package com.example.tasklist.service;

import com.example.tasklist.model.Event;
import com.example.tasklist.repository.EventRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

	private final EventRepository eventRepository;
	private final EmailService emailService;

	public EventService(EventRepository eventRepository, EmailService emailService) {
		this.eventRepository = eventRepository;
		this.emailService = emailService;
	}

	public List<Event> listAllSorted() {
		return eventRepository.findAllByOrderByStartTimeAsc();
	}

    public List<Event> listSorted(String sortBy, String direction) {
        String field = ("endTime".equalsIgnoreCase(sortBy)) ? "endTime" : "startTime";
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(Sort.Order.desc(field))
                : Sort.by(Sort.Order.asc(field));
        return eventRepository.findAll(sort);
    }

	public Event getById(Long id) {
		return eventRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Событие не найдено"));
	}

	@Transactional
	public Event create(Event event) {
		validateTimes(event);
		return eventRepository.save(event);
	}

	@Transactional
	public Event update(Long id, Event event) {
		validateTimes(event);
		Event existing = getById(id);
		existing.setTitle(event.getTitle());
		existing.setDescription(event.getDescription());
		existing.setStartTime(event.getStartTime());
		existing.setEndTime(event.getEndTime());
		existing.setEmail(event.getEmail());
		existing.setReminderSent(false);
		return eventRepository.save(existing);
	}

	@Transactional
	public void delete(Long id) {
		if (!eventRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Событие не найдено");
		}
		eventRepository.deleteById(id);
	}

	@Transactional
	public Event sendReminderNow(Long id) {
		Event event = getById(id);
		emailService.sendReminder(event);
		event.setReminderSent(true);
		return event;
	}

	private void validateTimes(Event event) {
		LocalDateTime start = event.getStartTime();
		LocalDateTime end = event.getEndTime();
		if (start == null || end == null || !end.isAfter(start)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Время Окончания должно быть позже Начала");
		}
	}

	public boolean isFinished(Event event) {
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime end = event.getEndTime();
		return end != null && (end.isBefore(now) || end.isEqual(now));
	}
}



