package com.room_rental.com.stha.service.impl;

import com.room_rental.com.stha.DTO.ReviewDTO;
import com.room_rental.com.stha.exception.RoomRentalException;
import com.room_rental.com.stha.models.Review;
import com.room_rental.com.stha.models.User;
import com.room_rental.com.stha.repository.ReviewRepository;
import com.room_rental.com.stha.repository.UserRepository;
import com.room_rental.com.stha.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    @Override
    public Review addReview(String userEmail,ReviewDTO reviewDTO) throws IOException {
        User user = userRepository.findByUsernameOrEmail(userEmail).get();
        Review review = Review.builder()
                .message(reviewDTO.getMessage())
                .rating(reviewDTO.getRating())
                .isBestReview(false)
                .createdDate(new Date(System.currentTimeMillis()))
                .user(user)
                .build();
        reviewRepository.save(review);
        return review;
    }

    @Override
    public Review getReviewById(String id) {
        return reviewRepository.findById(id).orElseThrow(()->new RoomRentalException("Review not found"));
    }

    @Override
    public void deleteReviewById(String id) {
        reviewRepository.deleteById(id);
    }

    @Override
    public List<Review> getAllReview() {
        return  reviewRepository.findAll();
    }

    @Override
    public List<Review> getBestReview() {
       return reviewRepository.getBestReview();
    }
}
