package com.scholarsphere.contentservice;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/content")
public class ContentController {
    private final ResourceRepository resources;
    public ContentController(ResourceRepository resources) { this.resources = resources; }

    @GetMapping public List<ResourceEntity> all() { return resources.findAll(); }
    @GetMapping("/{id}") public ResourceEntity one(@PathVariable Long id) { return resources.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found")); }
    @PostMapping public ResourceEntity create(@RequestBody ResourceInput in) { validate(in); return resources.save(new ResourceEntity(in.title(), in.type(), in.link(), in.description())); }
    @PutMapping("/{id}") public ResourceEntity update(@PathVariable Long id, @RequestBody ResourceInput in) { validate(in); ResourceEntity r=resources.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found")); r.update(in.title(),in.type(),in.link(),in.description()); return resources.save(r); }
    @DeleteMapping("/{id}") public java.util.Map<String,String> delete(@PathVariable Long id) { if(!resources.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Resource not found"); resources.deleteById(id); return java.util.Map.of("status","deleted","id",String.valueOf(id)); }
    private void validate(ResourceInput in) { if(in==null || in.title()==null || in.title().isBlank() || in.type()==null || in.type().isBlank() || in.link()==null || in.link().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Title, type and link are required"); }
    public record ResourceInput(String title,String type,String link,String description) {}
}
