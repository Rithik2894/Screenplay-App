package com.example.screenwriting.screenplay.repository;
import com.example.screenwriting.screenplay.entity.ScreenplayDraft;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ScreenplayDraftReposiotry extends JpaRepository<ScreenplayDraft,Long>{
	
	List<ScreenplayDraft> findScreenplayDraftByScreenplayID(Long screenplayId);

}
