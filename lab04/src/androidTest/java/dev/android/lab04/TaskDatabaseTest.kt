package dev.android.lab04

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import dev.android.lab04.data.*

class TaskDatabaseTest {
    @Test fun tasksPersistUpdateAndDelete() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "test-tasks-${System.nanoTime()}.db"
        fun open() = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
        var db = open()
        try {
            val title = "Title" + "a".repeat(300) + "END"
            val id = db.taskDao().insert(Task(title = title))
            val task = db.taskDao().observeAll().first().single()
            assertEquals(id, task.id)
            db.taskDao().update(task.copy(isDone = true))
            db.close(); db = open()
            val restored = db.taskDao().observeAll().first().single()
            assertTrue(restored.isDone)
            assertEquals(title, restored.title)
            db.taskDao().delete(restored)
            assertTrue(db.taskDao().observeAll().first().isEmpty())
        } finally { db.close(); context.deleteDatabase(name) }
    }
}
