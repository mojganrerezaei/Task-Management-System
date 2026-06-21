package com.task.payload;


import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ApiErrorResponse {


    private boolean success;

    private String message;

    private String path;

    private LocalDateTime timestamp;

}

