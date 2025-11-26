package englishlearn.vocabularygame.vocabbuilder.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import englishlearn.vocabularygame.vocabbuilder.data.datasource.DataSourceType
import englishlearn.vocabularygame.vocabbuilder.data.entities.ProverbEntity
import englishlearn.vocabularygame.vocabbuilder.data.repository.ProverbRepository
import kotlinx.coroutines.launch

class ProverbViewModel(private val repository: ProverbRepository) : ViewModel() {
    private val _data = MutableLiveData<List<ProverbEntity>>()
    val data: LiveData<List<ProverbEntity>> get() = _data

    private val _updatedProverb = MutableLiveData<ProverbEntity>()
    val updatedProverb: LiveData<ProverbEntity> get() = _updatedProverb

    private val _removedProverb = MutableLiveData<ProverbEntity>()
    val removedProverb: LiveData<ProverbEntity> get() = _removedProverb

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _favoriteProverbs = repository.getFavoriteProverbs()
    val favoriteProverbs: LiveData<List<ProverbEntity>> get() = _favoriteProverbs

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    private val _filteredData = MutableLiveData<List<ProverbEntity>>()
    val filteredData: LiveData<List<ProverbEntity>> get() = _filteredData

    init {
        fetchData()
    }

    private fun fetchData() {
        viewModelScope.launch {
            _data.value = repository.getAllProverbs()
        }
    }

    fun hasData(): Boolean {
        return _data.value?.isNotEmpty() ?: false
    }

    fun fetchProverbs(dataSourceType: DataSourceType, fileNames: List<String>?, context: Context, forceRefresh: Boolean = false) {
        _loading.value = true
        viewModelScope.launch {
            try {
                when (dataSourceType) {
                    DataSourceType.JSON -> {
                        TODO()
                    }
                    DataSourceType.SQLITE -> {
                        val proverbs = repository.getAllDataFromSqlite(context)

                        if (proverbs.isNotEmpty() && !forceRefresh) {
                            _data.value = proverbs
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
            val proverbs = repository.getAllDataFromSqlite(context)
            _data.value = proverbs
        } catch (e: Exception) {
            handleError(e)
        } finally {
            _loading.value = false
        }
    }

    private fun handleError(e: Exception) {
        Log.e("ProverbData", "Error fetching proverb data", e)
        _error.value = "Error loading proverb data: ${e.message}"
        _loading.value = false
    }

    fun insertProverbs(proverbs: List<ProverbEntity>) {
        viewModelScope.launch {
            repository.insertProverbs(proverbs)
        }
    }

    suspend fun removeFromFavorites(proverb: ProverbEntity) {
        repository.removeFromFavorites(proverb)
    }

    fun toggleFavoriteStatusWithoutUpdate(proverb: ProverbEntity) {
        viewModelScope.launch {
            repository.toggleFavoriteStatus(proverb)
            val updatedProverb = proverb.copy(isFavorite = !proverb.isFavorite)
            _updatedProverb.postValue(updatedProverb)
        }
    }

    fun toggleFavoriteStatus(proverb: ProverbEntity) {
        viewModelScope.launch {
            repository.toggleFavoriteStatus(proverb)
            _updatedProverb.postValue(proverb)
        }
    }

    fun getFavoriteProverbsFromDatabase(): LiveData<List<ProverbEntity>> {
        return repository.getFavoriteProverbs()
    }

    fun addToFavorites(proverb: ProverbEntity) {
        viewModelScope.launch {
            repository.addToFavorites(proverb)
        }
    }

    // Update the LiveData with the changed item when the favorite status is toggled
    fun updateWordItem(item: ProverbEntity) {
        _updatedProverb.value = item
    }



}
