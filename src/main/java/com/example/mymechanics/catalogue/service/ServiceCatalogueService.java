package com.example.mymechanics.catalogue.service;

import com.example.mymechanics.catalogue.dto.*;
import com.example.mymechanics.catalogue.entity.ServiceItem;
import com.example.mymechanics.catalogue.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServiceCatalogueService {
    private final ServiceCategoryRepository categories;
    private final ServiceItemRepository items;

    public List<ServiceCategoryResponse> getCategories() {
        return categories.findAllByActiveTrueOrderByDisplayOrderAscCodeAsc().stream()
            .map(c -> new ServiceCategoryResponse(c.getId(), c.getCode(), c.getName(),
                    c.getDescription(), c.getDisplayOrder())).toList();
    }

    public List<ServiceItemResponse> getServices(String category) {
        if (category == null) return items.findAvailable().stream().map(this::toResponse).toList();
        String code = normalize(category);
        if (categories.findByCodeAndActiveTrue(code).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Service category not found");
        }
        return items.findAvailableByCategory(code).stream().map(this::toResponse).toList();
    }

    public ServiceItemResponse getService(String code) {
        return items.findAvailableByCode(normalize(code)).map(this::toResponse)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found"));
    }

    private String normalize(String code) {
        if (code.isBlank() || code.length() > 64) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid catalogue code");
        }
        return code.strip().toUpperCase(Locale.ROOT);
    }

    private ServiceItemResponse toResponse(ServiceItem s) {
        var c = s.getCategory();
        return new ServiceItemResponse(s.getId(), s.getCode(), s.getName(), s.getDescription(),
                c.getId(), c.getCode(), c.getName(), s.getPricingModel(), s.getEstimatedDurationMinutes(),
                s.isSupportsAsap(), s.isSupportsScheduled(), s.getDisplayOrder());
    }
}
