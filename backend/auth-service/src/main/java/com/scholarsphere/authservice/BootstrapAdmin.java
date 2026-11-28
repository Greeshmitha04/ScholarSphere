package com.scholarsphere.authservice;
import org.springframework.boot.CommandLineRunner; import org.springframework.beans.factory.annotation.Value; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
@Configuration public class BootstrapAdmin {
 @Bean CommandLineRunner seedAdmin(AppUserRepository users,@Value("${app.bootstrap-admin.email}") String email,@Value("${app.bootstrap-admin.password}") String password,@Value("${app.bootstrap-admin.name}") String name){return args->{if(users.findByEmailIgnoreCase(email).isEmpty()){users.save(new AppUser(name,email,new BCryptPasswordEncoder().encode(password),"ADMIN"));System.out.println("Initial Admin created: "+email+" (change password after first login)");}};}
}
