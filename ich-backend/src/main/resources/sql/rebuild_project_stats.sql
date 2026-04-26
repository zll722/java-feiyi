-- 基于真实业务表回填 ich_project 冗余统计字段
UPDATE ich_project p
SET
  p.collect_count = (
    SELECT COUNT(1)
    FROM uc_collection c
    WHERE c.target_type = 'PROJECT'
      AND c.target_id = p.id
  ),
  p.comment_count = (
    SELECT COUNT(1)
    FROM uc_comment cm
    WHERE cm.target_type = 'PROJECT'
      AND cm.target_id = p.id
      AND cm.status = 1
      AND cm.deleted = 0
  ),
  p.score_avg = (
    SELECT COALESCE(ROUND(AVG(cm.score), 1), 0)
    FROM uc_comment cm
    WHERE cm.target_type = 'PROJECT'
      AND cm.target_id = p.id
      AND cm.status = 1
      AND cm.deleted = 0
      AND cm.score IS NOT NULL
  )
WHERE p.deleted = 0;

-- 按你的选择：浏览量全部清零，后续由真实访问重新累计
UPDATE ich_project
SET view_count = 0
WHERE deleted = 0;
