-- ============================================================
-- 山东省非物质文化遗产管理系统 — 测试数据预置
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;

-- 清空已有数据 (可选，避免主键冲突)
TRUNCATE TABLE `sys_region`;
TRUNCATE TABLE `sys_category`;
TRUNCATE TABLE `sys_level`;
TRUNCATE TABLE `sys_tag`;
TRUNCATE TABLE `sys_user`;
TRUNCATE TABLE `inheritor_profile`;
TRUNCATE TABLE `user_profile`;
TRUNCATE TABLE `ich_project`;
TRUNCATE TABLE `ich_project_tag`;
TRUNCATE TABLE `ich_project_inheritor`;
TRUNCATE TABLE `inheritor_lineage`;
TRUNCATE TABLE `ich_media`;
TRUNCATE TABLE `ich_craft_step`;
TRUNCATE TABLE `ich_activity`;
TRUNCATE TABLE `ich_enrollment`;
TRUNCATE TABLE `inheritor_log`;
TRUNCATE TABLE `inheritor_artwork`;
TRUNCATE TABLE `inheritor_post`;
TRUNCATE TABLE `uc_comment`;
TRUNCATE TABLE `uc_collection`;
TRUNCATE TABLE `uc_follow`;
TRUNCATE TABLE `uc_consultation`;
TRUNCATE TABLE `ich_clue`;
TRUNCATE TABLE `uc_ugc_content`;
TRUNCATE TABLE `sys_notification`;
TRUNCATE TABLE `sys_announcement`;
TRUNCATE TABLE `sys_banner`;
TRUNCATE TABLE `uc_view_record`;

SET FOREIGN_KEY_CHECKS = 1;


-- 1. 地区数据 sys_region
INSERT INTO `sys_region` (`code`, `name`, `parent_code`, `level`, `sort_order`, `longitude`, `latitude`) VALUES
('370000', '山东省', NULL, 1, 1, 117.120098, 36.6512),
('370100', '济南市', '370000', 2, 1, 117.120098, 36.6512),
('370102', '历下区', '370100', 3, 1, 117.076899, 36.666611),
('370200', '青岛市', '370000', 2, 2, 120.38264, 36.067082),
('370300', '淄博市', '370000', 2, 3, 118.066427, 36.804936),
('370700', '潍坊市', '370000', 2, 4, 119.161756, 36.706774),
('370800', '济宁市', '370000', 2, 5, 116.592505, 35.405527),
('370900', '泰安市', '370000', 2, 6, 117.087641, 36.200102),
('371400', '德州市', '370000', 2, 7, 116.358249, 37.433999),
('371500', '聊城市', '370000', 2, 8, 115.986872, 36.457816);

-- 2. 分类数据 sys_category
INSERT INTO `sys_category` (`id`, `name`, `parent_id`, `sort_order`, `description`) VALUES
(1, '民间文学', NULL, 1, '神话、传说、故事等'),
(2, '传统音乐', NULL, 2, '民歌、器乐等'),
(3, '传统舞蹈', NULL, 3, '民间舞蹈等'),
(4, '传统戏剧', NULL, 4, '地方戏曲等'),
(5, '曲艺', NULL, 5, '说唱艺术等'),
(6, '传统体育、游艺与杂技', NULL, 6, '武术、杂技等'),
(7, '传统美术', NULL, 7, '绘画、雕塑、剪纸等'),
(8, '传统技艺', NULL, 8, '手工艺制造等'),
(9, '传统医药', NULL, 9, '中医药、民族医药等'),
(10, '民俗', NULL, 10, '节庆、婚丧、礼仪等');

-- 3. 级别数据 sys_level
INSERT INTO `sys_level` (`code`, `name`, `sort_order`) VALUES
('NATIONAL', '国家级', 1),
('PROVINCIAL', '省级', 2),
('MUNICIPAL', '市级', 3),
('COUNTY', '县级', 4);

-- 4. 标签数据 sys_tag
INSERT INTO `sys_tag` (`id`, `name`, `color`, `sort_order`) VALUES
(1, '百年历史', '#FF5733', 1),
(2, '手工制作', '#33FF57', 2),
(3, '濒危', '#FF3333', 3),
(4, '非遗工坊', '#3357FF', 4),
(5, '热门打卡', '#FFB533', 5);

