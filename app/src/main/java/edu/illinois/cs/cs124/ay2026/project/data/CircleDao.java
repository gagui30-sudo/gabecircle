package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

/** Database operations for {@link Circle} records. */
@Dao
public interface CircleDao {

    @Insert
    void insert(Circle circle);

    @Delete
    void delete(Circle circle);

    @Query("SELECT * FROM circles ORDER BY id ASC")
    LiveData<List<Circle>> getAll();

    @Query("SELECT * FROM circles WHERE id = :id LIMIT 1")
    Circle getByIdSync(int id);

    @Query("SELECT * FROM circles ORDER BY id ASC")
    java.util.List<Circle> getAllSync();

    @Query("SELECT COUNT(*) FROM circles")
    int count();

    @Query("DELETE FROM circles")
    void deleteAll();
}
