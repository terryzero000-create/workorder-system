package com.terry.workordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.terry.workordersystem.entity.Ticket;
import org.apache.ibatis.annotations.Mapper;

import java.io.Serializable;

@Mapper
public interface TicketMapper extends BaseMapper<Ticket> {

}
