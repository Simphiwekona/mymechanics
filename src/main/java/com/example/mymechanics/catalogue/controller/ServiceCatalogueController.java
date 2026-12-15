package com.example.mymechanics.catalogue.controller;

import com.example.mymechanics.catalogue.dto.*;
import com.example.mymechanics.catalogue.service.ServiceCatalogueService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class ServiceCatalogueController {
    private final ServiceCatalogueService catalogue;

    @GetMapping("/categories")
    public List<ServiceCategoryResponse> getCategories() {
        return catalogue.getCategories();
    }

    @GetMapping("/catalogue")
    public List<ServiceItemResponse> getServices(@RequestParam(name = "category", required = false) String category) {
        return catalogue.getServices(category);
    }

    @GetMapping("/catalogue/{code}")
    public ServiceItemResponse getService(@PathVariable("code") String code) {
        return catalogue.getService(code);
    }
}
