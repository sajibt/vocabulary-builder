package englishlearn.vocabularygame.vocabbuilder.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.widget.Toast

fun shareCommand(context: Context, command: String) {
    val shareIntent = Intent()
    shareIntent.action = Intent.ACTION_SEND
    shareIntent.type = "text/plain"
    shareIntent.putExtra(Intent.EXTRA_TEXT, command)
    context.startActivity(Intent.createChooser(shareIntent, "Share Command"))
}

fun copyToClipboard(context: Context, text: String) {
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clipData = ClipData.newPlainText("Git Command", text)
    clipboardManager.setPrimaryClip(clipData)
}

fun speakText(context: Context, textToSpeak: String, tts: TextToSpeech?, speechRate: Float = 1.0f) {
    if (tts == null) {
        // TextToSpeech initialization failed
        Toast.makeText(context, "TextToSpeech initialization failed", Toast.LENGTH_SHORT).show()
        return
    }
    // Set the speech rate
    tts.setSpeechRate(speechRate)
    // Speak the text
    try {
        tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "")
    } catch (e: Exception) {
        // Handle any exceptions that may occur during speaking
        Toast.makeText(context, "Error occurred during speaking: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
