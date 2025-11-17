# 基础镜像：根据项目实际 JDK 版本选（这里用 17）
FROM openjdk:17-jdk-slim

LABEL maintainer="your-name"

WORKDIR /app

# 注意 JAR 包名称大小写匹配实际文件
COPY Medical-0.0.1-SNAPSHOT.jar /app/medical-app.jar

# 复制 Docker 环境配置文件（确保本地存在且路径正确）
COPY application.yml /app/config/application-docker.yml

# 暴露与应用、Compose 一致的端口
EXPOSE 3031

# 启动时指定激活 docker 配置，并确保配置文件路径被应用加载
ENTRYPOINT ["java", "-jar", "medical-app.jar", "--spring.profiles.active=docker"]