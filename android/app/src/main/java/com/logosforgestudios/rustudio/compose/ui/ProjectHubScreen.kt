package com.logosforgestudios.rustudio.compose.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.logosforgestudios.rustudio.compose.data.ProjectCategory
import com.logosforgestudios.rustudio.compose.data.ProjectKind
import com.logosforgestudios.rustudio.compose.data.ProjectTemplate
import com.logosforgestudios.rustudio.compose.data.StudioProject
import com.logosforgestudios.rustudio.compose.theme.GothicPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProjectHubScreen(
    viewModel: ProjectHubViewModel,
    onOpenProject: (StudioProject) -> Unit,
    onEnterStudio: () -> Unit,
    onRequestImport: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GothicAmbientCanvas()

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                GothicFloatingActionDock(
                    onNewProject = { viewModel.openCreateDialog() },
                    onImport = onRequestImport,
                    onEnterStudio = onEnterStudio
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = GothicPalette.Velvet.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GothicPalette.Hairline)
                    ) {
                        Text(
                            text = "v1.1.2-r7",
                            style = MaterialTheme.typography.labelSmall,
                            color = GothicPalette.SilverText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GothicCircleAction(
                            icon = if (state.searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "Search",
                            onClick = { viewModel.toggleSearch() }
                        )
                        GothicCircleAction(
                            icon = Icons.Rounded.SwapVert,
                            contentDescription = "Sort",
                            onClick = { viewModel.cycleSort() }
                        )
                        GothicCircleAction(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = "Refresh",
                            onClick = { viewModel.refresh() }
                        )
                    }
                }

                AnimatedCursiveHeader(projectCount = state.projects.size)

                AnimatedVisibility(
                    visible = state.searchExpanded,
                    enter = fadeIn() + expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.updateSearch(it) },
                        placeholder = {
                            Text("Search places, models, folders...", color = GothicPalette.AshMuted)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GothicPalette.BoneWhite,
                            unfocusedBorderColor = GothicPalette.Hairline,
                            focusedContainerColor = GothicPalette.Velvet,
                            unfocusedContainerColor = GothicPalette.Obsidian,
                            focusedTextColor = GothicPalette.BoneWhite,
                            unfocusedTextColor = GothicPalette.BoneWhite,
                            cursorColor = GothicPalette.BoneWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ProjectCategory.entries) { cat ->
                        val selected = state.category == cat
                        Surface(
                            onClick = { viewModel.selectCategory(cat) },
                            shape = RoundedCornerShape(50),
                            color = if (selected) GothicPalette.BoneWhite else GothicPalette.Velvet.copy(alpha = 0.9f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) GothicPalette.PureIvory else GothicPalette.Hairline
                            )
                        ) {
                            Text(
                                text = cat.label.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) GothicPalette.VoidBlack else GothicPalette.SilverText,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                            )
                        }
                    }

                    item {
                        Surface(
                            onClick = { viewModel.cycleSort() },
                            shape = RoundedCornerShape(50),
                            color = GothicPalette.Obsidian.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, GothicPalette.Hairline)
                        ) {
                            Text(
                                text = "SORT: ${state.sort.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GothicPalette.AshMuted,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                if (state.category == ProjectCategory.TEMPLATES) {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(state.templates, key = { it.id }) { tpl ->
                            GothicTemplateCard(
                                template = tpl,
                                onSelect = { viewModel.openCreateDialog(tpl) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(18.dp)) }
                    }
                } else {
                    val visible = state.visibleProjects
                    if (!state.isLoading && visible.isEmpty()) {
                        GothicEmptyState(
                            hasSearch = state.searchQuery.isNotBlank(),
                            onCreateNew = { viewModel.openCreateDialog() },
                            onImport = onRequestImport,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            itemsIndexed(visible, key = { _, item -> item.id }) { _, project ->
                                GothicProjectCard(
                                    project = project,
                                    onOpen = { onOpenProject(project) },
                                    onRename = { viewModel.requestRename(project) },
                                    onDuplicate = { viewModel.duplicateProject(project) },
                                    onDelete = { viewModel.requestDelete(project) }
                                )
                            }
                            item { Spacer(modifier = Modifier.height(18.dp)) }
                        }
                    }
                }
            }
        }
    }

    state.createDialogTemplate?.let { tpl ->
        CreateProjectDialog(
            template = tpl,
            onDismiss = { viewModel.dismissCreateDialog() },
            onConfirm = { name ->
                viewModel.createProject(name, tpl, onOpenProject)
            }
        )
    }

    state.renameTarget?.let { target ->
        RenameProjectDialog(
            project = target,
            onDismiss = { viewModel.dismissRename() },
            onConfirm = { newName -> viewModel.confirmRename(target, newName) }
        )
    }

    state.deleteTarget?.let { target ->
        DeleteProjectDialog(
            project = target,
            onDismiss = { viewModel.dismissDelete() },
            onConfirm = { viewModel.confirmDelete(target) }
        )
    }
}

