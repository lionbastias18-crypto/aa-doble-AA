package com.logosforgestudios.rustudio.compose.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ProjectRepository(private val context: Context) {

    fun resolveDataDir(): File {
        val ext = context.getExternalFilesDir(null)
        if (ext != null && (ext.exists() || ext.mkdirs()) && isWritable(ext)) {
            return ext
        }
        return context.filesDir.apply { mkdirs() }
    }

    private fun isWritable(dir: File): Boolean {
        return try {
            val probe = File(dir, ".rustudio-compose-probe")
            probe.writeText("")
            probe.delete()
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun placesDir(): File = File(resolveDataDir(), "Places").apply { mkdirs() }
    private fun importedDir(): File = File(resolveDataDir(), "Imported").apply { mkdirs() }
    private fun autosavesDir(): File = File(resolveDataDir(), "Autosaves")

    suspend fun loadProjects(): List<StudioProject> = withContext(Dispatchers.IO) {
        val root = resolveDataDir()
        val folders = listOf(
            "Places" to placesDir(),
            "Imported" to importedDir(),
            "Autosaves" to autosavesDir(),
            "Root" to root
        )
        val seen = HashSet<String>()
        val results = ArrayList<StudioProject>()
        val validExts = setOf("rbxl", "rbxlx", "rbxm", "rbxmx")

        for ((label, dir) in folders) {
            if (!dir.exists() || !dir.isDirectory) continue
            val children = dir.listFiles() ?: continue
            for (f in children) {
                if (!f.isFile) continue
                val ext = f.extension.lowercase()
                if (ext !in validExts) continue
                val canonical = try { f.canonicalPath } catch (_: Throwable) { f.absolutePath }
                if (!seen.add(canonical)) continue
                val kind = if (ext == "rbxl" || ext == "rbxlx") ProjectKind.PLACE else ProjectKind.MODEL
                results.add(
                    StudioProject(
                        id = canonical,
                        name = f.nameWithoutExtension.ifBlank { f.name },
                        file = f,
                        extension = ext.uppercase(),
                        kind = kind,
                        folderLabel = label,
                        sizeBytes = f.length(),
                        lastModifiedMs = f.lastModified()
                    )
                )
            }
        }
        results.sortedByDescending { it.lastModifiedMs }
    }

    suspend fun createFromTemplate(rawName: String, templateId: String): Result<StudioProject> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safe = sanitizeFileName(rawName.ifBlank { "Untitled" })
                val target = uniqueFile(placesDir(), safe, "rbxlx")
                target.writeText(buildTemplateXml(templateId))
                StudioProject(
                    id = target.canonicalPath,
                    name = target.nameWithoutExtension,
                    file = target,
                    extension = "RBXLX",
                    kind = ProjectKind.PLACE,
                    folderLabel = "Places",
                    sizeBytes = target.length(),
                    lastModifiedMs = target.lastModified()
                )
            }
        }

    suspend fun importFromUri(uri: Uri): Result<StudioProject> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            var displayName: String? = null
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) displayName = c.getString(idx)
                }
            }
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Unable to read selected file")
            val rawExt = displayName?.substringAfterLast('.', "")?.lowercase().orEmpty()
            val ext = when {
                rawExt in setOf("rbxl", "rbxlx", "rbxm", "rbxmx") -> rawExt
                bytes.startsWithAscii("<roblox!") -> "rbxm"
                else -> "rbxmx"
            }
            val stem = sanitizeFileName(
                displayName?.substringBeforeLast('.')?.ifBlank { "Imported" } ?: "Imported"
            )
            val target = uniqueFile(importedDir(), stem, ext)
            FileOutputStream(target).use { it.write(bytes) }
            val kind = if (ext == "rbxl" || ext == "rbxlx") ProjectKind.PLACE else ProjectKind.MODEL
            StudioProject(
                id = target.canonicalPath,
                name = target.nameWithoutExtension,
                file = target,
                extension = ext.uppercase(),
                kind = kind,
                folderLabel = "Imported",
                sizeBytes = target.length(),
                lastModifiedMs = target.lastModified()
            )
        }
    }

    suspend fun renameProject(project: StudioProject, newName: String): Result<StudioProject> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safe = sanitizeFileName(newName.trim())
                require(safe.isNotEmpty()) { "Project name cannot be empty" }
                val ext = project.file.extension.lowercase().ifBlank { "rbxlx" }
                val parent = project.file.parentFile ?: placesDir()
                val dest = File(parent, "$safe.$ext")
                require(!dest.exists() || dest.canonicalPath == project.file.canonicalPath) {
                    "A file with that name already exists"
                }
                check(project.file.renameTo(dest)) { "Failed to rename file" }
                project.copy(
                    id = dest.canonicalPath,
                    name = dest.nameWithoutExtension,
                    file = dest,
                    lastModifiedMs = dest.lastModified()
                )
            }
        }

    suspend fun duplicateProject(project: StudioProject): Result<StudioProject> =
        withContext(Dispatchers.IO) {
            runCatching {
                val parent = project.file.parentFile ?: placesDir()
                val ext = project.file.extension.lowercase().ifBlank { "rbxlx" }
                val dest = uniqueFile(parent, "${project.name} Copy", ext)
                project.file.copyTo(dest, overwrite = false)
                project.copy(
                    id = dest.canonicalPath,
                    name = dest.nameWithoutExtension,
                    file = dest,
                    sizeBytes = dest.length(),
                    lastModifiedMs = dest.lastModified()
                )
            }
        }

    suspend fun deleteProject(project: StudioProject): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            check(!project.file.exists() || project.file.delete()) { "Could not delete file" }
        }
    }

    private fun sanitizeFileName(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9._\\- ]"), "_").trim().ifBlank { "Untitled" }
    }

    private fun uniqueFile(dir: File, stem: String, ext: String): File {
        var candidate = File(dir, "$stem.$ext")
        var n = 2
        while (candidate.exists()) {
            candidate = File(dir, "$stem ($n).$ext")
            n++
        }
        return candidate
    }

    private fun ByteArray.startsWithAscii(prefix: String): Boolean {
        if (size < prefix.length) return false
        for (i in prefix.indices) {
            if (this[i].toInt() != prefix[i].code) return false
        }
        return true
    }

    private fun buildTemplateXml(templateId: String): String {
        val partBlock = when (templateId) {
            "empty_void" -> ""
            "monolith_stage" -> """
                <Item class="Part" referent="RBXSTAGE1">
                    <Properties>
                        <string name="Name">StageFloor</string>
                        <bool name="Anchored">true</bool>
                        <bool name="Locked">true</bool>
                        <CoordinateFrame name="CFrame">
                            <X>0</X><Y>-2</Y><Z>0</Z>
                            <R00>1</R00><R01>0</R01><R02>0</R02>
                            <R10>0</R10><R11>1</R11><R12>0</R12>
                            <R20>0</R20><R21>0</R21><R22>1</R22>
                        </CoordinateFrame>
                        <Vector3 name="size">
                            <X>256</X><Y>4</Y><Z>256</Z>
                        </Vector3>
                        <Color3uint8 name="Color3uint8">4280295462</Color3uint8>
                        <token name="Material">272</token>
                    </Properties>
                </Item>
            """.trimIndent()
            "classic_baseplate" -> """
                <Item class="Part" referent="RBXBASE1">
                    <Properties>
                        <string name="Name">Baseplate</string>
                        <bool name="Anchored">true</bool>
                        <bool name="Locked">true</bool>
                        <CoordinateFrame name="CFrame">
                            <X>0</X><Y>-8</Y><Z>0</Z>
                            <R00>1</R00><R01>0</R01><R02>0</R02>
                            <R10>0</R10><R11>1</R11><R12>0</R12>
                            <R20>0</R20><R21>0</R21><R22>1</R22>
                        </CoordinateFrame>
                        <Vector3 name="size">
                            <X>512</X><Y>16</Y><Z>512</Z>
                        </Vector3>
                        <Color3uint8 name="Color3uint8">4284703586</Color3uint8>
                    </Properties>
                </Item>
                <Item class="SpawnLocation" referent="RBXSPAWN1">
                    <Properties>
                        <string name="Name">SpawnLocation</string>
                        <bool name="Anchored">true</bool>
                        <CoordinateFrame name="CFrame">
                            <X>0</X><Y>0.5</Y><Z>0</Z>
                            <R00>1</R00><R01>0</R01><R02>0</R02>
                            <R10>0</R10><R11>1</R11><R12>0</R12>
                            <R20>0</R20><R21>0</R21><R22>1</R22>
                        </CoordinateFrame>
                        <Vector3 name="size">
                            <X>12</X><Y>1</Y><Z>12</Z>
                        </Vector3>
                    </Properties>
                </Item>
            """.trimIndent()
            else -> """
                <Item class="Part" referent="RBXOBS1">
                    <Properties>
                        <string name="Name">Baseplate</string>
                        <bool name="Anchored">true</bool>
                        <bool name="Locked">true</bool>
                        <CoordinateFrame name="CFrame">
                            <X>0</X><Y>-8</Y><Z>0</Z>
                            <R00>1</R00><R01>0</R01><R02>0</R02>
                            <R10>0</R10><R11>1</R11><R12>0</R12>
                            <R20>0</R20><R21>0</R21><R22>1</R22>
                        </CoordinateFrame>
                        <Vector3 name="size">
                            <X>512</X><Y>16</Y><Z>512</Z>
                        </Vector3>
                        <Color3uint8 name="Color3uint8">4279966494</Color3uint8>
                        <token name="Material">272</token>
                    </Properties>
                </Item>
                <Item class="SpawnLocation" referent="RBXSPAWN1">
                    <Properties>
                        <string name="Name">SpawnLocation</string>
                        <bool name="Anchored">true</bool>
                        <CoordinateFrame name="CFrame">
                            <X>0</X><Y>0.5</Y><Z>0</Z>
                            <R00>1</R00><R01>0</R01><R02>0</R02>
                            <R10>0</R10><R11>1</R11><R12>0</R12>
                            <R20>0</R20><R21>0</R21><R22>1</R22>
                        </CoordinateFrame>
                        <Vector3 name="size">
                            <X>12</X><Y>1</Y><Z>12</Z>
                        </Vector3>
                    </Properties>
                </Item>
            """.trimIndent()
        }
        return """
            <roblox version="4">
                <Item class="Workspace" referent="RBXWS0">
                    <Properties>
                        <string name="Name">Workspace</string>
                    </Properties>
                    $partBlock
                </Item>
                <Item class="Lighting" referent="RBXLGT0">
                    <Properties>
                        <string name="Name">Lighting</string>
                        <float name="ClockTime">14</float>
                        <float name="Brightness">2</float>
                    </Properties>
                </Item>
                <Item class="ReplicatedStorage" referent="RBXRS0">
                    <Properties>
                        <string name="Name">ReplicatedStorage</string>
                    </Properties>
                </Item>
                <Item class="ServerScriptService" referent="RBXSSS0">
                    <Properties>
                        <string name="Name">ServerScriptService</string>
                    </Properties>
                </Item>
                <Item class="StarterGui" referent="RBXSG0">
                    <Properties>
                        <string name="Name">StarterGui</string>
                    </Properties>
                </Item>
            </roblox>
        """.trimIndent()
    }
}
