package dev.joaomario.enrollment.controller;

import dev.joaomario.enrollment.dto.billing.BillingNotificationResponse;
import dev.joaomario.enrollment.service.BillingNotifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/billing-notifications")
public class BillingNotificationController {

    private final BillingNotifier billingNotifier;

    public BillingNotificationController(BillingNotifier billingNotifier) {
        this.billingNotifier = billingNotifier;
    }

    @GetMapping
    public List<BillingNotificationResponse> list() {
        return billingNotifier.listSent();
    }
}
