package com.koreaIT.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.koreaIT.demo.interceptor.BeforeActionInterceptor;
import com.koreaIT.demo.interceptor.NeedLoginInterceptor;
import com.koreaIT.demo.interceptor.NeedLogoutInterceptor;
import com.koreaIT.demo.interceptor.SameOriginInterceptor;

@Configuration
public class MyWebMvcConfigurer implements WebMvcConfigurer{

	private BeforeActionInterceptor beforeActionInterceptor;
	private SameOriginInterceptor sameOriginInterceptor;
	private NeedLoginInterceptor needLoginInterceptor;
	private NeedLogoutInterceptor needLogoutInterceptor;

	public MyWebMvcConfigurer(BeforeActionInterceptor beforeActionInterceptor, SameOriginInterceptor sameOriginInterceptor, NeedLoginInterceptor needLoginInterceptor, NeedLogoutInterceptor needLogoutInterceptor) {
		this.beforeActionInterceptor = beforeActionInterceptor;
		this.sameOriginInterceptor = sameOriginInterceptor;
		this.needLoginInterceptor = needLoginInterceptor;
		this.needLogoutInterceptor = needLogoutInterceptor;
	}
	
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		
		InterceptorRegistration ir;
		
		ir = registry.addInterceptor(beforeActionInterceptor);
		ir.addPathPatterns("/**");
		ir.addPathPatterns("/favicon.ico");
		ir.excludePathPatterns("/resource/**");

		// 로그인 검사보다 먼저 실행해, 다른 사이트에서 온 상태 변경 요청은 바로 403으로 거부한다.
		ir = registry.addInterceptor(sameOriginInterceptor);
		ir.addPathPatterns("/usr/**");

		// default-deny: /usr/** 는 기본으로 로그인 필요, 아래 공개 URL만 제외한다.
		ir = registry.addInterceptor(needLoginInterceptor);
		ir.addPathPatterns("/usr/**");
		ir.excludePathPatterns("/usr/home/main");
		ir.excludePathPatterns("/usr/home/popUp");
		ir.excludePathPatterns("/usr/article/list");
		ir.excludePathPatterns("/usr/article/detail");
		ir.excludePathPatterns("/usr/recommendPoint/getRecommendPoint");
		ir.excludePathPatterns("/usr/member/login");
		ir.excludePathPatterns("/usr/member/join");
		ir.excludePathPatterns("/usr/member/loginIdDupChk");
		ir.excludePathPatterns("/usr/member/doJoin");
		ir.excludePathPatterns("/usr/member/doLogin");

		ir = registry.addInterceptor(needLogoutInterceptor);
		ir.addPathPatterns("/usr/member/join");
		ir.addPathPatterns("/usr/member/doJoin");
		ir.addPathPatterns("/usr/member/login");
		ir.addPathPatterns("/usr/member/doLogin");
		
	}
	
}