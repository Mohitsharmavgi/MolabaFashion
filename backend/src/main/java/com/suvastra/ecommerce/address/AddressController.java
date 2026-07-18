package com.suvastra.ecommerce.address;

import com.suvastra.ecommerce.address.dto.AddressRequest;
import com.suvastra.ecommerce.address.dto.AddressResponse;
import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users/me/addresses")
@RequiredArgsConstructor
@Tag(name = "Address Management", description = "Manage the current user's saved shipping/billing addresses")
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    @Operation(summary = "List the current user's saved addresses")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(addressService.listForUser(principal.getId())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one of the current user's addresses by id")
    public ResponseEntity<ApiResponse<AddressResponse>> get(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(addressService.getForUser(principal.getId(), id)));
    }

    @PostMapping
    @Operation(summary = "Add a new address")
    public ResponseEntity<ApiResponse<AddressResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Address added successfully", addressService.create(principal.getId(), request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing address")
    public ResponseEntity<ApiResponse<AddressResponse>> update(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id,
            @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Address updated successfully", addressService.update(principal.getId(), id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an address")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        addressService.delete(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.message("Address deleted successfully"));
    }

    @PutMapping("/{id}/default")
    @Operation(summary = "Mark an address as the default")
    public ResponseEntity<ApiResponse<AddressResponse>> setDefault(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Default address updated", addressService.setDefault(principal.getId(), id)));
    }
}
