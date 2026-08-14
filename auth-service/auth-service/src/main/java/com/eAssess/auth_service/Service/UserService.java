package com.eAssess.auth_service.Service;

import com.eAssess.auth_service.Exception.*;
import com.eAssess.auth_service.Model.User;
import com.eAssess.auth_service.Repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Optional;

import java.util.*;

@Service
public class UserService {

	@Autowired
	UserRepo repo;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private JwtService jwtService;

	private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

	public User save(User user) {

		if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
			throw new BlankFieldException("Username must not be blank");
		}

		if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
			throw new BlankFieldException("Email must not be blank");
		}

		// Username already exists
		if (repo.findByUsername(user.getUsername()) != null) {
			throw new UsernameAlreadyExistsException("Username already exists");
		}

		// Email already exists
		if (repo.findByEmail(user.getEmail()) != null) {
			throw new EmailAlreadyExistsException("Email already exists");
		}

		// Email validation
		if (user.getEmail() == null || !user.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.com$")) {
			throw new InvalidEmailFormatException("Invalid email format: must contain '@' and end with '.com'");
		}

		// Password validation
		String password = user.getPassword();
		if (password.length() < 5) {
			throw new WeakPasswordException("Password must be at least 5 characters long");
		}

		String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).+$";
		if (!password.matches(regex)) {
			throw new WeakPasswordException("Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character");
		}

		user.setPassword(encoder.encode(user.getPassword()));

		if (user.getRoles() == null || user.getRoles().isEmpty()) {
			Set<String> roles = new HashSet<String>();
			roles.add("USER");
			user.setRoles(roles);
		}

		return repo.save(user);
	}

	public ResponseEntity<?> register(@RequestBody User user){
		Map<String, Object> response = new HashMap<String, Object>();
		User savedUser = save(user);
		response.put("message", savedUser.getUsername()+" registered successfully");
		response.put("username", savedUser.getUsername());
		response.put("email", savedUser.getEmail());
		response.put("id",savedUser.getId());
		return new ResponseEntity<Map<String, Object>>(response, HttpStatus.CREATED);
	}

	public User findByUsername(String username) {
		return repo.findByUsername(username);
	}

	public User addRoleToUser(String username, String role) {
		User user = repo.findByUsername(username);
		if (user != null) {
			Set<String> roles = user.getRoles();
			if (roles == null) {
				roles = new HashSet<String>();
				user.setRoles(roles);
			}
			roles.add(role.toUpperCase());
			return repo.save(user);
		}
		return null;
	}

	public ResponseEntity<?> login(@RequestBody User user){
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));

		if (authentication.isAuthenticated()) {
			String token = jwtService.generateToken(user.getUsername());
			User authenticatedUser = findByUsername(user.getUsername());

			Map<String, Object> response = new HashMap<String, Object>();
			response.put("token", token);
			response.put("username", user.getUsername());

			return new ResponseEntity<Map<String, Object>>(response, HttpStatus.OK);
		} else {
			return new ResponseEntity<String>("Authentication failed", HttpStatus.UNAUTHORIZED);
		}
	}

	public List<User> findAll() {
		return repo.findAll();
	}

	public String getUserById(String userId) {
		User user = repo.findByUsername(userId);
		if (user == null) {
			throw new ResourceNotFoundException("User not found with ID: " + userId);
		}
		return user.getUsername();
	}
}