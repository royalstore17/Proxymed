package com.example.proxymed.api;

import com.example.proxymed.data.dto.SignInDto;
import com.example.proxymed.data.entity.Doctor;
import com.example.proxymed.data.entity.Nurse;
import com.example.proxymed.data.entity.Patient;
import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.data.dto.SignUpDto;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // ── Auth ──────────────────────────────────────────────
    @POST("api/auth/signup")
    Call<Map<String, Object>> signup(@Body SignUpDto body);

    @POST("api/auth/signin")
    Call<Map<String, Object>> signin(@Body SignInDto body);

    @POST("api/auth/signin-doctor")
    Call<Map<String, Object>> signinDoctor(@Body Map<String, String> body);

    @POST("api/auth/reset-password")
    Call<Map<String, Object>> resetPassword(@Body Map<String, String> body);

    // ── Visits ────────────────────────────────────────────
    @GET("api/visits")
    Call<List<Visit>> getVisits();

    @GET("api/visits")
    Call<List<Visit>> getVisitsByNurse(@Query("nurseId") int nurseId);

    @POST("api/visits")
    Call<Visit> createVisit(@Body Visit visit);

    @PUT("api/visits/{id}")
    Call<Visit> updateVisit(@Path("id") int id, @Body Visit visit);

    @PUT("api/visits/{id}/note")
    Call<Map<String, Object>> addDoctorNote(@Path("id") int id, @Body Map<String, String> body);

    @PUT("api/visits/{id}/archive")
    Call<Map<String, Object>> archiveVisit(@Path("id") int id);

    @DELETE("api/visits/{id}")
    Call<Map<String, Object>> deleteVisit(@Path("id") int id);

    // ── Patients ──────────────────────────────────────────
    @GET("api/patients")
    Call<List<Patient>> getPatients();

    @POST("api/patients")
    Call<Patient> createPatient(@Body Patient patient);

    @PUT("api/patients/{id}")
    Call<Patient> updatePatient(@Path("id") int id, @Body Patient patient);

    @DELETE("api/patients/{id}")
    Call<Map<String, Object>> deletePatient(@Path("id") int id);

    // ── Doctors ───────────────────────────────────────────
    @GET("api/doctors")
    Call<List<Doctor>> getDoctors();

    @PUT("api/doctors/{id}")
    Call<Doctor> updateDoctor(@Path("id") int id, @Body Doctor doctor);

    // ── Nurse ───────────────────────────────────────────
    @PUT("api/auth/nurse/{id}")
    Call<Nurse> updateNurse(@Path("id") int id, @Body Nurse nurse);
}