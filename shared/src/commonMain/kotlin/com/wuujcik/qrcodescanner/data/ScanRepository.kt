package com.wuujcik.qrcodescanner.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.wuujcik.qrcodescanner.db.History
import com.wuujcik.qrcodescanner.db.LastScan
import com.wuujcik.qrcodescanner.db.QRDatabase
import com.wuujcik.qrcodescanner.model.QrContent
import com.wuujcik.qrcodescanner.model.ScanRecord
import com.wuujcik.qrcodescanner.platform.currentTimeMillis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ScanRepository(database: QRDatabase) {

    private val queries = database.scansQueries

    val lastScan: Flow<ScanRecord?> = queries.selectLastScan()
        .asFlow()
        .mapToOneOrNull(Dispatchers.IO)
        .map { row -> row?.toRecord() }

    val history: Flow<List<ScanRecord>> = queries.selectHistory()
        .asFlow()
        .mapToList(Dispatchers.IO)
        .map { rows -> rows.map { it.toRecord() } }

    suspend fun saveLast(rawValue: String) = withContext(Dispatchers.IO) {
        queries.upsertLastScan(content = rawValue, createdAt = currentTimeMillis())
    }

    suspend fun setLast(record: ScanRecord) = withContext(Dispatchers.IO) {
        queries.upsertLastScan(content = record.content.rawValue, createdAt = record.createdAt)
    }

    suspend fun clearLast() = withContext(Dispatchers.IO) {
        queries.clearLastScan()
    }

    suspend fun saveToHistory(record: ScanRecord) = withContext(Dispatchers.IO) {
        queries.insertHistory(content = record.content.rawValue, createdAt = record.createdAt)
    }

    suspend fun deleteFromHistory(id: Long) = withContext(Dispatchers.IO) {
        queries.deleteHistoryItem(id)
    }

    private fun LastScan.toRecord() = ScanRecord(id, QrContent.parse(content), createdAt)
    private fun History.toRecord() = ScanRecord(id, QrContent.parse(content), createdAt)
}
