package com.zorvyn.finance.service;

import com.zorvyn.finance.dto.RecordDto;
import com.zorvyn.finance.exception.AppException;
import com.zorvyn.finance.model.FinancialRecord;
import com.zorvyn.finance.model.RecordType;
import com.zorvyn.finance.model.User;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import com.zorvyn.finance.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class RecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    public RecordService(FinancialRecordRepository recordRepository, UserRepository userRepository) {
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
    }

    public RecordDto.RecordResponse createRecord(RecordDto.CreateRequest request) {
        User currentUser = getCurrentUser();
        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .date(request.getDate())
                .notes(request.getNotes())
                .createdBy(currentUser)
                .build();
        return toResponse(recordRepository.save(record));
    }

    public Page<RecordDto.RecordResponse> getRecords(
            String type, String category, LocalDate dateFrom, LocalDate dateTo,
            String search, int page, int size) {

        RecordType recordType = null;
        if (type != null && !type.isBlank()) {
            try {
                recordType = RecordType.valueOf(type.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new AppException("Invalid type. Must be INCOME or EXPENSE", HttpStatus.BAD_REQUEST);
            }
        }

        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date", "createdAt"));
        return recordRepository.findAllFiltered(recordType, category, dateFrom, dateTo, search, pageable)
                .map(this::toResponse);
    }

    public RecordDto.RecordResponse getRecordById(Long id) {
        return toResponse(findActiveOrThrow(id));
    }

    public RecordDto.RecordResponse updateRecord(Long id, RecordDto.UpdateRequest request) {
        FinancialRecord record = findActiveOrThrow(id);
        if (request.getAmount() != null) record.setAmount(request.getAmount());
        if (request.getType() != null) record.setType(request.getType());
        if (request.getCategory() != null) record.setCategory(request.getCategory());
        if (request.getDate() != null) record.setDate(request.getDate());
        if (request.getNotes() != null) record.setNotes(request.getNotes());
        return toResponse(recordRepository.save(record));
    }

    public void deleteRecord(Long id) {
        FinancialRecord record = findActiveOrThrow(id);
        record.setDeletedAt(LocalDateTime.now());
        recordRepository.save(record);
    }

    private FinancialRecord findActiveOrThrow(Long id) {
        return recordRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException("Record not found with id: " + id, HttpStatus.NOT_FOUND));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException("Current user not found", HttpStatus.INTERNAL_SERVER_ERROR));
    }

    // Helper to map entity to response DTO - kept it here for simplicity instead of a separate mapper class
    public RecordDto.RecordResponse toResponse(FinancialRecord record) {
        String createdByName = record.getCreatedBy() != null ? record.getCreatedBy().getName() : "System";
        return new RecordDto.RecordResponse(
                record.getId(), 
                record.getAmount(), 
                record.getType().name(), 
                record.getCategory(),
                record.getDate(), 
                record.getNotes(), 
                createdByName, 
                record.getCreatedAt(), 
                record.getUpdatedAt()
        );
    }
}
