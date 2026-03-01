package com.example.apiempleados.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @GET("empleados")
    suspend fun getPersonas(): ApiResponse

    @POST("empleados")
    suspend fun createPersona(@Body persona: Persona): Persona

    @PUT("empleados/{id}")
    suspend fun updatePersona(@Path("id") id: Int, @Body persona: Persona): Persona

    @DELETE("empleados/{id}")
    suspend fun deletePersona(@Path("id") id: Int)

}