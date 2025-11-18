package dev.junghyeon.everytime.interceptors;

import dev.junghyeon.everytime.services.SystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.ModelAndViewDefiningException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;

public class SystemInterceptor implements HandlerInterceptor {
    private static final ArrayList<String> BANNED_IPS = new ArrayList<>();

    @Autowired
    private SystemService systemService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String ip = request.getRemoteAddr();
        boolean isBanned = BANNED_IPS.contains(ip);
        if (isBanned || this.systemService.isIpBanned(request)) {
            if (!isBanned) {
                BANNED_IPS.add(ip);
            }
            // TODO : 아래 둘 중 하나 선택
            // "system/banned" 로 강제 redirect
//            response.sendRedirect("system/banned");
//            return false;
            // 주소는 유지한 상태에서 "banned.html" 를 표시
            ModelAndView bannedModelAndView = new ModelAndView("system/banned");
            throw new ModelAndViewDefiningException(bannedModelAndView);
        }
        return true;
    }

}
