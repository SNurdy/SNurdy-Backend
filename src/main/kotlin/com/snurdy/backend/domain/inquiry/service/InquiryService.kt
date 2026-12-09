package com.snurdy.backend.domain.inquiry.service

import com.snurdy.backend.domain.inquiry.dto.CreateInquiryRequest
import com.snurdy.backend.domain.inquiry.dto.InquiryDetailResponse
import com.snurdy.backend.domain.inquiry.dto.InquiryImageUploadResponse
import com.snurdy.backend.domain.inquiry.dto.InquiryListResponse
import com.snurdy.backend.domain.inquiry.dto.UpdateInquiryRequest
import com.snurdy.backend.domain.inquiry.dto.toDetail
import com.snurdy.backend.domain.inquiry.dto.toEntity
import com.snurdy.backend.domain.inquiry.dto.toSummary
import com.snurdy.backend.domain.inquiry.entity.InquiryEntity
import com.snurdy.backend.domain.inquiry.mail.entity.InquiryMailOutboxEntity
import com.snurdy.backend.domain.inquiry.mail.entity.InquiryMailType
import com.snurdy.backend.domain.inquiry.mail.event.InquiryMailRequestedEvent
import com.snurdy.backend.domain.inquiry.mail.repository.InquiryMailOutboxRepository
import com.snurdy.backend.domain.inquiry.repository.InquiryAnswerRepository
import com.snurdy.backend.domain.inquiry.repository.InquiryRepository
import com.snurdy.backend.global.constants.InquiryError
import com.snurdy.backend.global.exception.ApiException
import com.snurdy.backend.global.storage.S3Properties
import com.snurdy.backend.global.storage.S3StorageService
import org.springframework.context.ApplicationEventPublisher
import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.net.URI
import java.time.Clock
import java.util.UUID

