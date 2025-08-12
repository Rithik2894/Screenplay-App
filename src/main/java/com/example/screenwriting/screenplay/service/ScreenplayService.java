package com.example.screenwriting.screenplay.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.screenwriting.screenplay.entity.Screenplay;
import com.example.screenwriting.screenplay.entity.ScreenplayDraft;
import com.example.screenwriting.screenplay.entity.User;
import com.example.screenwriting.screenplay.exception.ScreenplayNotFoundException;
import com.example.screenwriting.screenplay.exception.UserIsNotAuthorizedException;
import com.example.screenwriting.screenplay.repository.ScreenplayRepository;
import com.example.screenwriting.screenplay.repository.UserRepository;
import com.example.screenwriting.screenplay.repository.ScreenplayDraftReposiotry;


@Service
public class ScreenplayService {
    
	@Autowired
    private final ScreenplayRepository screenplayRepository;
	
	@Autowired
    private final ScreenplayDraftReposiotry screenplayDraftRepository;
    
    @Autowired
    private final UserRepository userRepository;

    @Autowired
    public ScreenplayService(ScreenplayRepository screenplayRepository,ScreenplayDraftReposiotry screenplayDraftRepository,UserRepository userRepository) {
        this.screenplayRepository = screenplayRepository;
        this.screenplayDraftRepository = screenplayDraftRepository;
        this.userRepository=userRepository;
    }

    // Create a new screenplay
    public Screenplay createScreenplay(Screenplay screenplay,String email) {
    	User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

     screenplay.setUser(user); 
        return screenplayRepository.save(screenplay);
    }

    // Get all screenplays
    public List<Screenplay> getAllScreenplays() {
        return screenplayRepository.findAll();
    }

    // Get screenplays by a specific user
    public List<Screenplay> getScreenplaysByUser(Long userId) {
    	System.out.println("Looking for screenplays for user ID: " + userId);
        return screenplayRepository.findByUserId(userId);
    }

    // Get a single screenplay by ID
    public Optional<Screenplay> getScreenplayById(Long id) {
        return screenplayRepository.findById(id);
    }

    // Update a screenplay
    public Screenplay updateScreenplay(Long id, Screenplay updatedScreenplay,UserDetails userDetails) {
    	
        Optional<Screenplay> existingScreenplay = screenplayRepository.findById(id);
       
        
        if(!existingScreenplay.isPresent()) {
        	throw new ScreenplayNotFoundException("OOPS! The Screenplay You're Searching Does Not Exist");
        }
        
        Screenplay screenplay = existingScreenplay.get();
     
        if (userDetails.getUsername().equals(screenplay.getUser().getEmail())) {
            
            screenplay.setTitle(updatedScreenplay.getTitle());
            screenplay.setLogline(updatedScreenplay.getLogline());
            screenplay.setContent(updatedScreenplay.getContent());
            screenplay.setUpdatedAt(LocalDateTime.now());
            return screenplayRepository.save(screenplay);
        } else {
            throw new UserIsNotAuthorizedException("This Screenplay Does Not Belong To You, You Can Only Open Yours ");
        }
    }

    // Delete a screenplay
    public ResponseEntity<?> deleteScreenplay(Long id, String loggedInUserEmail) {
        Optional<Screenplay> optionalScreenplay = screenplayRepository.findById(id);
        
        if (optionalScreenplay.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Screenplay not found");
        }

        Screenplay screenplay = optionalScreenplay.get();

        // Fetch user from DB
        Optional<User> optionalUser = userRepository.findByEmail(loggedInUserEmail);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
        }
        
        User loggedInUser = optionalUser.get();

        // Check if the logged-in user is the owner or an admin
        if (!screenplay.getUser().getEmail().equals(loggedInUserEmail) || !loggedInUser.getRoles().contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You are not authorized to delete this screenplay");
        }

        screenplayRepository.delete(screenplay);
        return ResponseEntity.ok("Screenplay deleted successfully");
    }
    
    public List<Screenplay> searchScreenplays(String title) {
        return screenplayRepository.findByTitleContainingIgnoreCase(title);
    }
    
    public ResponseEntity<?> createNewDraft(Long id, ScreenplayDraft screenplay) {

        Optional<Screenplay> optionalScreenplay = screenplayRepository.findById(id);

        if (optionalScreenplay.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Screenplay not found");
        }

        Screenplay currentDraft = optionalScreenplay.get();
        currentDraft.setTitle(screenplay.getTitle());
        currentDraft.setLogline(screenplay.getDraftLogline());
        currentDraft.setContent(screenplay.getDraftContent());

        ScreenplayDraft newDraft = new ScreenplayDraft();
        newDraft.setDraftName(screenplay.getDraftName()); // Ensure draftName is set
        newDraft.setScreenplayID(currentDraft.getId());
        newDraft.setDraftContent(currentDraft.getContent() != null ? currentDraft.getContent() : "");
        newDraft.setFileID(currentDraft.getFileId() != null ? currentDraft.getFileId() : UUID.randomUUID());
        newDraft.setTitle(currentDraft.getTitle());
        newDraft.setDraftLogline(currentDraft.getLogline());
        newDraft.setUpdatedAt(LocalDateTime.now());

        screenplayDraftRepository.save(newDraft);

        Map<String, String> messages = new HashMap<>();
        messages.put("message", "Draft " + newDraft.getDraftId() + " Created");

        return ResponseEntity.ok(messages);
    }
 
     public ScreenplayDraft LoadDraftById(Long id) {
    	 
    	 Optional<ScreenplayDraft> draft =screenplayDraftRepository.findById(id);
    	 
    	 if(draft.isEmpty()) {
         	throw new ScreenplayNotFoundException("OOPS! The Screenplay Draft You're Searching Does Not Exist");
         }
    	 
         return draft.get();
     }
     
     
     public List<ScreenplayDraft> LoadDraftsByScreenplayId(Long screenplayId){
    	 return screenplayDraftRepository.findScreenplayDraftByScreenplayID(screenplayId);
     }
     
     
    
     
     
     
     
     
     
     
     
     
     
     
     
    
     
     
     
     
     

}
