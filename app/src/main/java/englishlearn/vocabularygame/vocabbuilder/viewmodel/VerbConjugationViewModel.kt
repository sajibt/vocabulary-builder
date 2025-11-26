package englishlearn.vocabularygame.vocabbuilder.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import englishlearn.vocabularygame.vocabbuilder.data.datasource.DataSourceType
import englishlearn.vocabularygame.vocabbuilder.data.entities.VerbConjugationEntity
import englishlearn.vocabularygame.vocabbuilder.data.repository.VerbConjugationRepository
import englishlearn.vocabularygame.vocabbuilder.utils.LoadData.getVerbsDataV
import kotlinx.coroutines.launch

class VerbConjugationViewModel(private val repository: VerbConjugationRepository) : ViewModel() {
    // LiveData for all verb conjugation items
    private val _data = MutableLiveData<List<VerbConjugationEntity>>()
    val data: LiveData<List<VerbConjugationEntity>> get() = _data

    // LiveData for the updated verb conjugation item
    private val _updatedVerbConjugation = MutableLiveData<VerbConjugationEntity>()
    val updatedVerbConjugation: LiveData<VerbConjugationEntity> get() = _updatedVerbConjugation

    // LiveData to indicate loading state
    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> get() = _loading

    // LiveData for favorite verb conjugation items
    private val _favoriteItems = repository.getFavoriteItems()
    val favoriteItems: LiveData<List<VerbConjugationEntity>> get() = _favoriteItems

    // LiveData for error messages
    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    // LiveData for the filtered list of verb conjugation items
    private val _filteredData = MutableLiveData<List<VerbConjugationEntity>>()
    val filteredData: LiveData<List<VerbConjugationEntity>> get() = _filteredData

    private var isDataLoaded = false

    // Initialize the ViewModel by fetching data
    init {
        fetchData()
    }

    // Function to fetch all verb conjugation items and update LiveData
    private fun fetchData() {
        viewModelScope.launch {
            _data.value = repository.getAll()
        }
    }

    fun refreshData() {
        fetchData() // Simply call the fetchData function to refresh the data
    }


    // for actual separate database data
    // Fetch word items from the repository based on the data source type
    fun fetchMainData(dataSourceType: DataSourceType, fileNames: List<String>?, context: Context, forceRefresh: Boolean = false) {
        _loading.value = true
        viewModelScope.launch {
            try {
                when (dataSourceType) {
                    DataSourceType.JSON -> {
                        // Fetch word items from JSON files
                            refreshDataFromJson(context, fileNames ?: emptyList())
                    }

                    DataSourceType.SQLITE -> {
                        // Fetch word items from the database
                        // Fetch word items from the SQLite database
                        val wordItems = repository.getAllDataFromSqlite(context)

                        if (wordItems.isNotEmpty() && !forceRefresh) {
                            // If wordItems is not empty and forceRefresh is false, update LiveData
                            _data.value = wordItems
                        } else {
                            // If no data is loaded or forceRefresh is true, fetch data from the SQLite database
                            refreshDataFromSqlite(context)
                        }
                    }
                }
            } catch (e: Exception) {
                // Handle errors gracefully
                handleError(e)
            } finally {
                // Set loading state to false
                _loading.value = false
            }
        }
    }

    private suspend fun refreshDataFromSqlite(context: Context) {
        try {
            // Fetch word items from the SQLite database main sql for words table
            val wordItems = repository.getAllDataFromSqlite(context)

            // Update LiveData with refreshed data
            _data.value = wordItems

            // Mark data as loaded
            isDataLoaded = true
        } catch (e: Exception) {
            // Handle errors gracefully
            handleError(e)
        } finally {
            // Set loading state to false
            _loading.value = false
        }
    }


    private suspend fun refreshDataFromJson(context: Context, fileNames: List<String>) {
        try {
            // Fetch word lists from JSON files
            val verbLists = getVerbsDataV(context, fileNames)

            // Log the fetched JSON data
            Log.d("Verb Data", "Fetched JSON data: $verbLists")

            // Update database with new data
            repository.clearWordItems() // Clear existing data
            repository.insertAll(verbLists.flatMap { it.VerbConjugations })

            // Update LiveData with refreshed data
            _data.value = repository.getAll()

            // Mark data as loaded
            isDataLoaded = true
        } catch (e: Exception) {
            // Handle errors gracefully
            handleError(e)
        } finally {
            // Set loading state to false
            _loading.value = false
        }
    }

    private fun handleError(e: Exception) {
        // Log the error
        Log.e("Verb Data", "Error fetching Verb data", e)

        // Update LiveData with error message
        _error.value = "Error loading word data: ${e.message}"

        // Set loading state to false
        _loading.value = false
    }





    fun toggleFavoriteStatus(item: VerbConjugationEntity) {
        viewModelScope.launch {
            repository.toggleFavoriteStatus(item)

//            fetchData()
            // Update the LiveData with the changed item only
            _updatedVerbConjugation.postValue(item)

        }
    }


    fun getFavoriteItemsFromDatabase(): LiveData<List<VerbConjugationEntity>> {
        Log.d("database update", "data updating ")
        return repository.getFavoriteItems()
    }

    fun hasData(): Boolean {
        return _data.value?.isNotEmpty() ?: false
    }

    // Other methods and functions similar to WordVm can be added here
}
