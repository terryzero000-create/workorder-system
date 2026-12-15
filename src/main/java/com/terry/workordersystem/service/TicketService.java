package com.terry.workordersystem.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terry.workordersystem.dto.CreateTicketDTO;
import com.terry.workordersystem.dto.TicketPage;
import com.terry.workordersystem.dto.UpdateTicketDTO;
import com.terry.workordersystem.entity.Ticket;
import com.terry.workordersystem.exception.BusinessException;
import com.terry.workordersystem.mapper.TicketMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TicketService {
    private final TicketMapper ticketMapper;
    public TicketService(TicketMapper ticketMapper){
        this.ticketMapper=ticketMapper;
    }

    public Ticket getTicketById(Long id){
        Ticket ticket = ticketMapper.selectById(id);
        if (ticket==null){
            throw new BusinessException("工单不存在");
        }
        return ticket;
    }

    public List<Ticket> getAllTickets(){
        return ticketMapper.selectList(null);
    }

    @Transactional(readOnly = true)
    public TicketPage searchTickets(String status, String priority, int page, int size) {
        var filters = Wrappers.<Ticket>lambdaQuery()
                .eq(status != null, Ticket::getStatus, status)
                .eq(priority != null, Ticket::getPriority, priority);
        long total = ticketMapper.selectCount(filters);
        long offset = (page - 1L) * size;
        if (offset >= total) {
            return new TicketPage(total, page, size, List.of());
        }
        var rows = ticketMapper.selectList(filters
                .select(Ticket::getId, Ticket::getTitle, Ticket::getStatus, Ticket::getPriority)
                .orderByDesc(Ticket::getId)
                .last("LIMIT " + size + " OFFSET " + offset));
        var items = rows.stream().map(ticket -> new TicketPage.Item(
                ticket.getId(), ticket.getTitle(), ticket.getStatus(), ticket.getPriority())).toList();
        return new TicketPage(total, page, size, items);
    }

    public Ticket createTicket(CreateTicketDTO dto){
        Ticket ticket = new Ticket();
        ticket.setTitle(dto.getTitle());
        ticket.setDescription(dto.getDescription());
        ticket.setPriority("MEDIUM");
        ticket.setStatus("OPEN");

        ticketMapper.insert(ticket);

        return ticketMapper.selectById(ticket.getId());
    }

    public int deleteTicketById(Long id){
       return ticketMapper.deleteById(id);
    }

    public Ticket updateTicketById(Long id,UpdateTicketDTO dto){
        Ticket ticket = getTicketById(id);
        ticket.setTitle(dto.getTitle());
        ticket.setDescription(dto.getDescription());
        ticket.setPriority(dto.getPriority());
        ticket.setStatus(dto.getStatus());
        ticketMapper.updateById(ticket);
        return ticketMapper.selectById(ticket.getId());

    }
}
