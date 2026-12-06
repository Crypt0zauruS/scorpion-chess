package ca.cgodin.p56.scorpion.data.probleme

import retrofit2.http.GET

// Ces deux classes reprennent seulement les champs du JSON de Lichess dont l'appli a besoin.
// Gson remplit chaque propriété qui porte le même nom qu'un champ du JSON, et ignore le reste.
// Exemple de réponse (raccourci) :
// {"puzzle":{"id":"xSeW5","rating":1778,"solution":["f1f4","e4c2"],"fen":"r3r1k1/... w - - 0 1"}}
// On met des types nullables (?) : si Lichess oublie un champ, on aura null au lieu d'un plantage.
data class ReponseLichess(
    val puzzle: PuzzleLichess?,
)

data class PuzzleLichess(
    val id: String?,
    val fen: String?,
    val solution: List<String>?,
    val rating: Int,
)

// Le service Retrofit : une fonction par adresse qu'on veut appeler.
// suspend : l'appel réseau se fait dans une coroutine, il ne bloque pas l'écran.
interface LichessApi {
    @GET("api/puzzle/daily")
    suspend fun problemeDuJour(): ReponseLichess
}
