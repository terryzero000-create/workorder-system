package com.terry.workordersystem.controller;

import com.terry.workordersystem.common.Result;
import com.terry.workordersystem.dto.CreateTicketDTO;
import com.terry.workordersystem.dto.TicketPage;
import com.terry.workordersystem.dto.UpdateTicketDTO;
import com.terry.workordersystem.entity.Ticket;
import com.terry.workordersystem.exception.BusinessException;
import com.terry.workordersystem.service.TicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService ticketService;
    public TicketController(TicketService ticketService){
        this.ticketService = ticketService;
    }

    @GetMapping("/{id}")
    public Result<Ticket> getTicketById(@PathVariable Long id){
        Ticket ticket = ticketService.getTicketById(id);
        return Result.success(ticket);
    }

    @PostMapping
    public Result<Ticket>  createTicket(@Valid @RequestBody CreateTicketDTO dto){
        return Result.success(ticketService.createTicket(dto));
    }

    @GetMapping
    public Result<List<Ticket>>  getAllTickets(){
        return Result.success(ticketService.getAllTickets());
    }

    @GetMapping("/search")
    public Result<TicketPage> searchTickets(
            @RequestParam(required = false) @Pattern(regexp = "[A-Z][A-Z0-9_]{0,19}") String status,
            @RequestParam(required = false) @Pattern(regexp = "[A-Z][A-Z0-9_]{0,19}") String priority,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "5") @Min(1) @Max(50) int size) {
        return Result.success(ticketService.searchTickets(status, priority, page, size));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteTicketById(@PathVariable Long id) {
        int rows = ticketService.deleteTicketById(id);

        if (rows == 0) {
            throw new BusinessException("工单不存在");
        }

        return Result.success(null);
    }

    @PutMapping("/{id}")
    public Result<Ticket> upTicketById(@PathVariable Long id, @RequestBody UpdateTicketDTO dto){
        return Result.success(ticketService.updateTicketById(id,dto));
    }
}
