package bg.liftlog.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "exercises", foreignKeys = @ForeignKey(entity = Plan.class,
        parentColumns = "id", childColumns = "planId", onDelete = ForeignKey.CASCADE),
        indices = @Index("planId"))
public class Exercise {
    @PrimaryKey(autoGenerate = true) public long id;
    public long planId;
    @NonNull public String name = "";
}
