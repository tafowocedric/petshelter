package com.petshelter.web;

import com.petshelter.exception.AdoptionNotFoundException;
import com.petshelter.exception.AnimalNotFoundException;
import com.petshelter.exception.ShelterException;
import com.petshelter.exception.UnauthorizedActionException;
import com.petshelter.exception.UserNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler({AnimalNotFoundException.class, UserNotFoundException.class, AdoptionNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(HttpServletRequest request, Model model) {
        model.addAttribute("path", request.getRequestURI());
        return "error/404";
    }

    @ExceptionHandler(UnauthorizedActionException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String forbidden() {
        return "error/403";
    }

    @ExceptionHandler(ShelterException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String serverError(ShelterException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/500";
    }
}
