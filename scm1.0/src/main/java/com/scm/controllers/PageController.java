package com.scm.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;



@Controller
public class PageController {

    @RequestMapping("/home")
    public String home(Model model){
        System.out.println("Home Page Handler");

        // Sending Data to View
        model.addAttribute("name", "Substring Technologies");
        model.addAttribute("linkedin", "www.linkedin.com/in/chaitali-shende-a28779256");
        model.addAttribute("githubRepo", "https://github.com/chaitali-shende/");
        return "home";
    }

    @RequestMapping("/about")
    public String aboutPage(Model model){
        model.addAttribute("isLogin", true);
        System.out.println("About Page Loading...");
        return "about";
    }

    @RequestMapping("/services")
    public String servicesPage(){
        System.out.println("Services Page Loading...");
        return "services";
    }

}
