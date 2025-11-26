package englishlearn.vocabularygame.vocabbuilder.fragments.games

import android.content.Context
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.ui.viewmodel.WordScrambleViewModel

class WordScrambleFragment : Fragment() {


    private val viewModel: WordScrambleViewModel by activityViewModels()
    private lateinit var adView: AdView


    private lateinit var textViewWord: TextView
    private lateinit var editTextAnswer: EditText
    private lateinit var buttonCheck: Button
    private lateinit var buttonHint: Button

    // game setup
    private lateinit var buttonStartGame: Button
    private var gameRunning = false


    private lateinit var textViewHintedResult: TextView // New TextView for displaying hinted result
    private lateinit var textViewTimer: TextView // TextView for displaying the timer

    private lateinit var originalWord: String // Store the original word separately
    private lateinit var shuffledWord: String // Store the shuffled word separately

    private var hintIndex = 0 // Track the index of the hinted letter
    private var hintedResult: String = "" // Store the hinted result


    // showansewr
    private lateinit var cardViewResults: CardView
    private lateinit var textViewTimeTaken: TextView


    private var wordSolvedCount = 0 // Track the number of words solved within a minute

    private var isAnswerCorrect = true
    private var wrongAnswersCount = 0
    private var correctAnswersCount = 0
    private var wrongAnswersList = mutableListOf<String>()
    private val wrongAnswerWords = mutableSetOf<String>()


    // Define colors for dots
    val greenColor = "#52b788"
    val purpleColor = "#c8b6ff"
    val redColor = "#ff5a5f"


    // Timer functionality
    private val TIMER_DURATION_MILLIS: Long = 60000 // 1 minute
    private var currentTimeMillis = TIMER_DURATION_MILLIS
    private var startTimeMillis: Long = 0
    private var endTimeMillis: Long = 0
    private lateinit var timer: CountDownTimer
    private var timerRunning = false


    // for scroe and attemptes
    private var score = 0
    private var attempts = 3
    private lateinit var scoreTextView: TextView
    private lateinit var attemptsTextView: TextView
    private var strikeCount = 0
    private var highestStrikeCount = 0

    // category data from argumetns
    private var selectedCategory: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_word_scramble, container, false)
        // Initialize the ViewModel using ViewModelProvider
//        val repository = Repository() // Initialize your repository
//        val viewModelFactory = WordScrambleViewModelFactory(repository)

        // Retrieve selectedCategory from arguments bundle
        selectedCategory = arguments?.getString("selectedCategory")

//        viewModel = ViewModelProvider(this, viewModelFactory).get(WordScrambleViewModel::class.java)

        // Fetch a limited number of words for the game
//        viewModel.fetchNextWords(20) // Fetch 20 words for example
        // Fetch words from the API
//        viewModel.fetchWords()
        // Initialize ViewModel
//        viewModel = ViewModelProvider(this).get(WordScrambleViewModel::class.java)



        // Call fetchWordsFromLocal when needed
//        context?.let { viewModel.fetchWordScrambleFromLocal(it) }
        context?.let { viewModel.fetchCategoriesFromLocal(it) }
        // Observe LiveData
        viewModel.categories.observe(viewLifecycleOwner, Observer { categories ->
            // Update UI with categories data
            Log.d("WordScrambleFragment", "Categories observed: $categories")
        })


//        viewModel.wordScramble.observe(viewLifecycleOwner, Observer { categories ->
//            // Update UI with categories data
//            Log.d("WordScrambleFragment", "Word observed: $categories")
//        })


        //observe errro
        viewModel.errorMessage.observe(viewLifecycleOwner, Observer { errorMessage ->
            // Update UI to show error message
            // For example, display a Toast, show an AlertDialog, or update a TextView
            // Here's an example of displaying a Toast
            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
        })
        // Observe network connectivity changes
