package dev.junghyeon.everytime.controllers;

import dev.junghyeon.everytime.services.SystemService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller(value = "dev.junghyeon.everytime.controllers.PageController")
@RequestMapping(value = "/page")
public class PageController extends StandardController {
    // there's no PageService

    public PageController(SystemService systemService) {
        super(systemService);
    }

    @RequestMapping(value = "faq", method = RequestMethod.GET)
    public ModelAndView getFag(
            ModelAndView modelAndView
    ) {
        modelAndView.setViewName("page/faq");
        return modelAndView;
    }

    @RequestMapping(value = "privacy", method = RequestMethod.GET)
    public ModelAndView getPrivacy(
            ModelAndView modelAndView
    ) {
        modelAndView.setViewName("page/privacy");
        return modelAndView;
    }

    @RequestMapping(value = "rules", method = RequestMethod.GET)
    public ModelAndView getRules(
            ModelAndView modelAndView
    ) {
        modelAndView.setViewName("page/rules");
        return modelAndView;
    }

    @RequestMapping(value = "service-agreement", method = RequestMethod.GET)
    public ModelAndView getServiceAgreement(
            ModelAndView modelAndView
    ) {
        modelAndView.setViewName("page/service-agreement");
        return modelAndView;
    }

}
