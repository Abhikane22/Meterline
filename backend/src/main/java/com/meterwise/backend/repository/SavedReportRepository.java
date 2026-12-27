package com.meterwise.backend.repository;
import com.meterwise.backend.entity.SavedReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface SavedReportRepository extends JpaRepository<SavedReport, Long> { Optional<SavedReport> findByPublicId(String publicId); }
