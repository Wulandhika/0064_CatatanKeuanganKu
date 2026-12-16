
package com.example.mytugasakhir.repository

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.RetrofitClient

import com.example.mytugasakhir.network.dto.CategoryDto
import com.example.mytugasakhir.network.dto.CreateCategoryRequest
import com.example.mytugasakhir.network.dto.UpdateCategoryRequest
import com.example.mytugasakhir.network.dto.DeleteCategoryResponse

import com.example.mytugasakhir.network.service.CategoryApiService
import com.example.mytugasakhir.session.SessionApiManager

class CategoryRepository(

    private val sessionApiManager: SessionApiManager,

    private val categoryApiService: CategoryApiService =
        RetrofitClient.categoryApiService

) {

    // ============================================
    // TAMBAH KATEGORI
    // ============================================

    suspend fun createCategory(
        name: String,
        type: String
    ): ApiResult<CategoryDto> {

        return sessionApiManager.authenticatedCall {

                authorization ->

            categoryApiService.createCategory(

                authorization = authorization,

                request = CreateCategoryRequest(
                    name = name.trim(),
                    type = type.trim().lowercase()
                )
            )
        }
    }

    // ============================================
    // DAFTAR, PENCARIAN, DAN FILTER KATEGORI
    // ============================================

    suspend fun getCategories(
        query: String? = null,
        type: String? = null
    ): ApiResult<List<CategoryDto>> {

        return sessionApiManager.authenticatedCall {

                authorization ->

            categoryApiService.getCategories(

                authorization = authorization,

                query = query
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() },

                type = type
                    ?.trim()
                    ?.lowercase()
                    ?.takeIf { it.isNotEmpty() }
            )
        }
    }

    // ============================================
    // DETAIL KATEGORI
    // ============================================

    suspend fun getCategoryById(
        id: Long
    ): ApiResult<CategoryDto> {

        if (id <= 0L) {
            return invalidCategoryId()
        }

        return sessionApiManager.authenticatedCall {

                authorization ->

            categoryApiService.getCategoryById(

                authorization = authorization,

                id = id.toString()
            )
        }
    }

    // ============================================
    // EDIT KATEGORI
    // ============================================

    suspend fun updateCategory(
        id: Long,
        name: String? = null,
        type: String? = null
    ): ApiResult<CategoryDto> {

        if (id <= 0L) {
            return invalidCategoryId()
        }

        if (name == null && type == null) {

            return ApiResult.Error(
                message = "Tidak ada perubahan kategori.",
                code = "EMPTY_UPDATE"
            )
        }

        return sessionApiManager.authenticatedCall {

                authorization ->

            categoryApiService.updateCategory(

                authorization = authorization,

                id = id.toString(),

                request = UpdateCategoryRequest(
                    name = name?.trim(),
                    type = type?.trim()?.lowercase()
                )
            )
        }
    }

    // ============================================
    // HAPUS KATEGORI
    // ============================================

    suspend fun deleteCategory(
        id: Long
    ): ApiResult<DeleteCategoryResponse> {

        if (id <= 0L) {
            return invalidCategoryId()
        }

        return sessionApiManager.authenticatedCall {

                authorization ->

            categoryApiService.deleteCategory(

                authorization = authorization,

                id = id.toString()
            )
        }
    }

    // ============================================
    // VALIDASI ID KATEGORI
    // ============================================

    private fun invalidCategoryId(): ApiResult.Error {

        return ApiResult.Error(
            message = "ID kategori tidak valid.",
            code = "INVALID_CATEGORY_ID"
        )
    }
}
