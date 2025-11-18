package dev.junghyeon.everytime.services;

import dev.junghyeon.everytime.dtos.user.ListCollegeDto;
import dev.junghyeon.everytime.entities.member.SessionEntity;
import dev.junghyeon.everytime.entities.member.UserEntity;
import dev.junghyeon.everytime.enums.member.user.Level;
import dev.junghyeon.everytime.enums.member.user.LoginResult;
import dev.junghyeon.everytime.enums.member.user.RegisterResult;
import dev.junghyeon.everytime.mappers.IUserMapper;
import dev.junghyeon.everytime.utils.CryptoUtil;
import dev.junghyeon.everytime.vos.member.user.LoginVo;
import dev.junghyeon.everytime.vos.member.user.RegisterVo;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service(value = "dev.junghyeon.everytime.services.UserService")
public class UserService {
    private static final String emailRegex = "^([A-Za-z0-9](\\.|_){0,1})+[A-Za-z0-9]\\@([A-Za-z0-9])+((\\.){0,1}[A-Za-z0-9]){2}\\.[a-z]{2,4}$";

    private static final String nicknameRegex = "^([0-9a-zA-Z가-힣]{2,10})$";

    private static final String idRegex = "^([0-9a-zA-Z]{2,20})$";

    private static final String passwordRegex = "^([0-9a-zA-Z`~!@#$%^&*()\\-_=+\\[{\\]}\\\\|;:'\",<.>/?]{8,100})$";

    private static final int DEFAULT_SESSION_LIFESPAN = 60; // minutes

    public static boolean checkRegex(String input, String regex) {
        return input != null && input.matches(regex);
    }

    private final IUserMapper userMapper;

    @Autowired
    public UserService(IUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public void expireSession(SessionEntity sessionEntity) {
        sessionEntity.setExpired(true);
        this.userMapper.updateSession(sessionEntity);
    }

    public void extendSession(SessionEntity sessionEntity) {
        sessionEntity.setUpdatedAt(new Date());
        sessionEntity.setExpiresAt(DateUtils.addMinutes(sessionEntity.getUpdatedAt(), UserService.DEFAULT_SESSION_LIFESPAN));
        this.userMapper.updateSession(sessionEntity);
    }

    public String[] getColleges() {
        return this.userMapper.selectUserColleges();
    }

    public ListCollegeDto[] getCollegesForList() {
        return this.userMapper.selectUserCollegesForList();
    }

    public int getEmailCount(String email) {
        return this.userMapper.selectCountByEmail(email);
    }

    public int getIdCount(String id) {
        return this.userMapper.selectCountById(id);
    }

    public int getNicknameCount(String nickname) {
        return this.userMapper.selectCountByNickname(nickname);
    }

    public int[] getUserStudentClasses() {
        return this.userMapper.selectUserStudentClasses();
    }

    public SessionEntity getSession(String key, String ua) {
        return this.userMapper.selectSessionByKeyAndUa(key, ua);
    }

    public UserEntity getUser(int index) {
        return this.userMapper.selectUserByIndex(index);
    }

    public void login(LoginVo loginVo, HttpServletRequest request) {
        loginVo.setPassword(CryptoUtil.hash(CryptoUtil.Hash.SHA512, loginVo.getPassword()));
        UserEntity userEntity = this.userMapper.selectUser(loginVo);
        if (userEntity == null || userEntity.getIndex() == 0) {
            loginVo.setResult(LoginResult.FAILURE);
            return;
        }
        if (userEntity.isDeleted()) {
            loginVo.setResult(LoginResult.DELETED);
            return;
        }
        if (userEntity.isSuspended()) {
            loginVo.setResult(LoginResult.SUSPENDED);
            return;
        }
        loginVo.copyValuesOf(userEntity);

        String sessionKey = String.format("%s%s%s%f%f",
                new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date()),
                loginVo.getEmail(),
                loginVo.getPassword(),
                Math.random(),
                Math.random());
        String userAgent = request.getHeader("User-Agent");
        sessionKey = CryptoUtil.hash(CryptoUtil.Hash.SHA512, sessionKey);
        userAgent = CryptoUtil.hash(CryptoUtil.Hash.SHA512, userAgent);

        Date createdAt = new Date();
        Date updatedAt = createdAt;
        int lifespan = UserService.DEFAULT_SESSION_LIFESPAN * (loginVo.isAutologin() ? 24 * 7 : 1);
        Date expiresAt = DateUtils.addMinutes(createdAt, lifespan);
        SessionEntity sessionEntity = new SessionEntity(
                createdAt, updatedAt, expiresAt, false, loginVo.getIndex(), sessionKey, userAgent);
        this.userMapper.insertSession(sessionEntity);

        loginVo.setSessionEntity(sessionEntity);
        loginVo.setResult(LoginResult.SUCCESS);
    }

    public void register(RegisterVo registerVo) {
        // check regex
        if (!UserService.checkRegex(registerVo.getEmail(), UserService.emailRegex) ||
                !UserService.checkRegex(registerVo.getNickname(), UserService.nicknameRegex) ||
                !UserService.checkRegex(registerVo.getId(), UserService.idRegex) ||
                !UserService.checkRegex(registerVo.getPassword(), UserService.passwordRegex)) {
            registerVo.setResult(RegisterResult.ILLEGAL);
            return;
        }
        // check duplicate
        if (this.userMapper.selectCountByEmail(registerVo.getEmail()) > 0) {
            registerVo.setResult(RegisterResult.DUPLICATE_EMAIL);
            return;
        }
        if (this.userMapper.selectCountByNickname(registerVo.getNickname()) > 0) {
            registerVo.setResult(RegisterResult.DUPLICATE_NICKNAME);
            return;
        }
        if (this.userMapper.selectCountById(registerVo.getId()) > 0) {
            registerVo.setResult(RegisterResult.DUPLICATE_ID);
            return;
        }
        // insert
        registerVo.setPassword(CryptoUtil.hash(CryptoUtil.Hash.SHA512, registerVo.getPassword()));
        registerVo.setResult(this.userMapper.insertUser(registerVo) == 0 ?
                RegisterResult.FAILURE :
                RegisterResult.SUCCESS);
    }
}
