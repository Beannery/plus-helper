package cn.mine;

import com.intellij.notification.Notification;
import com.intellij.notification.NotificationType;
import com.intellij.notification.Notifications;

/**
 * @author spleaner
 */
public class ToastNotification extends Notification {
    public ToastNotification(String modelName) {
        super( "DatabaseViewPopupMenu", modelName+"模块的相关代码已生成，相关接口已成功上传至YApi",
                NotificationType.INFORMATION);

    }
}
