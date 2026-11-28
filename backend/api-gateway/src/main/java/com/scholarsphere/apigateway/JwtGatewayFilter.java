package com.scholarsphere.apigateway;
import io.jsonwebtoken.Claims; import io.jsonwebtoken.Jwts; import io.jsonwebtoken.security.Keys; import javax.crypto.SecretKey; import java.util.*;
import org.springframework.beans.factory.annotation.Value; import org.springframework.cloud.gateway.filter.*; import org.springframework.core.Ordered; import org.springframework.http.*; import org.springframework.http.server.reactive.ServerHttpResponse; import org.springframework.stereotype.Component; import org.springframework.web.server.ServerWebExchange; import reactor.core.publisher.Mono;
@Component public class JwtGatewayFilter implements GlobalFilter,Ordered {
 private final SecretKey key; public JwtGatewayFilter(@Value("${jwt.secret}") String secret){key=Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));}
 public Mono<Void> filter(ServerWebExchange ex,GatewayFilterChain chain){String path=ex.getRequest().getURI().getPath(),method=ex.getRequest().getMethod().name();if(path.equals("/api/auth/login")||path.equals("/api/auth/register")||path.equals("/api/auth/health"))return chain.filter(ex);
 String auth=ex.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);if(auth==null||!auth.startsWith("Bearer "))return reject(ex,HttpStatus.UNAUTHORIZED);
 try{Claims c=Jwts.parser().verifyWith(key).build().parseSignedClaims(auth.substring(7)).getPayload();String role=c.get("role",String.class),email=c.getSubject();
 if((path.equals("/api/auth/managers")||path.equals("/api/auth/users")||path.matches("/api/auth/users/\\d+/active"))&&!"ADMIN".equals(role))return reject(ex,HttpStatus.FORBIDDEN);
 if(path.startsWith("/api/content")&&Set.of("POST","PUT","PATCH","DELETE").contains(method)&&!Set.of("ADMIN","MANAGER").contains(role))return reject(ex,HttpStatus.FORBIDDEN);
 if(path.startsWith("/api/access/requests/")&&method.equals("PATCH")&&!Set.of("ADMIN","MANAGER").contains(role))return reject(ex,HttpStatus.FORBIDDEN);
 if(path.equals("/api/access/requests")&&method.equals("GET")&&!Set.of("ADMIN","MANAGER").contains(role))return reject(ex,HttpStatus.FORBIDDEN);
 ServerWebExchange mutated=ex.mutate().request(ex.getRequest().mutate().headers(h->{h.set("X-Auth-Role",role);h.set("X-Auth-Email",email);h.set("X-Auth-UserId",String.valueOf(c.get("userId")));}).build()).build();return chain.filter(mutated);
 }catch(Exception e){return reject(ex,HttpStatus.UNAUTHORIZED);}}
 private Mono<Void> reject(ServerWebExchange ex,HttpStatus status){ServerHttpResponse r=ex.getResponse();r.setStatusCode(status);return r.setComplete();} public int getOrder(){return -1;}
}
