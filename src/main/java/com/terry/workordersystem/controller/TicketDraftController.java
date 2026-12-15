package com.terry.workordersystem.controller;

import com.terry.workordersystem.common.Result;
import com.terry.workordersystem.dto.CreateTicketDTO;
import com.terry.workordersystem.dto.TicketDraft;
import com.terry.workordersystem.service.TicketDraftService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/ticket-drafts")
public class TicketDraftController {
    private static final Logger LOG = LoggerFactory.getLogger(TicketDraftController.class);
    private final TicketDraftService drafts;

    public TicketDraftController(TicketDraftService drafts) {
        this.drafts = drafts;
    }

    @PostMapping
    public Result<TicketDraft> prepare(@Valid @RequestBody CreateTicketDTO request) {
        return Result.success(drafts.prepare(request));
    }

    @PostMapping("/{id}/confirm")
    public Result<TicketDraft> confirm(@PathVariable UUID id) {
        var draft = drafts.confirm(id);
        LOG.info("工单确认请求已完成，草稿编号={}，工单编号={}", id, draft.ticketId());
        return Result.success(draft);
    }

    @PostMapping("/{id}/cancel")
    public Result<TicketDraft> cancel(@PathVariable UUID id) {
        var draft = drafts.cancel(id);
        LOG.info("工单取消请求已完成，草稿编号={}", id);
        return Result.success(draft);
    }
}
