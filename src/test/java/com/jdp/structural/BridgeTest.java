package com.jdp.structural;

import com.jdp.structural.bridge.DeliveryResult;
import com.jdp.structural.bridge.EmailChannel;
import com.jdp.structural.bridge.MarketingNotification;
import com.jdp.structural.bridge.Notification;
import com.jdp.structural.bridge.PushChannel;
import com.jdp.structural.bridge.SmsChannel;
import com.jdp.structural.bridge.UrgentAlertNotification;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BridgeTest {

    @Test
    void urgentAlertWorksAcrossDifferentChannelsWithoutClassExplosion() {
        Notification smsAlert = new UrgentAlertNotification(new SmsChannel());
        Notification pushAlert = new UrgentAlertNotification(new PushChannel());

        DeliveryResult smsResult = smsAlert.dispatch("+905551112233", "Sunucu yanıt vermiyor");
        DeliveryResult pushResult = pushAlert.dispatch("device-token-42", "Sunucu yanıt vermiyor");

        assertTrue(smsResult.delivered());
        assertEquals("SMS", smsResult.channelName());
        assertTrue(smsResult.formattedPayload().contains("[ACİL UYARI]"));
        assertTrue(smsResult.formattedPayload().contains("SUNUCU YANIT VERMİYOR"));

        assertTrue(pushResult.delivered());
        assertEquals("PUSH", pushResult.channelName());
        assertTrue(pushResult.formattedPayload().contains("device-token-42"));
    }

    @Test
    void marketingNotificationUsesEmailChannelCleanly() {
        Notification emailCampaign = new MarketingNotification(new EmailChannel(), "YAZ2026");

        DeliveryResult result = emailCampaign.dispatch("mehmet@ornek.com", "Tüm kitaplarda %30 indirim");

        assertTrue(result.delivered());
        assertEquals("EMAIL", result.channelName());
        assertTrue(result.formattedPayload().contains("Fırsat Duyurusu"));
        assertTrue(result.formattedPayload().contains("#YAZ2026"));
    }
}
