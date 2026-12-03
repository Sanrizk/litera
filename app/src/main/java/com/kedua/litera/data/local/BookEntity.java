package com.kedua.litera.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.kedua.litera.model.Book;

@Entity(tableName = "books")
public class BookEntity {
    @PrimaryKey
    private long id;
    private String title;
    private String author;
    private String category;
    private String synopsis;
    private String coverUrl;
    private String fileUrl;
    private String fileType;
    private String status;
    private String rejectionReason;
    private long uploaderId;
    private String uploaderName;
    private float ratingAverage;
    private int reviewCount;

    // Offline & Reading Tracker Fields
    private String localFilePath;
    private String readingStatus; // "READING", "FINISHED", "ON_HOLD"
    private int lastPageRead;
    private int totalPages = 100;
    private boolean isDownloaded;
    private long updatedAt;

    public BookEntity() {}

    public static BookEntity fromModel(Book book) {
        BookEntity entity = new BookEntity();
        entity.setId(book.getId());
        entity.setTitle(book.getTitle());
        entity.setAuthor(book.getAuthor());
        entity.setCategory(book.getCategory());
        entity.setSynopsis(book.getSynopsis());
        entity.setCoverUrl(book.getCoverUrl());
        entity.setFileUrl(book.getFileUrl());
        entity.setFileType(book.getFileType());
        entity.setStatus(book.getStatus());
        entity.setRejectionReason(book.getRejectionReason());
        entity.setUploaderId(book.getUploaderId());
        entity.setUploaderName(book.getUploaderName());
        entity.setRatingAverage(book.getRatingAverage());
        entity.setReviewCount(book.getReviewCount());
        entity.setLocalFilePath(book.getLocalFilePath());
        entity.setReadingStatus(book.getReadingStatus());
        entity.setLastPageRead(book.getLastPageRead());
        entity.setTotalPages(book.getTotalPages() > 0 ? book.getTotalPages() : 100);
        entity.setDownloaded(book.isDownloaded());
        entity.setUpdatedAt(System.currentTimeMillis());
        return entity;
    }

    public Book toModel() {
        Book book = new Book();
        book.setId(id);
        book.setTitle(title);
        book.setAuthor(author);
        book.setCategory(category);
        book.setSynopsis(synopsis);
        book.setCoverUrl(coverUrl);
        book.setFileUrl(fileUrl);
        book.setFileType(fileType);
        book.setStatus(status);
        book.setRejectionReason(rejectionReason);
        book.setUploaderId(uploaderId);
        book.setUploaderName(uploaderName);
        book.setRatingAverage(ratingAverage);
        book.setReviewCount(reviewCount);
        book.setLocalFilePath(localFilePath);
        book.setReadingStatus(readingStatus);
        book.setLastPageRead(lastPageRead);
        book.setTotalPages(totalPages);
        book.setDownloaded(isDownloaded);
        return book;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }

    public String getCoverUrl() {
        if (coverUrl != null && !coverUrl.isEmpty()) {
            return coverUrl.replace("http://localhost:8000", "https://litera.sanrizk.online")
                           .replace("http://127.0.0.1:8000", "https://litera.sanrizk.online")
                           .replace("http://192.168.100.50:8000", "https://litera.sanrizk.online")
                           .replace("http://localhost", "https://litera.sanrizk.online")
                           .replace("http://127.0.0.1", "https://litera.sanrizk.online");
        }
        return coverUrl;
    }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public String getFileUrl() {
        if (fileUrl != null && !fileUrl.isEmpty()) {
            return fileUrl.replace("http://localhost:8000", "https://litera.sanrizk.online")
                          .replace("http://127.0.0.1:8000", "https://litera.sanrizk.online")
                          .replace("http://192.168.100.50:8000", "https://litera.sanrizk.online")
                          .replace("http://localhost", "https://litera.sanrizk.online")
                          .replace("http://127.0.0.1", "https://litera.sanrizk.online");
        }
        return fileUrl;
    }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public long getUploaderId() { return uploaderId; }
    public void setUploaderId(long uploaderId) { this.uploaderId = uploaderId; }

    public String getUploaderName() { return uploaderName; }
    public void setUploaderName(String uploaderName) { this.uploaderName = uploaderName; }

    public float getRatingAverage() { return ratingAverage; }
    public void setRatingAverage(float ratingAverage) { this.ratingAverage = ratingAverage; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public String getLocalFilePath() { return localFilePath; }
    public void setLocalFilePath(String localFilePath) { this.localFilePath = localFilePath; }

    public String getReadingStatus() { return readingStatus; }
    public void setReadingStatus(String readingStatus) { this.readingStatus = readingStatus; }

    public int getLastPageRead() { return lastPageRead; }
    public void setLastPageRead(int lastPageRead) { this.lastPageRead = lastPageRead; }

    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }

    public boolean isDownloaded() { return isDownloaded; }
    public void setDownloaded(boolean downloaded) { isDownloaded = downloaded; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
