package com.example.planazum.events;

import com.example.planazum.events.dto.EventCreateDTO;
import com.example.planazum.events.dto.EventFilterDTO;
import com.example.planazum.events.dto.EventResponseDTO;
import com.example.planazum.exception.ResourceNotFoundException;
import com.example.planazum.location.Location;
import com.example.planazum.location.dto.LocationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventService {

    private final EventRepository eventRepository;

    public Page<EventResponseDTO> findAll(EventFilterDTO f, Pageable pageable) {
        Specification<Event> spec = EventSpecification.fromFilter(f);
        return eventRepository.findAll(spec, pageable).map(this::toResponseDTO);
    }

    public EventResponseDTO findById(Long id) {
        return toResponseDTO(getEntity(id));
    }

    @Transactional
    public EventResponseDTO create(EventCreateDTO dto) {
        validation(dto);
        Event event = new Event();
        apply(event, dto);
        return toResponseDTO(eventRepository.save(event));
    }

    @Transactional
    public EventResponseDTO update(Long id, EventCreateDTO dto) {
        validation(dto);
        Event event = getEntity(id);
        apply(event, dto);
        return toResponseDTO(eventRepository.save(event));
    }

    @Transactional
    public void delete(Long id) {
        Event event = getEntity(id);
        eventRepository.delete(event);
    }

    private Event getEntity(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento no encontrado: " + id));
    }

    private void validation(EventCreateDTO dto) {
        if (dto.endTime() != null && !dto.endTime().isAfter(dto.startTime())) {
            throw new IllegalArgumentException("La hora de finalización debe ser posterior a la hora de comienzo");
        }
        LocationDTO loc = dto.location();
        if (loc != null && (loc.latitude() == null) != (loc.longitude() == null)) {
            throw new IllegalArgumentException("Las coordenadas deben enviarse juntas");
        }
    }

    private void apply(Event e, EventCreateDTO dto) {
        e.setTitle(dto.title());
        e.setStartTime(dto.startTime());
        e.setEndTime(dto.endTime());
        e.setDescription(dto.description());
        e.setPrice(dto.price());
        e.setLocation(toLocationEntity(dto.location()));
        e.setTag(dto.tag());
        e.setImageUrl(dto.imageUrl());
        e.setCapacity(dto.capacity());
        e.setRequiresApproval(dto.requiresApproval());
    }

    private EventResponseDTO toResponseDTO(Event e) {
        return new EventResponseDTO(
                e.getId(), e.getTitle(), e.getStartTime(), e.getEndTime(),
                e.getDescription(), e.getPrice(), toLocationDTO(e.getLocation()), e.getTag(), e.getImageUrl(),
                e.getCapacity(), e.isRequiresApproval()
        );
    }

    private LocationDTO toLocationDTO(Location l) {
        if (l == null) return null;
        return new LocationDTO(
                l.getName(),
                l.getAddress(),
                l.getCity(),
                l.getLatitude(),
                l.getLongitude(),
                l.getPlaceId()
        );
    }

    private Location toLocationEntity(LocationDTO dto) {
        if (dto == null) return null;
        return new Location(
                dto.name(),
                dto.address(),
                dto.city(),
                dto.latitude(),
                dto.longitude(),
                dto.placeId()
        );
    }
}