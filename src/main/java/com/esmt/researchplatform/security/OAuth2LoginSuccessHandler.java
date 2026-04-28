package com.esmt.researchplatform.security;

import com.esmt.researchplatform.model.Role;
import com.esmt.researchplatform.model.User;
import com.esmt.researchplatform.repository.RoleRepository;
import com.esmt.researchplatform.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2LoginSuccessHandler
        extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtService     jwtService;

    public OAuth2LoginSuccessHandler(UserRepository userRepository,
                                     RoleRepository roleRepository,
                                     JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.jwtService     = jwtService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        OAuth2User oAuth2User =
                (OAuth2User) authentication.getPrincipal();
        String email    = oAuth2User.getAttribute("email");
        String name     = oAuth2User.getAttribute("name");
        String googleId = oAuth2User.getAttribute("sub");

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            Role userRole = roleRepository.findByName("USER")
                    .orElse(roleRepository.save(
                            Role.builder().name("USER").build()));
            String username = email.split("@")[0]
                    .replaceAll("[^a-zA-Z0-9]", "")
                    + "_" + (System.currentTimeMillis() % 10000);
            return userRepository.save(User.builder()
                    .username(username).email(email)
                    .fullName(name).googleId(googleId)
                    .role(userRole).build());
        });

        if (user.getGoogleId() == null) {
            user.setGoogleId(googleId);
            userRepository.save(user);
        }

        String token = jwtService.generateToken(user);
        getRedirectStrategy().sendRedirect(request, response,
                "/dashboard?token=" + token);
    }
}