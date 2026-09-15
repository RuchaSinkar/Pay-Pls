package com.example.paypls.service;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    public void sendPaymentRequestNotification(String fcmToken, String payeeName, String amount) {
        if (fcmToken == null || fcmToken.isBlank()) {
            // no token registered yet — skip silently instead of crashing the whole request flow
            return;
        }

        Notification notification = Notification.builder()
                .setTitle("Payment request")
                .setBody("Your child wants to pay ₹" + amount + " to " + payeeName)
                .build();

        Message message = Message.builder()
                .setToken(fcmToken)
                .setNotification(notification)
                .build();

        try {
            FirebaseMessaging.getInstance().send(message);
        } catch (FirebaseMessagingException e) {
            // log it — don't let a notification failure break the payment request flow itself
            System.err.println("Failed to send FCM notification: " + e.getMessage());
        }
    }
}