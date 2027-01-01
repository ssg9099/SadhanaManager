package com.ssg9099.sadhanamanager.worker

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract as Docs
import android.util.AtomicFile
import com.ssg9099.sadhanamanager.data.*
import com.ssg9099.sadhanamanager.repository.SadhanaRepository
import com.ssg9099.sadhanamanager.utils.ExportImportUtils
import java.io.File
import java.util.UUID
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

fun localBackup(context: Context) = AtomicFile(File(context.noBackupFilesDir,"daily.json"))

fun writeLocal(context: Context, json: String) {
    val file = localBackup(context)
    val out = file.startWrite()
    try {
        out.write(json.toByteArray())
        file.finishWrite(out)
    } catch (e: Exception) {
        file.failWrite(out)
        throw e
    }
}

fun readBackup(context: Context, uri: Uri): String {
    val input = requireNotNull(context.contentResolver.openInputStream(uri))
    return input.bufferedReader().use {
        val chunk = CharArray(8192)
        val result = StringBuilder()
        while (true) {
            val read = it.read(chunk)
            if (read < 0) break
            require(result.length + read <= 16_000_000)
            result.append(chunk,0,read)
        }
        result.toString()
    }
}

private val syncLock = Mutex()

// Each installation writes its own snapshots. Never overwrite another device's file.
suspend fun syncFolder(context: Context, o: Options): Int = syncLock.withLock {
    val repo = SadhanaRepository(context)
    val prefs = context.getSharedPreferences("folder",Context.MODE_PRIVATE)
    val device = prefs.getString("id",null) ?: UUID.randomUUID().toString().also {
        prefs.edit().putString("id",it).apply()
    }
    val tree = Uri.parse(o.syncUri)
    val resolver = context.contentResolver
    val id = Docs.getTreeDocumentId(tree)
    val root = Docs.buildDocumentUriUsingTree(tree,id)
    val files = mutableListOf<Pair<String,Uri>>()
    val columns = arrayOf(Docs.Document.COLUMN_DISPLAY_NAME,Docs.Document.COLUMN_DOCUMENT_ID)
    requireNotNull(resolver.query(Docs.buildChildDocumentsUriUsingTree(tree,id),columns,null,null,null)).use {
        while (it.moveToNext()) {
            val name = it.getString(0) ?: continue
            if (name.matches(Regex("Sadhana-[a-f0-9-]{36}-[0-9]{13}[.]json")))
                files.add(name to Docs.buildDocumentUriUsingTree(tree,it.getString(1)))
        }
    }
    var imported = 0
    for ((_,snapshots) in files.groupBy { it.first.substring(0,44) }) {
        val latest = snapshots.maxBy { it.first }
        imported += repo.dao.restoreMissing(ExportImportUtils.parse(readBackup(context,latest.second)))
    }
    val json = ExportImportUtils.exportToJson(repo.all())
    val name = "Sadhana-$device-${System.currentTimeMillis()}.json"
    val uri = requireNotNull(Docs.createDocument(resolver,root,"application/json",name))
    requireNotNull(resolver.openOutputStream(uri)).use { it.write(json.toByteArray()) }
    imported
}