@Composable
private fun GothicCircleAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = GothicPalette.Velvet.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, GothicPalette.Hairline),
        modifier = Modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = GothicPalette.BoneWhite,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun GothicProjectCard(
    project: StudioProject,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "card_press"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = GothicPalette.CryptSurface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, if (pressed) GothicPalette.BoneWhite else GothicPalette.Hairline),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onOpen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GothicPalette.Obsidian),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (project.kind == ProjectKind.PLACE) Icons.Rounded.Public else Icons.Rounded.Layers,
                    contentDescription = null,
                    tint = GothicPalette.BoneWhite,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = GothicPalette.BoneWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = GothicPalette.ElevatedSlate,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = project.extension,
                            style = MaterialTheme.typography.labelSmall,
                            color = GothicPalette.BoneWhite,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${project.folderLabel} · ${formatSize(project.sizeBytes)} · ${formatDate(project.lastModifiedMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GothicPalette.AshMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Options",
                        tint = GothicPalette.SilverText
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = GothicPalette.ElevatedSlate
                ) {
                    DropdownMenuItem(
                        text = { Text("Rename", color = GothicPalette.BoneWhite) },
                        leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, null, tint = GothicPalette.SilverText) },
                        onClick = {
                            menuOpen = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Duplicate", color = GothicPalette.BoneWhite) },
                        leadingIcon = { Icon(Icons.Rounded.ContentCopy, null, tint = GothicPalette.SilverText) },
                        onClick = {
                            menuOpen = false
                            onDuplicate()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = GothicPalette.BoneWhite) },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = GothicPalette.SilverText) },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GothicTemplateCard(
    template: ProjectTemplate,
    onSelect: () -> Unit
) {
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(22.dp),
        color = GothicPalette.Velvet.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, GothicPalette.Hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GothicPalette.ElevatedSlate),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = GothicPalette.BoneWhite,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = GothicPalette.BoneWhite
                    )
                    Surface(
                        color = GothicPalette.Obsidian,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, GothicPalette.Hairline)
                    ) {
                        Text(
                            text = template.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = GothicPalette.SilverText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = template.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GothicPalette.AshMuted
                )
            }
        }
    }
}

