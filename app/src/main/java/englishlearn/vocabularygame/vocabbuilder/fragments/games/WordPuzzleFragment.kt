package englishlearn.vocabularygame.vocabbuilder.fragments.games

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import englishlearn.vocabularygame.vocabbuilder.R
import java.util.*

class WordPuzzleFragment : Fragment() {

    private lateinit var wordTextView: TextView
    private lateinit var userInputEditText: EditText
    private lateinit var checkButton: Button
    private lateinit var scoreTextView: TextView

    private val words = listOf("happy", "sad")
    private val synonyms = listOf("joyful", "merry")
    private val antonyms = listOf("unhappy", "miserable")

    private var currentIndex = 0
    private lateinit var currentWord: String
    private var score = 0
    private var attempts = 3

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_word_puzzle, container, false)

        wordTextView = view.findViewById(R.id.wordTextView)
        userInputEditText = view.findViewById(R.id.userInputEditText)
        checkButton = view.findViewById(R.id.checkButton)
        scoreTextView = view.findViewById(R.id.scoreTextView)

        // Display the first word puzzle
        showWordPuzzle()

        checkButton.setOnClickListener {
            checkAnswer()
        }

        return view
    }

    private fun showWordPuzzle() {
        // Choose a random word from the list
        val randomIndex = Random().nextInt(words.size)
        currentIndex = randomIndex
        currentWord = words[currentIndex]

        // Shuffle the word's letters
        val shuffledLetters = currentWord.toCharArray().toMutableList().shuffled()

        // Set the word puzzle text
        wordTextView.text = shuffledLetters.joinToString("")

        // Reset attempts and update UI
        attempts = 3
        updateUI()
    }

    private fun checkAnswer() {
        val userInput = userInputEditText.text.toString().trim().toLowerCase()
        val answer = currentWord.toLowerCase()

        if (userInput == answer) {
            Toast.makeText(context, "Correct!", Toast.LENGTH_SHORT).show()
            score += 10
            showWordPuzzle() // Proceed to the next word puzzle
        } else {
            Toast.makeText(context, "Incorrect, try again!", Toast.LENGTH_SHORT).show()
            attempts--
            if (attempts <= 0) {
                showWordPuzzle() // Proceed to the next word puzzle
            }
        }
        updateUI()
    }

    private fun updateUI() {
        scoreTextView.text = "Score: $score\nAttempts left: $attempts"
        userInputEditText.setText("") // Clear the input field
    }
}
