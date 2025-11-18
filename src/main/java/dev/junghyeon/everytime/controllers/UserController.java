package dev.junghyeon.everytime.controllers;

import dev.junghyeon.everytime.entities.member.SessionEntity;
import dev.junghyeon.everytime.entities.member.UserEntity;
import dev.junghyeon.everytime.enums.CookieName;
import dev.junghyeon.everytime.enums.member.user.Level;
import dev.junghyeon.everytime.enums.member.user.LoginResult;
import dev.junghyeon.everytime.enums.member.user.MyCase;
import dev.junghyeon.everytime.services.BbsService;
import dev.junghyeon.everytime.services.SystemService;
import dev.junghyeon.everytime.services.UserService;
import dev.junghyeon.everytime.vos.member.user.MyCaseVo;
import dev.junghyeon.everytime.vos.member.user.LoginVo;
import dev.junghyeon.everytime.vos.member.user.RegisterVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;

@Controller(value = "dev.junghyeon.everytime.controllers.UserController")
@RequestMapping(value = "/user")
public class UserController extends StandardController {
    private final UserService userService;
    private final BbsService bbsService;

    @Autowired
    public UserController(SystemService systemService, UserService userService, BbsService bbsService) {
        super(systemService);
        this.userService = userService;
        this.bbsService = bbsService;
    }

    @RequestMapping(value = "check-email", method = RequestMethod.POST)
    @ResponseBody
    public String postCheckEmail(
            @RequestParam(value = "email") String email
    ) {
        return String.valueOf(this.userService.getEmailCount(email));
    }

    @RequestMapping(value = "check-id", method = RequestMethod.POST)
    @ResponseBody
    public String postCheckId(
            @RequestParam(value = "id") String id
    ) {
        return String.valueOf(this.userService.getIdCount(id));
    }

    @RequestMapping(value = "college-list", method = RequestMethod.POST)
    @ResponseBody
    public String[] postCollegeList() {
        return this.userService.getColleges();
    }

    @RequestMapping(value = "check-nickname", method = RequestMethod.POST)
    @ResponseBody
    public String postCheckNickname(
            @RequestParam(value = "nickname") String nickname
    ) {
        return String.valueOf(this.userService.getNicknameCount(nickname));
    }

    @RequestMapping(value = "login", method = RequestMethod.GET)
    public ModelAndView getLogin(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            ModelAndView modelAndView
    ) {
        if (userEntity != null) {
            modelAndView.setViewName("redirect:/");
        } else {
            modelAndView.setViewName("user/login");
        }
        return modelAndView;
    }

    @RequestMapping(value = "login", method = RequestMethod.POST)
    public ModelAndView postLogin(
            HttpServletRequest request,
            HttpServletResponse response,
            LoginVo loginVo,
            @RequestParam(value = "prev", required = false, defaultValue = "/") String prevPath,
            ModelAndView modelAndView
    ) {
        loginVo.setResult(null);
        this.userService.login(loginVo, request);
        this.systemService.putActivityLog(request, loginVo);
        if (loginVo.getResult() == LoginResult.SUCCESS) {
            if (loginVo.isAutologin()) {
                Cookie autologinCookie = new Cookie(CookieName.AUTOLOGIN_KEY, loginVo.getSessionEntity().getKey());
                autologinCookie.setPath("/");
                autologinCookie.setMaxAge(60 * 60 * 24 * 7);
                response.addCookie(autologinCookie);
            }
            Cookie sessionKeyCookie = new Cookie(CookieName.SESSION_KEY, loginVo.getSessionEntity().getKey());
            sessionKeyCookie.setPath("/");
            response.addCookie(sessionKeyCookie);
            modelAndView.setViewName("redirect:" + prevPath);
        } else {
            modelAndView.setViewName("user/login");
            modelAndView.addObject("loginVo", loginVo);
        }
        return modelAndView;
    }

    @RequestMapping(value = "logout", method = RequestMethod.GET)
    public ModelAndView getLogout(
            @RequestAttribute(value = SessionEntity.ATTRIBUTE_NAME, required = false) SessionEntity sessionEntity,
            ModelAndView modelAndView
    ) {
        if (sessionEntity != null) {
            this.userService.expireSession(sessionEntity);
        }
        modelAndView.setViewName("redirect:/");
        return modelAndView;
    }

    @RequestMapping(value = "my", method = RequestMethod.GET)
    public ModelAndView getMy(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            ModelAndView modelAndView
    ) {
        if (userEntity == null) {
            modelAndView.setViewName("redirect:/user/login?prev=/user/my/");
        } else {
            modelAndView.setViewName("user/my");
        }
        return modelAndView;
    }

    @RequestMapping(value = "my-article", method = RequestMethod.GET)
    public ModelAndView getMyArticle(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            MyCaseVo myCaseVo,
            ModelAndView modelAndView
    ) {
        return this.getMyArticle(userEntity, 1, myCaseVo, modelAndView);
    }

