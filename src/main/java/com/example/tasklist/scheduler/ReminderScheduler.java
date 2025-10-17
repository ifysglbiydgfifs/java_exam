package com.example.tasklist.scheduler;

import com.example.tasklist.model.Event;
import com.example.tasklist.repository.EventRepository;
import com.example.tasklist.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReminderScheduler {

    private final EventRepository eventRepository;
    private final EmailService emailService;
    private static final Logger log = LoggerFactory.getLogger(ReminderScheduler.class);

	@Value("${app.reminders.enabled}")
	private boolean remindersEnabled;

	@Value("${app.reminders.offset-hours}")
	private long offsetHours;

	public ReminderScheduler(EventRepository eventRepository, EmailService emailService) {
		this.eventRepository = eventRepository;
		this.emailService = emailService;
	}

	@Scheduled(cron = "${app.reminders.cron}")
    @Transactional
    public void sendReminders() {
        if (!remindersEnabled) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
		LocalDateTime cutoff = now.plusHours(offsetHours);
        List<Event> toRemind = eventRepository.findNeedingReminderBefore(cutoff);
        if (toRemind.isEmpty()) {
            log.info("Планировщик: событий для напоминаний не найдено");
        } else {
            String summary = toRemind.stream()
                    .map(e -> "#" + e.getId() + " (" + e.getStartTime() + ")")
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("");
            log.info("Планировщик: найдено {} событий: {}", toRemind.size(), summary);
        }
        for (Event event : toRemind) {
            try {
                emailService.sendReminder(event);
                event.setReminderSent(true);
                log.info("Напоминание отправлено: id={}, время отправки: {}", event.getId(), now);
            } catch (MailException ex) {
                log.warn("Ошибка при отправке напоминания для события id={}: {}", event.getId(), ex.getMessage());
            } catch (Exception ex) {
                log.error("Непредвиденная ошибка при отправке напоминания для события id=" + event.getId(), ex);
            }
        }
    }
}



