package com.koreaIT.demo.config;

import java.util.EnumSet;

import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.servlet.SessionTrackingMode;

@Configuration
public class SessionConfig {

	// 세션 ID를 쿠키로만 주고받게 해서, URL(;jsessionid=)에 세션 ID가 노출되지 않게 한다.
	@Bean
	public ServletContextInitializer sessionTrackingModeInitializer() {
		return servletContext -> servletContext.setSessionTrackingModes(EnumSet.of(SessionTrackingMode.COOKIE));
	}
}
