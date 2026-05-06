# 电影票务系统API接口文档

## 基础信息

| 项目    | 地址                                |
| ----- | --------------------------------- |
| 后端服务  | http://localhost:8080             |
| Web前端 | http://localhost:5173             |
| 微信小程序 | localhost:8080/api (需在微信开发者工具中运行) |

## 通用说明

- 所有API请求都需要在Header中携带Token: `Authorization: Bearer <token>`
- 用户角色：`admin`(管理员)、`cinema`(影院)、`user`(普通用户)
- 日期格式：`yyyy-MM-dd HH:mm:ss`
- 响应格式：成功 `{success: true, data: ...}`，失败 `{success: false, message: "错误信息"}`

---

## 一、认证接口

### 1.1 用户登录

```
POST /api/auth/login
Content-Type: application/json

Request:
{
  "username": "admin",
  "password": "123456"
}

Response:
{
  "success": true,
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "role": "admin",
  "cinemaId": null
}
```

### 1.2 用户注册

```
POST /api/auth/register
Content-Type: application/json

Request:
{
  "username": "user1",
  "password": "123456",
  "role": "user",           // user/cinema
  "cinemaId": null          // 影院用户需要填写
}

Response:
{"success": true}
```

---

## 二、电影接口

### 2.1 获取电影列表

```
GET /api/movies

Header: Authorization: Bearer <token>

Response:
[
  {
    "id": 1,
    "name": "流浪地球2",
    "poster": "https://...",
    "director": "郭帆",
    "actors": "吴京,刘德华...",
    "type": "科幻",
    "duration": 173,
    "rating": 8.5,
    "description": "太阳危机即将来袭...",
    "releaseDate": "2023-01-22",
    "wantWatch": 1000,
    "isPreSale": false
  }
]
```

### 2.2 获取即将上映

```
GET /api/movies/expected

Response: 返回想看人数前5的电影列表
```

### 2.3 获取电影详情

```
GET /api/movies/{id}

Response: 返回单个电影详细信息
```

### 2.4 添加电影 (管理员)

```
POST /api/movies
Authorization: Bearer <token> (role=admin)

Request:
{
  "name": "流浪地球2",
  "poster": "https://...",
  "director": "郭帆",
  "actors": "吴京,刘德华",
  "type": "科幻",
  "duration": 173,
  "rating": 8.5,
  "description": "...",
  "releaseDate": "2023-01-22"
}

Response: {"success": true, "id": 1}
```

---

## 三、影院接口

### 3.1 获取影院列表

```
GET /api/cinema/list

Response:
[
  {
    "id": 1,
    "name": "万达影城",
    "address": "北京市朝阳区...",
    "avatar": "https://..."
  }
]
```

### 3.2 获取影院票房 (影院用户)

```
GET /api/cinema/boxoffice
Authorization: Bearer <token> (role=cinema)

Response:
{
  "today": 15000.00,
  "week": 98000.00,
  "month": 380000.00,
  "total": 1500000.00
}
```

### 3.3 获取影院售出票券 (影院用户)

```
GET /api/cinema/tickets
Authorization: Bearer <token> (role=cinema)

Response:
[
  {
    "id": 1,
    "movieName": "流浪地球2",
    "scheduleTime": "2023-02-01 19:00:00",
    "seatNumber": "A5",
    "price": 50.00,
    "status": "used"
  }
]
```

### 3.4 获取收入趋势 (影院用户)

```
GET /api/cinema/trend
Authorization: Bearer <token> (role=cinema)

Response:
[
  {"date": "2023-01-01", "revenue": 5000},
  {"date": "2023-01-02", "revenue": 6800}
]
```

---

## 四、影厅接口

### 4.1 获取影厅列表 (影院用户)

```
GET /api/cinema/halls
Authorization: Bearer <token> (role=cinema)

Response:
[
  {"name": "1号厅", "seats": 100, "type": "普通", "price": 50},
  {"name": "VIP厅", "seats": 30, "type": "VIP", "price": 80}
]
```

### 4.2 添加影厅 (影院用户)

```
POST /api/cinema/halls
Authorization: Bearer <token> (role=cinema)

Request:
{
  "name": "3号厅",
  "seats": 120,
  "type": "IMAX",
  "price": 60
}

Response: {"success": true, "message": "添加成功"}
```

### 4.3 删除影厅 (影院用户)

