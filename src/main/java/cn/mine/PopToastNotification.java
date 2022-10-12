package cn.mine;

import com.intellij.notification.Notification;
import com.intellij.notification.NotificationType;
import com.intellij.notification.Notifications;

/**
 * @author spleaner
 */
public class PopToastNotification extends Notification {
    public PopToastNotification(String msg) {
        super(Notifications.SYSTEM_MESSAGES_GROUP_ID, "提示", msg,
                NotificationType.INFORMATION);
    }
}
