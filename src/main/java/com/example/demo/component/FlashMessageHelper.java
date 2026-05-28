package com.example.demo.component;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Component
public class FlashMessageHelper {

    public void success(RedirectAttributes ra, String message) {
        ra.addFlashAttribute("successMessage", message);
    }

    public void error(RedirectAttributes ra, String message) {
        ra.addFlashAttribute("errorMessage", message);
    }
}
