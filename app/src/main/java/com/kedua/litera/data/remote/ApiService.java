package com.kedua.litera.data.remote;

import com.kedua.litera.model.ApiResponse;
import com.kedua.litera.model.AuthResponse;
import com.kedua.litera.model.Book;
import com.kedua.litera.model.LoginRequest;
import com.kedua.litera.model.RegisterRequest;
import com.kedua.litera.model.Review;
import com.kedua.litera.model.User;
import com.kedua.litera.model.VotingSession;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // Auth Endpoints
    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    // Catalog & Book Endpoints
    @GET("books")
    Call<ApiResponse<List<Book>>> getBooks(
            @Query("status") String status,
            @Query("category") String category,
            @Query("search") String search
    );

    @GET("books/my-uploads")
    Call<ApiResponse<List<Book>>> getMyUploads();

    @GET("books/{id}")
    Call<ApiResponse<Book>> getBookDetail(@Path("id") long id);

    @Multipart
    @POST("books/upload")
    Call<ApiResponse<Book>> uploadBook(
            @Part("title") RequestBody title,
            @Part("author") RequestBody author,
            @Part("category") RequestBody category,
            @Part("synopsis") RequestBody synopsis,
            @Part MultipartBody.Part bookFile,
            @Part MultipartBody.Part coverImage
    );

    // Admin Moderation
    @FormUrlEncoded
    @POST("books/{id}/moderation")
    Call<ApiResponse<Book>> updateBookStatus(
            @Path("id") long id,
            @Field("status") String status,
            @Field("rejection_reason") String rejectionReason
    );

    // Reviews & Social
    @GET("books/{id}/reviews")
    Call<ApiResponse<List<Review>>> getBookReviews(@Path("id") long id);

    @FormUrlEncoded
    @POST("books/{id}/reviews")
    Call<ApiResponse<Review>> addReview(
            @Path("id") long id,
            @Field("rating") float rating,
            @Field("comment") String comment
    );

    @DELETE("reviews/{id}")
    Call<ApiResponse<Void>> deleteReview(@Path("id") long id);

    // Voting & Community
    @GET("voting-sessions")
    Call<ApiResponse<List<VotingSession>>> getVotingSessions();

    @FormUrlEncoded
    @POST("voting-sessions/{id}/vote")
    Call<ApiResponse<VotingSession>> submitVote(
            @Path("id") long id,
            @Field("vote") String vote
    );

    @FormUrlEncoded
    @POST("voting-sessions")
    Call<ApiResponse<VotingSession>> createVotingSession(
            @Field("title") String title,
            @Field("description") String description,
            @Field("candidate_name") String candidateName,
            @Field("deadline") String deadline
    );

    // Admin Member Management
    @GET("users/members")
    Call<ApiResponse<List<User>>> getMembers();

    @FormUrlEncoded
    @POST("users/{id}/suspend")
    Call<ApiResponse<User>> toggleUserSuspend(
            @Path("id") long id,
            @Field("is_suspended") boolean isSuspended
    );

    // Sync Reading Progress
    @FormUrlEncoded
    @POST("reading-tracker/sync")
    Call<ApiResponse<Void>> syncReadingProgress(
            @Field("book_id") long bookId,
            @Field("last_page_read") int lastPageRead,
            @Field("reading_status") String readingStatus
    );
}
