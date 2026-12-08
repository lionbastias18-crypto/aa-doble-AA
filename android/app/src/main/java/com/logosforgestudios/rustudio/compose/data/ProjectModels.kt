package com.logosforgestudios.rustudio.compose.data

import java.io.File

enum class ProjectKind(val badge: String) {
    PLACE("PLACE"),
    MODEL("MODEL")
}

enum class ProjectCategory(val label: String) {
    ALL("All"),
    PLACES("Places"),
    MODELS("Models"),
    TEMPLATES("Templates")
}

enum class ProjectSort(val label: String) {
    RECENT("Recent"),
    NAME("Name"),
    SIZE("Size")
}

data class StudioProject(
    val id: String,
    val name: String,
    val file: File,
    val extension: String,
    val kind: ProjectKind,
    val folderLabel: String,
    val sizeBytes: Long,
    val lastModifiedMs: Long
)

data class ProjectTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String
)

val DefaultStudioTemplates = listOf(
    ProjectTemplate(
        id = "baseplate",
        title = "Obsidian Baseplate",
        subtitle = "Clean 512x512 dark matte baseplate with spawn and neutral lighting",
        badge = "PLACE"
    ),
    ProjectTemplate(
        id = "classic_baseplate",
        title = "Classic Baseplate",
        subtitle = "Standard stud baseplate ready for scripting and quick prototyping",
        badge = "PLACE"
    ),
    ProjectTemplate(
        id = "monolith_stage",
        title = "Animation Stage",
        subtitle = "Minimal studio floor tuned for rig posing and plugin workflows",
        badge = "STAGE"
    ),
    ProjectTemplate(
        id = "empty_void",
        title = "Empty Void",
        subtitle = "Bare DataModel with Workspace, Lighting, and ReplicatedStorage",
        badge = "BLANK"
    )
)
