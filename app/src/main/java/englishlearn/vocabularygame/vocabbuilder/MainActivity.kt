package englishlearn.vocabularygame.vocabbuilder

import android.app.Activity
import android.content.ContentValues.TAG
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.GravityCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import englishlearn.vocabularygame.vocabbuilder.data.database.AppDatabase
import englishlearn.vocabularygame.vocabbuilder.data.datasource.DataSourceType
import englishlearn.vocabularygame.vocabbuilder.data.datasource.JsonDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteDataSource
import englishlearn.vocabularygame.vocabbuilder.data.remote.Repository
import englishlearn.vocabularygame.vocabbuilder.data.remote.WordPairsRepository
import englishlearn.vocabularygame.vocabbuilder.data.repository.AbbreviationRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.DailyWordRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.IdiomsRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.IeltsRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.ProverbRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.RegularVerbRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.VerbConjugationRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.WordRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.databinding.ActivityMainBinding
import englishlearn.vocabularygame.vocabbuilder.ui.viewmodel.WordPairsViewModel
import englishlearn.vocabularygame.vocabbuilder.ui.viewmodel.WordScrambleViewModel
import englishlearn.vocabularygame.vocabbuilder.ui.vmfactory.WordPairsViewModelFactory
import englishlearn.vocabularygame.vocabbuilder.ui.vmfactory.WordScrambleViewModelFactory
import englishlearn.vocabularygame.vocabbuilder.utils.AppUpdateUtility
import englishlearn.vocabularygame.vocabbuilder.utils.AppUpdateUtility.Companion.APP_UPDATE_REQUEST_CODE
import englishlearn.vocabularygame.vocabbuilder.utils.Constants
import englishlearn.vocabularygame.vocabbuilder.utils.Constants.shareMessage
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil
import englishlearn.vocabularygame.vocabbuilder.utils.ViewModelFactory
import englishlearn.vocabularygame.vocabbuilder.viewmodel.AbbreviationViewModel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.DailyWordViewModel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.IdiomsViewmodel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.IeltsWordViewModel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.ProverbViewModel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.GreViewModel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.VerbConjugationViewModel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.WordVm

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding
        get() = _binding!!

    //for games
    //wordtwist
    private lateinit var viewModel: WordScrambleViewModel
    //wrodpair
    private lateinit var wordPairViewModel: WordPairsViewModel


    // Initialize AppUpdateUtility
    private lateinit var appUpdateUtility: AppUpdateUtility

    // Step 1: declare viemodel
    private lateinit var wordViewModel: WordVm
    private lateinit var verbConjugationViewModel: VerbConjugationViewModel
    private lateinit var greViewModel: GreViewModel
    private lateinit var idiomsViewModel: IdiomsViewmodel
    private lateinit var proverbViewModel: ProverbViewModel
    private lateinit var ieltsViewModel: IeltsWordViewModel
    private lateinit var abbreviationViewModel: AbbreviationViewModel
    private lateinit var dailyWordViewModel: DailyWordViewModel



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


// Step 2:  Specify the data source type based on your requirement
        val wordDataSourceType = DataSourceType.SQLITE
        val verbConjugationDataSourceType = DataSourceType.SQLITE
        val regularVerbDataSourceType = DataSourceType.SQLITE
        val idiomsDataSourceType = DataSourceType.SQLITE
        val proverbDataSourceType = DataSourceType.SQLITE
        val ieltsDataSourceType = DataSourceType.SQLITE
        val abbreviationDataSourceType = DataSourceType.SQLITE
        val dailyWordDataSourceType = DataSourceType.SQLITE

// Step 3:  Using JSON for verb conjugations if needed
// Initialize Room databases for each data source type
        val wordDatabase = AppDatabase.getInstance(
            this, wordDataSourceType
        ) // Get or create Room database instance for idioms
        val verbConjugationDatabase = AppDatabase.getInstance(
            this, verbConjugationDataSourceType
        )
        val regularVerbDatabase = AppDatabase.getInstance(
            this,
            regularVerbDataSourceType
        )
//      init room  for idioms
        val idiomsDatabase = AppDatabase.getInstance(
            this,
            idiomsDataSourceType
        )
//       init room for proverbs
        val proverbDatabase = AppDatabase.getInstance(
            this,
            proverbDataSourceType
        )

        val ieltsDatabase = AppDatabase.getInstance(
            this,
            ieltsDataSourceType
        )
        val abbreviationDatabase = AppDatabase.getInstance(this, abbreviationDataSourceType)
        val dailyWordDatabase = AppDatabase.getInstance(this, dailyWordDataSourceType)



// Step 4:  Initialize DAOs for each entity
        val wordDao = wordDatabase.wordItemDao() // Initialize DAO for words
        val verbConjugationDao =
            verbConjugationDatabase.verbConjugationDao()
        val regularVerbDao = regularVerbDatabase.regularVerbDao()
        val idiomsDao = idiomsDatabase.idiomsDao()
        val proverbDao = proverbDatabase.proverbDao()
        val ieltsDao = ieltsDatabase.ieltsDao()
        val abbreviationDao = abbreviationDatabase.abbreviationDao()
        val dailyWordDao = dailyWordDatabase.dailyWordDao()

