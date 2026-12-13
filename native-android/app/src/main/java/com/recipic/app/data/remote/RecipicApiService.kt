package com.recipic.app.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Retrofit contract for the existing Express backend (`backend/src/routes/api.ts`).
 * All Gemini, YouTube, and Pixabay credentials stay strictly on the server.
 */
interface RecipicApiService {
    @GET("api/health")
    suspend fun getHealth(): HealthResponseDto

    @POST("api/food/recognize")
    suspend fun recognizeFood(
        @Body request: RecognizeFoodRequestDto,
    ): RecognizeFoodResponseDto

    @POST("api/recipe/generate")
    suspend fun generateRecipe(
        @Body request: GenerateRecipeRequestDto,
    ): GenerateRecipeEnvelopeDto

    @POST("api/chat")
    suspend fun sendChat(
        @Body request: ChatRequestDto,
    ): ChatResponseDto

    @GET("api/videos/search")
    suspend fun searchVideos(
        @Query("q") query: String? = null,
        @Query("dish") dish: String? = null,
        @Query("maxResults") maxResults: Int = 6,
        @Query("language") language: String = "en",
    ): VideoSearchResponseDto

    @GET("api/images/recipe")
    suspend fun searchRecipeImage(
        @Query("dish") dish: String,
        @Query("ingredients") ingredients: String? = null,
        @Query("category") category: String? = null,
        @Query("language") language: String = "en",
    ): RecipeImageSearchResponseDto

    @POST("api/reports/ai-content")
    suspend fun submitAiContentReport(
        @Body request: ReportAiContentRequestDto,
    ): ReportAiContentResponseDto
}