-- 5. 用户数据 sys_user
-- 密码全部为 123456 加密后: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi
INSERT INTO `sys_user` (`id`, `username`, `password`, `role`, `nickname`, `email`, `phone`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'ADMIN', '系统管理员', 'admin@example.com', '13800138000', 1),
(2, 'weifang_zhang', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'INHERITOR', '张三(风筝大师)', 'zhangsan@example.com', '13800138001', 1),
(3, 'taishan_li', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'INHERITOR', '李四(皮影传人)', 'lisi@example.com', '13800138002', 1),
(4, 'normal_user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'USER', '文化爱好者王五', 'wangwu@example.com', '13800138003', 1),
(5, 'weifang_zhao', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'INHERITOR', '赵六(学徒)', 'zhaoliu@example.com', '13800138005', 1),
(6, 'linzi_zhou', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'INHERITOR', '周七(蹴鞠教练)', 'zhouqi@example.com', '13800138006', 1);

-- 6. 传承人档案 inheritor_profile
INSERT INTO `inheritor_profile` (`id`, `user_id`, `real_name`, `gender`, `birth_date`, `id_card`, `region_code`, `address`, `level`, `specialty`, `bio`, `apply_status`, `follower_count`, `view_count`) VALUES
(1, 2, '张三', 1, '1960-01-01', '370700196001011234', '370700', '潍坊市寒亭区杨家埠', 'NATIONAL', '扎制潍坊风筝', '自幼学习风筝制作，传承六世，代表作品有龙头蜈蚣等。', 'APPROVED', 1500, 3200),
(2, 3, '李四', 1, '1975-05-12', '370900197505121234', '370900', '泰安市泰山区东岳大街', 'PROVINCIAL', '泰山皮影戏表演与制作', '泰山皮影第七代传人，擅长十不闲表演技艺。', 'APPROVED', 800, 1500),
(3, 5, '赵六', 1, '1995-08-20', '370700199508201234', '370700', '潍坊市寒亭区', 'MUNICIPAL', '现代风筝创新设计', '新一代风筝传承人，致力于将现代审美融入传统扎制。', 'APPROVED', 120, 500),
(4, 6, '周七', 1, '1988-11-11', '370300198811111234', '370300', '淄博市临淄区太公湖', 'NATIONAL', '蹴鞠表演及器材制作', '临淄蹴鞠代表人物，曾多次出国参加文化交流。', 'APPROVED', 2200, 4800);

-- 7. 用户档案 user_profile
INSERT INTO `user_profile` (`id`, `user_id`, `real_name`, `gender`, `region_code`, `bio`) VALUES
(1, 4, '王五', 1, '370100', '热爱中国传统文化，特别喜欢手工艺。周末经常去各地看展览。');

-- 8. 非遗项目 ich_project
INSERT INTO `ich_project` (`id`, `name`, `category_id`, `level_code`, `region_code`, `summary`, `history`, `craft_process`, `protect_status`, `audit_status`, `view_count`, `collect_count`, `score_avg`) VALUES
(1, '潍坊风筝', 8, 'NATIONAL', '370700', '潍坊风筝是山东潍坊传统手工艺珍品，民间传统节日文化习俗。', '历史悠久，始于鲁国（鲁班做木鸢）。明清时期达到鼎盛...', '选竹、劈竹、扎骨架、糊纸、绘图等几十道工序。', 'GOOD', 'APPROVED', 10200, 850, 4.9),
(2, '泰山皮影戏', 4, 'NATIONAL', '370900', '泰山皮影戏是一种古老的传统民间艺术，又称“挑影子”。', '起源于明代，盛行于清代，是一种声乐、视觉结合的艺术。', '制皮（选料去毛）、雕刻、上色、组装等。', 'NORMAL', 'APPROVED', 6500, 420, 4.8),
(3, '临淄蹴鞠', 6, 'NATIONAL', '370300', '蹴鞠是中国古代的一种足球运动，临淄是世界足球起源地。', '战国时期齐都临淄就已盛行，汉代成为军中练兵之法。', '选购牛皮、裁剪、缝制、塞毛等（古代皮革球）。', 'GOOD', 'APPROVED', 8800, 600, 4.7),
(4, '德州扒鸡制作技艺', 8, 'NATIONAL', '371400', '德州扒鸡，山东传统名吃，鲁菜经典。', '创于清朝，康熙赐名“神州一奇”。', '选鸡、宰杀、涂蜜、油炸、药膳焖煮等。', 'GOOD', 'APPROVED', 15000, 1200, 5.0),
(5, '东阿阿胶制作技艺', 9, 'NATIONAL', '371500', '东阿阿胶是传统中药材，以驴皮为主要原料。', '历史可以追溯到距今2000多年前的汉代。', '泡皮、切皮、化皮、熬汁、凝胶、切片、晾胶。', 'GOOD', 'APPROVED', 9000, 700, 4.8);

-- 9. 项目-标签 ich_project_tag
INSERT INTO `ich_project_tag` (`project_id`, `tag_id`) VALUES
(1, 1), (1, 2), (1, 5),
(2, 1), (2, 3),
(3, 1),
(4, 1), (4, 2), (4, 5),
(5, 1), (5, 2);

-- 10. 项目-传承人 ich_project_inheritor
INSERT INTO `ich_project_inheritor` (`project_id`, `inheritor_id`, `is_primary`) VALUES
(1, 1, 1),
(1, 3, 0),
(2, 2, 1),
(3, 4, 1);

-- 11. 传承谱系 inheritor_lineage
INSERT INTO `inheritor_lineage` (`master_id`, `apprentice_id`, `project_id`, `start_year`, `relation_desc`) VALUES
(1, 3, 1, 2012, '正式收徒，传承潍坊风筝扎制技艺。');

-- 12. 非遗多媒体资料 ich_media
INSERT INTO `ich_media` (`project_id`, `uploader_id`, `type`, `title`, `file_url`, `audit_status`) VALUES
(1, 2, 'IMAGE', '龙头蜈蚣风筝展示', 'https://example.com/images/weifang_fengzheng.jpg', 'APPROVED'),
(2, 3, 'VIDEO', '十不闲表演实录', 'https://example.com/videos/taishan_piying.mp4', 'APPROVED'),
(3, 6, 'IMAGE', '蹴鞠复原图', 'https://example.com/images/linzi_cuju.jpg', 'APPROVED'),
(4, 1, 'IMAGE', '刚出锅的德州扒鸡', 'https://example.com/images/dezhou_paji.jpg', 'APPROVED');

-- 13. 工艺流程 ich_craft_step
INSERT INTO `ich_craft_step` (`project_id`, `step_no`, `title`, `content`) VALUES
(1, 1, '选竹与劈竹', '精选南方三年以上的毛竹，劈成合适粗细的竹条。'),
(1, 2, '扎骨架', '用丝线将竹条扎制成风筝的骨架，要求左右对称。'),
(1, 3, '糊纸与绘画', '将桃花纸或宣纸糊上，晾干后用国画颜料绘制色彩鲜艳的花纹。'),
(4, 1, '白条鸡整形', '将洗净的鸡进行盘型，将双腿交叉塞入腹腔，双翅从颈部穿出。'),
(4, 2, '涂蜜与油炸', '全身均匀涂抹蜂蜜水，放入高温油锅炸至金黄色。'),
(4, 3, '老汤慢炖', '放入含有八角、丁香等几十种香料的老汤中，大火煮沸后小火慢炖6-8小时。');

-- 14. 活动 ich_activity
INSERT INTO `ich_activity` (`id`, `title`, `type`, `project_id`, `organizer_id`, `description`, `start_time`, `end_time`, `location`, `region_code`, `max_capacity`, `enrolled_count`, `status`) VALUES
(1, '2026年潍坊风筝节文化体验周', 'WORKSHOP', 1, 1, '现场名师手把手教你扎制专属风筝。', DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY), '潍坊市世界风筝都纪念广场', '370700', 100, 1, 'PUBLISHED'),
(2, '泰山皮影戏公益演出', 'EXHIBITION', 2, 2, '免费观看纯正的泰山皮影戏表演。', DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY), '泰安市文化馆', '370900', 200, 0, 'PUBLISHED');

