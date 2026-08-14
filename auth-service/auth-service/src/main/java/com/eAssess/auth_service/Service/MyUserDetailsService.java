package com.eAssess.auth_service.Service;

import com.eAssess.auth_service.Model.User;
import com.eAssess.auth_service.Model.UserPrincipal;
import com.eAssess.auth_service.Repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Service
public class MyUserDetailsService implements UserDetailsService{

	private static final Logger logger = LoggerFactory.getLogger(MyUserDetailsService.class);

	@Autowired
	UserRepo userRepo;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepo.findByUsername(username);
		if (user == null) {
			logger.warn("User not found with username: {}", username);
			throw new UsernameNotFoundException("User not found with username: " + username);
		}
		return  new UserPrincipal(user);
		
	}

}
