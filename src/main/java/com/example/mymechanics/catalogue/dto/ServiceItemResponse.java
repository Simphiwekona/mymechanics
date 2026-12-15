package com.example.mymechanics.catalogue.dto;

import com.example.mymechanics.catalogue.entity.PricingModel;
import java.util.UUID;

public record ServiceItemResponse(UUID id, String code, String name, String description,
                                  UUID categoryId, String categoryCode, String categoryName,
                                  PricingModel pricingModel, Integer estimatedDurationMinutes,
                                  boolean supportsAsap, boolean supportsScheduled, int displayOrder) {}