-- 15. 活动报名 ich_enrollment
INSERT INTO `ich_enrollment` (`activity_id`, `user_id`, `real_name`, `phone`, `status`) VALUES
(1, 4, '王五', '13800138003', 'APPROVED');

-- 16. 传承日志 inheritor_log
INSERT INTO `inheritor_log` (`inheritor_id`, `title`, `content`, `project_id`, `status`) VALUES
(1, '新设计的一批微型风筝', '今天尝试用极细的竹条做了一批手掌大小的沙燕风筝，测试飞行效果不错。', 1, 1),
(2, '整理老一辈留下的皮影人', '从箱底翻出了爷爷当年刻的皮影人，虽然皮质有些发黄，但线条依然灵动。', 2, 1);

-- 17. 传承人作品 inheritor_artwork
INSERT INTO `inheritor_artwork` (`inheritor_id`, `project_id`, `title`, `description`, `create_year`, `view_count`) VALUES
(1, 1, '百年献礼百米龙头蜈蚣', '为庆祝活动特制的超大风筝，全场120米，重达百斤。', 2021, 560),
(2, 2, '西游记全套皮影', '完整雕刻了唐僧师徒四人及各种妖怪的皮影道具。', 2015, 300);

-- 18. 传承人动态 inheritor_post
INSERT INTO `inheritor_post` (`inheritor_id`, `content`, `like_count`) VALUES
(1, '这几天的风真是不错，正是放风筝的好时候！欢迎大家来潍坊玩。', 45),
(2, '今晚在文化馆有免费演出，老少爷们儿捧个场哈。', 88);

