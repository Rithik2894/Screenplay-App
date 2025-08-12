package com.example.screenwriting.screenplay.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.screenwriting.screenplay.entity.Comment;
import com.example.screenwriting.screenplay.entity.Screenplay;
import com.example.screenwriting.screenplay.entity.User;
import com.example.screenwriting.screenplay.exception.ScreenplayNotFoundException;
import com.example.screenwriting.screenplay.repository.CommentRepository;
import com.example.screenwriting.screenplay.repository.ScreenplayRepository;
import com.example.screenwriting.screenplay.repository.UserRepository;

@Service
public class CommentService {
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private ScreenplayRepository screenplayRepo;
	
	@Autowired
	private CommentRepository commentRepo;
	
	
	public ResponseEntity<?> addComment(Long ScreenplayId, String commentContent ,String LoggedEmail){
		
		Optional<Screenplay> optionalScreenplay =  screenplayRepo.findById(ScreenplayId);
		
		if (optionalScreenplay.isEmpty()) {
			throw new ScreenplayNotFoundException("OOPS! The Screenplay You're Searching Does Not Exist");
			
		}
		
		Optional<User> optionalUser = userRepo.findByEmail(LoggedEmail);
		
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found, Please Register and Login");
            
        }
        Comment comment = new Comment(commentContent, optionalUser.get(), optionalScreenplay.get());
        commentRepo.save(comment);
        return ResponseEntity.ok("Comment added successfully");

	}
	
	public ResponseEntity<List<Comment>> getComments(Long screenplayId) {
        List<Comment> comments = commentRepo.findByScreenplayId(screenplayId);
        return ResponseEntity.ok(comments);
    }

    public ResponseEntity<?> deleteComment(Long commentId, String userEmail) {
        Optional<Comment> optionalComment = commentRepo.findById(commentId);
        if (optionalComment.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Comment not found");
        }

        Comment comment = optionalComment.get();

        // Check if the user owns the comment or is an admin
        Optional<User> optionalUser = userRepo.findByEmail(userEmail);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
        }

        User loggedInUser = optionalUser.get();

        if (!comment.getUser().getEmail().equals(userEmail) || !loggedInUser.getRoles().contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You are not authorized to delete this comment");
        }

        commentRepo.delete(comment);
        return ResponseEntity.ok("Comment deleted successfully");
    }
}
