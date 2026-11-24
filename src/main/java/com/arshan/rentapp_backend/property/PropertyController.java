package com.arshan.rentapp_backend.property;

import com.arshan.rentapp_backend.property.dto.CreatePropertyRequest;
import com.arshan.rentapp_backend.property.dto.DeactivatePropertyDto;
import com.arshan.rentapp_backend.property.dto.PropertyResponse;
import com.arshan.rentapp_backend.property.dto.UpdatePropertyRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/v1/property")
public class PropertyController {

    private  PropertyService propertyService;
    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @PostMapping
    public ResponseEntity<PropertyResponse> save(@Valid @RequestBody CreatePropertyRequest createPropertyRequest) {
        PropertyResponse response = propertyService.createProperty(createPropertyRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<PropertyResponse>> getAllProperties() {
        return ResponseEntity.ok().body(propertyService.getAllProperties());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyResponse> getPropertyById(@PathVariable long id) {
        return ResponseEntity.ok(propertyService.getPropertyById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PropertyResponse> updateProperty(@PathVariable long id , @Valid @RequestBody UpdatePropertyRequest updatePropertyRequest) {
        return ResponseEntity.ok(propertyService.updateProperty(id, updatePropertyRequest));
    }

    @PatchMapping("{id}/deactivate")
    public ResponseEntity<DeactivatePropertyDto> deactivateProperty(@PathVariable long id) {
        return ResponseEntity.ok(propertyService.deactivateProperty(id));
    }

}
