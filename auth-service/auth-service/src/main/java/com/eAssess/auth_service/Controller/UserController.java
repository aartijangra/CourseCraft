package com.eAssess.auth_service.Controller;

import com.eAssess.auth_service.Model.User;
import com.eAssess.auth_service.Service.JwtService;
import com.eAssess.auth_service.Service.UserService;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("auth")
public class UserController {

	@Autowired
	private UserService service;

	@PostMapping("register")
	public ResponseEntity<?> register(@RequestBody User user) {
		return service.register(user);
	}

	@PostMapping("login")
	public ResponseEntity<?> login(@RequestBody User user) {
		return service.login(user);
	}

	@GetMapping("admin/users")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<?> getAllUsers() {
		return new ResponseEntity<java.util.List<User>>(service.findAll(), HttpStatus.OK);
	}

	@GetMapping("user/{userId}")
	public String getUserById(@PathVariable("userId") String userId){
		return service.getUserById(userId);
	}
}