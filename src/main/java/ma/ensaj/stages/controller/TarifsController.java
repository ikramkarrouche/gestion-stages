package ma.ensaj.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TarifsController {

    @GetMapping("/tarifs")
    public String page() {
        return "tarifs";
    }
}
