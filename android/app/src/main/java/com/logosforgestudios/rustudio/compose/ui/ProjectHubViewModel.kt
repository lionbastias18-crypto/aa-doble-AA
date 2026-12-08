package com.logosforgestudios.rustudio.compose.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.logosforgestudios.rustudio.compose.data.DefaultStudioTemplates
import com.logosforgestudios.rustudio.compose.data.ProjectCategory
import com.logosforgestudios.rustudio.compose.data.ProjectKind
import com.logosforgestudios.rustudio.compose.data.ProjectRepository
import com.logosforgestudios.rustudio.compose.data.ProjectSort
import com.logosforgestudios.rustudio.compose.data.ProjectTemplate
import com.logosforgestudios.rustudio.compose.data.StudioProject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProjectHubUiState(
    val projects: List<StudioProject> = emptyList(),
    val templates: List<ProjectTemplate> = DefaultStudioTemplates,
    val category: ProjectCategory = ProjectCategory.ALL,
    val sort: ProjectSort = ProjectSort.RECENT,
    val searchQuery: String = "",
    val searchExpanded: Boolean = false,
    val isLoading: Boolean = true,
    val createDialogTemplate: ProjectTemplate? = null,
    val renameTarget: StudioProject? = null,
    val deleteTarget: StudioProject? = null,
    val snackbarMessage: String? = null
) {
    val visibleProjects: List<StudioProject>
        get() {
            val q = searchQuery.trim().lowercase()
            val filtered = projects.filter { p ->
                val catOk = when (category) {
                    ProjectCategory.ALL -> true
                    ProjectCategory.PLACES -> p.kind == ProjectKind.PLACE
                    ProjectCategory.MODELS -> p.kind == ProjectKind.MODEL
                    ProjectCategory.TEMPLATES -> false
                }
                val qOk = q.isEmpty() || p.name.lowercase().contains(q) || p.folderLabel.lowercase().contains(q)
                catOk && qOk
            }
            return when (sort) {
                ProjectSort.RECENT -> filtered.sortedByDescending { it.lastModifiedMs }
                ProjectSort.NAME -> filtered.sortedBy { it.name.lowercase() }
                ProjectSort.SIZE -> filtered.sortedByDescending { it.sizeBytes }
            }
        }
}

class ProjectHubViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = ProjectRepository(application)
    private val _state = MutableStateFlow(ProjectHubUiState())
    val state: StateFlow<ProjectHubUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val list = repo.loadProjects()
            _state.update { it.copy(projects = list, isLoading = false) }
        }
    }

    fun selectCategory(cat: ProjectCategory) {
        _state.update { it.copy(category = cat) }
    }

    fun cycleSort() {
        _state.update { cur ->
            val values = ProjectSort.entries
            val next = values[(cur.sort.ordinal + 1) % values.size]
            cur.copy(sort = next)
        }
    }

    fun toggleSearch() {
        _state.update { cur ->
            val next = !cur.searchExpanded
            cur.copy(searchExpanded = next, searchQuery = if (!next) "" else cur.searchQuery)
        }
    }

    fun updateSearch(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun openCreateDialog(template: ProjectTemplate = DefaultStudioTemplates.first()) {
        _state.update { it.copy(createDialogTemplate = template) }
    }

    fun dismissCreateDialog() {
        _state.update { it.copy(createDialogTemplate = null) }
    }

    fun createProject(name: String, template: ProjectTemplate, onCreated: (StudioProject) -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(createDialogTemplate = null) }
            repo.createFromTemplate(name, template.id)
                .onSuccess { created ->
                    refresh()
                    onCreated(created)
                }
                .onFailure { err ->
                    _state.update { it.copy(snackbarMessage = err.message ?: "Failed to create project") }
                }
        }
    }

    fun importFile(uri: Uri, onImported: (StudioProject) -> Unit) {
        viewModelScope.launch {
            repo.importFromUri(uri)
                .onSuccess { imported ->
                    refresh()
                    _state.update { it.copy(snackbarMessage = "Imported ${imported.name}.${imported.extension.lowercase()}") }
                    onImported(imported)
                }
                .onFailure { err ->
                    _state.update { it.copy(snackbarMessage = err.message ?: "Import failed") }
                }
        }
    }

    fun requestRename(project: StudioProject) {
        _state.update { it.copy(renameTarget = project) }
    }

    fun dismissRename() {
        _state.update { it.copy(renameTarget = null) }
    }

    fun confirmRename(project: StudioProject, newName: String) {
        viewModelScope.launch {
            _state.update { it.copy(renameTarget = null) }
            repo.renameProject(project, newName)
                .onSuccess {
                    refresh()
                    _state.update { it.copy(snackbarMessage = "Renamed to $newName") }
                }
                .onFailure { err ->
                    _state.update { it.copy(snackbarMessage = err.message ?: "Rename failed") }
                }
        }
    }

    fun duplicateProject(project: StudioProject) {
        viewModelScope.launch {
            repo.duplicateProject(project)
                .onSuccess { copy ->
                    refresh()
                    _state.update { it.copy(snackbarMessage = "Duplicated as ${copy.name}") }
                }
                .onFailure { err ->
                    _state.update { it.copy(snackbarMessage = err.message ?: "Duplicate failed") }
                }
        }
    }

    fun requestDelete(project: StudioProject) {
        _state.update { it.copy(deleteTarget = project) }
    }

    fun dismissDelete() {
        _state.update { it.copy(deleteTarget = null) }
    }

    fun confirmDelete(project: StudioProject) {
        viewModelScope.launch {
            _state.update { it.copy(deleteTarget = null) }
            repo.deleteProject(project)
                .onSuccess {
                    refresh()
                    _state.update { it.copy(snackbarMessage = "Deleted ${project.name}") }
                }
                .onFailure { err ->
                    _state.update { it.copy(snackbarMessage = err.message ?: "Delete failed") }
                }
        }
    }

    fun clearSnackbar() {
        _state.update { it.copy(snackbarMessage = null) }
    }
}
