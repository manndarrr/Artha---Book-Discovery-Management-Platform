
package com.artha.controller;

import com.artha.security.ArthaUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfileController {

    @GetMapping("/profile")
    public String profile(
            @AuthenticationPrincipal ArthaUserDetails userDetails,
            Model model
    ) {
        model.addAttribute("account", userDetails.getUserAccount());

        return "profile/index";
    }
}
