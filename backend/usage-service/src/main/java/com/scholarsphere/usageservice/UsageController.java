package com.scholarsphere.usageservice;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController @RequestMapping("/api/usage")
public class UsageController {
 private final UsageEventRepository events;
 public UsageController(UsageEventRepository events){this.events=events;}
 @PostMapping public UsageEventEntity log(@RequestBody UsageInput in,@RequestHeader(value="X-Auth-UserId",required=false) String authenticatedUserId){String userId=authenticatedUserId==null?in.userId():authenticatedUserId;if(userId==null||in.contentId()==null||in.action()==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"User, content and action are required");return events.save(new UsageEventEntity(userId,in.contentId(),in.action()));}
 @GetMapping public List<UsageEventEntity> all(){return events.findAll();}
 @GetMapping("/user/{userId}") public List<UsageEventEntity> byUser(@PathVariable String userId){return events.findByUserId(userId);}
 public record UsageInput(String userId,String contentId,String action){}
}
