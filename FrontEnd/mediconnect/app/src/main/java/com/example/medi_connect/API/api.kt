package com.example.medi_connect.API

import com.example.medi_connect.models.DefaultResponse
import com.example.medi_connect.models.DefaultResponse1
import com.example.medi_connect.models.DonorResponse
import com.example.medi_connect.models.ItemRequest
import com.example.medi_connect.models.LoginRequest
import com.example.medi_connect.models.LoginRequest1
import com.example.medi_connect.models.RecipientResponse
import com.example.medi_connect.models.RequestBlood
import com.example.medi_connect.models.SignUpRequest
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query
import java.time.LocalDate
import kotlin.io.encoding.Base64

interface api {
    @POST("signup")
    fun createUser(
        @Body request: SignUpRequest
    ): Call<DefaultResponse>

    @POST("hossignup")
    fun createUser1(
        @Body request: SignUpRequest
    ): Call<DefaultResponse>



    @POST("login")
    fun login(
        @Body request: LoginRequest
    ): Call<DefaultResponse>


    @POST("recipient_id")
    fun loginrec_id(
        @Body request: LoginRequest1
    ): Call<DefaultResponse1>


    @PUT("updateDonor")
        fun donorprofile(
        @Query("full_name") full_name: String,
        @Query("gender") gender: String,
        @Query("blood_group") blood_group: String,
        @Query("email") email: String,
        @Query("last_donation") last_donation: LocalDate,
        @Query("willing_organ") willing_organ: Boolean,
        @Query("donate_kidney") donate_kidney: Boolean,
        @Query("donate_liver") donate_liver: Boolean,
        @Query("location") location: String,
        @Query("share_gps") share_gps: Boolean,
        @Query("gps_lat") gps_lat: Float,
        @Query("gps_lng") gps_lng: Float

        ): Call<DefaultResponse>


    @GET("/api/mediconnect/getDonorByEmail")
    fun getDonor(@Query("email") email: String): Call<DonorResponse>



    @PUT("updatehospital")
    fun hospitalprofile(
        @Query("organization_name") organization_name: String,
        @Query("full_name") full_name: String,
        @Query("email") email: String,
        @Query("address") address: String,
        @Query("city") city: String,
        @Query("state") state: String,
        @Query("gps_lat") gps_lat: Float,
        @Query("gps_lng") gps_lng: Float
    ): Call<DefaultResponse>

    @GET("/api/mediconnect/getHospitalByEmail")
    fun getHospital(@Query("email") email: String): Call<RecipientResponse>


    @POST("hosrequest")
    fun postrequest(
        @Body requestBlood: RequestBlood
    ) : Call<DefaultResponse>





}

