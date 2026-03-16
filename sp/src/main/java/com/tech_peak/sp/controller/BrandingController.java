package com.tech_peak.sp.controller;

import com.tech_peak.sp.dto.ApiResponse;
import com.tech_peak.sp.dto.BrandingUploadResponse;
import com.tech_peak.sp.dto.tenant.TenantResponse;
import com.tech_peak.sp.dto.tenant.UpdateTenantRequest;
import com.tech_peak.sp.service.TenantService;
import com.tech_peak.sp.service.impl.MinioStorageServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/super-admin/tenants/{id}/branding")
@Tag(name = "Branding Management", description = "Tenant branding configuration")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class BrandingController {

    private final TenantService tenantService;
    private final MinioStorageServiceImpl fileStorageService;

    @Autowired
    public BrandingController(TenantService tenantService, MinioStorageServiceImpl fileStorageService) {
        this.tenantService = tenantService;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping(value = "/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BrandingUploadResponse>> uploadLogo(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file) {
        
        validateImageFile(file);
        
        String logoUrl = fileStorageService.uploadTenantFile(id, file, "logo");
        
        TenantResponse currentTenant = tenantService.getTenantById(id);
        UpdateTenantRequest updateRequest = new UpdateTenantRequest();
        updateRequest.setName(currentTenant.getName());
        updateRequest.setLogoUrl(logoUrl);
        
        TenantResponse tenant = tenantService.updateTenant(id, updateRequest);
        
        ApiResponse<BrandingUploadResponse> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setMessage("Logo uploaded successfully");
        response.setData(new BrandingUploadResponse(tenant.getLogoUrl(), tenant.getFaviconUrl()));
        
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/favicon", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BrandingUploadResponse>> uploadFavicon(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file) {
        
        validateImageFile(file);
        
        String faviconUrl = fileStorageService.uploadTenantFile(id, file, "favicon");
        
        TenantResponse currentTenant = tenantService.getTenantById(id);
        UpdateTenantRequest updateRequest = new UpdateTenantRequest();
        updateRequest.setName(currentTenant.getName());
        updateRequest.setFaviconUrl(faviconUrl);
        
        TenantResponse tenant = tenantService.updateTenant(id, updateRequest);
        
        ApiResponse<BrandingUploadResponse> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setMessage("Favicon uploaded successfully");
        response.setData(new BrandingUploadResponse(tenant.getLogoUrl(), tenant.getFaviconUrl()));
        
        return ResponseEntity.ok(response);
    }

    @PutMapping("/colors")
    public ResponseEntity<ApiResponse<TenantResponse>> updateColors(
            @PathVariable UUID id,
            @RequestBody ColorsRequest request) {
        
        TenantResponse currentTenant = tenantService.getTenantById(id);
        UpdateTenantRequest updateRequest = new UpdateTenantRequest();
        updateRequest.setName(currentTenant.getName());
        updateRequest.setPrimaryColor(request.primaryColor());
        updateRequest.setSecondaryColor(request.secondaryColor());
        
        TenantResponse tenant = tenantService.updateTenant(id, updateRequest);
        
        ApiResponse<TenantResponse> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setMessage("Branding colors updated successfully");
        response.setData(tenant);
        
        return ResponseEntity.ok(response);
    }

    private void validateImageFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("File must be an image");
        }
        
        long maxSize = 5 * 1024 * 1024; // 5MB
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("File size must not exceed 5MB");
        }
    }

    public record ColorsRequest(String primaryColor, String secondaryColor) {}
}
