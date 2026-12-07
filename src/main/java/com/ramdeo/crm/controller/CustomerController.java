package com.ramdeo.crm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ramdeo.crm.model.Customer;
import com.ramdeo.crm.model.CustomerStatus;
import com.ramdeo.crm.service.CustomerService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) CustomerStatus status,
                       Model model) {
        model.addAttribute("customers", customerService.search(keyword, status));
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", CustomerStatus.values());
        return "customers/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("customer", new Customer());
        model.addAttribute("statuses", CustomerStatus.values());
        return "customers/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("customer") Customer customer,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        customer.setId(null);
        if (customerService.isEmailTaken(customer.getEmail(), null)) {
            result.rejectValue("email", "duplicate", "A customer with this email already exists");
        }
        if (result.hasErrors()) {
            model.addAttribute("statuses", CustomerStatus.values());
            return "customers/form";
        }
        customerService.save(customer);
        redirectAttributes.addFlashAttribute("message", "Customer created successfully");
        return "redirect:/customers";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("customer", customerService.findById(id));
        model.addAttribute("statuses", CustomerStatus.values());
        return "customers/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("customer") Customer customer,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        customer.setId(id);
        if (customerService.isEmailTaken(customer.getEmail(), id)) {
            result.rejectValue("email", "duplicate", "A customer with this email already exists");
        }
        if (result.hasErrors()) {
            model.addAttribute("statuses", CustomerStatus.values());
            return "customers/form";
        }
        customerService.update(id, customer);
        redirectAttributes.addFlashAttribute("message", "Customer updated successfully");
        return "redirect:/customers";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        customerService.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "Customer deleted");
        return "redirect:/customers";
    }
}