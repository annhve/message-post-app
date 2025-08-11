SELECT
  post_id,
  COUNT(*) AS comment_count
FROM `crystalloids-candidates.annhve.message`
GROUP BY post_id
HAVING COUNT(*) > 10
ORDER BY comment_count DESC;


SELECT
  column_name,
  data_type,
  is_nullable
FROM
  `crystalloids-candidates.annhve.INFORMATION_SCHEMA.COLUMNS`
WHERE
  table_name = 'message';