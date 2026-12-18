package com.koreaIT.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.koreaIT.demo.service.ArticleService;

@Controller
public class UsrHomeController {

	private ArticleService articleService;

	public UsrHomeController(ArticleService articleService) {
		this.articleService = articleService;
	}

	@RequestMapping("usr/home/main")
	public String showMain(Model model) {
		model.addAttribute("urgentArticles", articleService.getUrgentArticles());
		model.addAttribute("unresolvedArticles", articleService.getUnresolvedArticles());

		return "usr/home/main";
	}

	@RequestMapping("/")
	public String showRoot() {
		return "redirect:/usr/home/main";
	}

	@RequestMapping("/usr/home/popUp")
	public String popUp() {
		return "/usr/home/popUp";
	}
}
