FROM nginx:1.27-alpine
COPY deploy/nginx.conf /etc/nginx/conf.d/default.conf
COPY frontend /usr/share/nginx/html
# Trong bản triển khai, API nằm cùng tên miền với trang web
RUN sed -i '1i window.SPORTPARK_API_BASE = window.location.origin;' /usr/share/nginx/html/js/api.js
