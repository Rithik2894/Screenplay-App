package com.example.screenwriting.screenplay.entity;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="screenplays_drafts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScreenplayDraft {
     
	
	@Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long draftId;
	
	@Column(nullable=false)
	private String draftName;
	
	@Column(nullable=false)
	private Long screenplayID;
	
	@Column(nullable=false)
	private String title;
	
	@Column(nullable=false,length=500)
	private String draftLogline;
	
	private UUID fileID;
	
	@Basic(fetch = FetchType.LAZY)
	@Column(nullable=false,columnDefinition="Text")
	private String draftContent;
	
	@CreationTimestamp
	private LocalDateTime createdAt;
	
	@UpdateTimestamp
	private LocalDateTime updatedAt;
	
	
	
	
	
	 
	

}
