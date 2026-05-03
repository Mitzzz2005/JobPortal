package com.jobportal.controller;

import com.jobportal.model.Company;
import com.jobportal.service.CompanyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/student/companies")
public class CompanyUIController {

    private final CompanyService companyService;

    public CompanyUIController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public String showPopularCompanies(Model model) {
        model.addAttribute("companies", companyService.getAllCompanies());
        return "popular-companies";
    }

    @GetMapping("/{id}")
    public String showCompanyDetails(@PathVariable Long id, Model model) {
        Optional<Company> companyOpt = companyService.getCompanyById(id);
        if (companyOpt.isPresent()) {
            model.addAttribute("company", companyOpt.get());
            model.addAttribute("jobs", companyService.getJobsByCompanyId(id));
            return "company-jobs";
        }
        return "redirect:/student/companies";
    }
}
