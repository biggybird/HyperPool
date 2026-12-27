package dev.hyperpool.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Optional, local-only history for provider calls. No job data is uploaded by this store. */
internal class JobHistoryStore(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    override fun onCreate(database: SQLiteDatabase) {
        database.execSQL(
            "CREATE TABLE $TABLE_JOBS (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "provider TEXT NOT NULL, command TEXT NOT NULL, state TEXT NOT NULL, " +
                "output TEXT NOT NULL, error INTEGER NOT NULL)",
        )
    }

    override fun onUpgrade(database: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 1) onCreate(database)
    }

    fun loadRecent(limit: Int = MAX_JOBS): List<JobRun> {
        val result = mutableListOf<JobRun>()
        readableDatabase.query(
            TABLE_JOBS,
            arrayOf("provider", "command", "state", "output", "error"),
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
    }

    private fun ContentValues.putJob(job: JobRun) {
        put("provider", job.provider)
        put("command", job.command)
        put("state", job.state)
        put("output", job.output)
        put("error", if (job.error) 1 else 0)
    }

    private fun JobRun.toValues() = ContentValues().also { it.putJob(this) }

    private fun android.database.Cursor.toJobRun() = JobRun(
        provider = getString(getColumnIndexOrThrow("provider")),
        command = getString(getColumnIndexOrThrow("command")),
        state = getString(getColumnIndexOrThrow("state")),
        output = getString(getColumnIndexOrThrow("output")),
        error = getInt(getColumnIndexOrThrow("error")) != 0,
    )

    private companion object {
        const val DATABASE_NAME = "hyperpool_job_history.db"
        const val DATABASE_VERSION = 1
        const val TABLE_JOBS = "jobs"
        const val MAX_JOBS = 100
    }
}
