package top.renjuan.mysite.service;

import org.springframework.stereotype.Service;
import top.renjuan.mysite.entity.Message;
import top.renjuan.mysite.mapper.MessageMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Service
public class MessageService {

    private static final List<String> BANNED_WORDS = List.of(
            "傻逼", "操你", "广告", "加微信", "代刷", "博彩", "色情"
    );

    private final MessageMapper messageMapper;

    public MessageService(MessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    public List<Message> list(String target) {
        return messageMapper.findByTarget(target);
    }

    public Message create(String target, String author, String content, String ip) {
        String rawAuthor = author == null ? "" : author.trim();
        String rawContent = content == null ? "" : content.trim();

        if (rawContent.isEmpty()) {
            throw new IllegalArgumentException("内容不能为空");
        }
        if (rawContent.length() > 500) {
            throw new IllegalArgumentException("内容不能超过 500 字");
        }
        if (hasBannedWord(rawAuthor) || hasBannedWord(rawContent)) {
            throw new IllegalArgumentException("内容包含违规词，请修改后再提交");
        }

        String finalAuthor = rawAuthor.isEmpty()
                ? "匿名访客"
                : rawAuthor.substring(0, Math.min(24, rawAuthor.length()));
        String ipHash = hashIp(ip);

        if (messageMapper.countRecentByIpHash(ipHash) >= 1) {
            throw new IllegalStateException("发送太频繁，请稍后再试");
        }

        Message message = new Message();
        message.setTarget(target);
        message.setAuthor(finalAuthor);
        message.setContent(rawContent);
        message.setIpHash(ipHash);

        messageMapper.insert(message);
        return messageMapper.findById(message.getId());
    }

    private boolean hasBannedWord(String text) {
        return BANNED_WORDS.stream().anyMatch(text::contains);
    }

    private String hashIp(String ip) {
        if (ip == null || ip.isBlank()) return "unknown";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(ip.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "unknown";
        }
    }
}