package com.example.tasklist.repository;

import com.example.tasklist.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

	List<Event> findAllByOrderByStartTimeAsc();

	@Query("select e from Event e where e.reminderSent = false and e.startTime between :from and :to")
	List<Event> findUpcomingNeedingReminder(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

	@Query("select e from Event e where e.reminderSent = false and e.startTime <= :cutoff")
	List<Event> findNeedingReminderBefore(@Param("cutoff") LocalDateTime cutoff);
}



