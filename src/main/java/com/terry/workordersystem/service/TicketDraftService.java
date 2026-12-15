package com.terry.workordersystem.service;

import com.terry.workordersystem.dto.CreateTicketDTO;
import com.terry.workordersystem.dto.TicketDraft;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class TicketDraftService {
    private final JdbcTemplate jdbc;
    private final TicketService tickets;

    public TicketDraftService(JdbcTemplate jdbc, TicketService tickets) {
        this.jdbc = jdbc;
        this.tickets = tickets;
    }

    public TicketDraft prepare(CreateTicketDTO request) {
        var id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO ticket_draft (id, title, description, expires_at)
                VALUES (?, ?, ?, CURRENT_TIMESTAMP + INTERVAL 30 MINUTE)
                """, id.toString(), request.getTitle(), request.getDescription());
        return new TicketDraft(id, request.getTitle(), request.getDescription(), "PENDING", null);
    }

    @Transactional
    public TicketDraft confirm(UUID id) {
        var draft = lockDraft(id);
        if ("CONFIRMED".equals(draft.state())) {
            return draft;
        }
        if (!"PENDING".equals(draft.state())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "草稿已取消");
        }
        var request = new CreateTicketDTO();
        request.setTitle(draft.title());
        request.setDescription(draft.description());
        var ticketId = tickets.createTicket(request).getId();
        jdbc.update("UPDATE ticket_draft SET state = 'CONFIRMED', ticket_id = ? WHERE id = ?",
                ticketId, id.toString());
        return new TicketDraft(id, draft.title(), draft.description(), "CONFIRMED", ticketId);
    }

    @Transactional
    public TicketDraft cancel(UUID id) {
        var draft = lockDraft(id);
        if ("CANCELLED".equals(draft.state())) {
            return draft;
        }
        if (!"PENDING".equals(draft.state())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "草稿已确认");
        }
        jdbc.update("UPDATE ticket_draft SET state = 'CANCELLED' WHERE id = ?", id.toString());
        return new TicketDraft(id, draft.title(), draft.description(), "CANCELLED", null);
    }

    private TicketDraft lockDraft(UUID id) {
        var rows = jdbc.query("""
                SELECT title, description, state, ticket_id, expires_at <= CURRENT_TIMESTAMP AS expired
                FROM ticket_draft WHERE id = ? FOR UPDATE
                """, (row, index) -> {
            String state = row.getString("state");
            if ("PENDING".equals(state) && row.getBoolean("expired")) {
                throw new ResponseStatusException(HttpStatus.GONE, "草稿已过期");
            }
            return new TicketDraft(id, row.getString("title"), row.getString("description"),
                    state, row.getObject("ticket_id", Long.class));
        }, id.toString());
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "草稿不存在");
        }
        return rows.getFirst();
    }
}