// Step 5: Initialize data sources (JSON and SQLite)
        val jsonDataSource = JsonDataSource() // Initialize JSON data source
        val sqliteDataSource = SqliteDataSource(wordDatabase) // Initialize SQLite data source main database
//        val sqliteDataSource = SqliteDataSource(abbreviationDatabase)

// Step 6:  Initialize repositories for each entity
        val wordRepository = WordRepositoryImpl(wordDao, jsonDataSource, sqliteDataSource)
        val verbConjugationRepository =
            VerbConjugationRepositoryImpl(verbConjugationDao, jsonDataSource, sqliteDataSource)
        val regularVerbRepository = RegularVerbRepositoryImpl(regularVerbDao, jsonDataSource, sqliteDataSource)
        val idioms = IdiomsRepositoryImpl(idiomsDao, jsonDataSource, sqliteDataSource)
        val proverb = ProverbRepositoryImpl(proverbDao, jsonDataSource, sqliteDataSource)
        val ielts = IeltsRepositoryImpl(ieltsDao, jsonDataSource, sqliteDataSource)
        val abbreviationRepository = AbbreviationRepositoryImpl(abbreviationDao,jsonDataSource, sqliteDataSource)
        val dailyWordRepository = DailyWordRepositoryImpl(dailyWordDao,jsonDataSource, sqliteDataSource)


// Step 7: Initialize ViewModel factories for each entity dynamicy
        val viewModelFactory =
            ViewModelFactory(wordRepository, verbConjugationRepository, regularVerbRepository,idioms,proverb,ielts,abbreviationRepository,dailyWordRepository)

// Step 7: Initialize ViewModels
        wordViewModel = ViewModelProvider(
            this,
            viewModelFactory
        ).get(WordVm::class.java) // Initialize ViewModel for words
        verbConjugationViewModel = ViewModelProvider(
            this, viewModelFactory
        ).get(VerbConjugationViewModel::class.java)

        greViewModel = ViewModelProvider(
            this,
            viewModelFactory
        ).get(GreViewModel::class.java)

        // they both are same
        idiomsViewModel = ViewModelProvider(
            this,
            viewModelFactory
        ).get(IdiomsViewmodel::class.java)

        proverbViewModel = ViewModelProvider(
            this,
            viewModelFactory
        ).get(ProverbViewModel::class.java)

        ieltsViewModel = ViewModelProvider(
            this,
            viewModelFactory
        ).get(IeltsWordViewModel::class.java)

        abbreviationViewModel = ViewModelProvider(
            this,
            viewModelFactory
        ).get(AbbreviationViewModel::class.java)


        dailyWordViewModel = ViewModelProvider(
            this,
            viewModelFactory
        ).get(DailyWordViewModel::class.java)


//        -----------------ViewModel Stop Here -----------------


        // viewmodel for verb conjuction  databaase

        // force dark mode
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)

        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appBarLayout = binding.appBarLayout


// Get the version name of your app dynamically
        val versionName = packageManager.getPackageInfo(packageName, 0).versionName


        // for api data
        val repository = Repository() // Initialize your repository
        val wordPrepository = WordPairsRepository() // Initialize your repository
        val viewModelFactoryws = WordScrambleViewModelFactory(repository)
        val wordPairViewModelFactoryws = WordPairsViewModelFactory(wordPrepository)
        // Initialize ViewModel for games
        viewModel = ViewModelProvider(this, viewModelFactoryws).get(WordScrambleViewModel::class.java)
        wordPairViewModel = ViewModelProvider(this, wordPairViewModelFactoryws).get(WordPairsViewModel::class.java)



        // Check for update availability and start update flow if needed

        // Initialize AppUpdateUtility
        appUpdateUtility = AppUpdateUtility(this)
        // Check for updates and start the update process if available
        appUpdateUtility.checkAndStartAppUpdate(this)
        // Fetch words from the API
//        viewModel.fetchWords()
        // Observe LiveData
//        viewModel.words.observe(this, Observer { words ->
//            // Update UI with words data
//            Log.d("MainActivity", "Words observed: ${words.size}")
//        })



