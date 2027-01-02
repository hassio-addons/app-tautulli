server {
    listen {{ .interface }}:{{ .port }} default_server;

    include /etc/nginx/includes/server_params.conf;
    include /etc/nginx/includes/proxy_params.conf;

    # Home Assistant compresses for the browser, and would unpack this first.
    gzip off;

    # NGINX would add its own port to redirects, which a browser can't reach.
    absolute_redirect off;

    location / {
        allow   172.30.32.2;
        deny    all;

        proxy_pass {{ .scheme }}://backend{{ .root }};

        # Tautulli expects to be at a fixed path, so its redirects, cookies and
        # the links in its pages have to get the path of Ingress instead.
        proxy_redirect http://$http_host{{ .root }} $http_x_ingress_path/;
        proxy_redirect https://$http_host{{ .root }} $http_x_ingress_path/;
        proxy_cookie_path / $http_x_ingress_path/;

        sub_filter_once off;
        sub_filter '"{{ .root }}auth/' '"$http_x_ingress_path/auth/';
        sub_filter '"{{ .root }}css/' '"$http_x_ingress_path/css/';
        sub_filter '"{{ .root }}images/' '"$http_x_ingress_path/images/';
        sub_filter '"{{ .root }}index"' '"$http_x_ingress_path/index"';
        sub_filter '"{{ .root }}js/' '"$http_x_ingress_path/js/';
        sub_filter '"{{ .root }}settings#' '"$http_x_ingress_path/settings#';
        sub_filter "'{{ .root }}auth/" "'$http_x_ingress_path/auth/";
        sub_filter '({{ .root }}images/' '($http_x_ingress_path/images/';
        sub_filter 'location = "{{ .root }}"' 'location = "$http_x_ingress_path/"';
    }
}
