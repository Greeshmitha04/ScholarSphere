package com.scholarsphere.accessservice;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;

@RestController @RequestMapping("/api/access")
public class AccessController {
    private final ResourceRequestRepository requests;
    public AccessController(ResourceRequestRepository requests){this.requests=requests;}
    @GetMapping("/requests") public List<ResourceRequestEntity> all(){return requests.findAll();}
    @GetMapping("/requests/mine") public List<ResourceRequestEntity> mine(@RequestHeader(value="X-Auth-UserId",required=false) String userId){if(userId==null||userId.isBlank()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User identity missing");return requests.findByUserId(userId);}
    @PostMapping("/requests") public ResourceRequestEntity request(@RequestBody RequestInput in,@RequestHeader(value="X-Auth-UserId",required=false) String authenticatedUserId){String owner=authenticatedUserId==null?in.userId():authenticatedUserId;if(owner==null||owner.isBlank()||in.title()==null||in.title().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"User and resource title are required");return requests.save(new ResourceRequestEntity(owner,in.title(),in.reason(),"PENDING"));}
    @PatchMapping("/requests/{id}") public ResourceRequestEntity status(@PathVariable Long id,@RequestBody StatusInput in){if(in.status()==null||!List.of("PENDING","APPROVED","REJECTED").contains(in.status().toUpperCase()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Status must be PENDING, APPROVED or REJECTED");ResourceRequestEntity old=requests.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Request not found"));old.setStatus(in.status().toUpperCase());return requests.save(old);}
    public record RequestInput(String userId,String title,String reason){} public record StatusInput(String status){}
}
