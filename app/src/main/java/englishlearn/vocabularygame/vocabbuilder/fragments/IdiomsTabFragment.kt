package englishlearn.vocabularygame.vocabbuilder.fragments

import android.animation.ObjectAnimator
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
import englishlearn.vocabularygame.vocabbuilder.adapters.viewpager.IdiomsPagerAdapter
import englishlearn.vocabularygame.vocabbuilder.databinding.FragmentRverbTabBinding
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil

class  IdiomsTabFragment : Fragment() {

    private var _binding: FragmentRverbTabBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRverbTabBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize TabLayout and ViewPager
        val tabLayout = binding.tabLayout
        val viewPager = binding.viewPager

        // Create a ViewPager adapter
        val adapter = IdiomsPagerAdapter(childFragmentManager, lifecycle)

        // Set adapter to ViewPager
        viewPager.adapter = adapter

        // Link TabLayout with ViewPager
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            // Customize tab view here
            val customTabView = LayoutInflater.from(requireContext()).inflate(R.layout.custom_tab_layout, null)
            val tabIcon = customTabView.findViewById<ImageView>(R.id.tabIcon)
            val tabText = customTabView.findViewById<TextView>(R.id.tabText)

            // Set icon and text for each tab
            when (position) {
                0 -> {
                    tabIcon.setImageResource(R.drawable.idioms_icon)
                    tabText.text = "IDIOMS"
                }
                1 -> {
                    tabIcon.setImageResource(R.drawable.favorite_ms)
                    tabText.text = "FAVORITE"
                }

                2 -> {
                    tabIcon.setImageResource(R.drawable.quiz_ms)
                    tabText.text = "Quiz"
                }
                // Add more cases for other tabs as needed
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

        // Add listener to TabLayout for tab selection
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.customView?.let { customTabView ->
                    val tabIcon = customTabView.findViewById<ImageView>(R.id.tabIcon)
                    val tabText = customTabView.findViewById<TextView>(R.id.tabText)

                    // Hide icon and show text for selected tab
                    tabIcon.visibility = View.GONE
                    tabText.visibility = View.VISIBLE

                    val bounceAnimation = ObjectAnimator.ofFloat(tabText, "translationY", -200f, 0f).apply {
                        duration = 444
                        interpolator = OvershootInterpolator() // Use OvershootInterpolator for a bounce effect
                    }

// Start the animation
                    bounceAnimation.start()
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
                // No action needed when tab is unselected
                tab?.customView?.let { customTabView ->
                    val tabIcon = customTabView.findViewById<ImageView>(R.id.tabIcon)
                    val tabText = customTabView.findViewById<TextView>(R.id.tabText)

                    // Show icon and hide text for unselected tab
                    tabIcon.visibility = View.VISIBLE
                    tabText.visibility = View.GONE
                }

            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
                // No action needed when tab is reselected
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
