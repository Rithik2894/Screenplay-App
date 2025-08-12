package com.example.screenwriting.screenplay.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="screenplays")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Screenplay {
	
	
	@Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long Id;
	
	@Column(nullable=false)
	private String title;
	
	@Column(nullable=false,length=500)
	private String logline;
	
	
	@Column(name="file_id", nullable=true)
	private UUID fileId;  

	
	@Basic(fetch = FetchType.LAZY)
	@Column(nullable = false, columnDefinition = "TEXT")
	private String content;
	
	@CreationTimestamp
	private LocalDateTime createdAt;
	
	@UpdateTimestamp
	private LocalDateTime updatedAt;
	
	
	@ManyToOne
	@JoinColumn(name="user_id",nullable=false)
	private User user;
		
	
	
}