```
DELETE /api/cinema/halls/{name}
Authorization: Bearer <token> (role=cinema)

Response: {"success": true, "message": "删除成功"}
```

---

## 五、排期接口

### 5.1 获取排期列表

```
GET /api/schedules?cinemaId=1&movieId=1

Response:
[
  {
    "id": 1,
    "movieId": 1,
    "cinemaId": 1,
    "movieName": "流浪地球2",
    "cinemaName": "万达影城",
    "showTime": "2023-02-01 19:00:00",
    "price": 50.00,
    "hall": "1号厅",
    "totalSeats": 100
  }
]
```

### 5.2 获取排期详情

```
GET /api/schedules/{id}

Response: 返回单个排期详细信息，包含totalSeats
```

### 5.3 获取已售座位

```
GET /api/schedules/{scheduleId}/seats

Response: ["A1", "A2", "B5"]
```

### 5.4 添加排期 (影院用户)

```
POST /api/schedules
Authorization: Bearer <token> (role=cinema)

Request:
{
  "movieId": 1,
  "showTime": "2023-02-01 19:00:00",
  "price": 50,
  "hall": "1号厅"
}

Response: {"success": true}
// totalSeats会自动从影厅获取
```

### 5.5 删除排期 (影院用户)

```
DELETE /api/schedules/{id}
Authorization: Bearer <token> (role=cinema)

Response: {"success": true}
```

---

## 六、用户接口

### 6.1 获取用户信息

```
GET /api/user/info
Authorization: Bearer <token> (role=user)

Response:
{
  "success": true,
  "id": 1,
  "username": "user1",
  "nickname": "张三",
  "role": "user",
  "avatar": "https://..."
}
```

### 6.2 修改昵称

```
PUT /api/user/nickname
Authorization: Bearer <token> (role=user)

Request:
{
  "nickname": "新昵称"
}

Response: {"success": true}
```

### 6.3 修改头像

```
POST /api/user/avatar
Authorization: Bearer <token> (role=user)

Request:
{
  "avatar": "https://oss.../avatar.jpg"
}

Response: {"success": true}
```

### 6.4 购票

```
POST /api/user/ticket
Authorization: Bearer <token> (role=user)

Request:
{
  "scheduleId": 1,
  "seatNumber": "A5"
}

Response:
{
  "success": true,
  "ticketId": 1,
  "message": "购票成功"
}
```

### 6.5 批量购票

```
POST /api/user/tickets/batch
Authorization: Bearer <token> (role=user)

Request:
{
  "scheduleId": 1,
  "seatNumbers": ["A1", "A2", "A3"]
}

Response: {"success": true}
```

### 6.6 获取我的票券

```
GET /api/user/tickets
Authorization: Bearer <token> (role=user)

Response:
[
  {
    "id": 1,
    "movieName": "流浪地球2",
    "cinemaName": "万达影城",
    "hall": "1号厅",
    "seatNumber": "A5",
    "price": 50,
    "showTime": "2023-02-01 19:00:00",
    "status": "used"
  }
]
```

### 6.7 退票

```
DELETE /api/user/ticket/{ticketId}
Authorization: Bearer <token> (role=user)

Response: {"success": true}
```

---

## 七、评论接口

### 7.1 获取电影评论

```
GET /api/comments/movie/{movieId}?page=1&size=10

Response:
{
  "comments": [
    {
      "id": 1,
      "userId": 1,
      "username": "user1",
      "avatar": "https://...",
      "content": "非常好看！",
      "rating": 5,
      "createTime": "2023-02-01 12:00:00"
    }
  ],
  "total": 100
}
```

### 7.2 获取影院评论

```
GET /api/comments/cinema/{cinemaId}?page=1&size=10

Response: 同电影评论格式
```

### 7.3 添加评论 (普通用户)

```
POST /api/comments
Authorization: Bearer <token> (role=user)

Request:
{
  "movieId": 1,
  "content": "非常好看！",
  "rating": 5,
  "cinemaId": 1  // 可选，评论影院时填写
}

Response: {"success": true}
```

---

## 八、管理员接口

### 8.1 获取票房统计

```
GET /api/admin/boxoffice
Authorization: Bearer <token> (role=admin)

Response:
{
  "today": 50000.00,
  "week": 350000.00,
  "month": 1200000.00
}
```

