package com.scm.helper;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;

public class Helper {
    
    public static String getEmailOfLoggedInUser(Authentication authentication){

        //AuthenticatedPrincipal principal = (AuthenticatedPrincipal)authentication.getPrincipal();

        if(authentication instanceof OAuth2AuthenticationToken){

            var oauth2AuthenicationToken = (OAuth2AuthenticationToken)authentication;
            var clientId = oauth2AuthenicationToken.getAuthorizedClientRegistrationId();

            var oauth2User = (OAuth2User)authentication.getPrincipal();
            String userName="";

            if(clientId.equalsIgnoreCase("google")){

                System.out.println("Getting email from Google");
                userName = oauth2User.getAttribute("email").toString();
            }
            else if(clientId.equalsIgnoreCase("github")){

                System.out.println("getting email from Github");
                userName = oauth2User.getAttribute("email") != null ? oauth2User.getAttribute("email").toString()
                : oauth2User.getAttribute("login").toString() + "@gmail.com" ;
            }
            
            return userName;
        }
        else {
            System.out.println("Getting data from local database");
            return authentication.getName();
        }
      
    }
}
