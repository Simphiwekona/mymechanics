package com.example.mymechanics.catalogue.dto;

import java.util.UUID;

public record ServiceCategoryResponse(UUID id, String code, String name,
                                      String description, int displayOrder) {}
