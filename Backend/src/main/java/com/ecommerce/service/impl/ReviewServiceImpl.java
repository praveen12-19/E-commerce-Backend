package com.ecommerce.service.impl;

import com.ecommerce.dto.request.ReviewRequest;
import com.ecommerce.dto.response.ReviewResponse;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.Review;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.util.ReviewMapper;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.ReviewRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional
    public ReviewResponse addReview(ReviewRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        Review review = reviewMapper.toEntity(request);
        review.setUser(user);
        review.setProduct(product);
        review.setReviewDate(LocalDateTime.now());

        Review savedReview = reviewRepository.save(review);
        reviewRepository.flush();
        updateProductRatingAndCount(product);
        return reviewMapper.toResponse(savedReview);
    }

    @Override
    @Transactional
    public ReviewResponse updateReview(Long id, ReviewRequest request) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));

        review.setRating(request.getRating());
        review.setComment(request.getComment());
        // keep the original date or update it? Keep original is fine, or set new date. Let's keep original or update, let's update it to current time to reflect modification.
        review.setReviewDate(LocalDateTime.now());

        Review updatedReview = reviewRepository.save(review);
        reviewRepository.flush();
        updateProductRatingAndCount(updatedReview.getProduct());
        return reviewMapper.toResponse(updatedReview);
    }

    @Override
    @Transactional
    public void deleteReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));
        Product product = review.getProduct();
        reviewRepository.delete(review);
        reviewRepository.flush();
        updateProductRatingAndCount(product);
    }

    private void updateProductRatingAndCount(Product product) {
        List<Review> reviews = reviewRepository.findByProductId(product.getId());
        int count = reviews.size();
        double avg = 0.0;
        if (count > 0) {
            double total = reviews.stream().mapToDouble(Review::getRating).sum();
            avg = total / count;
        }
        product.setReviewCount(count);
        product.setAverageRating(avg);
        productRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found with id: " + productId);
        }
        return reviewRepository.findByProductId(productId).stream()
                .map(reviewMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        return reviewRepository.findByUserId(userId).stream()
                .map(reviewMapper::toResponse)
                .collect(Collectors.toList());
    }
}
