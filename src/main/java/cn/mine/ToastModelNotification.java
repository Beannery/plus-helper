package cn.mine;

import com.intellij.notification.Notification;
import com.intellij.notification.NotificationType;

/**
 * @author spleaner
 */
public class ToastModelNotification extends Notification {
    public ToastModelNotification(String msg) {
        super( "DatabaseViewPopupMenu", msg,
                NotificationType.INFORMATION);
    }
}
