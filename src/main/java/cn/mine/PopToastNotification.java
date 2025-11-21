package cn.mine;

import com.intellij.notification.Notification;
import com.intellij.notification.NotificationType;
import com.intellij.notification.Notifications;

/**
 * @author spleaner
 */
public class PopToastNotification extends Notification {
    public PopToastNotification(String msg) {
        super( "DatabaseViewPopupMenu", msg,
                NotificationType.INFORMATION);
    }
}
