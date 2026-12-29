package top.renjuan.mysite.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import top.renjuan.mysite.dto.CommentRequest;
import top.renjuan.mysite.dto.MessageRequest;
import top.renjuan.mysite.entity.Message;
import top.renjuan.mysite.service.MessageService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/messages")
    public List<Message> listMessages() {
        return messageService.list("wall");
    }

    @PostMapping("/messages")
    public ResponseEntity<?> createMessage(@RequestBody MessageRequest request, HttpServletRequest httpRequest) {
        try {
            Message created = messageService.create(
                    "wall",
                    request.getAuthor(),
                    request.getContent(),
                    clientIp(httpRequest)
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/comments")
    public ResponseEntity<?> listComments(@RequestParam("target") String target) {
        if (target == null || target.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "缺少 target 参数"));
        }
        return ResponseEntity.ok(messageService.list(target));
    }

    @PostMapping("/comments")
    public ResponseEntity<?> createComment(@RequestBody CommentRequest request, HttpServletRequest httpRequest) {
        if (request.getTarget() == null || request.getTarget().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "缺少 target"));
        }

        try {
            Message created = messageService.create(
                    request.getTarget(),
                    request.getAuthor(),
                    request.getContent(),
                    clientIp(httpRequest)
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(Map.of("error", e.getMessage()));
        }
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}