//        observeNetworkConnectivity()

        // Load interstitial ad
        AdManager.loadInterstitialAd(requireContext(), getString(R.string.admob_interstitial)) {}


        textViewWord = view.findViewById(R.id.textViewWord)
        editTextAnswer = view.findViewById(R.id.editTextAnswer)


        // Button for game
        buttonStartGame = view.findViewById(R.id.buttonStartGame)
        buttonCheck = view.findViewById(R.id.buttonCheck)
        buttonHint = view.findViewById(R.id.buttonHint)


        textViewHintedResult =
            view.findViewById(R.id.textViewHintedResult) // Initialize the new TextView
        textViewTimer = view.findViewById(R.id.textViewTimer) // Initialize the timer TextView

        cardViewResults = view.findViewById(R.id.cardViewTimeTaken)
        textViewTimeTaken = view.findViewById(R.id.textViewTimeTaken)

        scoreTextView = view.findViewById(R.id.scoreTextView)
        attemptsTextView = view.findViewById(R.id.attemptsTextView)



        // Initialize AdView for banner ads
        adView = view.findViewById(R.id.adView)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)

        // start the game
        buttonStartGame.setOnClickListener {
            toggleGame()
        }

        // check answer
        buttonCheck.setOnClickListener {
            checkAnswer()
        }

        // hint
        buttonHint.setOnClickListener {
            textViewHintedResult.visibility = View.VISIBLE
            provideHint()

        }


//        toggleStatStop.setOnClickListener {
//            toggleGame()
//        }


        disableButtons()
        // Update UI with initial score and attempts
        updateScoreAndAttempts()

//        generateWord()
        // Start timer
//        startTimer() // automai cstarts when freagmetn stars
//        startGame()

        // start animation
        val animation = AnimationUtils.loadAnimation(context, R.anim.popup_anim)
        view?.startAnimation(animation)

        // Hide the main toolbar
//        MainActivity.appBarLayout.visibility = View.GONE

        // Hide the default action bar
        (requireActivity() as AppCompatActivity).supportActionBar?.hide()


        // Set the custom toolbar as the support action bar