@Composable
private fun GothicEmptyState(
    hasSearch: Boolean,
    onCreateNew: () -> Unit,
    onImport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.FolderOpen,
            contentDescription = null,
            tint = GothicPalette.SilverRim,
            modifier = Modifier.size(46.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (hasSearch) "No matching workspaces" else "Your vault is empty",
            style = MaterialTheme.typography.headlineSmall,
            color = GothicPalette.BoneWhite
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (hasSearch) {
                "Try a different filter or search phrase."
            } else {
                "Forge a new place from a template or import an .rbxl / .rbxm file."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = GothicPalette.AshMuted
        )
        if (!hasSearch) {
            Spacer(modifier = Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    onClick = onCreateNew,
                    shape = RoundedCornerShape(50),
                    color = GothicPalette.BoneWhite
                ) {
                    Text(
                        text = "NEW PLACE",
                        style = MaterialTheme.typography.labelLarge,
                        color = GothicPalette.VoidBlack,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp)
                    )
                }
                Surface(
                    onClick = onImport,
                    shape = RoundedCornerShape(50),
                    color = GothicPalette.CryptSurface,
                    border = BorderStroke(1.dp, GothicPalette.SilverRim)
                ) {
                    Text(
                        text = "IMPORT",
                        style = MaterialTheme.typography.labelLarge,
                        color = GothicPalette.BoneWhite,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GothicFloatingActionDock(
    onNewProject: () -> Unit,
    onImport: () -> Unit,
    onEnterStudio: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = GothicPalette.Obsidian.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, GothicPalette.Hairline),
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onNewProject,
                    shape = RoundedCornerShape(24.dp),
                    color = GothicPalette.BoneWhite
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = GothicPalette.VoidBlack, modifier = Modifier.size(18.dp))
                        Text("NEW", style = MaterialTheme.typography.labelLarge, color = GothicPalette.VoidBlack)
                    }
                }

                Surface(
                    onClick = onImport,
                    shape = RoundedCornerShape(24.dp),
                    color = GothicPalette.CryptSurface,
                    border = BorderStroke(1.dp, GothicPalette.Hairline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.FileUpload, null, tint = GothicPalette.BoneWhite, modifier = Modifier.size(18.dp))
                        Text("IMPORT", style = MaterialTheme.typography.labelLarge, color = GothicPalette.BoneWhite)
                    }
                }

                Surface(
                    onClick = onEnterStudio,
                    shape = RoundedCornerShape(24.dp),
                    color = GothicPalette.ElevatedSlate,
                    border = BorderStroke(1.dp, GothicPalette.SilverRim)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = GothicPalette.BoneWhite, modifier = Modifier.size(18.dp))
                        Text("STUDIO", style = MaterialTheme.typography.labelLarge, color = GothicPalette.BoneWhite)
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateProjectDialog(
    template: ProjectTemplate,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(template.title) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GothicPalette.Velvet,
        title = { Text("New Workspace", style = MaterialTheme.typography.headlineSmall, color = GothicPalette.BoneWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Template: ${template.title}", style = MaterialTheme.typography.labelSmall, color = GothicPalette.AshMuted)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("Project name", color = GothicPalette.AshMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GothicPalette.BoneWhite,
                        unfocusedBorderColor = GothicPalette.Hairline,
                        focusedTextColor = GothicPalette.BoneWhite,
                        unfocusedTextColor = GothicPalette.BoneWhite,
                        cursorColor = GothicPalette.BoneWhite
                    )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }) {
                Text("CREATE", color = GothicPalette.BoneWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = GothicPalette.AshMuted)
            }
        }
    )
}

@Composable
private fun RenameProjectDialog(
    project: StudioProject,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(project.name) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GothicPalette.Velvet,
        title = { Text("Rename Workspace", style = MaterialTheme.typography.headlineSmall, color = GothicPalette.BoneWhite) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GothicPalette.BoneWhite,
                    unfocusedBorderColor = GothicPalette.Hairline,
                    focusedTextColor = GothicPalette.BoneWhite,
                    unfocusedTextColor = GothicPalette.BoneWhite,
                    cursorColor = GothicPalette.BoneWhite
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }) {
                Text("RENAME", color = GothicPalette.BoneWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = GothicPalette.AshMuted)
            }
        }
    )
}

@Composable
private fun DeleteProjectDialog(
    project: StudioProject,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GothicPalette.Velvet,
        title = { Text("Delete Workspace", style = MaterialTheme.typography.headlineSmall, color = GothicPalette.BoneWhite) },
        text = {
            Text(
                "Permanently delete \"${project.name}.${project.extension.lowercase()}\" from device storage?",
                style = MaterialTheme.typography.bodyMedium,
                color = GothicPalette.SilverText
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("DELETE", color = GothicPalette.BoneWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = GothicPalette.AshMuted)
            }
        }
    )
}

private fun formatSize(bytes: Long): String {
    if (bytes < 1024L) return "${bytes}B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    return String.format(Locale.US, "%.2f MB", mb)
}

private fun formatDate(ms: Long): String {
    if (ms <= 0L) return ""
    val fmt = SimpleDateFormat("MMM d", Locale.US)
    return fmt.format(Date(ms))
}
