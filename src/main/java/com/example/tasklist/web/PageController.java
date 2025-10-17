package com.example.tasklist.web;

import com.example.tasklist.model.Event;
import com.example.tasklist.service.EventService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PageController {

	private final EventService eventService;

	public PageController(EventService eventService) {
		this.eventService = eventService;
	}

    @GetMapping("/")
    public String index(@RequestParam(name = "sortBy", defaultValue = "startTime") String sortBy,
                        @RequestParam(name = "direction", defaultValue = "asc") String direction,
                        @RequestParam(name = "editId", required = false) Long editId,
                        Model model) {
        model.addAttribute("events", eventService.listSorted(sortBy, direction));
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        if (editId != null) {
            model.addAttribute("event", eventService.getById(editId));
        }
        return "index";
    }

    @GetMapping("/events")
    public String eventsPage(@RequestParam(name = "sortBy", defaultValue = "startTime") String sortBy,
                             @RequestParam(name = "direction", defaultValue = "asc") String direction,
                             Model model) {
        model.addAttribute("events", eventService.listSorted(sortBy, direction));
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        return "index";
    }

	@PostMapping("/events")
	public String createEvent(@ModelAttribute Event event) {
		eventService.create(event);
		return "redirect:/events";
	}

    @GetMapping("/events/{id}")
    public String editEvent(@PathVariable Long id, Model model,
                            @RequestParam(name = "sortBy", defaultValue = "startTime") String sortBy,
                            @RequestParam(name = "direction", defaultValue = "asc") String direction) {
		model.addAttribute("event", eventService.getById(id));
		model.addAttribute("events", eventService.listSorted(sortBy, direction));
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        return "index";
    }

	@PostMapping("/events/{id}")
	public String updateEvent(@PathVariable Long id, @ModelAttribute Event event,
							@RequestParam(name = "sortBy", defaultValue = "startTime") String sortBy,
							@RequestParam(name = "direction", defaultValue = "asc") String direction) {
		eventService.update(id, event);
		return "redirect:/events?sortBy=" + sortBy + "&direction=" + direction;
	}

	@PostMapping("/events/{id}/delete")
	public String deleteEvent(@PathVariable Long id) {
		eventService.delete(id);
		return "redirect:/events";
	}
}

