package com.snurdy.backend.global.constants

import org.springframework.http.HttpStatus

interface SuccessCode {
    val status: HttpStatus
    val code: String
    val message: String
}

enum class CommonSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    OK(HttpStatus.OK, "COMMON_S200", "요청이 성공했습니다"),
    CREATED(HttpStatus.CREATED, "COMMON_S201", "생성되었습니다")
}

enum class AuthSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    LOGIN(HttpStatus.OK, "AUTH_S001", "로그인에 성공했습니다"),
    LOGOUT(HttpStatus.OK, "AUTH_S002", "로그아웃에 성공했습니다"),
    SIGNUP(HttpStatus.CREATED, "AUTH_S003", "회원가입에 성공했습니다"),
    REISSUE(HttpStatus.OK, "AUTH_S004", "토큰 재발급에 성공했습니다"),
    MERGE(HttpStatus.OK, "AUTH_S005", "데이터 병합에 성공했습니다")
}

enum class BookmarkSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    LIST(HttpStatus.OK, "BOOKMARK_S001", "북마크 목록 조회에 성공했습니다"),
    ADD(HttpStatus.OK, "BOOKMARK_S002", "북마크를 추가했습니다"),
    REMOVE(HttpStatus.OK, "BOOKMARK_S003", "북마크를 삭제했습니다")
}

enum class UserSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    WITHDRAW(HttpStatus.OK, "USER_S002", "회원탈퇴에 성공했습니다"),
    GET_STREAK(HttpStatus.OK, "USER_S010", "스트릭 조회에 성공했습니다"),
    GET_PROFILE(HttpStatus.OK, "USER_S011", "프로필 조회에 성공했습니다"),
    UPDATE_PROFILE(HttpStatus.OK, "USER_S012", "프로필을 수정했습니다"),
    UPDATE_MARKETING_CONSENT(HttpStatus.OK, "USER_S013", "마케팅 수신 동의를 변경했습니다"),
    GET_DASHBOARD(HttpStatus.OK, "USER_S020", "학습 리포트 대시보드 조회에 성공했습니다"),
    LIST_DASHBOARD_GLOSSARIES(HttpStatus.OK, "USER_S021", "과 목록 조회에 성공했습니다"),
    LIST_DASHBOARD_GLOSSARY_STATISTICS(HttpStatus.OK, "USER_S022", "과 지표 리스트 조회에 성공했습니다"),
    UPDATE_DEFAULT_TEST_TYPES(HttpStatus.OK, "USER_S030", "기본 테스트 유형 리스트를 변경했습니다"),
    UPDATE_SELECTED_GLOSSARY(HttpStatus.OK, "USER_S031", "선택된 단어장으로 변경했습니다"),
    GET_PREFERENCES(HttpStatus.OK, "USER_S032", "사용자 학습 옵션 조회에 성공했습니다"),
    UPDATE_DEFAULT_CARD_COUNT(HttpStatus.OK, "USER_S033", "한 세션 학습 카드 수를 변경했습니다"),
    GET_STUDY_DASHBOARD(HttpStatus.OK, "USER_S023", "학습 Home 대시보드 조회에 성공했습니다")
}

enum class MigrationSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    START(HttpStatus.CREATED, "MIGRATION_S001", "마이그레이션이 시작되었습니다"),
    UPLOAD(HttpStatus.OK, "MIGRATION_S002", "업로드가 완료되었습니다"),
    FINALIZE(HttpStatus.OK, "MIGRATION_S003", "마이그레이션이 완료되었습니다"),
    STATUS(HttpStatus.OK, "MIGRATION_S004", "마이그레이션 상태 조회에 성공했습니다"),
    DECLINE(HttpStatus.OK, "MIGRATION_S005", "마이그레이션을 거부했습니다")
}

enum class ProfileImageSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    UPLOAD(HttpStatus.OK, "PROFILE_IMAGE_S001", "프로필 이미지를 변경했습니다")
}

// 기존 학습 API
enum class CardSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    LIST_CARDS(HttpStatus.OK, "CARD_S001", "학습 카드를 조회했습니다")
}

