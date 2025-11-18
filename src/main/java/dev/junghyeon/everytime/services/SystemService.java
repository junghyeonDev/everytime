package dev.junghyeon.everytime.services;

import dev.junghyeon.everytime.entities.system.ActivityLogEntity;
import dev.junghyeon.everytime.entities.system.BannedIpEntity;
import dev.junghyeon.everytime.entities.system.ExceptionLogEntity;
import dev.junghyeon.everytime.interfaces.IResult;
import dev.junghyeon.everytime.mappers.ISystemMapper;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;

@Service(value = "dev.junghyeon.everytime.services.SystemService")
public class SystemService {
    public static final int BAD_ACTIVITY_LOOK_BACK_SECONDS = 600;
    public static final int BAD_ACTIVITY_LIMIT = 5;
    public static final int BAN_MINUTES = 10;

    private final ISystemMapper systemMapper;

    @Autowired
    public SystemService(ISystemMapper systemMapper) {
        this.systemMapper = systemMapper;
    }

    public void checkActivityAndBan(HttpServletRequest request) {
        int badActivityCount = this.systemMapper.selectBadActivityCountByIp(request.getRemoteAddr(), BAD_ACTIVITY_LOOK_BACK_SECONDS);
        if (badActivityCount >= BAD_ACTIVITY_LIMIT) {
            int bannedTimes = this.systemMapper.selectBannedIpCountByIpAll(request.getRemoteAddr()) + 1;
            int banMinutes = (int) (BAN_MINUTES * Math.pow(bannedTimes, bannedTimes));
            if(banMinutes < 0) { // int overflow
                banMinutes = Integer.MAX_VALUE;
            }
            Date createdAt = new Date();
            BannedIpEntity bannedIpEntity = new BannedIpEntity();
            bannedIpEntity.setCreatedAt(createdAt);
            bannedIpEntity.setExpiresAt(DateUtils.addMinutes(createdAt, banMinutes));
            bannedIpEntity.setExpired(false);
            bannedIpEntity.setIp(request.getRemoteAddr());
            this.systemMapper.insertBannedIp(bannedIpEntity);
        }
    }

    public boolean isIpBanned(HttpServletRequest request) {
        return this.systemMapper.selectBannedIpCountByIp(request.getRemoteAddr()) > 0;
    }

    public void putActivityLog(HttpServletRequest request, IResult<? extends Enum<?>> iResult) {
        this.putActivityLog(request, iResult, true);
    }

    public void putActivityLog(HttpServletRequest request, IResult<? extends Enum<?>> iResult, boolean checkPast) {
        Date createdAt = new Date();
        String clientIp = request.getRemoteAddr();
        String clientUa = request.getHeader("User-Agent");
        String requestUri = request.getRequestURI();
        String result = iResult.getResult().name();
        ActivityLogEntity activityLogEntity = new ActivityLogEntity();

        activityLogEntity.setCreatedAt(createdAt);
        activityLogEntity.setClientIp(clientIp);
        activityLogEntity.setClientUa(clientUa);
        activityLogEntity.setRequestUri(requestUri);
        activityLogEntity.setResult(result);
        this.systemMapper.insertActivityLog(activityLogEntity);

        if (checkPast) {
            this.checkActivityAndBan(request);
        }
    }

    public void putExceptionLog(Exception exception) {
        String message = exception.getMessage();
        String stacktrace = ExceptionUtils.getStackTrace(exception);
        if(message == null) {
            message = "";
        }
        ExceptionLogEntity exceptionLogEntity = new ExceptionLogEntity();
        exceptionLogEntity.setCreatedAt(new Date());
        exceptionLogEntity.setMessage(message);
        exceptionLogEntity.setStacktrace(stacktrace);
        this.systemMapper.insertExceptionLog(exceptionLogEntity);
    }




}
