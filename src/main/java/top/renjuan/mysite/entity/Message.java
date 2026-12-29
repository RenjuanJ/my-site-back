package top.renjuan.mysite.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class Message {

    private Long id;

    private String target;

    private String author;

    private String content;
    
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    private String status;
    
    private String ipHash;
}
