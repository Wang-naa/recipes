# Chay web Bep Viet (WAR) tren Tomcat 10.1 + JDK 17.
# WAR duoc build truoc trong NetBeans (Clean and Build -> dist/recipes.war)
# roi commit cung vao repo; Railway build image tu Dockerfile nay.
FROM tomcat:10.1-jdk17-temurin

# Xoa webapp mac dinh cua Tomcat, chi chay recipes.
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy WAR da build san (context path /recipes).
COPY dist/recipes.war /usr/local/tomcat/webapps/recipes.war

# Script khoi dong: doi cong Tomcat thanh $PORT (Railway cap) roi chay.
# sed loai ky tu CR de script van chay duoc neu file bi luu dang CRLF tren Windows.
COPY start.sh /usr/local/tomcat/start.sh
RUN sed -i 's/\r$//' /usr/local/tomcat/start.sh && chmod +x /usr/local/tomcat/start.sh

EXPOSE 8080

CMD ["/usr/local/tomcat/start.sh"]
