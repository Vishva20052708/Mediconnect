package com.example.medi_connect.API

import com.example.medi_connect.models.ItemRequest
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

const val BASE_URL="http://192.168.142.118:8080/api/mediconnect/getrequest/"

interface RequestApi {
    @GET("{donor_id}")
    fun showRequest(
        @Path("donor_id") donorId: Long
    ): Call<List<ItemRequest>>


    companion object{
        operator fun invoke() : RequestApi{
            return  Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(RequestApi::class.java)
        }




    }

}