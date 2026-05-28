package com.example.demo.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Task;

@Service
public class TaskUtil {

	public List<Task> sortTasks(List<Task> tasks, String sortBy) {

		Comparator<Task> comparator = switch (sortBy) {

		case "priority_desc" -> Comparator.comparingInt(Task::getPriorityValue)
				.reversed()
				.thenComparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
				.thenComparing(Task::getId);

		case "priority_asc" -> Comparator.comparingInt(Task::getPriorityValue)
				.thenComparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
				.thenComparing(Task::getId);

		case "duedate_asc" -> Comparator.comparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
				.thenComparingInt(Task::getPriorityValue)
				.thenComparing(Task::getId);

		case "duedate_desc" -> Comparator.comparing(Task::getDueDate, Comparator.nullsLast(Comparator.reverseOrder()))
				.thenComparingInt(Task::getPriorityValue)
				.thenComparing(Task::getId);

		case "status" -> Comparator.comparingInt(Task::getStatusOrder)
				.thenComparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
				.thenComparing(Task::getId);

		default -> Comparator.comparing(Task::getId);
		};

		return tasks.stream()
				.sorted(comparator)
				.toList();
	}


}
