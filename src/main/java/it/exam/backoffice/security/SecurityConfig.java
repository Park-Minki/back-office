package it.exam.backoffice.security;

import it.exam.backoffice.common.handler.LoginFailureHandler;
import it.exam.backoffice.common.handler.LoginSuccessHandler;
import it.exam.backoffice.common.handler.LogoutHandler;
import it.exam.backoffice.security.service.UserServiceDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.HttpStatusAccessDeniedHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserServiceDetails serviceDetails;

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer(){
        return web ->  
            web.ignoring()
                .requestMatchers("/static/imgs/**")
                .requestMatchers(PathRequest.toStaticResources().atCommonLocations());
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{

        http.csrf(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(
                auth ->
                    auth.requestMatchers("/user/login").permitAll()
                    .requestMatchers("/user/login/error").permitAll()
                    .requestMatchers("/user/logout/**").permitAll()
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .requestMatchers("/.well-known/**").permitAll()
                    .requestMatchers("/favicon.ico").permitAll()
                    .requestMatchers("/gal/**", "/api/v1/gal/**").permitAll()
                    //.requestMatchers("/board/**", "/api/v1/board/**").permitAll()
                    //.requestMatchers("/admin/**", "/api/v1/admin/**").permitAll()
                    .anyRequest().authenticated()             
            )
            .formLogin(
                form ->
                    form.loginPage("/user/login")
                        .loginProcessingUrl("/login/proc")
                        .successHandler(new LoginSuccessHandler())
                       .failureHandler(new LoginFailureHandler())
            ).logout(
                out->
                        out.logoutUrl("/logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .clearAuthentication(true)
                        .logoutSuccessHandler(new LogoutHandler())
            )
            .exceptionHandling(exp ->
                  exp.defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                          request -> request.getRequestURI().startsWith("/api/")
                ).defaultAccessDeniedHandlerFor(
                    new HttpStatusAccessDeniedHandler(HttpStatus.FORBIDDEN),
                          request -> request.getRequestURI().startsWith("/api/")
            ));

        return http.build();
    }

    @Bean
    public AuthenticationProvider authProvider() {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(serviceDetails);
        provider.setPasswordEncoder(bcyPasswordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder bcyPasswordEncoder(){
        return  new BCryptPasswordEncoder();
    }
}
