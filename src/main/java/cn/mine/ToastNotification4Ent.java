package cn.mine;

import com.intellij.notification.Notification;
import com.intellij.notification.NotificationType;
import com.intellij.notification.Notifications;

/**
 * @author spleaner
 */
public class ToastNotification4Ent extends Notification {
    public ToastNotification4Ent(String modelName) {
        super(Notifications.SYSTEM_MESSAGES_GROUP_ID, "成功提示", modelName+"实体已经生成！",
                NotificationType.INFORMATION);
    }
}
