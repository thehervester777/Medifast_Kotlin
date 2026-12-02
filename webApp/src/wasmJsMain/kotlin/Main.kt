import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.medget.MedgetApp
import com.medget.data.AppConfig
import kotlinx.browser.document
import kotlinx.browser.window

@JsFun("(s) => decodeURIComponent(s)")
private external fun decodeUri(s: String): String

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    // Open the page as  index.html?api=http://localhost:3000/api/v1/  to use a live server (such as the
    // MediFast admin panel's API). Without it the browser build runs on the offline demo backend.
    val api = Regex("[?&]api=([^&]+)").find(window.location.search)?.groupValues?.get(1)?.let { decodeUri(it).trim() }
    if (!api.isNullOrEmpty()) AppConfig.API_BASE_URL = if (api.endsWith("/")) api else "$api/"
    ComposeViewport(document.body!!) { MedgetApp() }
}
