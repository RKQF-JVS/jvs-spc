FROM registry.cn-hangzhou.aliyuncs.com/rkqf/dragonwell:17

MAINTAINER jvs <www.bctools.com>

RUN yum install -y libgomp libstdc++ && yum clean all

RUN ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime
RUN echo 'Asia/Shanghai' > /etc/timezone
ADD ./target/jvs-spc-mgr.jar /app/app.jar
RUN mkdir -p /usr/share/fonts/zh_CN  && chmod 755 /usr/share/fonts
COPY arthas-boot.jar arthas-boot.jar
COPY templates templates

ENV LANG C.UTF-8

ENV JAVA_OPTS=""
ENV nacosAddr="cloud-nacos:8848"
ENV namespace="jvs"
ENV nacosPass="nacos"
ENV nacosName="nacos"

ENTRYPOINT ["sh","-c","java -Dspring.cloud.nacos.config.password=$nacosPass -Dspring.cloud.nacos.config.username=$nacosName -Dspring.cloud.nacos.discovery.server-addr=$nacosAddr -Dspring.cloud.nacos.discovery.namespace=$namespace $JAVA_OPTS -jar /app/app.jar"]




