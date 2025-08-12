package io.sahil.callmonitorpoc;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import io.sahil.callmonitorpoc.db.NotificationDatabase;
import io.sahil.callmonitorpoc.db.NotificationEntity;

public class NotificationListener extends NotificationListenerService {
    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {

        String pkg = sbn.getPackageName();
        long postTime = sbn.getPostTime();
        int id = sbn.getId();
        String tag = sbn.getTag();

        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(postTime));

        Notification notification = sbn.getNotification();
        Bundle extras = notification.extras;

        String title = extras.getString(Notification.EXTRA_TITLE);
        String text = extras.getString(Notification.EXTRA_TEXT);
        String subText = extras.getString(Notification.EXTRA_SUB_TEXT);
        String bigText = extras.getString(Notification.EXTRA_BIG_TEXT);
        String infoText = extras.getString(Notification.EXTRA_INFO_TEXT);

        int priority = notification.priority;
        String priorityName = getPriorityName(priority);

        String category = notification.category;
        String categoryLabel = getCategoryLabel(category);

        int flags = notification.flags;

        String flagsLabel = getNotificationFlagsDescription(flags);

        Notification.Action[] actions = notification.actions;

        StringBuilder actionBuilder = new StringBuilder("{");
        if (actions != null) {
            for (int i=0; i<actions.length; i++) {
                actionBuilder.append(actions[i].title);
                if (i != actions.length - 1) {
                    actionBuilder.append(", ");
                }
            }
        }
        actionBuilder.append("}");

        NotificationEntity entity = new NotificationEntity(
                timestamp,
                pkg,
                title,
                text,
                id,
                tag,
                subText,
                bigText,
                infoText,
                categoryLabel,
                actionBuilder.toString(),
                flagsLabel,
                priorityName
        );

        NotificationDatabase db = NotificationDatabase.getInstance(getApplicationContext());
        new Thread(() -> {
            db.notificationDao().insert(entity);
        }).start();

    }

    public static String getCategoryLabel(String category) {
        if (category == null) return "UNKNOWN";

        switch (category) {
            case Notification.CATEGORY_CALL: return "CALL";
            case Notification.CATEGORY_MESSAGE: return "MESSAGE";
            case Notification.CATEGORY_ALARM: return "ALARM";
            case Notification.CATEGORY_EMAIL: return "EMAIL";
            case Notification.CATEGORY_EVENT: return "EVENT";
            case Notification.CATEGORY_PROMO: return "PROMO";
            case Notification.CATEGORY_ERROR: return "ERROR";
            case Notification.CATEGORY_PROGRESS: return "PROGRESS";
            case Notification.CATEGORY_SOCIAL: return "SOCIAL";
            case Notification.CATEGORY_TRANSPORT: return "TRANSPORT";
            case Notification.CATEGORY_SYSTEM: return "SYSTEM";
            case Notification.CATEGORY_SERVICE: return "SERVICE";
            case Notification.CATEGORY_RECOMMENDATION: return "RECOMMENDATION";
            case Notification.CATEGORY_STATUS: return "STATUS";
            case Notification.CATEGORY_NAVIGATION: return "NAVIGATION";
            case Notification.CATEGORY_REMINDER: return "REMINDER";
            default: return "UNKNOWN";
        }
    }

    public static String getPriorityName(int priority) {
        switch (priority) {
            case Notification.PRIORITY_MIN:
                return "MIN";
            case Notification.PRIORITY_LOW:
                return "LOW";
            case Notification.PRIORITY_DEFAULT:
                return "DEFAULT";
            case Notification.PRIORITY_HIGH:
                return "HIGH";
            case Notification.PRIORITY_MAX:
                return "MAX";
            default:
                return "UNKNOWN";
        }
    }

    public static String getNotificationFlagsDescription(int flags) {
        List<String> descriptions = new ArrayList<>();

        if ((flags & Notification.FLAG_ONGOING_EVENT) != 0) descriptions.add("ONGOING_EVENT");
        if ((flags & Notification.FLAG_NO_CLEAR) != 0) descriptions.add("NO_CLEAR");
        if ((flags & Notification.FLAG_FOREGROUND_SERVICE) != 0) descriptions.add("FOREGROUND_SERVICE");
        if ((flags & Notification.FLAG_AUTO_CANCEL) != 0) descriptions.add("AUTO_CANCEL");
        if ((flags & Notification.FLAG_ONLY_ALERT_ONCE) != 0) descriptions.add("ONLY_ALERT_ONCE");
        if ((flags & Notification.FLAG_INSISTENT) != 0) descriptions.add("INSISTENT");
        if ((flags & Notification.FLAG_HIGH_PRIORITY) != 0) descriptions.add("HIGH_PRIORITY");
        if ((flags & Notification.FLAG_SHOW_LIGHTS) != 0) descriptions.add("SHOW_LIGHTS");
        if ((flags & Notification.FLAG_GROUP_SUMMARY) != 0) descriptions.add("GROUP_SUMMARY");
        if ((flags & Notification.FLAG_LOCAL_ONLY) != 0) descriptions.add("LOCAL_ONLY");

        return TextUtils.join(", ", descriptions);
    }



}