enum class TestSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    LIST_DISTRACTORS(HttpStatus.OK, "TEST_S001", "다지선다 오답을 생성했습니다"),
    SUBMIT_TEST(HttpStatus.OK, "TEST_S002", "테스트 결과를 반영했습니다"),
    LIST_TEST_CARDS(HttpStatus.OK, "TEST_S003", "테스트 카드를 조회했습니다")
}

enum class StudySuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    LIST_STUDY_CARDS(HttpStatus.OK, "STUDY_S001", "학습 카드를 조회했습니다")
}

enum class CalendarSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    GET_MONTHLY(HttpStatus.OK, "CALENDAR_S001", "월별 학습 캘린더 조회에 성공했습니다")
}

enum class DictionarySuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    // SEARCH(S001) 는 이전 클라이언트 계약 보존을 위해 enum 에 남겨둔다. 신규 호출은 endpoint 별 세분화 코드를 사용한다
    SEARCH(HttpStatus.OK, "DICTIONARY_S001", "조회에 성공했습니다"),
    SEARCH_TERMS(HttpStatus.OK, "DICTIONARY_S002", "용어 검색에 성공했습니다"),
    GET_TERM_DETAIL(HttpStatus.OK, "DICTIONARY_S003", "용어 상세 조회에 성공했습니다"),
    GET_GLOSSARIES(HttpStatus.OK, "DICTIONARY_S004", "용어장 목록 조회에 성공했습니다"),
    GET_GLOSSARY_TERMS(HttpStatus.OK, "DICTIONARY_S005", "용어장 용어 목록 조회에 성공했습니다"),
    SEARCH_BY_MORPHEME(HttpStatus.OK, "DICTIONARY_S006", "어근어미 키워드 검색에 성공했습니다"),
    LIST_MORPHEMES(HttpStatus.OK, "DICTIONARY_S007", "어근어미 목록 조회에 성공했습니다"),
    LIST_TERMS_BY_MORPHEME(HttpStatus.OK, "DICTIONARY_S008", "어근어미별 용어 목록 조회에 성공했습니다"),
    GET_DICTIONARY_VERSION(HttpStatus.OK, "DICTIONARY_S009", "사전 버전 조회에 성공했습니다")
}

enum class TermMemoSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    UPSERT_MEMO(HttpStatus.OK, "TERM_MEMO_S001", "메모를 저장했습니다"),
    DELETE_MEMO(HttpStatus.OK, "TERM_MEMO_S002", "메모를 삭제했습니다")
}

enum class WrongAnswerNoteSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    LIST_BY_PERIOD(HttpStatus.OK, "WRONG_ANSWER_NOTE_S001", "기간별 오답노트 카드 조회에 성공했습니다"),
    LIST_BY_GLOSSARY(HttpStatus.OK, "WRONG_ANSWER_NOTE_S002", "과별 오답노트 카드 조회에 성공했습니다"),
    LIST_PERIOD_TERMS(HttpStatus.OK, "WRONG_ANSWER_NOTE_S003", "기간별 오답 단어 목록 조회에 성공했습니다"),
    LIST_GLOSSARY_TERMS(HttpStatus.OK, "WRONG_ANSWER_NOTE_S004", "과별 오답 단어 목록 조회에 성공했습니다"),
    DELETE_TERMS(HttpStatus.OK, "WRONG_ANSWER_NOTE_S005", "오답 단어를 삭제했습니다"),
    LIST_ALL_GLOSSARIES(HttpStatus.OK, "WRONG_ANSWER_NOTE_S006", "전 과목 오답노트 카드 조회에 성공했습니다")
}

