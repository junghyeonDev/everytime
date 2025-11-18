package dev.junghyeon.everytime.interceptors;

import dev.junghyeon.everytime.entities.member.SessionEntity;
import dev.junghyeon.everytime.entities.member.UserEntity;
import dev.junghyeon.everytime.enums.CookieName;
import dev.junghyeon.everytime.services.UserService;
import dev.junghyeon.everytime.utils.CryptoUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class SessionInterceptor implements HandlerInterceptor {
    @Autowired
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Cookie sessionKeyCookie = null;
        Cookie autologinKeyCookie = null;
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (sessionKeyCookie != null && autologinKeyCookie != null) {
                    break;
                }
                if (sessionKeyCookie == null && cookie.getName().equals(CookieName.SESSION_KEY)) {
                    sessionKeyCookie = cookie;
                }
                if (autologinKeyCookie == null && cookie.getName().equals(CookieName.AUTOLOGIN_KEY)) {
                    autologinKeyCookie = cookie;
                }
            }
        }
        String userAgent = request.getHeader("User-Agent");
        userAgent = CryptoUtil.hash(CryptoUtil.Hash.SHA512, userAgent);
        SessionEntity sessionEntity = null;
        if (autologinKeyCookie != null && autologinKeyCookie.getValue() != null) {
            String autologinKey = autologinKeyCookie.getValue();
            sessionEntity = this.userService.getSession(autologinKey, userAgent);
        }
        if (sessionKeyCookie != null && sessionKeyCookie.getValue() != null && sessionEntity == null) {
            String sessionKey = sessionKeyCookie.getValue();
            sessionEntity = this.userService.getSession(sessionKey, userAgent);
        }
        if (sessionEntity != null && sessionEntity.getUserIndex() != 0) {
            UserEntity userEntity = this.userService.getUser(sessionEntity.getUserIndex());
            if (userEntity != null && userEntity.getIndex() != 0) {
                this.userService.extendSession(sessionEntity);
                request.setAttribute(SessionEntity.ATTRIBUTE_NAME, sessionEntity);
                request.setAttribute(UserEntity.ATTRIBUTE_NAME, userEntity);
            }
        }

        if (request.getAttribute(UserEntity.ATTRIBUTE_NAME) == null) {
            if (autologinKeyCookie != null) {
                autologinKeyCookie.setMaxAge(0);
                response.addCookie(autologinKeyCookie);
            }
            if (sessionKeyCookie != null) {
                sessionKeyCookie.setMaxAge(0);
                response.addCookie(sessionKeyCookie);
            }
        }
        return true;
    }

}
