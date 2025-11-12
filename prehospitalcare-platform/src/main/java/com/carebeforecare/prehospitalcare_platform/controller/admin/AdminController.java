package com.carebeforecare.prehospitalcare_platform.controller.admin;

import com.carebeforecare.prehospitalcare_platform.service.FirstAidService;
import com.carebeforecare.prehospitalcare_platform.service.SymptomService;
import com.carebeforecare.prehospitalcare_platform.service.MedicationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final FirstAidService firstAidService;
    private final SymptomService symptomService;
    private final MedicationService medicationService;

    public AdminController(FirstAidService firstAidService, 
                          SymptomService symptomService, 
                          MedicationService medicationService) {
        this.firstAidService = firstAidService;
        this.symptomService = symptomService;
        this.medicationService = medicationService;
    }

    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                       @RequestParam(value = "logout", required = false) String logout,
                       Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid username or password!");
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully.");
        }
        model.addAttribute("pageTitle", "Admin Login");
        return "admin/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long firstAidCount = firstAidService.countFirstAidGuides();
        long symptomsCount = symptomService.countSymptoms();
        long medicationsCount = medicationService.countMedications();
        
        model.addAttribute("pageTitle", "Admin Dashboard");
        model.addAttribute("firstAidCount", firstAidCount);
        model.addAttribute("symptomsCount", symptomsCount);
        model.addAttribute("medicationsCount", medicationsCount);
        
        return "admin/dashboard";
    }
}