-- 19. 评论 uc_comment
INSERT INTO `uc_comment` (`target_type`, `target_id`, `user_id`, `content`, `score`) VALUES
('PROJECT', 1, 4, '作为山东人，看到潍坊风筝能有这么好的发展，感到非常自豪！', 5),
('PROJECT', 4, 4, '德州扒鸡是真的好吃，连骨头都是酥的。', 5);

-- 20. 收藏 uc_collection
INSERT INTO `uc_collection` (`user_id`, `target_type`, `target_id`) VALUES
(4, 'PROJECT', 1),
(4, 'PROJECT', 2);

-- 21. 关注 uc_follow
INSERT INTO `uc_follow` (`follower_id`, `inheritor_id`) VALUES
(4, 1), (4, 2);

-- 22. 咨询 uc_consultation
INSERT INTO `uc_consultation` (`user_id`, `inheritor_id`, `project_id`, `question`, `answer`, `status`) VALUES
(4, 1, 1, '大师您好，我想请问下初学者自己在家扎风筝，是用普通的竹子就可以吗？', '建议购买专门处理过的烤条，韧性更好，不容易折断。', 'ANSWERED'),
(4, 2, 2, '李老师您好，请问最近有带徒弟的计划吗？', NULL, 'PENDING');

-- 23. 线索 ich_clue
INSERT INTO `ich_clue` (`reporter_id`, `name`, `region_code`, `description`, `status`) VALUES
(4, '济南某社区发现失传老字号糕点技艺', '370102', '有一位老爷爷每天推车卖的糕点，据说是有百年历史的宫廷配方，建议考察保护。', 'PENDING');

-- 24. UGC内容 uc_ugc_content
INSERT INTO `uc_ugc_content` (`user_id`, `project_id`, `type`, `content`) VALUES
(4, 1, 'STORY', '小时候每到春天，爸爸就会亲手给我扎一个沙燕风筝，那是我童年最美好的回忆。');

-- 25. 系统通知 sys_notification
INSERT INTO `sys_notification` (`receiver_id`, `type`, `title`, `content`) VALUES
(4, 'SYSTEM', '欢迎加入非遗大家庭', '欢迎您注册成为山东省非物质文化遗产管理系统的一员！在这里体验齐鲁文化的魅力。');

-- 26. 公告 sys_announcement
INSERT INTO `sys_announcement` (`title`, `content`, `target_role`, `publisher_id`, `status`, `is_top`) VALUES
('热烈庆祝平台正式上线', '历经半年筹备，山东省非遗数字管理平台今天正式对外提供服务！', 'ALL', 1, 1, 1),
('关于开展传承人年度审核的通知', '请各位传承人于本月底前登录系统完善个人档案，准备参加年度审核。', 'INHERITOR', 1, 1, 0);

-- 27. 轮播图 sys_banner
INSERT INTO `sys_banner` (`title`, `image_url`, `status`, `sort_order`, `target_type`, `target_id`) VALUES
('探秘齐鲁非遗：潍坊风筝', 'https://example.com/banner/weifang.jpg', 1, 1, 'PROJECT', 1),
('千年技艺：泰山皮影戏', 'https://example.com/banner/taishan.jpg', 1, 2, 'PROJECT', 2);

-- 28. 浏览记录 uc_view_record
INSERT INTO `uc_view_record` (`user_id`, `target_type`, `target_id`, `ip`) VALUES
(4, 'PROJECT', 1, '127.0.0.1'),
(4, 'PROJECT', 2, '127.0.0.1'),
(4, 'PROJECT', 4, '127.0.0.1');

