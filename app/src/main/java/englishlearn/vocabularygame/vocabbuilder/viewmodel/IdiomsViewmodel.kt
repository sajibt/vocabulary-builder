package englishlearn.vocabularygame.vocabbuilder.viewmodel


import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import englishlearn.vocabularygame.vocabbuilder.data.datasource.DataSourceType
import englishlearn.vocabularygame.vocabbuilder.data.entities.IdiomsEntity
import englishlearn.vocabularygame.vocabbuilder.data.repository.IdiomsRepository
import kotlinx.coroutines.launch


class IdiomsViewmodel(private val repository: IdiomsRepository) : ViewModel() {
    // LiveData for all word items
    private val _data = MutableLiveData<List<IdiomsEntity>>()
    val data: LiveData<List<IdiomsEntity>> get() = _data

    private val _updatedWordItem = MutableLiveData<IdiomsEntity>()
    val updatedWordItem: LiveData<IdiomsEntity> get() = _updatedWordItem

    private val _removedWordItem = MutableLiveData<IdiomsEntity>()
    val removedWordItem: LiveData<IdiomsEntity> get() = _removedWordItem


    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading


    private val _favoriteItems = repository.getFavoriteItems() // LiveData for favorite items
    val favoriteItems: LiveData<List<IdiomsEntity>> get() = _favoriteItems


    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    // Define a LiveData for the filtered list
    // LiveData to hold the filtered list of word items
    private val _filteredData = MutableLiveData<List<IdiomsEntity>>()
    val filteredData: LiveData<List<IdiomsEntity>> get() = _filteredData


    fun toggleFavoriteStatusWithoutUpdate(item: IdiomsEntity) {
        viewModelScope.launch {
            // Perform the database operation without updating the LiveData
            repository.toggleFavoriteStatus(item)

            // Update the isFavorite field locally without notifying LiveData observers
            val updatedItem = item.copy(isFavorite = !item.isFavorite)
            _updatedWordItem.postValue(updatedItem)
        }
    }

//    private val _favoriteItems = MutableLiveData<List<IdiomsEntity>>()
//    val favoriteItems: LiveData<List<IdiomsEntity>> get() = _favoriteItems



    private var isDataLoaded = false

    init {
        // Fetch all word items when the ViewModel is created
        fetchData()
    }

    // Function to fetch all word items and update LiveData
    private fun fetchData() {
        viewModelScope.launch {
            _data.value = repository.getAllWordItems()
        }
    }


    fun hasData(): Boolean {
        return _data.value?.isNotEmpty() ?: false
    }


    // Fetch word items from the repository based on the data source type
    fun fetchWordItems(dataSourceType: DataSourceType, fileNames: List<String>?, context: Context, forceRefresh: Boolean = false) {
        _loading.value = true
        viewModelScope.launch {
            try {
                when (dataSourceType) {
                    DataSourceType.JSON -> {
                        // Fetch word items from JSON files
                        // Fetch word items from JSON files
                        TODO()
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

//    // fetch data from json /sql or api
//    fun fetchWordItems(fileNames: List<String>, context: Context, forceRefresh: Boolean = false) {
//        _loading.value = true
//        viewModelScope.launch {
//            try {
//                // Fetch word items from the database
//                val wordItems = repository.getAllWordItems()
//
//                if (wordItems.isNotEmpty() && !forceRefresh) {
//                    // If wordItems is not empty and forceRefresh is false, update LiveData
//                    _data.value = wordItems
//                    _loading.value = false
//                } else {
//                    // If no data is loaded or forceRefresh is true, fetch data from JSON files
//                    refreshDataFromJson(context, fileNames)
//                }
//            } catch (e: Exception) {
//                // Handle errors gracefully
//                handleError(e)
//            }
//        }
//    }


    private suspend fun refreshDataFromSqlite(context: Context) {
        try {
            // Fetch word items from the SQLite database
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


    private fun handleError(e: Exception) {
        // Log the error
        Log.e("WordData", "Error fetching word data", e)

        // Update LiveData with error message
        _error.value = "Error loading word data: ${e.message}"

        // Set loading state to false
        _loading.value = false
    }

    //insert single words
    fun insertWordItems(wordItems: List<IdiomsEntity>) {
        viewModelScope.launch {
            repository.insertWordItems(wordItems)
        }
    }

    suspend fun removeFromFavorites(IdiomsEntity: IdiomsEntity) {
        repository.removeFromFavorites(IdiomsEntity)
    }

    // Method to update the filtered list
    private fun updateFilteredList() {
        val favorites = _favoriteItems.value ?: emptyList()
        val allItems = _data.value ?: emptyList()

        // Filter the allItems list based on favorite status
        val filteredList = allItems.filter { item ->
            favorites.any { it.id == item.id } // Check if the item is in favorites
        }

        // Update the filtered list LiveData
        _filteredData.value = filteredList
    }


    fun toggleFavoriteStatus(item: IdiomsEntity) {
        viewModelScope.launch {
            repository.toggleFavoriteStatus(item)
//            fetchData()

            // Only post the updated item if it was toggled
//            if (item.isFavorite != _updatedWordItem.value?.isFavorite) {
//                _updatedWordItem.postValue(item)
//            }
            // Update the LiveData with the changed item only
            _updatedWordItem.postValue(item)

            // Fetch the updated list of items from the repository and update the LiveData


        }
    }



    // Function to update the filtered list after any changes
//    private fun updateFilteredList() {
//        _filteredData.value = _data.value
//    }

//    fun deleteFavorite(favorite: Favorites) {
//        viewModelScope.launch(Dispatchers.IO) {
//            repository.deleteFavorite(favorite)
//        }
//    }


    private fun refreshAllWordItems() {
        // Fetch updated list of all word items from repository
        viewModelScope.launch {
            _data.value = repository.getAllWordItems()
        }
    }

    fun getFavoriteItemsFromDatabase(): LiveData<List<IdiomsEntity>> {
        Log.d("database update", "data updating ")
        return repository.getFavoriteItems()
    }

    private fun addToFavorites(wordItem: IdiomsEntity) {
        viewModelScope.launch {
            repository.addToFavorites(wordItem)
        }
    }

    // Update the LiveData with the changed item when the favorite status is toggled
    fun updateWordItem(item: IdiomsEntity) {
        _updatedWordItem.value = item
    }



}
