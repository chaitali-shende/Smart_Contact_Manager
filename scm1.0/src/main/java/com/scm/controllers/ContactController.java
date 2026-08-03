package com.scm.controllers;

import org.slf4j.Logger;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.scm.entities.Contact;
import com.scm.entities.User;
import com.scm.forms.ContactForm;
import com.scm.forms.ContactSearchForm;
import com.scm.helper.AppConstants;
import com.scm.helper.Helper;
import com.scm.helper.Message;
import com.scm.helper.MessageType;
import com.scm.services.ContactService;
import com.scm.services.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@Controller
@RequestMapping("/user/contacts")
@RequiredArgsConstructor
public class ContactController {

    private  Logger logger = org.slf4j.LoggerFactory.getLogger(ContactController.class);

    private final ContactService contactService;
    private final UserService userService;

    // add contact page
    @RequestMapping("/add")
    public String addContactView(Model model) {

        ContactForm contactForm = new ContactForm();
        contactForm.setFavorite(true);
        model.addAttribute("contactForm", contactForm);
        return "user/add_contact";
    }

    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public String saveContact(@Valid @ModelAttribute ContactForm contactForm,
        BindingResult result, Authentication authentication, HttpSession session){

        //Validation 
        if(result.hasErrors()){
            result.getAllErrors().forEach(error -> logger.info(error.toString()));

            session.setAttribute("message", Message.builder()
                                .content("Please correct the errors")
                                .type(MessageType.red)
                                .build());
            return "user/add_contact" ;
        }

        String username = Helper.getEmailOfLoggedInUser(authentication);
        
        User user = userService.getUserByEmail(username);

        Contact contact = new Contact();

        contact.setName(contactForm.getName());
        contact.setFavourite(contactForm.isFavorite());
        contact.setEmail(contactForm.getEmail());
        contact.setPhoneNumber(contactForm.getPhoneNumber());
        contact.setAddress(contactForm.getAddress());
        contact.setDescription(contactForm.getDescription());
        contact.setUser(user);
        contact.setLinkedInLink(contactForm.getLinkedInLink());

        contactService.save(contact);
        System.out.println(contactForm);

        session.setAttribute("message", Message.builder()
                            .content("Contact added successfully")
                            .type(MessageType.green)
                            .build());
        return "redirect:/user/contacts/add";
    }

    @RequestMapping
    public String viewContact(@RequestParam(value = "page", defaultValue = "0") int page,
    @RequestParam(value = "size", defaultValue = "8") int size,
    @RequestParam(value = "sortBy", defaultValue = "name") String sortBy,
    @RequestParam(value = "direction" , defaultValue = "asc") String direction,
    Model model, Authentication authentication){

    String username =  Helper.getEmailOfLoggedInUser(authentication);

    User user = userService.getUserByEmail(username);

    Page<Contact> pageContact = contactService.getByUser(user, page, size, sortBy, direction);

    model.addAttribute("pageContact", pageContact);
    model.addAttribute("pageSize", AppConstants.PAGE_SIZE);

    model.addAttribute("contactSearchForm", new ContactSearchForm());

        // load all contacts
        contactService.getByUserId(null);

        return "user/contacts";
    }

    //search handler
    @RequestMapping("/search")
    public String searchHandler(
            @ModelAttribute ContactSearchForm contactSearchForm,
            @RequestParam(value = "size", defaultValue = AppConstants.PAGE_SIZE + "") int size,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(value = "direction", defaultValue = "asc") String direction,
            Model model, Authentication authentication) {
    
        logger.info("field {} keyword {}", contactSearchForm.getField(), contactSearchForm.getValue());
    
        var user = userService.getUserByEmail(
                Helper.getEmailOfLoggedInUser(authentication));
    
        Page<Contact> pageContact = null;
    
        if (contactSearchForm.getField().equalsIgnoreCase("name")) {
    
            pageContact = contactService.searchByName(
                    contactSearchForm.getValue(), size, page, sortBy, direction, user);
    
        } else if (contactSearchForm.getField().equalsIgnoreCase("email")) {
    
            pageContact = contactService.searchByEmail(
                    contactSearchForm.getValue(), size, page, sortBy, direction, user);
    
        } else if (contactSearchForm.getField().equalsIgnoreCase("phone")) {
    
            pageContact = contactService.searchByPhoneNumber(
                    contactSearchForm.getValue(), size, page, sortBy, direction, user);
    
        } else {
            pageContact = contactService.getByUser(user, page, size, sortBy, direction);
        }
    
        model.addAttribute("contactSearchForm", contactSearchForm);
        model.addAttribute("pageContact", pageContact);
        model.addAttribute("pageSize", AppConstants.PAGE_SIZE);
    
        return "user/contacts";  
    }    

     // detete contact
    @RequestMapping("/delete/{contactId}")
    public String deleteContact( @PathVariable("contactId") String contactId,
            HttpSession session) {

        contactService.delete(contactId);
        logger.info("contactId {} deleted", contactId);

        session.setAttribute("message",
                Message.builder()
                        .content("Contact is Deleted successfully !! ")
                        .type(MessageType.green)
                        .build() );
        return "redirect:/user/contacts";
    }

      // update contact
    @GetMapping("/view/{contactId}")
    public String updateContactFormView(
            @PathVariable("contactId") String contactId,
            Model model) {

        var contact = contactService.getById(contactId);
        ContactForm contactForm = new ContactForm();
        contactForm.setName(contact.getName());
        contactForm.setEmail(contact.getEmail());
        contactForm.setPhoneNumber(contact.getPhoneNumber());
        contactForm.setAddress(contact.getAddress());
        contactForm.setDescription(contact.getDescription());
        contactForm.setFavorite(contact.isFavourite());
        contactForm.setLinkedInLink(contact.getLinkedInLink());
        contactForm.setPicture(contact.getPicture());
        ;
        model.addAttribute("contactForm", contactForm);
        model.addAttribute("contactId", contactId);

        return "user/update_contact_view";
    }

    @RequestMapping(value = "/update/{contactId}", method = RequestMethod.POST)
    public String updateContact(@PathVariable("contactId") String contactId,
            @Valid @ModelAttribute ContactForm contactForm,
            BindingResult bindingResult, Model model) {

        if (bindingResult.hasErrors()) {
            return "user/update_contact";
        }

        var con = contactService.getById(contactId);
        con.setId(contactId);
        con.setName(contactForm.getName());
        con.setEmail(contactForm.getEmail());
        con.setPhoneNumber(contactForm.getPhoneNumber());
        con.setAddress(contactForm.getAddress());
        con.setDescription(contactForm.getDescription());
        con.setPicture(contactForm.getPicture());
        con.setFavourite(contactForm.isFavorite());
        con.setLinkedInLink(contactForm.getLinkedInLink());

        var updateCon = contactService.update(con);
        logger.info("updated contact {}", updateCon);

        model.addAttribute("message", Message.builder()
        .content("Contact Updated Successfully !!")
        .type(MessageType.green).build());

        return "redirect:/user/contacts/" + contactId;
    }
}
