package com.lockin.app.data.remote;

import com.lockin.app.data.model.AuthResponse;
import com.lockin.app.data.model.EventRequest;
import com.lockin.app.data.model.LoginRequest;
import com.lockin.app.data.model.Overview;
import com.lockin.app.data.model.PlanningEvent;
import com.lockin.app.data.model.RegisterRequest;
import com.lockin.app.data.model.SessionRequest;
import com.lockin.app.data.model.Stats;
import com.lockin.app.data.model.StatsRange;
import com.lockin.app.data.model.StatusRequest;
import com.lockin.app.data.model.Subject;
import com.lockin.app.data.model.Task;
import com.lockin.app.data.model.TaskRequest;
import com.lockin.app.data.model.TaskStatus;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/** The LockIn REST API (see docs/ARCHITECTURE.md §4.3). Null query parameters are left out. */
public interface LockInApi {

    // ---- Auth ----
    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("auth/logout")
    Call<Void> logout();

    // ---- Subjects ----
    @GET("subjects")
    Call<List<Subject>> getSubjects();

    @POST("subjects")
    Call<Subject> createSubject(@Body Subject subject);

    @PUT("subjects/{id}")
    Call<Subject> updateSubject(@Path("id") long id, @Body Subject subject);

    @DELETE("subjects/{id}")
    Call<Void> deleteSubject(@Path("id") long id);

    // ---- Tasks ----
    @GET("tasks")
    Call<List<Task>> getTasks(@Query("status") TaskStatus status, @Query("subjectId") Long subjectId);

    @GET("tasks/{id}")
    Call<Task> getTask(@Path("id") long id);

    @POST("tasks")
    Call<Task> createTask(@Body TaskRequest request);

    @PUT("tasks/{id}")
    Call<Task> updateTask(@Path("id") long id, @Body TaskRequest request);

    @PATCH("tasks/{id}/status")
    Call<Task> changeTaskStatus(@Path("id") long id, @Body StatusRequest request);

    @DELETE("tasks/{id}")
    Call<Void> deleteTask(@Path("id") long id);

    // ---- Planning ----
    @GET("events")
    Call<List<PlanningEvent>> getEvents(@Query("from") String from, @Query("to") String to);

    @POST("events")
    Call<PlanningEvent> createEvent(@Body EventRequest request);

    @PUT("events/{id}")
    Call<PlanningEvent> updateEvent(@Path("id") long id, @Body EventRequest request);

    @DELETE("events/{id}")
    Call<Void> deleteEvent(@Path("id") long id);

    // ---- Focus sessions ----
    @POST("sessions")
    Call<Void> recordSession(@Body SessionRequest request);

    // ---- Statistics ----
    @GET("stats")
    Call<Stats> getStats(@Query("range") StatsRange range, @Query("subjectId") Long subjectId);

    @GET("stats/overview")
    Call<Overview> getOverview();
}
