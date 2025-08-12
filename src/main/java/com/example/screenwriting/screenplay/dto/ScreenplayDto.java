package com.example.screenwriting.screenplay.dto;


import com.example.screenwriting.screenplay.entity.Screenplay;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScreenplayDto {
	
	 private Long id;
	 private String title;
	 private String logline;
	 private String content;

	    public static ScreenplayDto fromEntity(Screenplay screenplay) {
	        ScreenplayDto dto = new ScreenplayDto();
	        dto.setId(screenplay.getId());
	        dto.setTitle(screenplay.getTitle());
	        dto.setLogline(screenplay.getLogline());
	        dto.setContent(screenplay.getContent());
	        return dto;
	    }


}
