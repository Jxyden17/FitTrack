package nl.fitnessapi.api.controller;

import jakarta.validation.Valid;
import nl.fitnessapi.api.dto.weight.request.WeightEntryRequest;
import nl.fitnessapi.api.dto.weight.response.WeightEntryResponse;
import nl.fitnessapi.api.security.AuthenticatedUser;
import nl.fitnessapi.api.service.interfaces.IWeightEntryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/weight-entries")
public class WeightEntryController {
    private final IWeightEntryService weightEntryService;

    public WeightEntryController(IWeightEntryService weightEntryService) {
        this.weightEntryService = weightEntryService;
    }

    @GetMapping
    public List<WeightEntryResponse> list(Authentication authentication) {
        return weightEntryService.list(userId(authentication));
    }

    @PostMapping
    public ResponseEntity<WeightEntryResponse> create(
            Authentication authentication,
            @Valid @RequestBody WeightEntryRequest request
    ) {
        WeightEntryResponse response = weightEntryService.create(userId(authentication), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.status(HttpStatus.CREATED)
                .location(location)
                .body(response);
    }

    @GetMapping("/{id}")
    public WeightEntryResponse get(Authentication authentication, @PathVariable Long id) {
        return weightEntryService.get(userId(authentication), id);
    }

    @PutMapping("/{id}")
    public WeightEntryResponse update(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody WeightEntryRequest request
    ) {
        return weightEntryService.update(userId(authentication), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication authentication, @PathVariable Long id) {
        weightEntryService.delete(userId(authentication), id);
        return ResponseEntity.noContent().build();
    }

    private Long userId(Authentication authentication) {
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) authentication.getPrincipal();
        return authenticatedUser.userId();
    }
}


