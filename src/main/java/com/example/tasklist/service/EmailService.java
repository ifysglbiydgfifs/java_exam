package com.example.tasklist.service;

import com.example.tasklist.model.Event;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

	private final JavaMailSender mailSender;

	@Value("${app.reminders.from}")
	private String fromAddress;

	public EmailService(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}

	public void sendReminder(Event event) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(fromAddress);
		message.setTo(event.getEmail());
		message.setSubject("Напоминание о событии: " + event.getTitle());
		StringBuilder body = new StringBuilder();
		body.append("Событие начнется ").append(event.getStartTime()).append(" и закончится ").append(event.getEndTime());
		if (event.getDescription() != null && !event.getDescription().isBlank()) {
			body.append("\n\nОписание:\n").append(event.getDescription());
		}
		message.setText(body.toString());
		mailSender.send(message);
	}
}