enum class CustomNoteSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    CREATE_NOTE(HttpStatus.CREATED, "CUSTOM_NOTE_S001", "커스텀 단어장을 생성했습니다"),
    LIST_NOTES(HttpStatus.OK, "CUSTOM_NOTE_S002", "커스텀 단어장 목록 조회에 성공했습니다"),
    GET_NOTE(HttpStatus.OK, "CUSTOM_NOTE_S003", "커스텀 단어장 상세 조회에 성공했습니다"),
    UPDATE_NOTE(HttpStatus.OK, "CUSTOM_NOTE_S004", "커스텀 단어장을 수정했습니다"),
    DELETE_NOTE(HttpStatus.OK, "CUSTOM_NOTE_S005", "커스텀 단어장을 삭제했습니다"),
    ADD_TERMS(HttpStatus.OK, "CUSTOM_NOTE_S006", "단어를 추가했습니다"),
    DELETE_TERM(HttpStatus.OK, "CUSTOM_NOTE_S007", "단어를 삭제했습니다"),
    LIST_TERMS(HttpStatus.OK, "CUSTOM_NOTE_S008", "커스텀 단어장 단어 목록 조회에 성공했습니다"),
    DELETE_TERMS(HttpStatus.OK, "CUSTOM_NOTE_S009", "선택한 단어들을 삭제했습니다"),
    DELETE_NOTES(HttpStatus.OK, "CUSTOM_NOTE_S010", "선택한 커스텀 단어장들을 삭제했습니다"),
    ISSUE_SHARE_CODE(HttpStatus.CREATED, "CUSTOM_NOTE_S011", "공유 코드를 발급했습니다"),
    GET_SHARED_NOTE(HttpStatus.OK, "CUSTOM_NOTE_S012", "공유 단어장 조회에 성공했습니다"),
    IMPORT_SHARED_NOTE(HttpStatus.CREATED, "CUSTOM_NOTE_S013", "공유 단어장을 불러왔습니다"),
    REVOKE_SHARE_CODE(HttpStatus.OK, "CUSTOM_NOTE_S014", "공유 코드를 비활성화했습니다"),
    GET_SHARE_CODE(HttpStatus.OK, "CUSTOM_NOTE_S015", "공유 코드 조회에 성공했습니다"),
    ADD_TERM_TO_NOTES(HttpStatus.OK, "CUSTOM_NOTE_S016", "선택한 단어장들에 단어를 추가했습니다"),
    LIST_NOTES_FOR_TERM(HttpStatus.OK, "CUSTOM_NOTE_S017", "단어 기준 커스텀 단어장 보유 현황 조회에 성공했습니다")
}

enum class VersionSuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    CHECK(HttpStatus.OK, "VERSION_S001", "업데이트 확인이 완료되었습니다");
}

enum class InquirySuccess(
    override val status: HttpStatus,
    override val code: String,
    override val message: String
) : SuccessCode {
    CREATE_INQUIRY(HttpStatus.CREATED, "INQUIRY_S001", "문의를 등록했습니다"),
    LIST_INQUIRIES(HttpStatus.OK, "INQUIRY_S002", "문의 목록 조회에 성공했습니다"),
    GET_INQUIRY(HttpStatus.OK, "INQUIRY_S003", "문의 상세 조회에 성공했습니다"),
    UPDATE_INQUIRY(HttpStatus.OK, "INQUIRY_S004", "문의를 수정했습니다"),
    DELETE_INQUIRY(HttpStatus.OK, "INQUIRY_S005", "문의를 삭제했습니다"),
    ADMIN_LIST_INQUIRIES(HttpStatus.OK, "INQUIRY_S006", "관리자 문의 목록 조회에 성공했습니다"),
    ADMIN_GET_INQUIRY(HttpStatus.OK, "INQUIRY_S007", "관리자 문의 상세 조회에 성공했습니다"),
    CREATE_INQUIRY_ANSWER(HttpStatus.CREATED, "INQUIRY_S008", "답변을 등록했습니다"),
    UPDATE_INQUIRY_ANSWER(HttpStatus.OK, "INQUIRY_S009", "답변을 수정했습니다"),
    CHECK_INQUIRY(HttpStatus.OK, "INQUIRY_S010", "문의를 확인중으로 변경했습니다"),
    UPLOAD_INQUIRY_IMAGE(HttpStatus.OK, "INQUIRY_S011", "문의 이미지를 업로드했습니다")
}