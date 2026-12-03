package com.zouviro.cs2wiki.presentation.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouviro.core.common.model.GameContent
import com.zouviro.games.cs2.content.Cs2ContentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExploreUiState(
    val categories: List<ExploreCategoryUiModel> = emptyList(),
    val selectedCategory: String? = null,
    val items: List<GameContent> = emptyList(),
    val selectedItem: GameContent? = null,
    val openedFromFavorites: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ExploreCategoryUiModel(
    val id: String,
    val title: String,
    val description: String,
    val itemCount: Int
)

class ExploreViewModel(
    private val repository: Cs2ContentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val allItems = repository.getAll()

                val categoryDefinitions = listOf(
                    Triple("weapon", "Weapons", "Rifles, pistols and equipment"),
                    Triple("map", "Maps", "Explore competitive battlefields"),
                    Triple("rank", "Ranks", "Competitive ranking system"),
                    Triple("guide", "Guides", "Tips for players")
                )

                val categories = categoryDefinitions.map { definition ->
                    ExploreCategoryUiModel(
                        id = definition.first,
                        title = definition.second,
                        description = definition.third,
                        itemCount = allItems.count {
                            it.category.equals(definition.first, ignoreCase = true)
                        }
                    )
                }

                _uiState.value = _uiState.value.copy(
                    categories = categories,
                    isLoading = false,
                    error = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Unable to load game content"
                )
            }
        }
    }

    fun selectCategory(categoryId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                selectedCategory = categoryId,
                selectedItem = null,
                openedFromFavorites = false,
                error = null
            )

            try {
                val items = repository.getByCategory(categoryId)

                _uiState.value = _uiState.value.copy(
                    items = items,
                    isLoading = false,
                    error = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Unable to load category"
                )
            }
        }
    }

    fun selectItem(item: GameContent) {
        _uiState.value = _uiState.value.copy(
            selectedItem = item,
            openedFromFavorites = false
        )
    }

    fun openItem(
        item: GameContent,
        fromFavorites: Boolean = false
    ) {
        _uiState.value = _uiState.value.copy(
            selectedCategory = item.category,
            selectedItem = item,
            openedFromFavorites = fromFavorites,
            items = if (fromFavorites) emptyList() else _uiState.value.items,
            isLoading = fromFavorites,
            error = null
        )

        if (fromFavorites) {
            viewModelScope.launch {
                try {
                    val items = repository.getByCategory(item.category)

                    if (_uiState.value.selectedItem?.id == item.id) {
                        _uiState.value = _uiState.value.copy(
                            items = items,
                            isLoading = false,
                            error = null
                        )
                    }
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    if (_uiState.value.selectedItem?.id == item.id) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Unable to load category"
                        )
                    }
                }
            }
        }
    }

    fun clearSelection() {
        _uiState.value = _uiState.value.copy(
            selectedCategory = null,
            selectedItem = null,
            openedFromFavorites = false,
            items = emptyList(),
            isLoading = false,
            error = null
        )
    }

    fun clearItemSelection() {
        _uiState.value = _uiState.value.copy(
            selectedItem = null
        )
    }

    fun retry() {
        if (_uiState.value.selectedCategory == null) {
            loadCategories()
        } else {
            selectCategory(_uiState.value.selectedCategory!!)
        }
    }

    companion object {
        fun factory(
            repository: Cs2ContentRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {
                    if (modelClass.isAssignableFrom(ExploreViewModel::class.java)) {
                        return ExploreViewModel(repository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
    }
}