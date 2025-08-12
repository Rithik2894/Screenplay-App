package com.example.screenwriting.screenplay.entity;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Comment {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long Id;
	
	@Column(nullable=false)
	private String comment;
	
	@ManyToOne
	@JoinColumn(name = "user_id", nullable = false)
	private User user;
	
	@ManyToOne
	@JoinColumn(name = "screenplay_id", nullable = false)
	private Screenplay screenplay;
	

	 @Temporal(TemporalType.TIMESTAMP)
	 private Date createdAt = new Date();
	 
	 public Comment(String comment, User user, Screenplay screenplay) {
	        this.comment = comment;
	        this.user = user;
	        this.screenplay = screenplay;
	    }
}