@Service
class InquiryService(
    private val inquiryRepository: InquiryRepository,
    private val inquiryAnswerRepository: InquiryAnswerRepository,
    private val inquiryMailOutboxRepository: InquiryMailOutboxRepository,
    private val inquiryRateLimiter: InquiryRateLimiter,
    private val s3StorageService: S3StorageService,
    private val s3Properties: S3Properties,
    private val eventPublisher: ApplicationEventPublisher,
    private val clock: Clock
) {

    @Transactional
    fun createInquiry(userId: UUID, request: CreateInquiryRequest): InquiryDetailResponse {
        validateImageUrls(userId, request.imageUrls)
        inquiryRateLimiter.checkMailSendingAllowed(userId)
        val inquiry = inquiryRepository.save(request.toEntity(userId))
        requestInquiryMail(inquiry, InquiryMailType.CREATED)
        return inquiry.toDetail(answer = null)
    }

    @Transactional(readOnly = true)
    fun listInquiries(userId: UUID): InquiryListResponse =
        InquiryListResponse(
            inquiries = inquiryRepository
                .findAllByUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(userId)
                .map { it.toSummary() }
        )

    @Transactional(readOnly = true)
    fun getInquiry(userId: UUID, inquiryId: Long): InquiryDetailResponse {
        val inquiry = inquiryRepository.findByIdAndUserIdAndDeletedAtIsNull(inquiryId, userId)
            ?: throw ApiException(InquiryError.NOT_FOUND)
        val answer = inquiryAnswerRepository.findByInquiryId(inquiry.id)
        return inquiry.toDetail(answer)
    }

    @Transactional
    fun updateInquiry(userId: UUID, inquiryId: Long, request: UpdateInquiryRequest): InquiryDetailResponse {
        val inquiry = inquiryRepository.findByIdAndUserIdAndDeletedAtIsNull(inquiryId, userId)
            ?: throw ApiException(InquiryError.NOT_FOUND)
        if (!inquiry.isEditable()) throw ApiException(InquiryError.NOT_MODIFIABLE)

        val content = request.content.trim()
        // 내용이 같으면 수정 메일이 중복으로 가지 않도록 아무것도 하지 않는다
        if (inquiry.hasSameContent(request.category, content, request.imageUrls)) {
            return inquiry.toDetail(answer = null)
        }

        validateImageUrls(userId, request.imageUrls)
        inquiryRateLimiter.checkMailSendingAllowed(userId)
        // TODO: 수정으로 빠진 이미지의 S3 객체 삭제 여부 미정
        inquiry.update(request.category, content, request.imageUrls)
        flushWithAnswerConflictCheck()
        requestInquiryMail(inquiry, InquiryMailType.UPDATED)
        return inquiry.toDetail(answer = null)
    }

    @Transactional
    fun deleteInquiry(userId: UUID, inquiryId: Long) {
        val inquiry = inquiryRepository.findByIdAndUserIdAndDeletedAtIsNull(inquiryId, userId)
            ?: throw ApiException(InquiryError.NOT_FOUND)
        if (!inquiry.isDeletable()) throw ApiException(InquiryError.NOT_MODIFIABLE)

        // TODO: 문의 삭제 시 첨부 이미지 S3 객체 삭제 여부 미정
        inquiry.softDelete(clock.instant())
        flushWithAnswerConflictCheck()
    }

    // 관리자 답변과 동시에 커밋되면 version 충돌이 커밋 시점에 나므로 미리 flush 해 문의 도메인 에러로 바꾼다
    private fun flushWithAnswerConflictCheck() {
        try {
            inquiryRepository.flush()
        } catch (e: OptimisticLockingFailureException) {
            throw ApiException(InquiryError.NOT_MODIFIABLE, cause = e)
        }
    }

    fun uploadImage(userId: UUID, image: MultipartFile?): InquiryImageUploadResponse {
        if (image == null || image.isEmpty) throw ApiException(InquiryError.IMAGE_REQUIRED)
        if (image.size > s3Properties.inquiryImageMaxSizeBytes) throw ApiException(InquiryError.IMAGE_TOO_LARGE)
        val extension = resolveAllowedExtension(image)

        val url = s3StorageService.upload(
            domainFolder = INQUIRY_IMAGE_FOLDER,
            filename = "${userId}/${UUID.randomUUID()}.${extension}",
            inputStream = image.inputStream,
            contentType = image.contentType ?: "image/${extension}"
        )
        return InquiryImageUploadResponse(imageUrl = url)
    }

    private fun resolveAllowedExtension(image: MultipartFile): String {
        val byContentType = when (image.contentType?.lowercase()) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/heic" -> "heic"
            else -> null
        }
        val byExtension = when (image.originalFilename?.substringAfterLast('.')?.lowercase()) {
            "jpg", "jpeg" -> "jpg"
            "png" -> "png"
            "heic" -> "heic"
            else -> null
        }
        if (byContentType == null || byContentType != byExtension) {
            throw ApiException(InquiryError.INVALID_IMAGE_FORMAT)
        }
        return byContentType
    }

    private fun validateImageUrls(userId: UUID, imageUrls: List<String>) {
        val ownPath = Regex(
            Regex.escape("/" + s3Properties.resolveKey(INQUIRY_IMAGE_FOLDER, "${userId}/")) + "[0-9a-f-]{36}\\.(jpg|png|heic)"
        )
        val isValid = imageUrls.distinct().size == imageUrls.size && imageUrls.all { url ->
            val uri = runCatching { URI(url) }.getOrNull() ?: return@all false
            uri.scheme == "https" &&
                    uri.host.orEmpty().startsWith("${s3Properties.bucket}.s3.") &&
                    uri.host.orEmpty().endsWith(".amazonaws.com") &&
                    ownPath.matches(uri.rawPath.orEmpty())
        }
        if (!isValid) throw ApiException(InquiryError.INVALID_IMAGE_URL)
    }

    private fun requestInquiryMail(inquiry: InquiryEntity, mailType: InquiryMailType) {
        val outbox = inquiryMailOutboxRepository.save(
            InquiryMailOutboxEntity(
                inquiryId = inquiry.id,
                mailType = mailType,
                category = inquiry.category,
                content = inquiry.content
            )
        )
        eventPublisher.publishEvent(InquiryMailRequestedEvent(outbox.id))
    }

    companion object {
        private const val INQUIRY_IMAGE_FOLDER = "inquiry"
    }
}