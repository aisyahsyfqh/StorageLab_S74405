package com.example.storagelab_s74405

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {

    @Insert
    suspend fun insert(s: Student)

    @Update
    suspend fun update(s: Student)

    @Delete
    suspend fun delete(s: Student)

    @Query("SELECT * FROM students")
    fun all(): Flow<List<Student>>

    @Query("""
        SELECT * FROM students
        WHERE name LIKE '%' || :term || '%'
        ORDER BY name
    """)
    fun search(term: String): Flow<List<Student>>

    @Query("SELECT COUNT(*) FROM students")
    fun countNow(): Int
}
