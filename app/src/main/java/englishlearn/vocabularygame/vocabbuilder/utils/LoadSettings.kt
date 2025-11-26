package englishlearn.vocabularygame.vocabbuilder.utils

import android.content.Context
import android.content.Context.MODE_PRIVATE
import englishlearn.vocabularygame.vocabbuilder.R

object LoadSettings {

    fun loadTheme(context: Context) {
        //load saved values
        val sp =
            context.getSharedPreferences("SETTINGS", MODE_PRIVATE).getString("user_theme", "wb")

        when (sp.toString()) {
            "red" -> {
                context.setTheme(R.style.Theme_RED)
            }

            "yellow" -> {
                context.setTheme(R.style.Theme_YELLOW)
            }

            "green" -> {
                context.setTheme(R.style.Theme_GREEN)
            }

            "cyan" -> {
                context.setTheme(R.style.Theme_CYAN)
            }

            "purple" -> {
                context.setTheme(R.style.Theme_PURPLE)
            }

            "wb" -> {
                context.setTheme(R.style.Theme_WB)
            }

            "blue" -> {
                context.setTheme(R.style.Theme_Learnms)
            }


            else -> {
                context.setTheme(R.style.Theme_WB)
            }
        }
    }

    fun getFontSize(context: Context, category: String): Float {
        return context.getSharedPreferences("SETTINGS", MODE_PRIVATE)
            .getFloat(category, 0f)
    }

    fun getLocale(context: Context): String {
        return context.getSharedPreferences("SETTINGS", MODE_PRIVATE)
            .getString(Constants.LOCALE, "en").toString()
    }

    fun getGrammarFolderName(context: Context): String {
        return context.getSharedPreferences("SETTINGS", MODE_PRIVATE)
            .getString(Constants.LOCALE, "grammar").toString()
    }


}
