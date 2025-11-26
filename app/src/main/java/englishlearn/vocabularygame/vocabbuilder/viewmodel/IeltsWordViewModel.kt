package englishlearn.vocabularygame.vocabbuilder.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import englishlearn.vocabularygame.vocabbuilder.data.datasource.DataSourceType
import englishlearn.vocabularygame.vocabbuilder.data.entities.IeltsWordEntity
import englishlearn.vocabularygame.vocabbuilder.data.repository.IeltsRepository
import kotlinx.coroutines.launch

class IeltsWordViewModel(private val repository: IeltsRepository) : ViewModel() {
    private val _data = MutableLiveData<List<IeltsWordEntity>>()
    val data: LiveData<List<IeltsWordEntity>> get() = _data

    private val _updatedWordItem = MutableLiveData<IeltsWordEntity>()
    val updatedWordItem: LiveData<IeltsWordEntity> get() = _updatedWordItem

    private val _removedWordItem = MutableLiveData<IeltsWordEntity>()
    val removedWordItem: LiveData<IeltsWordEntity> get() = _removedWordItem

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _favoriteItems = repository.getFavoriteItems()
    val favoriteItems: LiveData<List<IeltsWordEntity>> get() = _favoriteItems

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    private val _filteredData = MutableLiveData<List<IeltsWordEntity>>()
    val filteredData: LiveData<List<IeltsWordEntity>> get() = _filteredData


    init {
        fetchData()
    }

    private fun fetchData() {
        viewModelScope.launch {
            _data.value = repository.getAllWordItems()
        }
    }


    fun hasData(): Boolean {
        return _data.value?.isNotEmpty() ?: false
    }

    fun fetchWordItems(dataSourceType: DataSourceType, fileNames: List<String>?, context: Context, forceRefresh: Boolean = false) {
        _loading.value = true
        viewModelScope.launch {
            try {
                when (dataSourceType) {
                    DataSourceType.JSON -> {
                        TODO()
                    }
                    DataSourceType.SQLITE -> {
                        val wordItems = repository.getAllDataFromSqlite(context)
                        if (wordItems.isNotEmpty() && !forceRefresh) {
                            _data.value = wordItems
                        } else {
                            refreshDataFromSqlite(context)
                        }
                    }
                }
            } catch (e: Exception) {
                handleError(e)
            } finally {
                _loading.value = false
            }
        }
    }

    private suspend fun refreshDataFromSqlite(context: Context) {
        try {
            val wordItems = repository.getAllDataFromSqlite(context)
            _data.value = wordItems
        } catch (e: Exception) {
            handleError(e)
        } finally {
            _loading.value = false
        }
    }


    private fun handleError(e: Exception) {
        Log.e("WordData", "Error fetching word data", e)
        _error.value = "Error loading word data: ${e.message}"
        _loading.value = false
    }

    fun insertWordItems(wordItems: List<IeltsWordEntity>) {
        viewModelScope.launch {
            repository.insertWordItems(wordItems)
        }
    }

    suspend fun removeFromFavorites(wordItemEntity: IeltsWordEntity) {
        repository.removeFromFavorites(wordItemEntity)
    }

    private fun refreshAllWordItems() {
        viewModelScope.launch {
            _data.value = repository.getAllWordItems()
        }
    }

    fun getFavoriteItemsFromDatabase(): LiveData<List<IeltsWordEntity>> {
        Log.d("database update", "data updating ")
        return repository.getFavoriteItems()
    }

    fun toggleFavoriteStatus(item: IeltsWordEntity) {
        viewModelScope.launch {
            repository.toggleFavoriteStatus(item)
            // Update the LiveData with the changed item only
            _updatedWordItem.postValue(item)


        }
    }

    // Update the LiveData with the changed item when the favorite status is toggled
    fun updateWordItem(item: IeltsWordEntity) {
        _updatedWordItem.value = item
    }


}
