-- V68__remove_inquiry_checking_status.sql
-- 확인중(CHECKING) 상태 제거에 따라 남아 있는 CHECKING 문의를 WAITING 으로 되돌린다

UPDATE inquiries SET status = 'WAITING' WHERE status = 'CHECKING';