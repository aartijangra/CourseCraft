package com.eAssess.auth_service;

import com.eAssess.auth_service.Model.User;
import com.eAssess.auth_service.Service.JwtService;
import com.eAssess.auth_service.Service.UserService;
import com.eAssess.auth_service.Repository.UserRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestPropertySource(properties = {
		"jwt.secret=dGVzdFNlY3JldEtleUZvckpXVFRlc3RpbmdQdXJwb3Nlcw=="
})
class AuthServiceApplicationTests {

	@Autowired
	private UserService userService;

	@Autowired
	private JwtService jwtService;

	@MockBean
	private UserRepo userRepo;

	private User testUser;

	@BeforeEach
	void setUp() {
		testUser = new User();
		testUser.setUsername("testuser");
		testUser.setEmail("test@example.com");
		testUser.setPassword("password123");
		Set<String> roles = new HashSet<>();
		roles.add("USER");
		testUser.setRoles(roles);
	}

	@Test
	void contextLoads() {
	}

	@Test
	void testUserCreationWithDefaultRole() {
		when(userRepo.save(any(User.class))).thenReturn(testUser);

		User newUser = new User();
		newUser.setUsername("newuser");
		newUser.setPassword("password");

		User savedUser = userService.save(newUser);

		assertNotNull(savedUser);
		assertNotNull(savedUser.getRoles());
		assertTrue(savedUser.getRoles().contains("USER"));
	}

	@Test
	void testPasswordEncoding() {
		when(userRepo.save(any(User.class))).thenAnswer(invocation -> {
			User user = invocation.getArgument(0);
			return user;
		});

		String originalPassword = "plainPassword";
		User user = new User();
		user.setUsername("testuser");
		user.setPassword(originalPassword);

		User savedUser = userService.save(user);

		assertNotEquals(originalPassword, savedUser.getPassword());
		assertTrue(savedUser.getPassword().startsWith("$2a$12$"));
	}

	@Test
	void testJwtTokenGeneration() {
		when(userRepo.findByUsername(anyString())).thenReturn(testUser);

		String token = jwtService.generateToken("testuser");

		assertNotNull(token);
		assertTrue(token.length() > 0);
		assertTrue(token.contains("."));
	}

	@Test
	void testJwtUsernameExtraction() {
		when(userRepo.findByUsername(anyString())).thenReturn(testUser);

		String username = "testuser";
		String token = jwtService.generateToken(username);
		String extractedUsername = jwtService.extractUserName(token);

		assertEquals(username, extractedUsername);
	}

	@Test
	void testJwtRoleExtraction() {
		when(userRepo.findByUsername(anyString())).thenReturn(testUser);

		String token = jwtService.generateToken("testuser");
		String roles = jwtService.extractRoles(token);

		assertNotNull(roles);
		assertTrue(roles.contains("ROLE_USER"));
	}

	@Test
	void testAddRoleToUser() {
		when(userRepo.findByUsername("testuser")).thenReturn(testUser);
		when(userRepo.save(any(User.class))).thenReturn(testUser);

		User updatedUser = userService.addRoleToUser("testuser", "ADMIN");

		assertNotNull(updatedUser);
		assertTrue(updatedUser.getRoles().contains("ADMIN"));
	}

	@Test
	void testAddRoleToNonExistentUser() {
		when(userRepo.findByUsername("nonexistent")).thenReturn(null);

		User result = userService.addRoleToUser("nonexistent", "ADMIN");

		assertNull(result);
	}

	@Test
	void testUserWithMultipleRoles() {
		Set<String> roles = new HashSet<>();
		roles.add("USER");
		roles.add("ADMIN");
		testUser.setRoles(roles);

		when(userRepo.save(any(User.class))).thenReturn(testUser);

		User savedUser = userService.save(testUser);

		assertEquals(2, savedUser.getRoles().size());
		assertTrue(savedUser.getRoles().contains("USER"));
		assertTrue(savedUser.getRoles().contains("ADMIN"));
	}

	@Test
	void testFindUserByUsername() {
		when(userRepo.findByUsername("testuser")).thenReturn(testUser);

		User foundUser = userService.findByUsername("testuser");

		assertNotNull(foundUser);
		assertEquals("testuser", foundUser.getUsername());
		assertEquals("test@example.com", foundUser.getEmail());
	}

	@Test
	void testJwtTokenExpiration() {
		when(userRepo.findByUsername(anyString())).thenReturn(testUser);

		String token = jwtService.generateToken("testuser");

		assertFalse(jwtService.isTokenExpired(token));
	}
}