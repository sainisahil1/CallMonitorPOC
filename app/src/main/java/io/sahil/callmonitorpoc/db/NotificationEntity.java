package io.sahil.callmonitorpoc.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Notifications")
public class NotificationEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String timestamp;
    public String packageName;
    public String title;
    public String text;
    public int notificationId;
    public String tag;
    public String subText;
    public String bigText;
    public String infoText;
    public String category;
    public String actions;
    public String flags;
    public String priority;

    public NotificationEntity(String timestamp, String packageName, String title, String text, int notificationId, String tag, String subText, String bigText, String infoText, String category, String actions, String flags, String priority) {
        this.timestamp = timestamp;
        this.packageName = packageName;
        this.title = title;
        this.text = text;
        this.notificationId = notificationId;
        this.tag = tag;
        this.subText = subText;
        this.bigText = bigText;
        this.infoText = infoText;
        this.category = category;
        this.actions = actions;
        this.flags = flags;
        this.priority = priority;
    }
}
