package dev.junghyeon.everytime.controllers;

import dev.junghyeon.everytime.entities.member.UserEntity;
import dev.junghyeon.everytime.services.BbsService;
import dev.junghyeon.everytime.services.SystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.servlet.ModelAndView;

@Component
public abstract class StandardController {
    protected final SystemService systemService;

    public void addObjectsToAside(ModelAndView modelAndView, BbsService bbsService, UserEntity userEntity) {
        modelAndView.addObject("realTimeArticles", bbsService.getRealTimeArticles(userEntity));
        modelAndView.addObject("hotArticles", bbsService.getHotArticles(userEntity));
    }

    public void addObjectsToHeader(ModelAndView modelAndView, BbsService bbsService, UserEntity userEntity
    ) {
        for (int i = 1; i <= 4; i++) {
            modelAndView.addObject("type" + i, bbsService.getBoardsByTypeIndex(i, userEntity));
        }
    }

    @Autowired
    public StandardController(SystemService systemService) {
        this.systemService = systemService;
    }

    @ExceptionHandler(value = {Exception.class})
    public ModelAndView handleException(Exception exception) {
        try {
            System.out.println("exception message : " + exception.getMessage());
            exception.printStackTrace();
            this.systemService.putExceptionLog(exception);
            ModelAndView modelAndView = new ModelAndView("system/error");
            modelAndView.addObject("exception", exception); // TODO : remove this
            return modelAndView;
        } catch (Exception ignored) {
            return null;
        }
    }


}
