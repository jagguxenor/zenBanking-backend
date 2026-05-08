package com.example.NewBanking1.configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.NewBanking1.service.newBankingService;



@Configuration
@EnableAutoConfiguration

public class SecurityConfiguration {
	private newBankingService bs;

	@Bean
    public PasswordEncoder pwdEncoder() {
        return new BCryptPasswordEncoder();
    }
   @Bean
   public AuthenticationManager authManager(AuthenticationConfiguration a)throws Exception{
	   return a.getAuthenticationManager();
   }
	   @Bean
	   public SecurityFilterChain security(HttpSecurity http) throws Exception {
	       http
	           .csrf(csrf -> csrf.disable())
	           .authorizeHttpRequests(auth -> auth
	               .anyRequest().permitAll()
	           );
	       return http.build();
	   }

   
//	
//
//   @Bean
//	public SecurityFilterChain security(HttpSecurity http)throws Exception {
//
//       http.csrf(csrf->csrf.disable())
//               .authorizeHttpRequests((req) -> req
//               .requestMatchers("/api/**").permitAll()
//               .anyRequest().authenticated()
//       )
//       .httpBasic(Customizer.withDefaults())
//       .formLogin(Customizer.withDefaults());
//
//       return http.build();
//   }
//   
//   @Bean
//   public DaoAuthenticationProvider authProvider() {
//	   DaoAuthenticationProvider DAP=new DaoAuthenticationProvider(bs);
//	   DAP.setPasswordEncoder(pwdEncoder());
//	   return DAP;
//   }
//	   
}
