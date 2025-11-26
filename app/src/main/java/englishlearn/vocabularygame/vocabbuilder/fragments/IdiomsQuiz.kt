package englishlearn.vocabularygame.vocabbuilder.fragments


import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import android.widget.RadioButton
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import englishlearn.vocabularygame.vocabbuilder.MainActivity
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.databinding.FragmentQuizBinding
import englishlearn.vocabularygame.vocabbuilder.models.quiz.GrammarQuiz
import englishlearn.vocabularygame.vocabbuilder.models.quiz.Quiz
import englishlearn.vocabularygame.vocabbuilder.utils.Constants
import englishlearn.vocabularygame.vocabbuilder.utils.LoadData.getIdiomsQuizData
import englishlearn.vocabularygame.vocabbuilder.utils.LoadSettings
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil

class IdiomsQuiz : Fragment() {

    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!

    private lateinit var quizList: GrammarQuiz
    private var currentQuestionNumber: Int = 0

    private var correctAnswers: Int = 0
    private var incorrectAnswers: Int = 0


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Load settings
        LoadSettings.loadTheme(requireContext())

        // Inflate the layout for this fragment
        _binding = FragmentQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        // Get quiz data and initialize UI
//        quizList = getGrammarQuizData(requireContext(), "en") ?: GrammarQuiz(emptyList())
//
//        // Shuffle the list of questions
//        val shuffledQuestions = quizList.quiz.shuffled()

        // Get quiz data and initialize UI
        val allQuizList = getIdiomsQuizData(requireContext(), "quiz") ?: GrammarQuiz(emptyList())
        // Log the size of allQuizList
        Log.d("IdiomsQuiz", "Size of allQuizList: ${allQuizList.quiz.size}")

        // Shuffle the list of questions
        val shuffledQuestions = allQuizList.quiz.shuffled()

        // Select a subset of questions to display, limited to the first 10 questions
        val questionsToDisplay = shuffledQuestions.take(10)
        quizList = GrammarQuiz(questionsToDisplay)

        // Add automatic IDs to questions
        addQuestionsWithAutomaticIds(quizList.quiz)
        addProgressIndicators(quizList.quiz.size)

        // Log the loaded quiz data to confirm IDs
//        quizList.quiz.forEachIndexed { index, quiz ->
//            Log.d("IdiomsQuiz", "Question ${index + 1} ID: ${quiz.id}, Question: ${quiz.question}")
//        }



        if (currentQuestionNumber == 0) updateUI()
        initUI()
        handleButtons()
        handleInput()


        // admob code

