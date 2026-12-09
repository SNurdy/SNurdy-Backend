-- V67__add_image_urls_to_inquiries.sql
-- 문의 첨부 이미지 URL 목록 최대 3장

ALTER TABLE inquiries
    ADD COLUMN image_urls JSON NOT NULL DEFAULT (JSON_ARRAY()) COMMENT '첨부 이미지 S3 URL 배열' AFTER content;