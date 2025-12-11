package com.college.campusconnect.service;

import com.college.campusconnect.dto.EventDto;
import com.college.campusconnect.dto.EventRequest;
import com.college.campusconnect.dto.UserDto;
import com.college.campusconnect.entity.Category;
import com.college.campusconnect.entity.Event;
import com.college.campusconnect.entity.User;
import com.college.campusconnect.exception.ResourceNotFoundException;
import com.college.campusconnect.repository.CategoryRepository;
import com.college.campusconnect.repository.EventRepository;
import com.college.campusconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final MapperService mapperService;

    // --- Admin Functions ---

    public EventDto createEvent(EventRequest eventRequest) {
        Category category = categoryRepository.findById(eventRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", eventRequest.getCategoryId()));

        Event event = new Event();
        event.setName(eventRequest.getName());
        event.setDescription(eventRequest.getDescription());
        event.setOrganizingClub(eventRequest.getOrganizingClub());
        event.setDateTime(eventRequest.getDateTime());
        event.setVenue(eventRequest.getVenue());
        event.setPosterUrl(eventRequest.getPosterUrl());
        event.setMaxAttendees(eventRequest.getMaxAttendees());
        event.setRegistrationPrice(eventRequest.getRegistrationPrice());
        event.setCategory(category);

        Event savedEvent = eventRepository.save(event);
        return mapperService.mapToEventDto(savedEvent);
    }

    public EventDto updateEvent(Long eventId, EventRequest eventRequest) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", eventId));

        Category category = categoryRepository.findById(eventRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", eventRequest.getCategoryId()));

        // Update all fields
        event.setName(eventRequest.getName());
        event.setDescription(eventRequest.getDescription());
        event.setOrganizingClub(eventRequest.getOrganizingClub());
        event.setDateTime(eventRequest.getDateTime());
        event.setVenue(eventRequest.getVenue());
        event.setPosterUrl(eventRequest.getPosterUrl());
        event.setMaxAttendees(eventRequest.getMaxAttendees());
        event.setRegistrationPrice(eventRequest.getRegistrationPrice());
        event.setCategory(category);

        Event updatedEvent = eventRepository.save(event);
        return mapperService.mapToEventDto(updatedEvent);
    }

    public void deleteEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", eventId));
        eventRepository.delete(event);
    }

    public List<UserDto> getEventAttendees(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", eventId));

        return event.getAttendees().stream()
                .map(mapperService::mapToUserDto)
                .collect(Collectors.toList());
    }

    // --- Public Functions ---

    public List<EventDto> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(mapperService::mapToEventDto)
                .collect(Collectors.toList());
    }

    public List<EventDto> getUpcomingEvents() {
        return eventRepository.findByDateTimeAfter(LocalDateTime.now()).stream()
                .map(mapperService::mapToEventDto)
                .collect(Collectors.toList());
    }

    public EventDto getEventById(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", eventId));
        return mapperService.mapToEventDto(event);
    }

    public List<EventDto> getEventsByCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category", "id", categoryId);
        }
        return eventRepository.findByCategoryId(categoryId).stream()
                .map(mapperService::mapToEventDto)
                .collect(Collectors.toList());
    }

    // --- User Functions (FIXED) ---

    public void registerForEvent(Long eventId, String userEmail) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", eventId));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        if (event.getAttendees().size() >= event.getMaxAttendees()) {
            throw new RuntimeException("Event is already full.");
        }

        if (event.getAttendees().contains(user)) {
            throw new RuntimeException("User is already registered for this event.");
        }

        // --- START FIX ---
        // We must update BOTH sides of the relationship
        event.getAttendees().add(user);
        user.getRegisteredEvents().add(event); // <-- 1. Add event to user's list

        // We save the USER (the owning side) to update the join table
        userRepository.save(user); // <-- 2. Save the user, not the event
        // --- END FIX ---
    }

    public void unregisterFromEvent(Long eventId, String userEmail) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", eventId));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        if (!event.getAttendees().contains(user)) {
            throw new RuntimeException("User is not registered for this event.");
        }

        // --- START FIX ---
        // We must update BOTH sides of the relationship
        event.getAttendees().remove(user);
        user.getRegisteredEvents().remove(event); // <-- 1. Remove event from user's list

        // We save the USER (the owning side) to update the join table
        userRepository.save(user); // <-- 2. Save the user, not the event
        // --- END FIX ---
    }
}