package com.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.entity.MessageBoard;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * 留言板服务接口
 */
public interface MessageBoardService {
    
    /**
     * 分页查询留言列表（只查询顶级留言）
     */
    Page<MessageBoard> pageMessages(Integer current, Integer size);
    
    /**
     * 创建留言
     */
    Long createMessage(MessageBoard messageBoard, HttpServletRequest request);
    
    /**
     * 删除留言
     */
    void deleteMessage(Long id);
    
    /**
     * 查询回复列表
     */
    List<MessageBoard> listReplies(Long parentId);
}