// Set the version name to the TextView
        val appVersion = binding.navView.getHeaderView(0).findViewById<TextView>(R.id.tvAppVersion)
        appVersion.text = getString(R.string.app_version, versionName)

        binding.ivNavMenu.setOnClickListener { handleNavDrawer() }

        binding.ivNavMenu.setOnClickListener {
            // Handle navigation drawer opening
            handleNavDrawer()
            VibrationUtil.vibrate(this, 50)
        }


        binding.navView.setNavigationItemSelectedListener {
            when (it.itemId) {
                // R.id.itemReportBug -> {
                //     reportBug()
                // }

                R.id.itemHome -> {
                    goToHome()
                }

                R.id.itemRateUs -> {
                    rateUs()
                }

                R.id.itemShareApp -> {
                    shareApp()
                }

                // R.id.itemSourceCode -> {
                //     sourceCode()
                // }

                R.id.itemMoreApps -> {
                    moreApps()
                }

                // R.id.itemDeveloper -> {
                //     developerProfile()
                // }

            }
            true
        }

        binding.ivFontSize.setOnClickListener {
            val navHostFragment =
                supportFragmentManager.findFragmentById(R.id.fragmentContainerView) as
                        NavHostFragment
            val navController = navHostFragment.navController
            navController.navigateUp()
            navController.navigate(R.id.fontSettingFragment)
            VibrationUtil.vibrate(this, 50)

        }

        // binding.ivLanguage.setOnClickListener {
        //     val navHostFragment =
        //         supportFragmentManager.findFragmentById(R.id.fragmentContainerView) as
        // NavHostFragment
        //     val navController = navHostFragment.navController
        //     navController.navigateUp()
        //     navController.navigate(R.id.settingsFragment)
        // }

    }


    // app auto update
    // Handle the result of the update process if needed

    // Handle the result of the update process if needed
//    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
//        super.onActivityResult(requestCode, resultCode, data)
//        appUpdateUtility.onActivityResult(requestCode, resultCode)
//    }
    // Handle the result of the update process if needed
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            APP_UPDATE_REQUEST_CODE -> {
                when (resultCode) {
                    Activity.RESULT_CANCELED -> {
                        // Update process was canceled by the user
                        Log.d(TAG, "onActivityResult: Update process canceled by the user")

                    }
                    Activity.RESULT_OK -> {
                        // No action needed in this case
                        // Update was successful
                        Log.d(TAG, "onActivityResult: Update successful")
                    }
                }
            }
        }
        // Pass the result to AppUpdateUtility for handling
        appUpdateUtility.onActivityResult(requestCode, resultCode)
    }




    private fun handleNavDrawer() {
        binding.drawerLayout.openDrawer(GravityCompat.START)
    }

    private fun moreApps() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(Constants.GOOGLE_PLAY_DEV_LINK))
        startActivity(intent)
    }

    private fun shareApp() {
        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.type = "text/plain"
        shareMessage +=
            "https://play.google.com/store/apps/details?id=" +
                    applicationContext.packageName +
                    "\n\n"
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Linguify")
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage)
        startActivity(Intent.createChooser(shareIntent, "Share This App"))
    }

    private fun reportBug() {
        val subject = "Git Coach: Report Bug"
        val uriBuilder = StringBuilder("mailto:" + Uri.encode(Constants.email))
        uriBuilder.append("?subject=" + Uri.encode(subject))
        val uriString = uriBuilder.toString()

        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(uriString))
        startActivity(Intent.createChooser(intent, "Report Bug"))
    }

    private fun getSuggestions() {

        val subject = "Git Coach: Suggestions"
        val uriBuilder = StringBuilder("mailto:" + Uri.encode(Constants.email))
        uriBuilder.append("?subject=" + Uri.encode(subject))
        val uriString = uriBuilder.toString()

        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(uriString))
        startActivity(Intent.createChooser(intent, "Send Suggestions"))
    }

//    private fun goToHome() {
//        val navHostFragment =
//            supportFragmentManager.findFragmentById(R.id.fragmentContainerView) as NavHostFragment
//        val navController = navHostFragment.navController
//        navController.navigate(R.id.mainFragment)
//        binding.drawerLayout.close() // Close the navigation drawer
//    }

    private fun goToHome() {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainerView)
        if (navHostFragment is NavHostFragment) {
            val navController = navHostFragment.navController
            navController.navigate(R.id.mainFragment)
            binding.drawerLayout.close() // Close the navigation drawer
        } else {
            Log.e("MainActivity", "FragmentContainerView does not contain a NavHostFragment")
            // Handle the situation where the FragmentContainerView does not contain a NavHostFragment
            // You may want to display an error message or take alternative action.

        }
    }

//    private fun navigateToMainFragment() {
//        // Manually navigate to the main fragment
//        val mainFragment = MainFragment() // Assuming MainFragment is your main fragment class
//        supportFragmentManager.beginTransaction()
//            .replace(R.id.fragmentContainerView, mainFragment)
//            .addToBackStack(null)
//            .commit()
//        binding.drawerLayout.close() // Close the navigation drawer
//    }

//    private fun navigateToMainFragment() {
//        // Check if the current fragment is a flashcard detail fragment
//        val currentFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainerView)
//        if (currentFragment is FlashcardDetailsFragment) {
//            // Navigate to the main fragment
//            supportFragmentManager.beginTransaction()
//                .replace(R.id.fragmentContainerView, MainFragment())
//                .commit()
//
//            // Close the navigation drawer if it's open
//            binding.drawerLayout.close()
//        }
//    }


    private fun rateUs() {
        val intent =
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse(
                    "http://play.google.com/store/apps/details?id=" +
                            applicationContext.packageName
                )
            )
        startActivity(intent)
    }



    companion object {
        lateinit var appBarLayout: ConstraintLayout
    }

}


