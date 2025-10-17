package com.example.tasklist.web;

import com.example.tasklist.model.Event;
import com.example.tasklist.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

	private final EventService eventService;

	public EventController(EventService eventService) {
		this.eventService = eventService;
	}

	@GetMapping
	public List<Event> list() {
		return eventService.listAllSorted();
	}

	@GetMapping("/{id}")
	public Event get(@PathVariable Long id) {
		return eventService.getById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Event create(@Valid @RequestBody Event event) {
		return eventService.create(event);
	}

	@PutMapping("/{id}")
	public Event update(@PathVariable Long id, @Valid @RequestBody Event event) {
		return eventService.update(id, event);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		eventService.delete(id);
	}

	@PostMapping("/{id}/sendReminder")
	public Event sendReminder(@PathVariable Long id) {
		return eventService.sendReminderNow(id);
	}
}



