package englishlearn.vocabularygame.vocabbuilder.data.remote

import englishlearn.vocabularygame.vocabbuilder.data.model.WordScramble
import retrofit2.http.GET

interface ApiService {
    @GET("words")
    suspend fun getWords(): List<WordScramble>
}
