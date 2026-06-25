package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.presentation.advice.GlobalExceptionHandler;
import java.security.Principal;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

abstract class ControllerApiTestSupport {

    protected MockMvc mockMvc(Object controller, MessageService messageService) {
        ReflectionTestUtils.setField(controller, "messageService", messageService);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        return MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler(messageService))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setValidator(validator)
                .build();
    }

    protected Principal principal(String name) {
        return () -> name;
    }
}
