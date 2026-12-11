package ca.cgodin.p56.scorpion.data.scorpion

import ca.cgodin.p56.scorpion.data.joueurs.Role
import com.google.gson.annotations.SerializedName
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.HttpException
import retrofit2.http.Body
import retrofit2.http.POST
import java.io.IOException

// Le JSON qu'on envoie à OpenRouter et celui qu'il renvoie, au format "chat" des IA.
// On envoie une liste de messages : un message "system" (les consignes) et un message "user" (la situation).
data class MessageChat(val role: String, val content: String)

data class RequeteChat(
    val model: String,
    val messages: List<MessageChat>,
    // Dans le JSON le champ s'appelle max_tokens : @SerializedName fait le lien avec notre nom Kotlin,
    // comme dans la classe Autobus de l'exemple STM du prof.
    @SerializedName("max_tokens") val maxTokens: Int,
    val temperature: Double,
)

data class ReponseChat(val choices: List<ChoixChat>?)

data class ChoixChat(val message: MessageChat?)

// Le service Retrofit. Cette fois c'est un POST : comme @GET, mais on envoie des données
// dans le corps de la requête (@Body). Gson transforme l'objet RequeteChat en JSON.
interface OpenRouterApi {
    @POST("chat/completions")
    suspend fun completer(@Body requete: RequeteChat): ReponseChat
}

// La clé OpenRouter part dans l'en-tête de chaque requête. C'est la recette de StmInterceptor
// dans l'exemple STM du prof : l'intercepteur attrape la requête, lui ajoute l'en-tête, puis la laisse partir.
class OpenRouterInterceptor(private val cle: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val requeteAvecCle = chain.request().newBuilder()
            .header("Authorization", "Bearer $cle")
            .build()
        return chain.proceed(requeteAvecCle)
    }
}

// Le Scorpion branché sur une IA. Si internet ne répond pas, si la clé est refusée ou si la réponse
// est vide, on demande la phrase à la version hors ligne : le jeu continue toujours.
class OpenRouterChambreur(
    private val openRouterApi: OpenRouterApi,
    private val modele: String,
    private val secours: Chambreur,
) : Chambreur {

    override suspend fun vanne(contexte: ContexteVanne): String {
        return try {
            val requete = RequeteChat(
                model = modele,
                messages = listOf(
                    MessageChat("system", consignes(contexte.role)),
                    MessageChat("user", situation(contexte)),
                ),
                maxTokens = 80,
                temperature = 0.9,
            )
            val reponse = openRouterApi.completer(requete)
            // La phrase est dans le premier choix de la réponse, s'il y en a un.
            val choix = reponse.choices
            val texte = if (choix != null && choix.isNotEmpty()) choix[0].message?.content?.trim() else null
            if (texte != null && texte.isNotBlank()) texte else secours.vanne(contexte)
        } catch (e: IOException) {
            secours.vanne(contexte)
        } catch (e: HttpException) {
            secours.vanne(contexte)
        }
    }

    // Le rôle de l'IA, et le ton à prendre selon le rôle du joueur.
    private fun consignes(role: Role): String {
        val ton = when (role) {
            Role.APPRENTI -> "Le joueur débute : taquine-le gentiment et encourage-le."
            Role.JOUEUR -> "Le joueur a un niveau moyen : moque-toi de lui avec humour."
            Role.MAITRE -> "Le joueur se dit Maître : sois sans pitié, mais reste drôle et poli."
        }
        return "Tu es le Scorpion, le commentateur moqueur d'une application d'échecs faite par des étudiants. " +
            "Tu réponds en français, en une seule phrase de moins de 25 mots, avec humour, " +
            "sans grossièreté ni méchanceté. $ton"
    }

    // Ce qui vient de se passer, raconté en une ou deux phrases.
    private fun situation(contexte: ContexteVanne): String {
        val evenement = when (contexte.evenement) {
            Evenement.MAT -> "C'est échec et mat, il a gagné."
            Evenement.ECHEC -> "Il met le roi adverse en échec."
            Evenement.PRISE -> "Il vient de prendre une pièce."
            Evenement.COUP -> ""
        }
        val materiel = when {
            contexte.avantage > 0 -> "Il a ${contexte.avantage} pions d'avance."
            contexte.avantage < 0 -> "Il a ${-contexte.avantage} pions de retard."
            else -> "Le matériel est égal."
        }
        return "${contexte.nom} vient de jouer ${contexte.description}. $evenement $materiel Commente ce coup."
    }
}
