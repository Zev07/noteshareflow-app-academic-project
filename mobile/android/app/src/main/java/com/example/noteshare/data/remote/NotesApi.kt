package com.example.noteshare.data.remote

import com.example.noteshare.data.remote.dto.NoteRequestDto
import com.example.noteshare.data.remote.dto.NoteResponseDto
import com.example.noteshare.data.remote.dto.PageDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface NotesApi {

    @GET("notes")
    suspend fun list(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
        @Query("sort") sort: String = "updatedAt,desc"
    ): PageDto<NoteResponseDto>

    @POST("notes")
    suspend fun create(@Body body: NoteRequestDto): NoteResponseDto

    @DELETE("notes/{id}")
    suspend fun delete(@Path("id") id: Long)

    @GET("notes/trash")
    suspend fun trash(): List<NoteResponseDto>

    @POST("notes/{id}/restore")
    suspend fun restore(@Path("id") id: Long): NoteResponseDto

    @DELETE("notes/{id}/permanent")
    suspend fun deletePermanent(@Path("id") id: Long)

    @GET("notes/{id}")
    suspend fun getById(@Path("id") id: Long): NoteResponseDto

    @PUT("notes/{id}")
    suspend fun update(@Path("id") id: Long, @Body body: NoteRequestDto): NoteResponseDto

    @PATCH("notes/{id}")
    suspend fun patch(@Path("id") id: Long, @Body body: NoteRequestDto): NoteResponseDto

    @GET("notes/search")
    suspend fun search(
        @Query("query") query: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
        @Query("sort") sort: String = "updatedAt,desc"
    ): PageDto<NoteResponseDto>

    @POST("notes/{noteId}/categories/{categoryId}")
    suspend fun attachCategory(
        @Path("noteId") noteId: Long,
        @Path("categoryId") categoryId: Long
    )

    @DELETE("notes/{noteId}/categories/{categoryId}")
    suspend fun detachCategory(
        @Path("noteId") noteId: Long,
        @Path("categoryId") categoryId: Long
    )

    @POST("notes/sync")
    suspend fun syncNotes(@Body notes: List<NoteRequestDto>): List<NoteResponseDto>

    @GET("notes/public")
    suspend fun listPublic(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
        @Query("sort") sort: String = "createdAt,desc"
    ): PageDto<NoteResponseDto>
}
