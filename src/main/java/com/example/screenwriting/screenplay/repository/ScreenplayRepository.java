package com.example.screenwriting.screenplay.repository;

import com.example.screenwriting.screenplay.entity.Screenplay;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScreenplayRepository extends JpaRepository<Screenplay,Long> {
	
	List<Screenplay> findByUserId(Long userId);
	
	
	List<Screenplay> findByTitleContainingIgnoreCase(String Title);
	
	

}
