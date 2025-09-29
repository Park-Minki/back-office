package it.exam.backoffice.common.handler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import java.io.IOException;

public class LogoutHandler implements LogoutSuccessHandler{

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {

        HttpSession session = request.getSession();
        if(session.getAttribute("user") != null) {
            session.removeAttribute("user");        
        }

	Cookie[]  cookies = request.getCookies();
		
		if(cookies != null)  {
			for( Cookie  cookie :  cookies) {
				cookie.setMaxAge(0);
				response.addCookie(cookie);
			}
		}
		response.setStatus(HttpServletResponse.SC_OK);
        response.sendRedirect("/login/form");
    }
}
