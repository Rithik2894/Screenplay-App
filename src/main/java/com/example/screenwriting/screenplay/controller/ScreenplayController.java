package com.example.screenwriting.screenplay.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.screenwriting.screenplay.dto.ScreenplayDto;
import com.example.screenwriting.screenplay.entity.Comment;
import com.example.screenwriting.screenplay.entity.Screenplay;
import com.example.screenwriting.screenplay.entity.ScreenplayDraft;
import com.example.screenwriting.screenplay.entity.User;
import com.example.screenwriting.screenplay.repository.ScreenplayRepository;
import com.example.screenwriting.screenplay.repository.UserRepository;
import com.example.screenwriting.screenplay.service.CommentService;
import com.example.screenwriting.screenplay.service.LikeService;
import com.example.screenwriting.screenplay.service.ScreenplayService;
import com.example.screenwriting.screenplay.util.JwtUtil;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/screenplays")
public class ScreenplayController {
     
	@Autowired
    private final ScreenplayService screenplayService;
	
	@Autowired
	private final ScreenplayRepository screenplayRepository;
	
	@Autowired
	private final UserRepository userRepository;
    
	@Autowired
    private JwtUtil jwtUtil;
	
	@Autowired
    private CommentService commentService;

    @Autowired
    public ScreenplayController(ScreenplayService screenplayService, ScreenplayRepository screenplayRepository,UserRepository userRepository) {
        this.screenplayService = screenplayService;
        this.screenplayRepository = screenplayRepository;
        this.userRepository= userRepository	;
    }

    // Create a new screenplay
    @PostMapping
    public ResponseEntity<Screenplay> createScreenplay(
            @RequestBody Screenplay screenplay,
            @RequestHeader("Authorization") String token) {

        String email = jwtUtil.extractUsername(token.substring(7)); // 
        Screenplay createdScreenplay = screenplayService.createScreenplay(screenplay, email);

        return ResponseEntity.ok(createdScreenplay);
    }

    // Get all screenplays
    @GetMapping
    public ResponseEntity<List<ScreenplayDto>> getAllScreenplays() {
        List<Screenplay> screenplays = screenplayService.getAllScreenplays();
        List<ScreenplayDto> dtos = screenplays.stream().map(ScreenplayDto::fromEntity).toList();
        return ResponseEntity.ok(dtos);
    }

    // Get a single screenplay by ID
    @GetMapping("/{id}")
    public ResponseEntity<Screenplay> getScreenplayById(@PathVariable("id") Long id) {
        Optional<Screenplay> screenplay = screenplayService.getScreenplayById(id);
        return screenplay.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Get screenplays by user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ScreenplayDto>> getScreenplaysByUser(@PathVariable Long userId) {
        System.out.println("🔍 Incoming request for user screenplays. User ID: " + userId);
        List<Screenplay> screenplays = screenplayService.getScreenplaysByUser(userId);
        List<ScreenplayDto> dtos = screenplays.stream().map(ScreenplayDto::fromEntity).collect(Collectors.toList());
        System.out.println("✅ Converted to DTOs: " + dtos.size());
        return ResponseEntity.ok(dtos);
    }
    // Update a screenplay
    @PutMapping("/{id}")
    public ResponseEntity<Screenplay> updateScreenplay(@PathVariable Long id, @RequestBody Screenplay updatedScreenplay,@AuthenticationPrincipal UserDetails userDetails ) {
        Screenplay screenplay = screenplayService.updateScreenplay(id, updatedScreenplay, userDetails);
        return ResponseEntity.ok(screenplay);
    }

    // Delete a screenplay
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteScreenplay(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return screenplayService.deleteScreenplay(id, userDetails.getUsername());
    }
    
    @PostMapping("/new")
    public ResponseEntity<Screenplay> createEmptyScreenplay(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);

        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Screenplay newScreenplay = new Screenplay();
        newScreenplay.setTitle("Untitled Screenplay");
        newScreenplay.setLogline("");
        newScreenplay.setContent("");
        newScreenplay.setUser(userOpt.get());

        Screenplay saved = screenplayRepository.save(newScreenplay);
        return ResponseEntity.ok(saved);
    }

    
//  -------Screenplay Comments--------
    
    @PostMapping("/{id}/comments")
    public ResponseEntity<?> addComment(
            @PathVariable Long id,
            @RequestBody Map<String, String> requestBody,
            @AuthenticationPrincipal UserDetails userDetails) {
    	
    	System.out.println("username: " + (userDetails != null ? userDetails.getUsername() : "NULL"));
    	System.out.println("comment: " + requestBody.get("comment"));
        return commentService.addComment(id, requestBody.get("comment"), userDetails.getUsername());
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<List<Comment>> getComments(@PathVariable Long id) {
        return commentService.getComments(id);
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<?> deleteComment(
            @PathVariable Long commentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return commentService.deleteComment(commentId, userDetails.getUsername());
    }
    
//    -------Screenplay Like--------
    
    @Autowired
    private LikeService likeService;

    @PostMapping("/{id}/like")
    public ResponseEntity<?> likeScreenplay(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return likeService.likeScreenplay(id, userDetails.getUsername());
    }

    @DeleteMapping("/{id}/like")
    public ResponseEntity<?> unlikeScreenplay(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return likeService.unlikeScreenplay(id, userDetails.getUsername());
    }

    @GetMapping("/{id}/likes")
    public ResponseEntity<Integer> getLikeCount(@PathVariable Long id) {
        return likeService.getLikeCount(id);
    }
    
    @GetMapping("/search/{title}")
    public ResponseEntity<List<Screenplay>> searchScreenplays(@PathVariable String title) {
        List<Screenplay> results = screenplayService.searchScreenplays(title);
        return ResponseEntity.ok(results);
    }
    
//  -------Screenplay Draft--------
   
    @PostMapping("/{screenplayId}/drafts")    
    public ResponseEntity<?> createNewDraft(@PathVariable Long screenplayId,@RequestBody ScreenplayDraft screenplay){
    	log.info("Creating draft for screenplay ID: {}", screenplayId);
    	return screenplayService.createNewDraft(screenplayId, screenplay);
    	
    }
    
    @GetMapping("/{screenplayId}/drafts/{draftId}")
    public ResponseEntity<ScreenplayDraft> loadDraftbyId(@RequestParam(required=false) Long screenplayId,@PathVariable("draftId") Long id) {
    	
           return ResponseEntity.ok(screenplayService.LoadDraftById(id));
    }
    
    @GetMapping("/{screenplayId}/drafts")
    public ResponseEntity<List<ScreenplayDraft>> loadDraftsbyScreenplayId(@PathVariable Long screenplayId){
    	return ResponseEntity.ok(screenplayService.LoadDraftsByScreenplayId(screenplayId));
    }
    
    
    
    
    
    
}
    
    




