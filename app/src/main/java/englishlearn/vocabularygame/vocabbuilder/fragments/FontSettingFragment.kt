package englishlearn.vocabularygame.vocabbuilder.fragments

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import englishlearn.vocabularygame.vocabbuilder.MainActivity
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.databinding.FragmentFontSettingBinding
import englishlearn.vocabularygame.vocabbuilder.utils.Category
import englishlearn.vocabularygame.vocabbuilder.utils.Constants
import englishlearn.vocabularygame.vocabbuilder.utils.LoadSettings
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil

class FontSettingFragment : Fragment() {

    private var _binding: FragmentFontSettingBinding? = null
    private val binding get() = _binding!!

    private var titleSize: Float = Constants.FONT_SIZE_TITLE
    private var subTitleSize: Float = Constants.FONT_SIZE_SUB_TITLE
    private var descriptionSize: Float = Constants.FONT_SIZE_DESCRIPTION
    private var definitionSize: Float = Constants.FONT_SIZE_DEFINITION

    private var sliderTitleValue = 0f
    private var sliderSubTitleValue = 0f
    private var sliderDescriptionValue = 0f
    private var sliderCommandValue = 0f

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentFontSettingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initUI()
        handleInputs()
        handleButtons()

    }

    private fun initUI() {
        initFontSize()
        initAnimation()
    }

    private fun initAnimation() {
        binding.tvLessonTitle.animation =
            AnimationUtils.loadAnimation(requireContext(), R.anim.slide_down_anim)

        binding.layoutWordPreview.animation =
            AnimationUtils.loadAnimation(requireContext(), R.anim.alpha_anim)
    }

    private fun initFontSize() {
        //load font size from local
        sliderTitleValue = LoadSettings.getFontSize(requireContext(), Category.FS_TITLE)
        sliderSubTitleValue = LoadSettings.getFontSize(requireContext(), Category.FS_SUB_TITLE)
        sliderDescriptionValue = LoadSettings.getFontSize(requireContext(), Category.FS_DESCRIPTION)
        sliderCommandValue = LoadSettings.getFontSize(requireContext(), Category.FS_COMMAND)

        //update sliders
        binding.sliderTitle.value = sliderTitleValue
        binding.sliderSubTitle.value = sliderSubTitleValue
        binding.sliderDescription.value = sliderDescriptionValue
        binding.sliderCommand.value = sliderCommandValue

        //update UI font
        titleSize = Constants.FONT_SIZE_TITLE + sliderTitleValue
        binding.tvWordName.setTextSize(TypedValue.COMPLEX_UNIT_SP, titleSize)

        // sub title : example
        subTitleSize = Constants.FONT_SIZE_SUB_TITLE + sliderSubTitleValue
        binding.textExample.setTextSize(TypedValue.COMPLEX_UNIT_SP, subTitleSize)

        descriptionSize = Constants.FONT_SIZE_DESCRIPTION + sliderDescriptionValue
        binding.tvWordDescription.setTextSize(TypedValue.COMPLEX_UNIT_SP, descriptionSize)
        binding.tvWordExample.setTextSize(TypedValue.COMPLEX_UNIT_SP, descriptionSize)

        // definition or main block merceury  effect
        definitionSize = Constants.FONT_SIZE_DEFINITION + sliderCommandValue
        // changed git commands to definitions
        binding.definition.setTextSize(TypedValue.COMPLEX_UNIT_SP, definitionSize)

    }

    private fun handleButtons() {
        binding.btnReset.setOnClickListener {
            binding.apply {
                sliderTitle.value = 0f
                sliderSubTitle.value = 0f
                sliderDescription.value = 0f
                sliderCommand.value = 0f
            }
        }

        binding.tvLessonTitle.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnSave.setOnClickListener {
            val sharedPreferences =
                requireContext().getSharedPreferences("SETTINGS", MODE_PRIVATE)
            val editor = sharedPreferences.edit()
            editor.apply {
                putFloat(Category.FS_TITLE, binding.sliderTitle.value)
                putFloat(Category.FS_SUB_TITLE, binding.sliderSubTitle.value)
                putFloat(Category.FS_DESCRIPTION, binding.sliderDescription.value)
                putFloat(Category.FS_COMMAND, binding.sliderCommand.value)
            }.apply()

            Toast.makeText(requireContext(), "Font Setting Saved!", Toast.LENGTH_SHORT).show()
//            findNavController().popBackStack()
            findNavController().navigateUp()
            vibrateDevice()

        }
    }

    private fun handleInputs() {
        //title
        binding.sliderTitle.addOnChangeListener { _, value, _ ->
            titleSize = Constants.FONT_SIZE_TITLE + value
            binding.tvWordName.setTextSize(TypedValue.COMPLEX_UNIT_SP, titleSize)
            vibrateDevice()
        }

        // sub title
        binding.sliderSubTitle.addOnChangeListener { _, value, _ ->
            subTitleSize = Constants.FONT_SIZE_SUB_TITLE + value
            binding.textExample.setTextSize(TypedValue.COMPLEX_UNIT_SP, subTitleSize)
            vibrateDevice()
        }

        //description
        binding.sliderDescription.addOnChangeListener { _, value, _ ->
//            subTitleSize = Constants.FONT_SIZE_SUB_TITLE + value
            descriptionSize = Constants.FONT_SIZE_DESCRIPTION + value
            binding.tvWordDescription.setTextSize(TypedValue.COMPLEX_UNIT_SP, descriptionSize)
            binding.tvWordExample.setTextSize(TypedValue.COMPLEX_UNIT_SP, descriptionSize)
            vibrateDevice()
        }

        // definition
        binding.sliderCommand.addOnChangeListener { _, value, _ ->
            definitionSize= Constants.FONT_SIZE_DEFINITION + value
            binding.definition.setTextSize(TypedValue.COMPLEX_UNIT_SP, definitionSize)
            vibrateDevice()
        }
    }

    private fun vibrateDevice() {
        // Vibrate the device
        context?.let { it1 -> VibrationUtil.vibrate(it1, 50) }
    }

    override fun onResume() {
        super.onResume()
        MainActivity.appBarLayout.visibility = View.GONE
    }

    override fun onDestroy() {
        super.onDestroy()
        MainActivity.appBarLayout.visibility = View.VISIBLE
        _binding = null
    }


}
