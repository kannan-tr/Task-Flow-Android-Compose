package com.example.taskflow.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

//CRUD operation
@Dao
interface TaskDAO {

    @Query("SELECT * FROM tasks ORDER BY taskCreatedAt DESC LIMIT 4")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addTask(task: TaskEntity)

//    @Upsert
//    suspend fun upsertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE taskId = :taskId")
    suspend fun deleteTask(taskId: Int)

    @Query(
        "SELECT * FROM tasks WHERE (:query = '' OR taskTitle LIKE '%' || :query || '%' " +
                "OR taskDescription LIKE '%' || :query || '%') ORDER BY taskCreatedAt DESC"
    )
    fun searchTasks(query: String): Flow<List<TaskEntity>>
}