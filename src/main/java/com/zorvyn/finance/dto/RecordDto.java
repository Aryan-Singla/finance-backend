package com.zorvyn.finance.dto;

import com.zorvyn.finance.model.RecordType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class RecordDto {

    public static class CreateRequest {
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        private BigDecimal amount;

        @NotNull(message = "Type is required (INCOME or EXPENSE)")
        private RecordType type;

        @NotBlank(message = "Category is required")
        @Size(max = 100, message = "Category must be at most 100 characters")
        private String category;

        @NotNull(message = "Date is required")
        private LocalDate date;

        @Size(max = 500, message = "Notes must be at most 500 characters")
        private String notes;

        public CreateRequest() {}

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public RecordType getType() { return type; }
        public void setType(RecordType type) { this.type = type; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class UpdateRequest {
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        private BigDecimal amount;
        private RecordType type;
        @Size(max = 100, message = "Category must be at most 100 characters")
        private String category;
        private LocalDate date;
        @Size(max = 500, message = "Notes must be at most 500 characters")
        private String notes;

        public UpdateRequest() {}

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public RecordType getType() { return type; }
        public void setType(RecordType type) { this.type = type; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class RecordResponse {
        private Long id;
        private BigDecimal amount;
        private String type;
        private String category;
        private LocalDate date;
        private String notes;
        private String createdBy;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public RecordResponse(Long id, BigDecimal amount, String type, String category, LocalDate date, String notes, String createdBy, LocalDateTime createdAt, LocalDateTime updatedAt) {
            this.id = id;
            this.amount = amount;
            this.type = type;
            this.category = category;
            this.date = date;
            this.notes = notes;
            this.createdBy = createdBy;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        public Long getId() { return id; }
        public BigDecimal getAmount() { return amount; }
        public String getType() { return type; }
        public String getCategory() { return category; }
        public LocalDate getDate() { return date; }
        public String getNotes() { return notes; }
        public String getCreatedBy() { return createdBy; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public LocalDateTime getUpdatedAt() { return updatedAt; }
    }
}
