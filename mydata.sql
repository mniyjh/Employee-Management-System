create database mydata;
use mydata;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for announcement
-- ----------------------------
DROP TABLE IF EXISTS `announcement`;
CREATE TABLE `announcement`  (
                                 `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '公告id',
                                 `title` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '标题',
                                 `releaseTime` date NULL DEFAULT NULL COMMENT '发布时间',
                                 `roleToSee` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '谁可以看',
                                 `content` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '内容',
                                 `author` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '发布者',
                                 `eid` int(11) NULL DEFAULT NULL COMMENT '发布者id',
                                 PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 24 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of announcement
-- ----------------------------
INSERT INTO `announcement` VALUES (5, '工资调整', '2025-03-25', '全部员工', '        关于工资调整的内容，我司将决定对全体员工的工资在之前的基础上加500元，以鼓励大家对公司的贡献，请全体员工再接再厉，为我司再创辉煌！！！哈哈哈哈', '管理员', 239971542);
INSERT INTO `announcement` VALUES (21, '发布公告', '2025-05-07', '全部员工', '   我就要随便发布公告', '客服经理', 446);
INSERT INTO `announcement` VALUES (23, '四月二十二号', '2025-04-22', '全部员工', '今天加班', '管理员', 239971542);

-- ----------------------------
-- Table structure for attendancesetting
-- ----------------------------
DROP TABLE IF EXISTS `attendancesetting`;
CREATE TABLE `attendancesetting`  (
                                      `starttime` time(0) NOT NULL COMMENT '签到时间',
                                      `lateststarttime` time(0) NOT NULL COMMENT '最迟签到时间',
                                      `endtime` time(0) NULL DEFAULT NULL COMMENT '签退时间',
                                      PRIMARY KEY (`starttime`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of attendancesetting
-- ----------------------------
INSERT INTO `attendancesetting` VALUES ('08:30:00', '14:00:00', '18:00:00');

-- ----------------------------
-- Table structure for depart
-- ----------------------------
DROP TABLE IF EXISTS `depart`;
CREATE TABLE `depart`  (
                           `dept_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '部门id',
                           `dept_name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '部门名',
                           `dept_address` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '部门地址',
                           `established` date NULL DEFAULT NULL COMMENT '创建时间',
                           PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of depart
-- ----------------------------
INSERT INTO `depart` VALUES (1, '研发部', '重庆市', '2025-03-04');
INSERT INTO `depart` VALUES (2, '推广部', '重庆市', '2025-03-05');
INSERT INTO `depart` VALUES (3, '客服部', '重庆市', '2025-03-05');
INSERT INTO `depart` VALUES (4, '财务部', '重庆市', '2025-03-05');
INSERT INTO `depart` VALUES (5, '行政部', '重庆市', '2025-03-05');

-- ----------------------------
-- Table structure for employee
-- ----------------------------
DROP TABLE IF EXISTS `employee`;
CREATE TABLE `employee`  (
                             `id` int(20) NOT NULL AUTO_INCREMENT COMMENT 'id(工号）',
                             `name` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '姓名',
                             `sex` varchar(8) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '性别',
                             `edu` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '学历',
                             `wage` double(50, 0) NULL DEFAULT NULL COMMENT '工资',
                             `password` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '密码',
                             `hiredate` date NULL DEFAULT NULL COMMENT '入职时间',
                             `birthday` date NULL DEFAULT NULL COMMENT '出生日期',
                             `phone` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '手机号',
                             `email` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '邮箱',
                             PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 239971549 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of employee
-- ----------------------------
INSERT INTO `employee` VALUES (446, '赵武', '男', '本科', 0, '123456', '2025-03-13', '1995-06-15', '18532563258', '365236598@qq.com');
INSERT INTO `employee` VALUES (475, '长老', '女', '本科', 6800, '0kLi3Q', '2025-03-26', '1998-02-20', '16352874126', '632563@qq.com');
INSERT INTO `employee` VALUES (478, '张锋', '女', '本科', 6300, 'kCm7ii', '2025-03-27', '1988-07-22', '13526358745', '6325635478@qq.com');
INSERT INTO `employee` VALUES (479, '李志斌', '女', '研究生', 8900, '123456', '2025-03-28', '1997-12-10', '18536258745', '25625478@qq.com');
INSERT INTO `employee` VALUES (480, '李白', '男', '本科', 12000, 'x72uE7', '2025-03-27', '1998-04-10', '12536259856', '325863@qq.com');
INSERT INTO `employee` VALUES (481, '赵四', '女', '本科', 7960, 'xhQuQH', '2025-03-11', '1999-01-14', '13652475869', '98694@qq.com');
INSERT INTO `employee` VALUES (482, '五百', '男', '大专', 5900, 'M4KKTS', '2025-03-11', '2001-03-09', '13625412362', '998569@qq.com');
INSERT INTO `employee` VALUES (507, '362', '男', '本科', 3620, '0xs7T0', '2025-03-27', '1998-03-27', '13652458795', '326325236@qq.com');
INSERT INTO `employee` VALUES (508, '武当山', '男', '本科', 23000, '5n6Jh4', '2013-03-14', '1983-08-26', '15896586325', '965847@qq.com');
INSERT INTO `employee` VALUES (239971542, 'admin', '男', '本科', 10000, '123456', '2025-04-12', '2000-01-01', '13677949176', '2464814664@qq.com');
INSERT INTO `employee` VALUES (239971543, '张钊', '男', '本科', 10000, '123456', '2025-02-24', '2000-01-01', '13799469176', '2464814664@qq.com');
INSERT INTO `employee` VALUES (239971544, '王森旭', '男', '本科', 10000, '123123', '2025-03-03', '2000-01-01', '13677949176', '2464814664@qq.com');
INSERT INTO `employee` VALUES (239971545, '万顺治', '男', '本科', 10000, '123123', '2025-02-23', '2000-01-01', '12312312312', '12312312312@qq.com');
INSERT INTO `employee` VALUES (239971546, '郑永康', '男', '本科', 10000, '123456', '2025-04-22', '2000-01-01', '13677949176', '2464814664@qq.com');
INSERT INTO `employee` VALUES (239971547, 'lysoar', '男', '本科', 10000, '123456', '2025-04-23', '2000-01-01', '13677949176', '2464814664@qq.com');
INSERT INTO `employee` VALUES (239971548, 'siufatbb', '男', '本科', 10000, '123456', '2025-04-06', '2000-01-01', '17815213110', '17815213110@qq.com');

-- ----------------------------
-- Table structure for employee_depart
-- ----------------------------
DROP TABLE IF EXISTS `employee_depart`;
CREATE TABLE `employee_depart`  (
                                    `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '员工部门id',
                                    `eid` int(11) NOT NULL COMMENT '员工表id',
                                    `did` int(11) NOT NULL COMMENT '部门表id',
                                    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 109 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of employee_depart
-- ----------------------------
INSERT INTO `employee_depart` VALUES (1, 239971542, 1);
INSERT INTO `employee_depart` VALUES (10, 446, 3);
INSERT INTO `employee_depart` VALUES (39, 475, 4);
INSERT INTO `employee_depart` VALUES (42, 478, 3);
INSERT INTO `employee_depart` VALUES (43, 479, 1);
INSERT INTO `employee_depart` VALUES (44, 480, 5);
INSERT INTO `employee_depart` VALUES (45, 481, 3);
INSERT INTO `employee_depart` VALUES (46, 482, 2);
INSERT INTO `employee_depart` VALUES (71, 507, 1);
INSERT INTO `employee_depart` VALUES (72, 508, 1);
INSERT INTO `employee_depart` VALUES (101, 239971543, 1);
INSERT INTO `employee_depart` VALUES (102, 239971544, 2);
INSERT INTO `employee_depart` VALUES (103, 239971545, 1);
INSERT INTO `employee_depart` VALUES (104, 239971546, 3);
INSERT INTO `employee_depart` VALUES (106, 239971547, 1);
INSERT INTO `employee_depart` VALUES (108, 239971548, 1);

-- ----------------------------
-- Table structure for employee_role
-- ----------------------------
DROP TABLE IF EXISTS `employee_role`;
CREATE TABLE `employee_role`  (
                                  `id` int(20) NOT NULL AUTO_INCREMENT COMMENT '员工角色id',
                                  `eid` int(20) NULL DEFAULT NULL COMMENT '员工id',
                                  `rid` int(20) NULL DEFAULT NULL COMMENT '角色id',
                                  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 428 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of employee_role
-- ----------------------------
INSERT INTO `employee_role` VALUES (328, 446, 7);
INSERT INTO `employee_role` VALUES (357, 475, 2);
INSERT INTO `employee_role` VALUES (360, 478, 2);
INSERT INTO `employee_role` VALUES (361, 479, 3);
INSERT INTO `employee_role` VALUES (362, 480, 2);
INSERT INTO `employee_role` VALUES (363, 481, 2);
INSERT INTO `employee_role` VALUES (364, 482, 2);
INSERT INTO `employee_role` VALUES (389, 507, 2);
INSERT INTO `employee_role` VALUES (390, 508, 2);
INSERT INTO `employee_role` VALUES (418, 239971542, 1);
INSERT INTO `employee_role` VALUES (420, 239971543, 2);
INSERT INTO `employee_role` VALUES (421, 239971544, 2);
INSERT INTO `employee_role` VALUES (422, 239971545, 2);
INSERT INTO `employee_role` VALUES (423, 239971546, 3);
INSERT INTO `employee_role` VALUES (425, 239971547, 3);
INSERT INTO `employee_role` VALUES (427, 239971548, 2);

-- ----------------------------
-- Table structure for leavetime
-- ----------------------------
DROP TABLE IF EXISTS `leavetime`;
CREATE TABLE `leavetime`  (
                              `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '请假id',
                              `eid` int(11) NOT NULL COMMENT '员工id',
                              `starttime` date NULL DEFAULT NULL COMMENT '开始时间',
                              `endtime` date NULL DEFAULT NULL COMMENT '结束时间',
                              `reason` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '请假理由',
                              `filldate` date NULL DEFAULT NULL COMMENT '填表时间',
                              `status` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '审批状态',
                              `days` int(6) NULL DEFAULT NULL COMMENT '请假天数',
                              PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 42 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of leavetime
-- ----------------------------
INSERT INTO `leavetime` VALUES (36, 446, '2025-04-15', '2025-04-16', '请假', '2025-03-28', '已通过', 2);
INSERT INTO `leavetime` VALUES (37, 239971542, '2025-04-15', '2025-04-30', '出差', '2025-04-12', '已通过', 12);
INSERT INTO `leavetime` VALUES (38, 239971542, '2025-05-01', '2025-05-09', '出差', '2025-04-12', '已通过', 5);
INSERT INTO `leavetime` VALUES (39, 239971542, '2025-04-14', '2025-04-15', '家中有事', '2025-04-22', '已通过', 2);
INSERT INTO `leavetime` VALUES (40, 239971542, '2025-04-06', '2025-04-09', '有事情', '2025-04-23', '未通过', 4);
INSERT INTO `leavetime` VALUES (41, 239971542, '2025-04-14', '2025-04-15', '家中有事情', '2025-04-24', '待审批', 2);

-- ----------------------------
-- Table structure for overtime
-- ----------------------------
DROP TABLE IF EXISTS `overtime`;
CREATE TABLE `overtime`  (
                             `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '加班id',
                             `eid` int(11) NOT NULL COMMENT '员工id',
                             `days` int(20) NULL DEFAULT NULL COMMENT '加班天数',
                             `starttime` date NULL DEFAULT NULL COMMENT '开始时间',
                             `endtime` date NULL DEFAULT NULL COMMENT '结束时间',
                             `reason` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '理由',
                             `filldate` date NULL DEFAULT NULL COMMENT '填表时间',
                             `status` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '状态',
                             PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 45 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of overtime
-- ----------------------------
INSERT INTO `overtime` VALUES (43, 446, 2, '2025-05-09', '2025-05-10', '请假', '2025-05-07', '已通过');
INSERT INTO `overtime` VALUES (44, 239971542, 2, '2025-04-17', '2025-04-18', '未完成任务', '2025-04-12', '未通过');

-- ----------------------------
-- Table structure for permission
-- ----------------------------
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission`  (
                               `id` bigint(20) NOT NULL AUTO_INCREMENT,
                               `name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
                               `desc_` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
                               `url` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
                               PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of permission
-- ----------------------------
INSERT INTO `permission` VALUES (1, 'addProduct', '研发部权限', '/addProduct');
INSERT INTO `permission` VALUES (2, 'deleteProduct', '推广部权限', '/deleteProduct');
INSERT INTO `permission` VALUES (3, 'editeProduct', '客服部权限', '/editeProduct');
INSERT INTO `permission` VALUES (4, 'updateProduct', '财务部权限', '/updateProduct');
INSERT INTO `permission` VALUES (5, 'listProduct', '行政部权限', '/listProduct');

-- ----------------------------
-- Table structure for picture
-- ----------------------------
DROP TABLE IF EXISTS `picture`;
CREATE TABLE `picture`  (
                            `eid` int(11) NOT NULL COMMENT '员工id',
                            `date` timestamp(0) NULL DEFAULT NULL COMMENT '最近更改日期',
                            `name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '图片名',
                            `path` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '图片路径',
                            PRIMARY KEY (`eid`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of picture
-- ----------------------------
INSERT INTO `picture` VALUES (446, '2025-01-05 14:05:34', '1609827115781.jpg', '/images/1609827115781.jpg');
INSERT INTO `picture` VALUES (239971542, '2025-04-12 09:31:24', '1618192584422.jpg', '/images/1618192584422.jpg');

-- ----------------------------
-- Table structure for punchclock
-- ----------------------------
DROP TABLE IF EXISTS `punchclock`;
CREATE TABLE `punchclock`  (
                               `id` int(8) NOT NULL AUTO_INCREMENT COMMENT '考勤id',
                               `employeeid` int(8) NOT NULL COMMENT '员工号id',
                               `punch_inTime` datetime(0) NULL DEFAULT NULL COMMENT '签到时间',
                               `punch_outTime` datetime(0) NULL DEFAULT NULL COMMENT '签退时间',
                               `attendanceTime` date NULL DEFAULT NULL COMMENT '考勤当天日期',
                               `ps` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
                               PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 118 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of punchclock
-- ----------------------------
INSERT INTO `punchclock` VALUES (90, 446, '2025-03-26 08:46:23', '2025-03-26 18:46:31', '2025-03-26', '正常');
INSERT INTO `punchclock` VALUES (92, 446, '2025-03-27 08:36:35', NULL, '2025-03-27', '正常');
INSERT INTO `punchclock` VALUES (93, 446, '2025-04-09 08:38:58', '2025-04-09 18:09:13', '2025-04-09', '正常');
INSERT INTO `punchclock` VALUES (94, 446, '2025-04-07 08:40:41', '2025-04-25 18:26:52', '2025-04-07', '正常');
INSERT INTO `punchclock` VALUES (95, 446, '2025-04-15 08:41:30', '2025-04-15 18:41:53', '2025-04-15', '正常');
INSERT INTO `punchclock` VALUES (96, 446, '2025-04-13 09:11:17', '2025-04-13 18:02:44', '2025-04-13', '迟到');
INSERT INTO `punchclock` VALUES (97, 446, '2025-04-14 09:00:00', '2025-04-14 18:01:56', '2025-04-14', '正常');
INSERT INTO `punchclock` VALUES (98, 446, '2025-04-23 08:45:37', '2025-04-23 18:01:49', '2025-04-23', '正常');
INSERT INTO `punchclock` VALUES (107, 475, '2025-03-09 08:37:53', NULL, '2025-03-09', '正常');
INSERT INTO `punchclock` VALUES (108, 239971542, '2025-03-09 08:51:59', '2025-03-09 16:23:07', '2025-03-09', '正常');
INSERT INTO `punchclock` VALUES (109, 239971542, '2025-04-12 09:31:35', NULL, '2025-04-12', '迟到');
INSERT INTO `punchclock` VALUES (111, 239971546, '2025-04-12 11:09:59', NULL, '2025-04-12', '迟到');
INSERT INTO `punchclock` VALUES (112, 239971542, '2025-04-20 11:50:52', NULL, '2025-04-20', '迟到');
INSERT INTO `punchclock` VALUES (113, 239971542, '2025-04-22 10:47:37', NULL, '2025-04-22', '迟到');
INSERT INTO `punchclock` VALUES (115, 239971542, '2025-04-23 20:45:58', NULL, '2025-04-23', '迟到');
INSERT INTO `punchclock` VALUES (116, 239971547, '2025-04-23 22:35:49', NULL, '2025-04-23', '迟到');
INSERT INTO `punchclock` VALUES (117, 239971542, '2025-04-28 11:10:57', NULL, '2025-04-28', '迟到');

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
                         `id` bigint(11) NOT NULL AUTO_INCREMENT COMMENT '角色id',
                         `name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '角色名称',
                         `desc_` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '角色描述',
                         PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, 'admin', '管理员');
INSERT INTO `role` VALUES (2, 'employee', '普通员工');
INSERT INTO `role` VALUES (3, 'yfManager', '研发经理');
INSERT INTO `role` VALUES (4, 'cwManager', '财务经理');
INSERT INTO `role` VALUES (5, 'xzManager', '行政经理');
INSERT INTO `role` VALUES (6, 'tgManager', '推广经理');
INSERT INTO `role` VALUES (7, 'kfManager', '客服经理');

-- ----------------------------
-- Table structure for role_permission
-- ----------------------------
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission`  (
                                    `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                    `rid` bigint(20) NULL DEFAULT NULL,
                                    `pid` bigint(20) NULL DEFAULT NULL,
                                    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 61 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of role_permission
-- ----------------------------
INSERT INTO `role_permission` VALUES (1, 1, 1);
INSERT INTO `role_permission` VALUES (2, 1, 2);
INSERT INTO `role_permission` VALUES (3, 1, 3);
INSERT INTO `role_permission` VALUES (4, 1, 4);
INSERT INTO `role_permission` VALUES (5, 1, 5);
INSERT INTO `role_permission` VALUES (6, 2, 1);
INSERT INTO `role_permission` VALUES (57, 3, 2);
INSERT INTO `role_permission` VALUES (58, 4, 3);
INSERT INTO `role_permission` VALUES (59, 5, 4);
INSERT INTO `role_permission` VALUES (60, 6, 5);

-- ----------------------------
-- Table structure for travelschedule
-- ----------------------------
DROP TABLE IF EXISTS `travelschedule`;
CREATE TABLE `travelschedule`  (
                                   `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '出差id',
                                   `eid` int(11) NOT NULL COMMENT '员工id',
                                   `starttime` date NULL DEFAULT NULL COMMENT '开始时间',
                                   `endtime` date NULL DEFAULT NULL COMMENT '结束时间',
                                   `reason` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '理由',
                                   `filldate` date NULL DEFAULT NULL COMMENT '填表时间',
                                   `status` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '状态',
                                   `days` int(6) NULL DEFAULT NULL COMMENT '天数',
                                   `address` varchar(80) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '出差地址',
                                   PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 34 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of travelschedule
-- ----------------------------
INSERT INTO `travelschedule` VALUES (33, 446, '2025-04-08', '2025-04-16', '出差', '2025-03-28', '已通过', 7, '重庆市巴南区');

-- ----------------------------
-- Triggers structure for table employee
-- ----------------------------
DROP TRIGGER IF EXISTS `e_l`;
delimiter ;;
CREATE TRIGGER `e_l` AFTER DELETE ON `employee` FOR EACH ROW begin
    delete from overtime where overtime.eid = old.id;
    delete from leavetime where leavetime.eid = old.id;
    delete from picture where picture.eid = old.id;
    delete from punchclock where punchclock.employeeid = old.id;
    delete from travelschedule where travelschedule.eid = old.id;
    delete from employee_role where employee_role.eid = old.id;
    delete from employee_depart where employee_depart.eid = old.id;
end
;;
delimiter ;

SET FOREIGN_KEY_CHECKS = 1;

set @@GLOBAL.sql_mode='STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';


-- 1. 重置所有非管理员员工密码为"123456"
UPDATE employee 
SET password = '123456' 
WHERE id != 239971542;  -- 保留管理员密码不变



-- 7. 输出修改结果报告
SELECT '密码重置' AS Operation, COUNT(*) AS AffectedRows 
