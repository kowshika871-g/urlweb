package com.examportal.entity.model;

import com.examportal.entity.enums.ActivityEvent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivityLog {
    private LocalDateTime timestamp;
    private ActivityEvent event;
    private String details;
}