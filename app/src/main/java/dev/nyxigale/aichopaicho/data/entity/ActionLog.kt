package dev.nyxigale.aichopaicho.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.firebase.firestore.PropertyName
import java.util.UUID

@Entity(
    tableName = "action_logs",
    foreignKeys = [
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index(value = ["userId"]), Index(value = ["timestamp"])]
)
data class ActionLog(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String?,
    val action: String, // e.g., "Transaction Added", "Record Deleted", "Sign In"
    val details: String?, // e.g., "Added lent record of 500 to Alice"
    val timestamp: Long = System.currentTimeMillis(),
    @get:PropertyName("deleted")
    val isDeleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    // Default constructor for Firestore/Room
    constructor() : this(
        id = UUID.randomUUID().toString(),
        userId = null,
        action = "",
        details = null,
        timestamp = System.currentTimeMillis(),
        isDeleted = false,
        updatedAt = System.currentTimeMillis()
    )
}
