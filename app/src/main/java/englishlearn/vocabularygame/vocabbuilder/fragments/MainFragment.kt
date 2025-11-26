package englishlearn.vocabularygame.vocabbuilder.fragments

import android.animation.ObjectAnimator
import android.content.Context.MODE_PRIVATE
import android.content.res.ColorStateList
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.adapters.ViewPagerAdapter
import englishlearn.vocabularygame.vocabbuilder.databinding.FragmentMainBinding
import englishlearn.vocabularygame.vocabbuilder.utils.LoadSettings
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainFragment : Fragment() {

    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        //load settings
        LoadSettings.loadTheme(requireContext())

        // Inflate the layout for this fragment
        _binding = FragmentMainBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val viewPagerAdapter = ViewPagerAdapter(childFragmentManager, lifecycle)
        binding.viewPager.adapter = viewPagerAdapter


// Initialize TabLayoutMediator

// Initialize TabLayoutMediator
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            val customTabView = LayoutInflater.from(requireContext()).inflate(R.layout.custom_tab_layout, null)
            val tabIcon = customTabView.findViewById<ImageView>(R.id.tabIcon)
            val tabText = customTabView.findViewById<TextView>(R.id.tabText)

            // Set icon and text for each tab
            when (position) {
                0 -> {
                    tabIcon.setImageResource(R.drawable.read)
                    tabText.text = "LEARN"
                }
//                1 -> {
//                    tabIcon.setImageResource(R.drawable.dic_ms)
//                    tabText.text = "WORDHUB"
//                }
                1 -> {
                    tabIcon.setImageResource(R.drawable.quiz_ms)
                    tabText.text = "WORDPAIR"
                }

                2 -> {
                    tabIcon.setImageResource(R.drawable.ic_flashcard)
                    tabText.text = "FC"
                }

                3 -> {
                    tabIcon.setImageResource(R.drawable.wordtwist)
                    tabText.text = "WORDWIST"
                }
            }

            // Set width and height for the icon
            val layoutParams = tabIcon.layoutParams
            layoutParams.width = resources.getDimensionPixelSize(R.dimen.tab_icon_size)
            layoutParams.height = resources.getDimensionPixelSize(R.dimen.tab_icon_size)
            tabIcon.layoutParams = layoutParams
            // Define padding in pixels
            val padding = resources.getDimensionPixelSize(R.dimen.tab_pad)

// Set padding for the ImageView
            tabIcon.setPadding(padding, padding, padding, padding)

// Get theme attributes programmatically
            val typedValue = TypedValue()
            context?.theme?.resolveAttribute(com.google.android.material.R.attr.colorSecondary, typedValue, true)
            val tabIconTint = typedValue.data
// Set text color
            val unTxt = ContextCompat.getColor(requireContext(), R.color.colorgray2)
            tabIcon.imageTintList = ColorStateList.valueOf(unTxt)
            // Get the colorSecondary attribute from the current theme
//            context?.theme?.resolveAttribute(com.google.android.material.R.attr.colorOnSecondary, typedValue, true)
//            val colorSecondary = typedValue.data
// Set the text color for tabText
            tabText.setTextColor(tabIconTint)


            // Set constraints to center the icon and text horizontally
            val params = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.WRAP_CONTENT, ConstraintLayout.LayoutParams.WRAP_CONTENT)
            params.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
            params.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
            params.topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            params.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
            customTabView.layoutParams = params

            tab.customView = customTabView


            // Define the animation
//            val animation = TranslateAnimation(
//                0f, // fromXDelta: No change in X position
//                0f, // toXDelta: No change in X position
//                -tabText.height.toFloat(), // fromYDelta: Move from top of the view
//                0f // toYDelta: Move to original Y position
//            )
//
//// Set animation duration and fillAfter property
//            animation.duration = 500 // Adjust the duration as needed
//            animation.fillAfter = true
//
//// Apply the animation to the text view
//            tabText.startAnimation(animation)


