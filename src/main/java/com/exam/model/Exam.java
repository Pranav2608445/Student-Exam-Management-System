package com.exam.model;

import java.time.LocalDateTime;

public class Exam {
    private long id;
    private String examName;
    private long subjectId;
    private LocalDateTime examDate;
    private int durationMinutes;
    private int totalMarks;
    private String status;

    public Exam() {
    }

    public Exam(long id, String examName, long subjectId, LocalDateTime examDate,
                int durationMinutes, int totalMarks, String status) {
        this.id = id;
        this.examName = examName;
        this.subjectId = subjectId;
        this.examDate = examDate;
        this.durationMinutes = durationMinutes;
        this.totalMarks = totalMarks;
        this.status = status;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }
    public long getSubjectId() { return subjectId; }
    public void setSubjectId(long subjectId) { this.subjectId = subjectId; }
    public LocalDateTime getExamDate() { return examDate; }
    public void setExamDate(LocalDateTime examDate) { this.examDate = examDate; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public int getTotalMarks() { return totalMarks; }
    public void setTotalMarks(int totalMarks) { this.totalMarks = totalMarks; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