        // Load interstitial ad
        AdManager.loadInterstitialAd(requireContext(), getString(R.string.admob_interstitial)) {
        }


    }

    // add id to each quiz items
    private fun addQuestionsWithAutomaticIds(questions: List<Quiz>) {
        questions.forEachIndexed { index, quiz ->
            quiz.id = index + 1
        }
    }

    private fun addProgressIndicators(numQuestions: Int) {
        val progressLayout = binding.layoutProgressIndicator
        val context = requireContext()
        val dotSize = 36 // Adjust dot size directly
        val marginEnd = 24 // Adjust margin directly

        // Create a list to hold references to the progress indicators
        val progressIndicators = mutableListOf<View>()

        for (i in 0 until numQuestions) {
            val progressItem = View(context)
            val layoutParams = LinearLayout.LayoutParams(dotSize, dotSize)
            layoutParams.setMargins(0, 0, marginEnd, 0) // Adjust margins as needed
            progressItem.layoutParams = layoutParams
            progressItem.setBackgroundResource(R.drawable.circle_dot)
            progressLayout.addView(progressItem)
            progressIndicators.add(progressItem)
        }

        // Update alpha values based on currentQuestionNumber
        updateProgressIndicatorsAlpha()
    }


    private fun updateProgressIndicatorsAlpha() {
        val progressLayout = binding.layoutProgressIndicator
        val currentQuestionIndex = currentQuestionNumber + 1
        val magnetAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.mix_anim)

        for (index in 0 until progressLayout.childCount) {
            val progressItem = progressLayout.getChildAt(index)
            if (index < currentQuestionIndex) {
                if (progressItem.alpha != 1.0f) {
                    progressItem.startAnimation(magnetAnimation)
                    progressItem.alpha = 1.0f
                }
            } else {
                if (progressItem.alpha != 0.2f) {
                    progressItem.alpha = 0.2f
                }
            }
        }
    }

    private fun initUI() {
        initAnimation()
    }

    private fun initAnimation() {
        binding.textQuiz.animation =
            AnimationUtils.loadAnimation(requireContext(), R.anim.slide_down_anim)
        binding.tvQuestionNumber.animation =
            AnimationUtils.loadAnimation(requireContext(), R.anim.slide_down_anim)
    }

    private fun handleButtons() {
        binding.textQuiz.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnCheckAnswer.setOnClickListener {
            VibrationUtil.vibrate(requireContext(), 50)
            when (binding.btnCheckAnswer.text) {
                getString(R.string.check_answer) -> {
                    checkAnswer()
                }
                getString(R.string.next_question) -> {
                    currentQuestionNumber++
                    updateUI()
                }
                getString(R.string.finish) -> {
                    // All questions have been answered, show ads
                    AdManager.showInterstitialAd(requireActivity()) {
                        // Ad dismissed callback
//                        findNavController().popBackStack(R.id.mainFragment, false)
                    }

                    saveResult()
                    findNavController().popBackStack()
                }
            }
        }
    }


    // save reustl for quiz fragment
    private fun saveResult() {
        val sharedPreferences =
            requireContext().getSharedPreferences("SETTINGS", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.apply {
            putInt(Constants.IDIOMS_CORRECT_ANSWERS, correctAnswers)
            putInt(Constants.IDIOMS_INCORRECT_ANSWERS, incorrectAnswers)
        }.apply()
    }

    private fun handleInput() {
        binding.rgQuizChoice.setOnCheckedChangeListener { _, _ ->
            binding.btnCheckAnswer.isEnabled = binding.btnCheckAnswer.text == getString(R.string.check_answer)
        }

        // Add OnClickListener to each RadioButton individually
        binding.rbChoice1.setOnClickListener { animateRadioButton(binding.rbChoice1)

//            VibrationUtil.vibrate(requireContext(), 50)
        }
        binding.rbChoice2.setOnClickListener { animateRadioButton(binding.rbChoice2)

//            VibrationUtil.vibrate(requireContext(), 50)
        }
        binding.rbChoice3.setOnClickListener { animateRadioButton(binding.rbChoice3)
//            VibrationUtil.vibrate(requireContext(), 50)
        }
        binding.rbChoice4.setOnClickListener { animateRadioButton(binding.rbChoice4)

//            VibrationUtil.vibrate(requireContext(), 50)
        }

    }

    private fun animateRadioButton(radioButton: RadioButton) {
        val scaleUpAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.mix_anim)
        radioButton.startAnimation(scaleUpAnimation)
    }

    private fun checkAnswer() {
        val radioButtonId = binding.rgQuizChoice.checkedRadioButtonId
        val userAnswer =
            binding.rgQuizChoice.findViewById<RadioButton>(radioButtonId)
        val correctAnswer = quizList.quiz[currentQuestionNumber].correctAnswer

        // Check answer and show result
        if (userAnswer?.text.toString() == quizList.quiz[currentQuestionNumber].choices[correctAnswer]) {
            // Correct user answer
            userAnswer?.setBackgroundResource(R.drawable.radio_correct_choice_bg)
            correctAnswers++
        } else {
            // Incorrect user answer
            userAnswer?.setBackgroundResource(R.drawable.box_stroke_round_red)
            incorrectAnswers++

            // Highlight correct answer
            when (correctAnswer) {
                "A" -> binding.rbChoice1.setBackgroundResource(R.drawable.radio_correct_choice_bg)
                "B" -> binding.rbChoice2.setBackgroundResource(R.drawable.radio_correct_choice_bg)
                "C" -> binding.rbChoice3.setBackgroundResource(R.drawable.radio_correct_choice_bg)
                "D" -> binding.rbChoice4.setBackgroundResource(R.drawable.radio_correct_choice_bg)
            }
        }

        // Update UI
        updateRadioButtonClick(isClickable = false)
        updateButtonText()
    }


    private fun getCorrectAnswerRadioButton(): RadioButton? {
        val radioGroup = binding.rgQuizChoice
        for (i in 0 until radioGroup.childCount) {
            val id = radioGroup.getChildAt(i).id
            val correctAnswerRadioButton = binding.rgQuizChoice.findViewById<RadioButton>(id)
            if (correctAnswerRadioButton.text == quizList.quiz[currentQuestionNumber].correctAnswer) {
                return correctAnswerRadioButton
            }
        }
        return null
    }

    private fun updateButtonText() {
        binding.btnCheckAnswer.text = if (currentQuestionNumber < quizList.quiz.size - 1) {
            getString(R.string.next_question)
        } else {
            getString(R.string.finish)
        }
    }

    private fun updateRadioButtonClick(isClickable: Boolean) {
        val radioGroup = binding.rgQuizChoice
        for (i in 0 until radioGroup.childCount) {
            radioGroup.getChildAt(i).isClickable = isClickable
        }
    }


    private fun updateUI() {
        setDefaultUI()

        // Set question and its choices
        val currentQuiz = quizList.quiz[currentQuestionNumber]
        binding.tvQuestionTitle.text = currentQuiz.question
        currentQuiz.choices.forEach { (key, value) ->
            when (key) {
                "A" -> binding.rbChoice1.text = value
                "B" -> binding.rbChoice2.text = value
                "C" -> binding.rbChoice3.text = value
                "D" -> binding.rbChoice4.text = value
            }
        }




        // Update progress indicators
        updateProgressIndicatorsAlpha()


        // Show current/total questions
        val totalQuestions = quizList.quiz.size
        val currentQuestionIndex = currentQuestionNumber + 1
        binding.tvQuestionNumber.text = getString(
            R.string.remaining_questions,
            currentQuestionIndex,
            totalQuestions
        )



    }


    private fun setDefaultUI() {
        setDefaultRadioButtons()
        binding.btnCheckAnswer.text = getString(R.string.check_answer)
        binding.btnCheckAnswer.isEnabled = false
    }

    private fun setDefaultRadioButtons() {
        binding.rgQuizChoice.clearCheck()
        for (i in 0 until binding.rgQuizChoice.childCount) {
            val radioButton = binding.rgQuizChoice.getChildAt(i) as? RadioButton
            radioButton?.setBackgroundResource(R.drawable.radio_bg_selector)
        }
        updateRadioButtonClick(isClickable = true)
    }

    override fun onResume() {
        super.onResume()
        MainActivity.appBarLayout.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        MainActivity.appBarLayout.visibility = View.VISIBLE
        _binding = null
    }
}
