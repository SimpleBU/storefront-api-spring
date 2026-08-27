package com.example.shop.web;

import com.example.shop.dto.PageResponse;
import com.example.shop.dto.PromoCode;
import com.example.shop.dto.PromoCodeCreateRequest;
import com.example.shop.dto.RedemptionResult;
import com.example.shop.service.PromoCodeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/promo-codes")
public class PromoCodeController {

    private final PromoCodeService promoCodeService;

    public PromoCodeController(PromoCodeService promoCodeService) {
        this.promoCodeService = promoCodeService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<PromoCode>> listAll(@RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "20") int size) {
        List<PromoCode> found = promoCodeService.findAll();
        return ResponseEntity.ok(PageResponse.of(found, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PromoCode> getById(@PathVariable String id) {
        return ResponseEntity.ok(promoCodeService.findById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable String id) {
        promoCodeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<PromoCode> create(@Valid @RequestBody PromoCodeCreateRequest request) {
        PromoCode promoCode = promoCodeService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/promo-codes/" + promoCode.id())).body(promoCode);
    }

    @PostMapping("/{code}/redeem")
    public ResponseEntity<RedemptionResult> redeem(@PathVariable String code,
                                                   @RequestParam String orderId) {
        return ResponseEntity.ok(promoCodeService.redeem(code, orderId));
    }
}