//        val toolbar: Toolbar = view.findViewById(R.id.toolbar)
//        (requireActivity() as AppCompatActivity).setSupportActionBar(toolbar)

        return view
    }


    private fun generateWord(categoryName: String) {
        // Get the latest words from the ViewModel
        val categories = viewModel.categories.value

        // Check if the list of categories is not empty
        if (categories != null && categories.isNotEmpty()) {
            // Find the category with the specified name
            val category = categories.find { it.name == categoryName }

            // Check if the category is found
            if (category != null && category.words.isNotEmpty()) {
                // Get a random word from the category
                val randomIndex = (0 until category.words.size).random()
                val originalWord = category.words[randomIndex].word

                // Shuffle the characters of the original word
                val charArray = originalWord.toCharArray()
                charArray.shuffle()
                shuffledWord = String(charArray)

                // Set the shuffled word to the TextView
                textViewWord.text = shuffledWord

                // Store the original word for later use (e.g., for checking the answer)
                this.originalWord = originalWord

                // Reset hint index and hinted result
                hintIndex = 0
                hintedResult = ""
                textViewHintedResult.text = hintedResult // Clear the hinted result TextView
            } else {
                showMessage("No words found in the category: $categoryName")
            }
        } else {
            showMessage("No categories found")
        }
    }

    private fun checkAnswer() {
        val userAnswer = editTextAnswer.text.toString().trim() // Trim whitespace
        buttonHint.isEnabled = true

        if (userAnswer.equals(originalWord, ignoreCase = true)) {
            // Correct answer
            wordSolvedCount++ // Increment wordSolvedCount
            strikeCount++

            if (strikeCount > highestStrikeCount) {
                highestStrikeCount = strikeCount // Update highest strike count if needed
            }

            endTimeMillis = System.currentTimeMillis()

            // Show the correct answer and increment the score
            showMessage("Correct! The word is \"$originalWord\".")
            correctAnswersCount++
            score += 10 // Increment score by 10 for a correct answer

            // Reset UI and prepare for the next word
            editTextAnswer.setText("")
            editTextAnswer.setTextColor(Color.WHITE) // Reset text color
            isAnswerCorrect = true // Set flag to true for correct answer
            selectedCategory?.let { generateWord(it) }
        } else {
            // Incorrect answer
            if (!wrongAnswerWords.contains(originalWord)) {
                // Decrement the score by 5 points only if the wrong answer is provided for the first time
//                score = maxOf(0, score - 5) // Decrease score by 5 (or any other appropriate value)
                score -= 5
                showMessage("Incorrect. Try again! (Score -5)")
                wrongAnswerWords.add(originalWord) // Store the wrong answer
            } else {
                // Show message indicating that the answer is already attempted
                showMessage("Incorrect. Try again!")
            }


            val orangeColor = Color.parseColor(redColor)
            editTextAnswer.setTextColor(orangeColor)

//            editTextAnswer.setText(userAnswer) // Show the entered wrong answer
//            isAnswerCorrect = false // Set flag to false for incorrect answer

            // Decrease the attempts and handle game logic
            attempts--
            if (attempts == 0) {
                selectedCategory?.let { generateWord(it) }
                attempts = 3 // Reset attempts counter
                if (strikeCount > highestStrikeCount) {
                    highestStrikeCount = strikeCount // Update highest strike count
                }
                strikeCount = 0 // Reset the strike count
            }
        }

        // Update UI with score and attempts
        updateScoreAndAttempts()
    }

    private fun provideHint() {

        // Check if originalWord is initialized
        if (!::originalWord.isInitialized) {
            // originalWord is not initialized, show an error message or handle the scenario accordingly
            showMessage("Unable to provide hint. Please check your network connection.")
            return
        }

        if (hintIndex < originalWord.length) {
            // Decrease the score by 1 point for each hint
            score--

            val hintChar = originalWord[hintIndex]
            val hintIndexInShuffledWord = shuffledWord.indexOf(hintChar)
            if (hintIndexInShuffledWord != -1) {
                val hintStringBuilder = StringBuilder(shuffledWord)
                hintStringBuilder[hintIndexInShuffledWord] = hintChar
                shuffledWord = hintStringBuilder.toString()
                textViewWord.text = shuffledWord

                // Append the hinted letter to the hinted result
                hintedResult += hintChar
                textViewHintedResult.text =
                    hintedResult // Update the TextView with the hinted result

                hintIndex++
            } else {
                showMessage("No more hints available!")
            }
        } else {
            showMessage("No more hints available!")
            buttonHint.isEnabled = false
            // Change text color to gray when no more hints available
            buttonHint.setTextColor(Color.GRAY)
        }
    }

    // Timer functionality starts
    private fun initTimer() {

        timer = object : CountDownTimer(currentTimeMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                currentTimeMillis = millisUntilFinished
//                updateTimerDisplay()
            }

            override fun onFinish() {
                // Handle timeout here
//                showMessage("Time's up! Try the next Game.")
                stopGame()
                showResultCard()
            }
        }

        currentTimeMillis = TIMER_DURATION_MILLIS
        timerRunning = false
    }


    // timer functionality
    private fun startTimer() {
        // Initialize timer and start it
        if (!timerRunning) {
            timer = object : CountDownTimer(TIMER_DURATION_MILLIS, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    currentTimeMillis = millisUntilFinished
                    updateTimerDisplay() // Update the timer display in the UI
                }

                override fun onFinish() {
                    // Show result card when the timer finishes
                    stopGame()
                    showResultCard()
                }
            }.start()

            // Reset currentTimeMillis
            currentTimeMillis = TIMER_DURATION_MILLIS
            timerRunning = true // Set the timerRunning flag to true
        }
    }


    private fun stopTimer() {
        if (timerRunning) {
            timer.cancel()
            timerRunning = false
        }
    }

    private fun showTimeTaken(durationMillis: Long) {
        // Convert duration from milliseconds to seconds
        val seconds = durationMillis / 1000
        showMessage("Time taken: $seconds seconds")
    }

    private fun updateTimerDisplay() {
        val seconds = (currentTimeMillis / 1000).toInt()
        textViewTimer.text = seconds.toString()
    }


    // Timer functionaly fuction stop


    private fun showResultCard() {
        // Show the result card
        cardViewResults.visibility = View.VISIBLE

        // Set background color, rounded corners, and border
        cardViewResults.setCardBackgroundColor(Color.GRAY)
//        cardViewResults.radius = resources.getDimension(R.dimen.button_corner_radius)
        cardViewResults.setBackgroundResource(R.drawable.rounded_border_background)

        // Hide score and attempt TextViews
        attemptsTextView.visibility = View.GONE
        scoreTextView.visibility = View.GONE

        // Display counts of correct, wrong, and hinted answers
        displayCounts()
        // Disable buttons after timer finishes
        disableButtons()
        // Reset game state after result card is dismissed
        cardViewResults.setOnClickListener {
            // Hide the result card
//            cardViewResults.visibility = View.GONE
            // Reset the game state to default (like start game)
//            startGame()
            // Reset the game state to default (like start game)
//            startGame()
            // Clear the input field
//            editTextAnswer.text.clear()
        }

    }

