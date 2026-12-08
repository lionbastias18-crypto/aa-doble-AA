package com.logosforgestudios.rustudio.compose

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.StrictMode
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.logosforgestudios.rustudio.RustudioActivity
import com.logosforgestudios.rustudio.compose.data.StudioProject
import com.logosforgestudios.rustudio.compose.theme.RustudioGothicTheme
import com.logosforgestudios.rustudio.compose.ui.ProjectHubScreen
import com.logosforgestudios.rustudio.compose.ui.ProjectHubViewModel

class ProjectHubActivity : ComponentActivity() {
    private val viewModel: ProjectHubViewModel by viewModels()

    private val importLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importFile(uri) { imported ->
                launchStudioWithProject(imported)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            RustudioGothicTheme {
                ProjectHubScreen(
                    viewModel = viewModel,
                    onOpenProject = { launchStudioWithProject(it) },
                    onEnterStudio = { launchStudioBlank() },
                    onRequestImport = { importLauncher.launch(arrayOf("*/*")) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    private fun launchStudioWithProject(project: StudioProject) {
        val prevPolicy = StrictMode.getVmPolicy()
        try {
            StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().build())
            val intent = Intent(this, RustudioActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = Uri.fromFile(project.file)
            }
            startActivity(intent)
        } finally {
            StrictMode.setVmPolicy(prevPolicy)
        }
    }

    private fun launchStudioBlank() {
        val intent = Intent(this, RustudioActivity::class.java)
        startActivity(intent)
    }
}
