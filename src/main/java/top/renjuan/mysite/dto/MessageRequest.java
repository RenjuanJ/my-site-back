package top.renjuan.mysite.dto;

import lombok.Data;

@Data
public class MessageRequest {
    private String author;
    private String content;
}