//    private fun displayCounts() {
//        val wrongAnswersCount = getWrongAnswersCount()
//        textViewTimeTaken.text = "Correct: $correctAnswersCount\nWrong: $wrongAnswersCount"
//    }

    private fun displayCounts() {
        val wrongAnswersCount = getWrongAnswersCount()
        val displayText = "Correct: $correctAnswersCount\nWrong: $wrongAnswersCount\nCurrent Score: $score\nHighest Strike: $highestStrikeCount"
        textViewTimeTaken.text = displayText
    }




    private fun showMessage(message: String) {
        // Check if the fragment is attached to a context
        if (isAdded && activity != null) {
            // Display the message using Toast
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        } else {
            // Log a warning if the fragment is not attached
            Log.w("WordScrambleFragment", "Fragment not attached to a context")
        }
    }


    // start the timer
    private fun startGame() {
//        val connectivityManager =
//            requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
//        val networkCapabilities =
//            connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)

//        if (networkCapabilities == null || !networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
//            Toast.makeText(
//                requireContext(),
//                "No internet connection. Can't start the game.",
//                Toast.LENGTH_SHORT
//            ).show()
//            return
//        }
        // Initialize timer here
        initTimer()
        // Start the timer
        // Start timer
        startTimer()

        // Hide result card
        cardViewResults.visibility = View.GONE


        // Reset attempts, score to 0 (you can keep the highest strike count if you want it to persist across sessions)
        attempts = 3
        correctAnswersCount = 0
        wrongAnswersCount = 0
        score = 0
        highestStrikeCount = 0
        // Reset strike count only when starting a new game session
        strikeCount = 0
        // Reset the wrongAnswerWords set
        wrongAnswerWords.clear()


        scoreTextView.text = "Score: 0"
        // Start the color animation for the timer TextView
        gameRunning = true
        // Enable buttons
        enableButtons()
        // Generate the first word
        selectedCategory?.let { generateWord(it) }

        // Show the timer TextView
        textViewTimer.visibility = View.VISIBLE
        // Show the button to stop the game
        buttonStartGame.text = "Stop Game"
        // Enable the EditText
        editTextAnswer.isEnabled = true
        // Set the hint for entering the answer
        editTextAnswer.hint = "Enter your answer"
        editTextAnswer.setTextColor(Color.WHITE)

        // Show score and attempt TextViews
        attemptsTextView.visibility = View.VISIBLE
        scoreTextView.visibility = View.VISIBLE


    }

    private fun toggleGame() {
        if (gameRunning) {
            stopGame()
        } else {
            startGame()
        }
    }

    private fun stopGame() {
        // Stop all timers and reset the timer to 0
        stopTimer()
//        currentTimeMillis = TIMER_DURATION_MILLIS
//        updateTimerDisplay() // Update the timer display to show 0
        // Disable buttons
        disableButtons()
        // Clear the word displayed on the screen
        textViewWord.text = "WordTwist"
        gameRunning = false
        textViewTimer.visibility = View.GONE
        hintedResult = ""
        textViewHintedResult.text = hintedResult
        // Show the button to start the game
        buttonStartGame.text = "Start Game"
        // Disable the EditText
        editTextAnswer.isEnabled = false
        // Set the hint to press Start to begin
        editTextAnswer.hint = "Press Start to begin"

        // Reset attempts and score to 0
        // Reset attempts and score to 0
//        attemptsTextView.text = "Attempts left: $attempts"
//        scoreTextView.text = "Score: 0"
//        attempts = 3
//        correctAnswersCount = 0
//        score = 0
//        highestStrikeCount = 0

        // Update UI with default score and attempts
        updateScoreAndAttempts()

        // Hide score and attempt TextViews
        attemptsTextView.visibility = View.GONE
        scoreTextView.visibility = View.GONE
        // Clear the input field
        editTextAnswer.text.clear()
        // Show the final result card
        showResultCard()
        // Reset the timerRunning flag
        // Destroy the timer object
    }


    private fun getWrongAnswersCount(): Int {
        return wrongAnswerWords.size
    }

    // disable button
    private fun enableButtons() {
        buttonHint.isEnabled = true
        buttonCheck.isEnabled = true
        // Using predefined color
        buttonHint.setTextColor(Color.WHITE)
        buttonCheck.setTextColor(Color.WHITE)

    }

    private fun disableButtons() {
        buttonHint.isEnabled = false
        buttonCheck.isEnabled = false
    }


    // obserbe newtork
    private fun observeNetworkConnectivity() {
        val connectivityManager =
            requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                super.onAvailable(network)
                // Enable UI elements when network is available
                Handler(Looper.getMainLooper()).post {
//                    enableButtons()
//                    context?.let { viewModel.fetchWordsFromLocal(it) }
                    // Observe ViewModel data when network is available
                    viewModel.wordScramble.observe(viewLifecycleOwner, Observer { words ->
                        // Update game UI with words data
                        Log.d("WordScrambleFragment", "Words observed: $words ${words.categories.size}")
                    })
                }
            }

            override fun onLost(network: Network) {
                super.onLost(network)
                // Disable UI elements when network is lost
                disableButtons()
            }
        }

        // Register the network callback
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            connectivityManager.registerDefaultNetworkCallback(networkCallback)
        } else {
            // For older versions, handle connectivity changes differently
            // You can use other methods like `addOnNetworkActiveListener()` or `requestNetwork()`
        }
    }

    private fun updateScoreAndAttempts() {
        // Update score TextView
        scoreTextView.text = "Score: $score"

//        // Update attempts TextView
//        attemptsTextView.text = "Attempts left: $attempts"
        // Update attempts TextView with dots
//        val dotString = "* ".repeat(attempts.coerceAtLeast(0))
//        attemptsTextView.text = "Attempts left: $dotString"
        // Update attempts TextView with dots
//        val dotString = "• ".repeat(attempts.coerceAtLeast(0)) // Using the dot character and a space
//        attemptsTextView.text = dotString

        val dotString = "• ".repeat(attempts.coerceAtLeast(0)) // Repeat the dot character
        val spannableString = SpannableString(dotString)

// Define colors for the dots
//        val colors = intArrayOf(Color.GREEN, Color.YELLOW, Color.RED)

        val greenColorc = Color.parseColor(greenColor)
        val purpleColorc = Color.parseColor(purpleColor)
        val redColorc = Color.parseColor(redColor)

        val colors = intArrayOf(purpleColorc,greenColorc,redColorc)


// Apply colors to individual dots
        for (i in 0 until dotString.length step 2) { // Step 2 to account for the space after each dot
            val color = colors[i / 2 % colors.size]
            spannableString.setSpan(ForegroundColorSpan(color), i, i + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

// Set the SpannableString to the TextView
        attemptsTextView.text = spannableString

        // Set the text size of the dots
        attemptsTextView.textSize = 30f

        // Set the color of the dots
//        attemptsTextView.setTextColor(Color.WHITE)
//        attemptsTextView.paint.isFakeBoldText = true


        // Check if attempts are exhausted
        if (attempts == 0) {
            // Handle game over scenario
            handleGameOver()
        }
    }

    private fun handleGameOver() {
        // Disable UI elements or show a game over message
        disableButtons()
        editTextAnswer.isEnabled = false
        showMessage("Game Over! Your final score is $score")
    }


//    override fun onResume() {
//        super.onResume()
//        MainActivity.appBarLayout.visibility = View.VISIBLE
//    }

//    override fun onDestroyView() {
//        super.onDestroyView()
//        // Show the main toolbar when exiting the fragment
//        MainActivity.appBarLayout.visibility = View.VISIBLE
//        // Show the default action bar when exiting the fragment
//        (requireActivity() as AppCompatActivity).supportActionBar?.show()
//    }

    override fun onPause() {
        super.onPause()
        // Show interstitial ad when the fragment is stopped (i.e., when the user navigates away from the fragment)
        AdManager.showInterstitialAd(requireActivity()) {
        }
    }


}
