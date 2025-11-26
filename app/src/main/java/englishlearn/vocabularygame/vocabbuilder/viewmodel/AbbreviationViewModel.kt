package englishlearn.vocabularygame.vocabbuilder.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import englishlearn.vocabularygame.vocabbuilder.data.datasource.DataSourceType
import englishlearn.vocabularygame.vocabbuilder.data.entities.AbbreviationEntity
import englishlearn.vocabularygame.vocabbuilder.data.repository.AbbreviationRepository
import kotlinx.coroutines.launch

class AbbreviationViewModel(private val repository: AbbreviationRepository) : ViewModel() {
    private val _data = MutableLiveData<List<AbbreviationEntity>>()
    val data: LiveData<List<AbbreviationEntity>> get() = _data

    private val _updatedAbbreviation = MutableLiveData<AbbreviationEntity>()
    val updatedAbbreviation: LiveData<AbbreviationEntity> get() = _updatedAbbreviation

    private val _removedAbbreviation = MutableLiveData<AbbreviationEntity>()
    val removedAbbreviation: LiveData<AbbreviationEntity> get() = _removedAbbreviation

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _favoriteItems = repository.getFavoriteAbbreviations()
    val favoriteItems: LiveData<List<AbbreviationEntity>> get() = _favoriteItems

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    private val _filteredData = MutableLiveData<List<AbbreviationEntity>>()
    val filteredData: LiveData<List<AbbreviationEntity>> get() = _filteredData

    init {
        fetchData()
    }

    private fun fetchData() {
        viewModelScope.launch {
            _data.value = repository.getAllAbbreviations()
        }
    }

    fun hasData(): Boolean {
        return _data.value?.isNotEmpty() ?: false
    }

    fun fetchAbbreviations(dataSourceType: DataSourceType, fileNames: List<String>?, context: Context, forceRefresh: Boolean = false) {
        _loading.value = true
        viewModelScope.launch {
            try {
                when (dataSourceType) {
                    DataSourceType.JSON -> {
                        TODO()
                    }
                    DataSourceType.SQLITE -> {
                        val abbreviations = repository.getAllDataFromSqlite(context)
                        if (abbreviations.isNotEmpty() && !forceRefresh) {
                            _data.value = abbreviations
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
            val abbreviations = repository.getAllDataFromSqlite(context)
            _data.value = abbreviations
        } catch (e: Exception) {
            handleError(e)
        } finally {
            _loading.value = false
        }
    }

    private fun handleError(e: Exception) {
        Log.e("AbbreviationData", "Error fetching abbreviation data", e)
        _error.value = "Error loading abbreviation data: ${e.message}"
        _loading.value = false
    }

    fun insertAbbreviations(abbreviations: List<AbbreviationEntity>) {
        viewModelScope.launch {
            repository.insertAbbreviations(abbreviations)
        }
    }

    suspend fun removeFromFavorites(abbreviation: AbbreviationEntity) {
        repository.removeFromFavorites(abbreviation)
    }

    fun getFavoriteItemsFromDatabase(): LiveData<List<AbbreviationEntity>> {
        return repository.getFavoriteAbbreviations()
    }


    fun toggleFavoriteStatus(item: AbbreviationEntity) {
        viewModelScope.launch {
            repository.toggleFavoriteStatus(item)
            // Update the LiveData with the changed item only
            _updatedAbbreviation.postValue(item)
        }
    }
}
