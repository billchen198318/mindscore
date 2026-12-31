CREATE TABLE IF NOT EXISTS `tb_sys_mail_sequence` (
  `MAIL_DATE` char(8) NOT NULL,
  `CURRENT_NO` int(11) NOT NULL,
  PRIMARY KEY (`MAIL_DATE`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Pause mail producers until all application instances have been upgraded.
-- Preserve reservations even if the corresponding messages have been deleted.
INSERT INTO tb_sys_mail_sequence (MAIL_DATE, CURRENT_NO)
SELECT LEFT(MAIL_ID, 8), MAX(CAST(RIGHT(MAIL_ID, 9) AS UNSIGNED))
FROM tb_sys_mail_helper
WHERE MAIL_ID REGEXP '^[0-9]{17}$'
GROUP BY LEFT(MAIL_ID, 8)
ON DUPLICATE KEY UPDATE CURRENT_NO = GREATEST(CURRENT_NO, VALUES(CURRENT_NO));