### 8.2 获取所有影院

```
GET /api/admin/cinemas
Authorization: Bearer <token> (role=admin)

Response: 返回所有影院列表
```

### 8.3 获取所有票券

```
GET /api/admin/tickets
Authorization: Bearer <token> (role=admin)

Response: 返回所有票券列表
```

---

## 九、文件上传

### 9.1 上传文件

```
POST /api/file
Content-Type: multipart/form-data

Request:
file: (文件二进制)

Response:
{
  "success": true,
  "url": "https://oss-cn-beijing.aliyuncs.com/..."
}
```

---

## 十、测试账号

| 账号       | 密码     | 角色    |
| -------- | ------ | ----- |
| admin    | 123456 | 管理员   |
| wanda    | 123456 | 万达电影院 |
| jinyi    | 123456 | 金逸电影院 |
| hengdian | 123456 | 横店电影院 |
| user1    | 123456 | 普通用户  |

---

## 十一、数据库表结构

### 11.1 用户表 (user)

| 字段        | 类型           | 说明     |
| --------- | ------------ | ------ |
| id        | BIGINT       | 主键     |
| username  | VARCHAR(50)  | 用户名    |
| password  | VARCHAR(100) | 密码     |
| nickname  | VARCHAR(50)  | 昵称     |
| role      | VARCHAR(20)  | 角色     |
| avatar    | VARCHAR(500) | 头像URL  |
| cinema_id | BIGINT       | 关联影院ID |

### 11.2 电影表 (movie)

| 字段           | 类型           | 说明     |
| ------------ | ------------ | ------ |
| id           | BIGINT       | 主键     |
| name         | VARCHAR(100) | 电影名    |
| poster       | VARCHAR(500) | 海报     |
| director     | VARCHAR(100) | 导演     |
| actors       | VARCHAR(500) | 演员     |
| type         | VARCHAR(50)  | 类型     |
| duration     | INT          | 时长(分钟) |
| rating       | DECIMAL(3,1) | 评分     |
| description  | TEXT         | 简介     |
| release_date | DATE         | 上映日期   |
| want_watch   | INT          | 想看人数   |
| is_pre_sale  | TINYINT      | 是否预售   |

### 11.3 影院表 (cinema)

| 字段      | 类型           | 说明  |
| ------- | ------------ | --- |
| id      | BIGINT       | 主键  |
| name    | VARCHAR(100) | 影院名 |
| address | VARCHAR(500) | 地址  |
| avatar  | VARCHAR(500) | 头像  |

### 11.4 影厅表 (hall)

| 字段        | 类型            | 说明   |
| --------- | ------------- | ---- |
| id        | BIGINT        | 主键   |
| cinema_id | BIGINT        | 影院ID |
| name      | VARCHAR(50)   | 影厅名  |
| seats     | INT           | 座位数  |
| type      | VARCHAR(50)   | 类型   |
| price     | DECIMAL(10,2) | 基础票价 |

### 11.5 排期表 (schedule)

| 字段          | 类型            | 说明   |
| ----------- | ------------- | ---- |
| id          | BIGINT        | 主键   |
| movie_id    | BIGINT        | 电影ID |
| cinema_id   | BIGINT        | 影院ID |
| show_time   | DATETIME      | 放映时间 |
| price       | DECIMAL(10,2) | 票价   |
| hall        | VARCHAR(50)   | 影厅名  |
| total_seats | INT           | 总座位数 |

### 11.6 票券表 (ticket)

| 字段          | 类型            | 说明   |
| ----------- | ------------- | ---- |
| id          | BIGINT        | 主键   |
| user_id     | BIGINT        | 用户ID |
| schedule_id | BIGINT        | 排期ID |
| seat_number | VARCHAR(10)   | 座位号  |
| price       | DECIMAL(10,2) | 价格   |
| status      | VARCHAR(20)   | 状态   |
| create_time | DATETIME      | 创建时间 |

### 11.7 评论表 (comment)

| 字段          | 类型       | 说明   |
| ----------- | -------- | ---- |
| id          | BIGINT   | 主键   |
| user_id     | BIGINT   | 用户ID |
| movie_id    | BIGINT   | 电影ID |
| cinema_id   | BIGINT   | 影院ID |
| content     | TEXT     | 内容   |
| rating      | INT      | 评分   |
| create_time | DATETIME | 创建时间 |
