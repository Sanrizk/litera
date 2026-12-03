package com.kedua.litera.model;

import com.google.gson.annotations.SerializedName;

public class Book {
    @SerializedName("id")
    private long id;

    @SerializedName("title")
    private String title;

    @SerializedName("author")
    private String author;

    @SerializedName("category")
    private String category;

    @SerializedName("synopsis")
    private String synopsis;

    @SerializedName(value = "cover_url", alternate = {"cover_image_url", "cover_path", "cover"})
    private String coverUrl;

    @SerializedName(value = "file_url", alternate = {"download_url", "file_path"})
    private String fileUrl;

    @SerializedName("file_type")
    private String fileType; // "pdf" or "epub"

    @SerializedName("status")
    private String status; // "PENDING", "APPROVED", "REJECTED"

    @SerializedName(value = "rejection_reason", alternate = {"rejection_note"})
    private String rejectionReason;

    @SerializedName("uploader_id")
    private long uploaderId;

    @SerializedName("uploader_name")
    private String uploaderName;

    @SerializedName(value = "rating_average", alternate = {"average_rating"})
    private float ratingAverage;

    @SerializedName(value = "review_count", alternate = {"reviews_count"})
    private int reviewCount;

    // Local / Offline Tracker State
    private String localFilePath;
    private String readingStatus; // "READING", "FINISHED", "ON_HOLD"
    private int lastPageRead;
    private int totalPages = 100; // Default or calculated
    private boolean isDownloaded;

    public Book() {}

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

    public String getFileType() {
        if (fileType != null && !fileType.isEmpty()) {
            return fileType;
        }
        if (fileUrl != null) {
            String lower = fileUrl.toLowerCase();
            if (lower.endsWith(".epub") || lower.contains(".epub")) return "epub";
            if (lower.endsWith(".pdf") || lower.contains(".pdf")) return "pdf";
        }
        return "pdf";
    }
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

    public int getProgressPercentage() {
        if (totalPages <= 0) return 0;
        return Math.min(100, (int) (((float) lastPageRead / totalPages) * 100));
    }
}
