package com.snurdy.backend.domain.inquiry.service

import com.snurdy.backend.domain.inquiry.dto.CreateInquiryRequest
import com.snurdy.backend.domain.inquiry.dto.InquiryDetailResponse
import com.snurdy.backend.domain.inquiry.dto.InquiryListResponse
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
    fun createInquiry(userId: UUID, request: CreateInquiryRequest, images: List<MultipartFile>): InquiryDetailResponse {
        if (images.size > MAX_IMAGE_COUNT) throw ApiException(InquiryError.TOO_MANY_IMAGES)
        val extensions = images.map { validateImage(it) }
        inquiryRateLimiter.checkMailSendingAllowed(userId)

        val imageUrls = images.zip(extensions) { image, extension -> uploadImage(userId, image, extension) }
        val inquiry = inquiryRepository.save(request.toEntity(userId, imageUrls))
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
    fun deleteInquiry(userId: UUID, inquiryId: Long) {
        val inquiry = inquiryRepository.findByIdAndUserIdAndDeletedAtIsNull(inquiryId, userId)
            ?: throw ApiException(InquiryError.NOT_FOUND)
        if (!inquiry.isDeletable()) throw ApiException(InquiryError.ALREADY_ANSWERED)

        inquiry.softDelete(clock.instant())
        flushWithAnswerConflictCheck()
    }

    // 관리자 답변과 동시에 커밋되면 version 충돌이 커밋 시점에 나므로 미리 flush 해 문의 도메인 에러로 바꾼다
    private fun flushWithAnswerConflictCheck() {
        try {
            inquiryRepository.flush()
        } catch (e: OptimisticLockingFailureException) {
            throw ApiException(InquiryError.ALREADY_ANSWERED, cause = e)
        }
    }

    private fun validateImage(image: MultipartFile): String {
        if (image.isEmpty) throw ApiException(InquiryError.EMPTY_IMAGE)
        if (image.size > s3Properties.inquiryImageMaxSizeBytes) throw ApiException(InquiryError.IMAGE_TOO_LARGE)
        return resolveAllowedExtension(image)
    }

    private fun uploadImage(userId: UUID, image: MultipartFile, extension: String): String =
        s3StorageService.upload(
            domainFolder = INQUIRY_IMAGE_FOLDER,
            filename = "${userId}/${UUID.randomUUID()}.${extension}",
            inputStream = image.inputStream,
            contentType = image.contentType ?: "image/${extension}"
        )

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
        private const val MAX_IMAGE_COUNT = 3
    }
}