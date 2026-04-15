package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

/** Database operations for {@link CircleMember} records. */
@Dao
public interface CircleMemberDao {

    @Insert
    void insert(CircleMember member);

    @Delete
    void delete(CircleMember member);

    @Query("SELECT * FROM circle_members WHERE circle_id = :circleId ORDER BY is_owner DESC, joined_at ASC")
    LiveData<List<CircleMember>> getMembersForCircle(int circleId);

    @Query("SELECT COUNT(*) FROM circle_members WHERE circle_id = :circleId")
    int countForCircle(int circleId);

    @Query("UPDATE circle_members SET last_check_in_at = :timestamp WHERE id = :memberId")
    void updateLastCheckIn(int memberId, long timestamp);

    /** Returns every member across all circles — used by the inactivity background check. */
    @Query("SELECT * FROM circle_members")
    List<CircleMember> getAllSync();
}
