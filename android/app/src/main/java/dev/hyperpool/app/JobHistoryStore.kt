package dev.hyperpool.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Optional, local-only history for provider calls. No job data is uploaded by this store. */
internal class JobHistoryStore(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    private val outputVault = JobOutputVault()

    override fun onCreate(database: SQLiteDatabase) {
        database.execSQL(
            "CREATE TABLE $TABLE_JOBS (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "provider TEXT NOT NULL, command TEXT NOT NULL, state TEXT NOT NULL, " +
                "output TEXT NOT NULL DEFAULT '', output_ciphertext TEXT NOT NULL DEFAULT '', error INTEGER NOT NULL, " +
                "created_at INTEGER NOT NULL DEFAULT 0)",
        )
    }

    override fun onUpgrade(database: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            database.execSQL("ALTER TABLE $TABLE_JOBS ADD COLUMN output_ciphertext TEXT NOT NULL DEFAULT ''")
            val rows = mutableListOf<Pair<Long, String>>()
            database.query(TABLE_JOBS, arrayOf("id", "output"), null, null, null, null, "id ASC").use { cursor ->
                while (cursor.moveToNext()) rows += cursor.getLong(0) to cursor.getString(1).orEmpty()
            }
            rows.forEach { (id, output) ->
                val values = ContentValues().apply {
                    put("output", "")
                    put("output_ciphertext", outputVault.seal(output))
                }
                database.update(TABLE_JOBS, values, "id=?", arrayOf(id.toString()))
            }
        }
        if (oldVersion < 3) {
            database.execSQL("ALTER TABLE $TABLE_JOBS ADD COLUMN created_at INTEGER NOT NULL DEFAULT 0")
            database.execSQL("UPDATE $TABLE_JOBS SET created_at=${System.currentTimeMillis()} WHERE created_at=0")
        }
    }

    fun loadRecent(limit: Int = MAX_JOBS): List<JobRun> {
        val result = mutableListOf<JobRun>()
        readableDatabase.query(
            TABLE_JOBS,
            arrayOf("provider", "command", "state", "output", "output_ciphertext", "error"),
            null,
            null,
            null,
            null,
            "id DESC",
            limit.toString(),
        ).use { cursor ->
            while (cursor.moveToNext()) result += cursor.toJobRun()
        }
        return result
    }

    fun saveRecent(jobs: List<JobRun>) {
        val database = writableDatabase
        database.beginTransaction()
        try {
            database.delete(TABLE_JOBS, null, null)
            jobs.take(MAX_JOBS).asReversed().forEach { database.insertOrThrow(TABLE_JOBS, null, it.toValues()) }
            database.setTransactionSuccessful()
        } finally {
            database.endTransaction()
        }
    }

    fun append(job: JobRun) {
        writableDatabase.insertOrThrow(TABLE_JOBS, null, job.toValues())
        writableDatabase.execSQL(
            "DELETE FROM $TABLE_JOBS WHERE id NOT IN (SELECT id FROM $TABLE_JOBS ORDER BY id DESC LIMIT $MAX_JOBS)",
        )
    }

    fun clear() {
        writableDatabase.delete(TABLE_JOBS, null, null)
        outputVault.clearKey()
    }

    private fun ContentValues.putJob(job: JobRun) {
        put("provider", job.provider)
        put("command", job.command)
        put("state", job.state)
        put("output", "")
        put("output_ciphertext", outputVault.seal(job.output))
        put("error", if (job.error) 1 else 0)
        put("created_at", job.createdAtMillis)
    }

    private fun JobRun.toValues() = ContentValues().also { it.putJob(this) }

    private fun android.database.Cursor.toJobRun() = JobRun(
        provider = getString(getColumnIndexOrThrow("provider")),
        command = getString(getColumnIndexOrThrow("command")),
        state = getString(getColumnIndexOrThrow("state")),
        output = getString(getColumnIndexOrThrow("output_ciphertext"))
            .takeIf { it.isNotBlank() }
            ?.let(outputVault::open)
            ?: getString(getColumnIndexOrThrow("output")),
        error = getInt(getColumnIndexOrThrow("error")) != 0,
        createdAtMillis = getLong(getColumnIndexOrThrow("created_at")).takeIf { it > 0L } ?: System.currentTimeMillis(),
    )

    private companion object {
        const val DATABASE_NAME = "hyperpool_job_history.db"
        const val DATABASE_VERSION = 3
        const val TABLE_JOBS = "jobs"
        const val MAX_JOBS = 100
    }
}
