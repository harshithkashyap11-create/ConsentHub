package com.consenthub.application;

import com.consenthub.consent.ConsentService;
import com.consenthub.security.IdentityResolver;
import java.util.List;
import java.util.Set;
import org.bson.Document;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1")
@ConditionalOnProperty(name="consenthub.mode", havingValue="hub", matchIfMissing=true)
class ApplicationController {
    private final ApplicationRegistry registry;

    ApplicationController(ApplicationRegistry registry) { this.registry = registry; }

    record OrganisationInput(String id, String name) {}
    record ApplicationInput(String id, String name, String organisationId, String kind, Set<String> fields) {}

    @PostMapping("/organisations")
    @ResponseStatus(HttpStatus.CREATED)
    void organisation(@AuthenticationPrincipal Jwt actor, @RequestBody OrganisationInput input) {
        var developer = IdentityResolver.human(actor, "developer");
        validate(input.id(), input.name());
        registry.registerOrganisation(developer, input.id(), input.name());
    }

    @GetMapping("/applications")
    List<Document> applications(@AuthenticationPrincipal Jwt actor) {
        return registry.ownedApplications(IdentityResolver.human(actor, "developer"));
    }

    @GetMapping("/applications/{id}")
    Document application(@AuthenticationPrincipal Jwt actor, @PathVariable String id) {
        return applications(actor).stream().filter(app -> id.equals(app.getString("_id"))).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/applications")
    @ResponseStatus(HttpStatus.CREATED)
    void application(@AuthenticationPrincipal Jwt actor, @RequestBody ApplicationInput input) {
        var developer = IdentityResolver.human(actor, "developer");
        validate(input.id(), input.name());
        if (input.organisationId() == null || input.kind() == null
                || !Set.of("provider", "consumer").contains(input.kind()) || !ConsentService.validFields(input.fields()))
            throw new IllegalArgumentException("Invalid application");
        registry.registerApplication(developer, input.organisationId(), input.id(), input.name(), input.kind(), input.fields());
    }

    @PostMapping("/admin/organisations/{id}/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void approve(@AuthenticationPrincipal Jwt actor, @PathVariable String id) {
        IdentityResolver.human(actor, "administrator");
        if (!registry.approveOrganisation(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @PostMapping("/admin/applications/{id}/disable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void disable(@AuthenticationPrincipal Jwt actor, @PathVariable String id) {
        IdentityResolver.human(actor, "administrator");
        if (!registry.enableApplication(id, false)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @PostMapping("/admin/applications/{id}/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void enable(@AuthenticationPrincipal Jwt actor, @PathVariable String id) {
        IdentityResolver.human(actor, "administrator");
        if (!registry.enableApplication(id, true)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    private void validate(String id, String name) {
        if (id == null || !id.matches("[a-z][a-z0-9-]{1,63}"))
            throw new IllegalArgumentException("ID must start with a lowercase letter and contain only lowercase letters, numbers, or hyphens.");
        if (name == null || name.isBlank() || name.length() > 100)
            throw new IllegalArgumentException("Name is required and must be 100 characters or fewer.");
    }
}
