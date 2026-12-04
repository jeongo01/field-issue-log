package com.koreaIT.demo.interceptor;

import java.net.URI;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// CSRF 방어: 상태를 바꾸는 요청은 같은 사이트(scheme + host + port)에서 온 것만 받는다.
@Component
public class SameOriginInterceptor implements HandlerInterceptor {

	private static final Set<String> CHECK_METHODS = Set.of("POST", "PUT", "DELETE");

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

		if(!CHECK_METHODS.contains(request.getMethod().toUpperCase(Locale.ROOT))) {
			return true;
		}

		String serverOrigin = toOrigin(request.getScheme(), request.getServerName(), request.getServerPort());

		// Origin이 있으면 Origin으로 판단하고, 없을 때만 Referer로 판단한다.
		String source = request.getHeader("Origin");

		if(source == null) {
			source = request.getHeader("Referer");
		}

		if(source != null && serverOrigin.equals(toOrigin(source))) {
			return true;
		}

		response.sendError(HttpServletResponse.SC_FORBIDDEN, "허용되지 않은 요청입니다.");
		return false;
	}

	// Origin 또는 Referer 값을 "scheme://host:port" 형태로 바꾼다. 해석할 수 없으면 null.
	private String toOrigin(String url) {
		try {
			URI uri = new URI(url);

			if(uri.getScheme() == null || uri.getHost() == null) {
				return null;
			}

			return toOrigin(uri.getScheme(), uri.getHost(), uri.getPort());
		} catch (Exception e) {
			return null;
		}
	}

	// 기본 포트(http 80, https 443)를 명시해 "http://a.com"과 "http://a.com:80"을 같게 본다.
	private String toOrigin(String scheme, String host, int port) {
		scheme = scheme.toLowerCase(Locale.ROOT);

		if(port == -1) {
			port = scheme.equals("https") ? 443 : 80;
		}

		return scheme + "://" + host.toLowerCase(Locale.ROOT) + ":" + port;
	}
}
