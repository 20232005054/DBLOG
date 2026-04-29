package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.exception.BusinessException;
import com.blog.common.utils.IpUtil;
import com.blog.entity.MessageBoard;
import com.blog.mapper.MessageBoardMapper;
import com.blog.service.MessageBoardService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 留言板服务实现类
 */
@Slf4j
@Service
public class MessageBoardServiceImpl implements MessageBoardService {
    
    @Autowired
    private MessageBoardMapper messageBoardMapper;
    
    @Autowired
    private com.blog.mapper.UserMapper userMapper;
    
    @Override
    public Page<MessageBoard> pageMessages(Integer current, Integer size) {
        Page<MessageBoard> page = new Page<>(current, size);
        LambdaQueryWrapper<MessageBoard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessageBoard::getStatus, 1)  // 只查询已通过的留言
               .isNull(MessageBoard::getParentId)  // 只查询顶级留言
               .orderByDesc(MessageBoard::getCreatedAt);
        return messageBoardMapper.selectPage(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMessage(MessageBoard messageBoard, HttpServletRequest request) {
        // 获取 IP 地址
        String ip = IpUtil.getClientIp(request);
        messageBoard.setIpAddress(ip);
        
        // 如果是登录用户，从数据库查询用户昵称
        if (messageBoard.getUserId() != null) {
            com.blog.entity.User user = userMapper.selectById(messageBoard.getUserId());
            if (user != null) {
                messageBoard.setNickname(user.getNickname());
                messageBoard.setEmail(user.getEmail());
            }
        } else {
            // 如果是游客留言，基于 IP 生成昵称
            messageBoard.setNickname(IpUtil.generateVisitorNickname(ip));
            messageBoard.setEmail(null);
        }
        
        // 默认状态为已通过（阶段 3 会加 AI 审查）
        messageBoard.setStatus(1);
        
        messageBoardMapper.insert(messageBoard);
        log.info("创建留言：{} - {}", messageBoard.getNickname(), messageBoard.getContent());
        return messageBoard.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMessage(Long id) {
        MessageBoard messageBoard = messageBoardMapper.selectById(id);
        if (messageBoard == null) {
            throw new BusinessException("留言不存在");
        }
        messageBoardMapper.deleteById(id);
        log.info("删除留言：{}", id);
    }
    
    @Override
    public List<MessageBoard> listReplies(Long parentId) {
        LambdaQueryWrapper<MessageBoard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessageBoard::getParentId, parentId)
               .eq(MessageBoard::getStatus, 1)
               .orderByAsc(MessageBoard::getCreatedAt);
        return messageBoardMapper.selectList(wrapper);
    }
}
