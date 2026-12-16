
package com.example.mytugasakhir.network.service

import com.example.mytugasakhir.network.dto.ApiResponse
import com.example.mytugasakhir.network.dto.CategoryDto
import com.example.mytugasakhir.network.dto.CreateCategoryRequest
import com.example.mytugasakhir.network.dto.UpdateCategoryRequest
import com.example.mytugasakhir.network.dto.DeleteCategoryResponse

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CategoryApiService {

    // ============================================
    // TAMBAH KATEGORI
    // ============================================

    @POST("api/categories")
    suspend fun createCategory(
        @Header("Authorization") authorization: String,
        @Body request: CreateCategoryRequest
    ): Response<ApiResponse<CategoryDto>>

    // ============================================
    // DAFTAR, PENCARIAN, DAN FILTER KATEGORI
    // ============================================

    @GET("api/categories")
    suspend fun getCategories(
        @Header("Authorization") authorization: String,
        @Query("q") query: String? = null,
        @Query("type") type: String? = null
    ): Response<ApiResponse<List<CategoryDto>>>

    // ============================================
    // DETAIL KATEGORI
    // ============================================

    @GET("api/categories/{id}")
    suspend fun getCategoryById(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): Response<ApiResponse<CategoryDto>>

    // ============================================
    // EDIT KATEGORI
    // ============================================

    @PATCH("api/categories/{id}")
    suspend fun updateCategory(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body request: UpdateCategoryRequest
    ): Response<ApiResponse<CategoryDto>>

    // ============================================
    // HAPUS KATEGORI
    // ============================================

    @DELETE("api/categories/{id}")
    suspend fun deleteCategory(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): Response<ApiResponse<DeleteCategoryResponse>>
}