    @RequestMapping(value = "my-article/{page}", method = RequestMethod.GET)
    public ModelAndView getMyArticle(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            @PathVariable(name = "page", required = true) int page,
            MyCaseVo myCaseVo,
            ModelAndView modelAndView
    ) {
        if (userEntity == null) {
            modelAndView.setViewName("redirect:/user/login?prev=/user/my-article/" + page);
            return modelAndView;
        }
        myCaseVo.setRequestPage(page);
        myCaseVo.setResult(null);
        this.bbsService.listBoard(myCaseVo, userEntity, MyCase.MY_ARTICLE);
        this.addObjectsToAside(modelAndView, this.bbsService, userEntity);
        this.addObjectsToHeader(modelAndView, this.bbsService, userEntity);
        modelAndView.addObject("myCase", MyCase.MY_ARTICLE);
        modelAndView.addObject("boardListVo", myCaseVo);
        modelAndView.setViewName("user/my-case");
        return modelAndView;
    }

    @RequestMapping(value = "my-comment-article", method = RequestMethod.GET)
    public ModelAndView getMyCommentArticle(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            MyCaseVo myCaseVo,
            ModelAndView modelAndView
    ) {
        return this.getMyCommentArticle(userEntity, 1, myCaseVo, modelAndView);
    }

    @RequestMapping(value = "my-comment-article/{page}", method = RequestMethod.GET)
    public ModelAndView getMyCommentArticle(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            @PathVariable(name = "page", required = true) int page,
            MyCaseVo myCaseVo,
            ModelAndView modelAndView
    ) {
        if (userEntity == null) {
            modelAndView.setViewName("redirect:/user/login?prev=/user/my-comment-article/" + page);
            return modelAndView;
        }
        myCaseVo.setRequestPage(page);
        myCaseVo.setResult(null);
        this.bbsService.listBoard(myCaseVo, userEntity, MyCase.MY_COMMENT_ARTICLE);
        this.addObjectsToAside(modelAndView, this.bbsService, userEntity);
        this.addObjectsToHeader(modelAndView, this.bbsService, userEntity);
        modelAndView.addObject("myCase", MyCase.MY_COMMENT_ARTICLE);
        modelAndView.addObject("boardListVo", myCaseVo);
        modelAndView.setViewName("user/my-case");
        return modelAndView;
    }

    @RequestMapping(value = "my-scrap", method = RequestMethod.GET)
    public ModelAndView getMyScrap(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            MyCaseVo myCaseVo,
            ModelAndView modelAndView
    ) {
        return this.getMyScrap(userEntity, 1, myCaseVo, modelAndView);
    }

    @RequestMapping(value = "my-scrap/{page}", method = RequestMethod.GET)
    public ModelAndView getMyScrap(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            @PathVariable(name = "page", required = true) int page,
            MyCaseVo myCaseVo,
            ModelAndView modelAndView
    ) {
        if (userEntity == null) {
            modelAndView.setViewName("redirect:/user/login?prev=/user/my-scrap/" + page);
            return modelAndView;
        }
        myCaseVo.setRequestPage(page);
        myCaseVo.setResult(null);
        this.bbsService.listBoard(myCaseVo, userEntity, MyCase.MY_SCRAP);
        this.addObjectsToAside(modelAndView, this.bbsService, userEntity);
        this.addObjectsToHeader(modelAndView, this.bbsService, userEntity);
        modelAndView.addObject("myCase", MyCase.MY_SCRAP);
        modelAndView.addObject("boardListVo", myCaseVo);
        modelAndView.setViewName("user/my-case");
        return modelAndView;
    }

    @RequestMapping(value = "register", method = RequestMethod.GET)
    public ModelAndView getRegister(
            ModelAndView modelAndView
    ) {
        int[] userStudentClassList = this.userService.getUserStudentClasses();
        modelAndView.addObject("userStudentClassList", userStudentClassList);
        modelAndView.setViewName("user/register");
        return modelAndView;
    }

    @RequestMapping(value = "register", method = RequestMethod.POST)
    public ModelAndView postRegister(
            HttpServletRequest request,
            RegisterVo registerVo,
            ModelAndView modelAndView
    ) {
        // set default value
        registerVo.setIndex(0);
        registerVo.setLevel(Level.FRESHMAN.level);
        Date now = new Date();
        registerVo.setRegisteredAt(now);
        registerVo.setModifiedAt(now);
        registerVo.setDeleted(false);
        registerVo.setSuspended(false);
        registerVo.setResult(null);
        this.userService.register(registerVo);
        this.systemService.putActivityLog(request, registerVo);
        modelAndView.addObject("registerVo", registerVo);
        modelAndView.setViewName("user/register");
        return modelAndView;
    }

}
