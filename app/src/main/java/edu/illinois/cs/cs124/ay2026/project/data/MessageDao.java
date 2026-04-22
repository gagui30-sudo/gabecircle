package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

/** Database operations for private {@link Message} records. */
@Dao
public interface MessageDao {

    @Insert
    void insert(Message message);

    /** Full conversation thread with a member, oldest first. */
    @Query("SELECT * FROM messages WHERE member_id = :memberId ORDER BY timestamp ASC")
    LiveData<List<Message>> getConversation(String memberId);

    /** Most recent message per member — used for conversation list previews. */
    @Query("SELECT * FROM messages WHERE member_id = :memberId ORDER BY timestamp DESC LIMIT 1")
    Message getLastMessageSync(String memberId);

    /** UIDs of all members the user has exchanged at least one message with. */
    @Query("SELECT DISTINCT member_id FROM messages")
    List<String> getMemberIdsWithConversations();
}
