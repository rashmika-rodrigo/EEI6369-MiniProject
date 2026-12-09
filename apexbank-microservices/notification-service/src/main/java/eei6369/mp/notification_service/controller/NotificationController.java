package eei6369.mp.notification_service.controller;

import eei6369.mp.notification_service.entity.NotificationLog;
import eei6369.mp.notification_service.repository.NotificationRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public NotificationLog sendNotification(@RequestBody NotificationLog log) {
        return repository.save(log);
    }

    @GetMapping
    public List<NotificationLog> getAllNotifications() {
        return repository.findAll();
    }
}