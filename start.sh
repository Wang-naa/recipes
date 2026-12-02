#!/bin/sh
# Railway cap cong dong qua bien PORT (Railway tu dat, thay doi moi lan deploy).
# Tomcat mac dinh chay cong 8080 nen doi cong trong server.xml thanh $PORT.
PORT="${PORT:-8080}"
sed -i "s/port=\"8080\"/port=\"$PORT\"/" /usr/local/tomcat/conf/server.xml
exec catalina.sh run
