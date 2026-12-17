package com.example.planazum.events;

import com.example.planazum.events.dto.EventCreateDTO;
import com.example.planazum.events.dto.EventFilterDTO;
import com.example.planazum.events.dto.EventResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping
    public Page<EventResponseDTO> getAll(
            @ParameterObject @ModelAttribute EventFilterDTO filter,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return eventService.findAll(filter, pageable);
    }

    @GetMapping("/{id}")
    public EventResponseDTO getById(@PathVariable Long id) {
        return eventService.findById(id);
    }

    @PostMapping
    public ResponseEntity<EventResponseDTO> create(@Valid @RequestBody EventCreateDTO dto) {
        EventResponseDTO created = eventService.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public EventResponseDTO update(@PathVariable Long id, @Valid @RequestBody EventCreateDTO dto) {
        return eventService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        eventService.delete(id);
    }
}