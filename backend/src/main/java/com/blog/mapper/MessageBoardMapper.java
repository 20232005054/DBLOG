package com.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.entity.MessageBoard;
import org.apache.ibatis.annotations.Mapper;

/**
 * 留言板 Mapper
 */
@Mapper
public interface MessageBoardMapper extends BaseMapper<MessageBoard> {
}
