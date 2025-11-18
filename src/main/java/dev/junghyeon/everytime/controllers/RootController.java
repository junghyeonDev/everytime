package dev.junghyeon.everytime.controllers;

import dev.junghyeon.everytime.dtos.user.ListCollegeDto;
import dev.junghyeon.everytime.entities.member.UserEntity;
import dev.junghyeon.everytime.services.BbsService;
import dev.junghyeon.everytime.services.SystemService;
import dev.junghyeon.everytime.services.UserService;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.List;

@Controller(value = "dev.junghyeon.everytime.controllers.RootController")
@RequestMapping(value = "/")
public class RootController extends StandardController {
    private final BbsService bbsService;

    private final UserService userService;

    @Autowired
    public RootController(SystemService systemService, BbsService bbsService, UserService userService) {
        super(systemService);
        this.bbsService = bbsService;
        this.userService = userService;
    }

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public ModelAndView getIndex(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            ModelAndView modelAndView
    ) {
        if (userEntity != null) {
            this.addObjectsToAside(modelAndView, this.bbsService, userEntity);
            this.addObjectsToHeader(modelAndView, this.bbsService, userEntity);
            modelAndView.addObject("previews", this.bbsService.getPreviews(userEntity));
            modelAndView.setViewName("root/index.signed");
        } else {
            ListCollegeDto[] colleges = this.userService.getCollegesForList();
            modelAndView.addObject("colleges", colleges);
            modelAndView.setViewName("root/index.unsigned");
        }
        return modelAndView;
    }

}
