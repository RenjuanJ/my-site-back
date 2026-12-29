package top.renjuan.mysite.dto;

import lombok.Data;

@Data
public class CommentRequest {
    private String target;
    private String author;
    private String content;
}