//            // Set icon and text visibility based on tab selection
//            if (position == 0) {
//                // Show text and hide icon for the initially selected tab
//                tabIcon.visibility = View.GONE
//                tabText.visibility = View.VISIBLE
//            } else {
//                // Show icon and hide text for non-selected tabs
//                tabIcon.visibility = View.VISIBLE
//                tabText.visibility = View.GONE
//            }

            // Set initial visibility
            tabIcon.visibility = if (position == 0) View.GONE else View.VISIBLE
            tabText.visibility = if (position == 0) View.VISIBLE else View.GONE

            // Add OnClickListener to each tab
            tab.view.setOnClickListener {
                // Use VibrationUtil to vibrate the device for 50 milliseconds
                context?.let { it1 -> VibrationUtil.vibrate(it1, 50) }

                // Optionally, perform other actions when the tab is clicked
                // For example, switch to the corresponding fragment
                binding.viewPager.setCurrentItem(position, true)
            }



        }.attach()

        // Add an OnTabSelectedListener to the TabLayout
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.customView?.let { customTabView ->
                    val tabIcon = customTabView.findViewById<ImageView>(R.id.tabIcon)
                    val tabText = customTabView.findViewById<TextView>(R.id.tabText)

                    // Hide icon and show text for selected tab
                    tabIcon.visibility = View.GONE
                    tabText.visibility = View.VISIBLE

                    // Define the animation
//                    val animation = TranslateAnimation(
//                        0f, // fromXDelta: No change in X position
//                        0f, // toXDelta: No change in X position
//                        -tabText.height.toFloat(), // fromYDelta: Move from top of the view
//                        0f // toYDelta: Move to original Y position
//                    )
// Define the animation
                    val bounceAnimation = ObjectAnimator.ofFloat(tabText, "translationY", -200f, 0f).apply {
                        duration = 444
                        interpolator = OvershootInterpolator() // Use OvershootInterpolator for a bounce effect
                    }

// Start the animation
                    bounceAnimation.start()

                    // Set animation duration and fillAfter property
//                    animation.duration = 300 // Adjust the duration as needed
//                    animation.fillAfter = true

                    // Apply the animation to the text view
//                    tabText.startAnimation(animation)

                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
                tab?.customView?.let { customTabView ->
                    val tabIcon = customTabView.findViewById<ImageView>(R.id.tabIcon)
                    val tabText = customTabView.findViewById<TextView>(R.id.tabText)

                    // Show icon and hide text for unselected tab
                    tabIcon.visibility = View.VISIBLE
                    tabText.visibility = View.GONE
                }
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
                // Not needed
            }
        })





            binding.btnChangeTheme.setOnClickListener {
            changeUserTheme()
            // Use VibrationUtil to vibrate the device for 50 milliseconds
            context?.let { it1 -> VibrationUtil.vibrate(it1, 50) }
            restartApp()
        }






    }

    private fun restartApp() {
        val intent = requireActivity().intent
        requireActivity().let {
            it.finish()
            it.startActivity(intent)
        }

    }

    private fun changeUserTheme() {
        val themes = listOf("yellow", "red", "green", "blue", "cyan", "purple","wb")

        // Using CoroutineScope to launch a coroutine
        CoroutineScope(Dispatchers.IO).launch {
            // Retrieve current theme asynchronously in shared preferences
            val sp = withContext(Dispatchers.IO) {
                requireContext().getSharedPreferences("SETTINGS", MODE_PRIVATE)
                    .getString("user_theme", "yellow")
            }

            // Determine the new theme index
            val newThemeIndex = themes.indexOf(sp) + 1

            // Update the theme asynchronously
            withContext(Dispatchers.IO) {
                requireContext().getSharedPreferences("SETTINGS", MODE_PRIVATE).edit()
                    .putString("user_theme", themes.getOrNull(newThemeIndex % themes.size))
                    .apply()
            }
        }
    }


}
interface ViewPagerVisibilityListener {
    fun hideViewPager()
    fun showViewPager()
}
