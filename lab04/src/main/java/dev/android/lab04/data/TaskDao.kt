package dev.android.lab04.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface TaskDao {
    @Insert suspend fun insert(task: Task): Long
    @Update suspend fun update(task: Task)
    @Delete suspend fun delete(task: Task)
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC, id DESC") fun observeAll(): Flow<List<Task>>
}
