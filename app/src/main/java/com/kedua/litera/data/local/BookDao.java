package com.kedua.litera.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface BookDao {
    @Query("SELECT * FROM books WHERE status = 'APPROVED' ORDER BY id DESC")
    LiveData<List<BookEntity>> getAllApprovedBooks();

    @Query("SELECT * FROM books WHERE readingStatus = :status ORDER BY updatedAt DESC")
    LiveData<List<BookEntity>> getBooksByReadingStatus(String status);

    @Query("SELECT * FROM books WHERE readingStatus IS NOT NULL AND readingStatus != '' ORDER BY updatedAt DESC")
    LiveData<List<BookEntity>> getAllLibraryBooks();

    @Query("SELECT * FROM books WHERE id = :id LIMIT 1")
    BookEntity getBookById(long id);

    @Query("SELECT * FROM books WHERE id = :id LIMIT 1")
    LiveData<BookEntity> getBookByIdLiveData(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(BookEntity book);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<BookEntity> books);

    @Query("UPDATE books SET lastPageRead = :lastPage, readingStatus = :status, updatedAt = :timestamp WHERE id = :bookId")
    void updateReadingProgress(long bookId, int lastPage, String status, long timestamp);

    @Query("UPDATE books SET localFilePath = :filePath, isDownloaded = 1 WHERE id = :bookId")
    void updateDownloadState(long bookId, String filePath);

    @Query("DELETE FROM books")
    void deleteAll();
}
