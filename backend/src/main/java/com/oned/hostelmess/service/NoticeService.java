package com.oned.hostelmess.service;

import com.oned.hostelmess.dto.NoticeDtos.*;
import com.oned.hostelmess.exception.ApiException;
import com.oned.hostelmess.model.Notice;
import com.oned.hostelmess.repository.NoticeRepository;
import com.oned.hostelmess.security.AuthUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NoticeService {

    private final NoticeRepository notices;

    public NoticeService(NoticeRepository notices) {
        this.notices = notices;
    }

    @Transactional(readOnly = true)
    public List<NoticeDto> latest() {
        return notices.findTop20ByOrderByCreatedAtDesc().stream().map(NoticeDto::from).toList();
    }

    @Transactional
    public NoticeDto create(NoticeRequest req, AuthUser by) {
        Notice n = new Notice(req.title().trim(), req.message().trim(), req.important(), by.name());
        return NoticeDto.from(notices.save(n));
    }

    @Transactional
    public void delete(Long id) {
        if (!notices.existsById(id)) throw ApiException.notFound("Notice not found");
        notices.deleteById(id);
    }
}
