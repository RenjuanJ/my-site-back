package top.renjuan.mysite.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import top.renjuan.mysite.entity.Message;

@Mapper
public interface MessageMapper {
    List<Message> findByTarget(String target);

    int insert(Message message);

    Message findById(Long id);

    int countRecentByIpHash(String ipHash);
    
}
