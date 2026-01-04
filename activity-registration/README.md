# 校园活动报名系统

一个基于Spring Boot的校园活动报名管理系统，支持活动发布、学生报名、扫码签到和数据统计等功能。

## 功能特性

### 核心功能

1. **活动发布**
   - 社团管理员可以发布活动
   - 设置活动时间、地点、人数限制、报名截止时间
   - 支持编辑和删除活动

2. **报名模块**
   - 学生浏览活动列表
   - 提交报名（填写个人信息：姓名、班级）
   - 查看自己的报名记录
   - 查看报名结果

3. **签到模块**
   - 活动现场生成二维码
   - 学生扫描二维码进行签到
   - 支持手动签到（输入学号）
   - 标记已签到状态

4. **数据统计**
   - 查看活动报名人数
   - 查看签到率
   - 查看报名列表详情
   - 系统整体统计

## 技术栈

- **后端**: Spring Boot 3.1.5
- **数据库**: PostgreSQL
- **ORM**: JPA/Hibernate
- **模板引擎**: Thymeleaf
- **二维码生成**: ZXing
- **前端**: Bootstrap 5 + 自定义CSS

## 项目结构

```
src/main/java/com/campus/activity/
├── controller/          # 控制器层
│   ├── ActivityController.java    # 活动相关控制器
│   └── LoginController.java       # 登录控制器
├── entity/             # 实体类
│   ├── Activity.java              # 活动实体
│   └── Registration.java          # 报名实体
├── repository/         # 数据访问层
│   ├── ActivityRepository.java
│   └── RegistrationRepository.java
├── service/            # 服务层
│   ├── ActivityService.java
│   └── impl/
│       └── ActivityServiceImpl.java
└── util/               # 工具类
    └── QRCodeUtil.java            # 二维码生成工具

src/main/resources/
├── templates/          # 页面模板
│   ├── activity/      # 活动相关页面
│   │   ├── list.html              # 活动列表
│   │   ├── detail.html            # 活动详情
│   │   ├── form.html              # 发布/编辑活动
│   │   ├── manage.html            # 活动管理
│   │   ├── checkin.html           # 签到页面（组织者）
│   │   ├── qr-checkin.html        # 扫码签到页面（学生）
│   │   ├── statistics.html         # 统计页面
│   │   └── my-registrations.html   # 我的报名
│   └── login.html                 # 登录页面
└── application.yml     # 配置文件
```

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- PostgreSQL 12+

### 2. 数据库配置

创建数据库：
```sql
CREATE DATABASE campus_activity;
```

修改 `application.yml` 中的数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/campus_activity
    username: your_username
    password: your_password
```

### 3. 运行项目

```bash
# 使用Maven运行
mvn spring-boot:run

# 或打包后运行
mvn clean package
java -jar target/activity-registration-1.0.0.jar
```

### 4. 访问系统

- 首页: http://localhost:8080/activity/
- 活动列表: http://localhost:8080/activity/list
- 登录页面: http://localhost:8080/login

## 使用说明

### 学生端

1. **登录**
   - 访问登录页面
   - 输入学号、姓名（可选）
   - 选择身份为"学生"
   - 点击登录

2. **浏览活动**
   - 在活动列表页面查看所有可报名的活动
   - 点击"查看详情"了解活动详细信息

3. **报名活动**
   - 在活动详情页点击"立即报名"
   - 填写姓名和班级
   - 确认报名

4. **查看我的报名**
   - 在导航栏点击"我的报名"
   - 查看已报名的所有活动

5. **扫码签到**
   - 活动现场扫描组织者提供的二维码
   - 输入学号
   - 确认签到

### 组织者端

1. **登录**
   - 访问登录页面
   - 输入组织者ID（数字）
   - 选择身份为"组织者"
   - 点击登录

2. **发布活动**
   - 点击"活动管理"
   - 点击"发布新活动"
   - 填写活动信息（标题、描述、时间、地点、人数限制等）
   - 保存

3. **管理活动**
   - 在活动管理页面可以：
     - 编辑活动
     - 查看统计
     - 生成签到二维码
     - 删除活动

4. **查看统计**
   - 点击活动的"统计"按钮
   - 查看报名人数、签到率等数据
   - 查看报名列表

5. **签到管理**
   - 点击活动的"签到"按钮
   - 显示签到二维码供学生扫描
   - 支持手动输入学号签到

## 注意事项

1. **登录系统**：当前为简化版本，实际生产环境应集成真实的用户认证系统
2. **二维码URL**：生成二维码时使用的是localhost，生产环境需要修改为实际域名
3. **数据验证**：建议在生产环境中添加更完善的数据验证和异常处理
4. **权限控制**：当前权限控制较简单，建议加强权限验证

## 扩展建议

1. 添加用户管理模块（学生、组织者信息管理）
2. 添加邮件/短信通知功能
3. 添加活动分类和搜索功能
4. 添加数据导出功能（Excel）
5. 添加移动端API接口
6. 添加活动评价功能
7. 添加数据可视化图表

## 许可证

MIT License






