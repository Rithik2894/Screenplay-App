package com.example.screenwriting.screenplay.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.screenwriting.screenplay.entity.Like;
import com.example.screenwriting.screenplay.entity.Screenplay;
import com.example.screenwriting.screenplay.entity.User;
import com.example.screenwriting.screenplay.repository.LikeRepository;
import com.example.screenwriting.screenplay.repository.ScreenplayRepository;
import com.example.screenwriting.screenplay.repository.UserRepository;

@Service
public class LikeService {

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private ScreenplayRepository screenplayRepository;

    @Autowired
    private UserRepository userRepository;

    public ResponseEntity<?> likeScreenplay(Long screenplayId, String userEmail) {
        Optional<Screenplay> optionalScreenplay = screenplayRepository.findById(screenplayId);
        if (optionalScreenplay.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Screenplay not found");
        }

        Optional<User> optionalUser = userRepository.findByEmail(userEmail);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
        }

        Long userId = optionalUser.get().getId();
        Screenplay screenplay = optionalScreenplay.get();
        User user = optionalUser.get();

        Optional<Like> existingLike = likeRepository.findByUserIdAndScreenplayId(userId, screenplayId);
        if (existingLike.isPresent()) {
            likeRepository.delete(existingLike.get());
            return ResponseEntity.ok("Unliked");
        }

        Like like = new Like(user, screenplay);
        likeRepository.save(like);
        return ResponseEntity.ok("Liked");
    }

    public ResponseEntity<?> unlikeScreenplay(Long screenplayId, String userEmail) {
        Optional<User> optionalUser = userRepository.findByEmail(userEmail);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
        }

        Long userId = optionalUser.get().getId();
        likeRepository.deleteByUserIdAndScreenplayId(userId, screenplayId);
        return ResponseEntity.ok("Screenplay unliked successfully");
    }

    public ResponseEntity<Integer> getLikeCount(Long screenplayId) {
        int count = likeRepository.countByScreenplayId(screenplayId);
        return ResponseEntity.ok(count);
    }
}
