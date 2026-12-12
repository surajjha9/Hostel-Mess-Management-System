package com.oned.hostelmess.repository;

import com.oned.hostelmess.model.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    List<Notice> findTop20ByOrderByCreatedAtDesc();
}
