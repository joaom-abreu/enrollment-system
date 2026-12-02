package dev.joaomario.enrollment.repository;

import dev.joaomario.enrollment.model.BillingNotification;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BillingNotificationRepository extends MongoRepository<BillingNotification, String> {

    List<BillingNotification> findAllByOrderBySentAtDesc();
}
