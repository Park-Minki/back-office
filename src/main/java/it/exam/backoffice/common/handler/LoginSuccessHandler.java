package it.exam.backoffice.common.handler;

import it.exam.backoffice.security.dto.UserSecureDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

import java.io.IOException;

public class LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private RequestCache requestCache = new HttpSessionRequestCache();
    private RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

    public void setRequestCache(RequestCache requestCache) {
		this.requestCache = requestCache;
	}

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws ServletException, IOException {
    
        setDefaultTargetUrl("/board/list");
        setAlwaysUseDefaultTargetUrl(false);
        
        request.getSession().setMaxInactiveInterval(1800);
        SavedRequest savedRequest = requestCache.getRequest(request, response);
        HttpSession session = request.getSession();
        session.setAttribute("user", (UserSecureDTO)authentication.getPrincipal());

        if(savedRequest != null) {
            String targetURI = savedRequest.getRedirectUrl();

            if(targetURI.contains("error") || targetURI.contains(".well-known")
            || targetURI.contains("login")) {
                targetURI = getDefaultTargetUrl();
            }
            redirectStrategy.sendRedirect(request, response, targetURI);
        }else {
            redirectStrategy.sendRedirect(request, response,  getDefaultTargetUrl());
        }
    }
}
