package com.esmt.researchplatform.controller;

import com.esmt.researchplatform.model.Domain;
import com.esmt.researchplatform.model.User;
import com.esmt.researchplatform.repository.DomainRepository;
import com.esmt.researchplatform.repository.UserRepository;
import com.esmt.researchplatform.security.JwtService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class WebController {

    private final JwtService       jwtService;
    private final DomainRepository domainRepository;
    private final UserRepository   userRepository;

    public WebController(JwtService jwtService,
                         DomainRepository domainRepository,
                         UserRepository userRepository) {
        this.jwtService       = jwtService;
        this.domainRepository = domainRepository;
        this.userRepository   = userRepository;
    }

    @GetMapping("/")
    public String index() { return "redirect:/login"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/dashboard")
    public String dashboard(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {
        injectCommon(userDetails, model);
        return "dashboard";
    }

    @GetMapping("/projects")
    public String projects(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {
        injectCommon(userDetails, model);
        List<Domain> domains = domainRepository.findAll();
        List<User>   users   = userRepository.findAll();
        model.addAttribute("domains", domains);
        model.addAttribute("allUsers", users);
        return "projects/list";
    }

    @GetMapping("/users")
    public String users(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {
        injectCommon(userDetails, model);
        return "users/list";
    }

    private void injectCommon(UserDetails userDetails, Model model) {
        if (userDetails != null) {
            model.addAttribute("jwtToken",
                    jwtService.generateToken(userDetails));
            model.addAttribute("currentUsername",
                    userDetails.getUsername());
            String role = userDetails.getAuthorities()
                    .iterator().next().getAuthority()
                    .replace("ROLE_", "");
            model.addAttribute("currentRole", role);
        }
    }
}