package com.scm.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.scm.entities.User;
import com.scm.forms.UserForm;
import com.scm.helper.Message;
import com.scm.helper.MessageType;
import com.scm.services.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class PageController {

    private final UserService userService;

    // Constructor Injection
    public PageController(UserService service) {
        this.userService = service;
    }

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
   
   @GetMapping("/contact")
    public String contactPage(){
        System.out.println("Contact Page Loading...");
        return "contact";
    }

    //Registration components
    @GetMapping("/login")
    public String loginPage(){
        System.out.println("Login Page Loading...");
        return "login";
    }
    
    @GetMapping("/register")
    public String signUpPage(Model model){
        System.out.println("Sign Up Page Loading...");

         UserForm userForm = new UserForm();
        // userForm.setAbout("This is about : Write something about yourself");
        model.addAttribute("userForm", userForm);

        return "register";
    }

    //Processing registration
    @RequestMapping(value = "/do-register", method = RequestMethod.POST)
    public String processRegister(@Valid @ModelAttribute UserForm userForm, BindingResult result , HttpSession session){
       
        System.out.println("Processing registration..");
        //fetch from data
        System.out.println(userForm);

        // validate form data
        if (result.hasErrors()) {
            return "register";
        }

        //save to db
        User user = new User();
        user.setName(userForm.getName());
        user.setEmail(userForm.getEmail());
        user.setPassword(userForm.getPassword());
        user.setAbout(userForm.getAbout());
        user.setPhoneNumber(userForm.getPhoneNumber());
        user.setEnabled(false);
        user.setProfilePic(
                "https://www.pngall.com/user-png/download/168764/");

        User savedUser = userService.saveUser(user);

        System.out.println("user saved :");

        //Alert Message
        //session.setAttribute("message", "Ragistration Successful !");

        Message message = Message.builder().content("Registration Successful !").type(MessageType.green).build();
        session.setAttribute("message", message);

        // Redirection
        return "redirect:/register";
    }



}
