# 白码短链后端镜像：通过 MODULE 构建参数复用于 aggregation 与 gateway 两个可执行模块
#   docker build --build-arg MODULE=aggregation -t shortlink-aggregation .
#   docker build --build-arg MODULE=gateway -t shortlink-gateway .
# 不写 # syntax= 指令：避免弱网/离线环境下 BuildKit 尝试联网拉取前端镜像
ARG MODULE=aggregation

FROM maven:3.9-eclipse-temurin-17 AS build
ARG MODULE
WORKDIR /workspace

# 先拷贝 POM 与配置文件，最大化 Maven 依赖层缓存
COPY pom.xml lombok.config ./
COPY admin/pom.xml admin/pom.xml
COPY project/pom.xml project/pom.xml
COPY gateway/pom.xml gateway/pom.xml
COPY aggregation/pom.xml aggregation/pom.xml
RUN mvn -B -ntp -q dependency:go-offline || true

# 再拷贝源码构建目标模块（-am 自动编译内部依赖模块）
COPY admin/src admin/src
COPY project/src project/src
COPY gateway/src gateway/src
COPY aggregation/src aggregation/src
RUN mvn -B -ntp -pl ${MODULE} -am package -DskipTests

FROM eclipse-temurin:17-jre AS runtime
ARG MODULE
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
# 注意：aggregation 与 gateway 打包产物前缀均为 shortlink-（无连字符）
COPY --from=build /workspace/${MODULE}/target/shortlink-${MODULE}.jar /app/app.jar
RUN groupadd --system app && useradd --system --gid app --uid 10001 app \
    && mkdir -p /app/logs /app/config && chown -R app:app /app
USER app
ENV TZ=Asia/Shanghai \
    JAVA_OPTS=""
EXPOSE 8000 8003 8004
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
