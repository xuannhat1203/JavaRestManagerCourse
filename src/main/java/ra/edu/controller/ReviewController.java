package ra.edu.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ra.edu.model.dto.request.UpdateReviewRequest;
import ra.edu.model.dto.response.APIResponse;
import ra.edu.security.principal.UserPrincipal;
import ra.edu.service.interfacePack.ReviewService;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    @Autowired
    private ReviewService reviewService;
    @GetMapping("{reviewId}")
    public ResponseEntity<APIResponse<Void>> updateReview(@Valid @RequestBody UpdateReviewRequest request,@PathVariable Long reviewId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userDetails = (UserPrincipal) auth.getPrincipal();
        request.setCourseId(reviewId);
        reviewService.updateReview(userDetails.getId(), request);
        return ResponseEntity.ok(new APIResponse<>(true, "Cập nhật đánh giá thành công", null, HttpStatus.OK, LocalDateTime.now().toString()));
    }
    @DeleteMapping("{reviewId}")
    public ResponseEntity<APIResponse<Void>> deleteReview(@PathVariable Long reviewId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userDetails = (UserPrincipal) auth.getPrincipal();
        reviewService.deleteReview(userDetails.getId(), reviewId);
        return ResponseEntity.ok(new APIResponse<>(true, "Xóa đánh giá thành công", null,HttpStatus.OK, LocalDateTime.now().toString()));
    }

}
