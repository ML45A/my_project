# 电影票务系统开发配置

## 重要规则
- 所有回复必须使用**中文**
- 不管用户使用什么语言，都必须用中文回答

## 技术栈
- 后端：Spring Boot + MyBatis-Plus + MySQL + Redis + 阿里云OSS
- 前端：Vue3 + Element Plus + Vite + Pinia

## 数据库
- MySQL：root/123456
- Redis：localhost:6379

## 阿里云OSS
- Bucket: big-event-tests
- Endpoint: oss-cn-beijing.aliyuncs.com

## 测试账号
- admin/123456 (管理员)
- wanda/123456 (万达电影院)
- jinyi/123456 (金逸电影院)
- hengdian/123456 (横店电影院)
- user1/123456 (普通用户)

## 约定
- 时间格式：yyyy-MM-dd HH:mm:ss
- 头像存储：阿里云OSS，URL存数据库user.avatar字段