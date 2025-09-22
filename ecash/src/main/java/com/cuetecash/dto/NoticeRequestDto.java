package com.cuetecash.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class NoticeRequestDto {
    @NotEmpty
    private String title;
    
    @NotEmpty
    private String content;
    
    private String noticeType;
    
    private String postedAt; // "YYYY-MM-DD" format
}
