package com.example.shop.web;

import com.example.shop.dto.ModerationRequest;
import com.example.shop.dto.PageResponse;
import com.example.shop.dto.Review;
import com.example.shop.dto.ReviewCreateRequest;
import com.example.shop.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<Review>> list(@RequestParam(required = false) String productId,
                                                     @RequestParam(required = false) Integer minRating,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "20") int size) {
        List<Review> found = reviewService.findAll(productId, minRating);
        return ResponseEntity.ok(PageResponse.of(found, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Review> getOne(@PathVariable String id) {
        return ResponseEntity.ok(reviewService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Review> create(@Valid @RequestBody ReviewCreateRequest request) {
        Review review = reviewService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/reviews/" + review.id())).body(review);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        reviewService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/moderate")
    public ResponseEntity<Review> moderate(@PathVariable String id,
                                           @Valid @RequestBody ModerationRequest request) {
        return ResponseEntity.ok(reviewService.moderate(id, request));
    }
}
