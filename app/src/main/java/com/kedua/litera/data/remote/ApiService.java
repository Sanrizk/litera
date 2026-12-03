package com.kedua.litera.data.remote;

import com.kedua.litera.model.ApiResponse;
import com.kedua.litera.model.AuthResponse;
import com.kedua.litera.model.Book;
import com.kedua.litera.model.LoginRequest;
import com.kedua.litera.model.PaginatedData;
import com.kedua.litera.model.RegisterRequest;
import com.kedua.litera.model.Review;
import com.kedua.litera.model.User;
import com.kedua.litera.model.VotingSession;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // 1. Auth (AuthController)
    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("auth/logout")
    Call<ApiResponse<Void>> logout();

    @GET("auth/me")
    Call<ApiResponse<User>> getCurrentUserProfile();

    @FormUrlEncoded
    @PUT("profile")
    Call<ApiResponse<User>> updateProfile(
            @Field("name") String name,
            @Field("email") String email
    );

    // 2. Books & Catalog (BookController)
    @GET("books")
    Call<ApiResponse<PaginatedData<Book>>> getBooks(
            @Query("search") String search,
            @Query("category") String category
    );

    @GET("books/categories")
    Call<ApiResponse<List<String>>> getCategories();

    @GET("books/{id}")
    Call<ApiResponse<Book>> getBookDetail(@Path("id") long id);

    @GET("books/{id}/download")
    Call<ResponseBody> downloadBookFile(@Path("id") long id);

    // 3. Reviews (ReviewController)
    @GET("books/{id}/reviews")
    Call<ApiResponse<List<Review>>> getBookReviews(@Path("id") long id);

    @FormUrlEncoded
    @POST("books/{id}/reviews")
    Call<ApiResponse<Review>> addReview(
            @Path("id") long id,
            @Field("rating") float rating,
            @Field("comment") String comment
    );

    // 4. Reading Tracker / Progress (ReadingTrackerController)
    @FormUrlEncoded
    @POST("progress")
    Call<ApiResponse<Void>> syncReadingProgress(
            @Field("book_id") long bookId,
            @Field("last_page") int lastPageRead,
            @Field("percentage") int percentage,
            @Field("status") String readingStatus
    );

    // 5. Contributor (ContributorController)
    @GET("contributor/books")
    Call<ApiResponse<PaginatedData<Book>>> getMyUploads();

    @Multipart
    @POST("contributor/books")
    Call<ApiResponse<Book>> uploadBook(
            @Part("title") RequestBody title,
            @Part("author") RequestBody author,
            @Part("category") RequestBody category,
            @Part("synopsis") RequestBody synopsis,
            @Part MultipartBody.Part bookFile,
            @Part MultipartBody.Part coverImage
    );

    @FormUrlEncoded
    @PUT("contributor/books/{id}")
    Call<ApiResponse<Book>> updateMyBook(
            @Path("id") long id,
            @Field("title") String title,
            @Field("author") String author,
            @Field("category") String category,
            @Field("synopsis") String synopsis
    );

    @DELETE("contributor/books/{id}")
    Call<ApiResponse<Void>> deleteMyBook(@Path("id") long id);

    // 6. Admin (AdminController)
    @GET("admin/books/pending")
    Call<ApiResponse<PaginatedData<Book>>> getPendingModerationBooks();

    @FormUrlEncoded
    @PUT("admin/books/{id}/moderate")
    Call<ApiResponse<Book>> updateBookStatus(
            @Path("id") long id,
            @Field("status") String status,
            @Field("rejection_note") String rejectionNote
    );

    @GET("admin/users")
    Call<ApiResponse<List<User>>> getMembers();

    @DELETE("admin/reviews/{id}")
    Call<ApiResponse<Void>> deleteReview(@Path("id") long id);

    @FormUrlEncoded
    @PUT("admin/users/{id}/ban")
    Call<ApiResponse<User>> toggleUserSuspend(
            @Path("id") long id,
            @Field("is_suspended") boolean isSuspended
    );

    @GET("admin/eligible-candidates")
    Call<ApiResponse<List<User>>> getEligibleCandidates();

    @FormUrlEncoded
    @POST("admin/voting-sessions")
    Call<ApiResponse<VotingSession>> createVotingSession(
            @Field("title") String title,
            @Field("description") String description,
            @Field("candidate_name") String candidateName,
            @Field("candidate_user_id") long candidateUserId,
            @Field("deadline") String deadline
    );

    // 7. Community Voting (User Level)
    @GET("voting-sessions")
    Call<ApiResponse<List<VotingSession>>> getVotingSessions();

    @FormUrlEncoded
    @POST("voting-sessions/{id}/vote")
    Call<ApiResponse<VotingSession>> submitVote(
            @Path("id") long id,
            @Field("vote") String vote
    );
}
