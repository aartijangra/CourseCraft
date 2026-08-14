package com.eAssess.api_gateway;

import com.eAssess.api_gateway.config.GatewayConfig;
import com.eAssess.api_gateway.filter.AuthenticationFilter;
import com.eAssess.api_gateway.filter.RoleBasedAuthorizationFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;

import java.net.URI;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GatewayConfigTest {

	@Mock
	private AuthenticationFilter authFilter;

	@Mock
	private RoleBasedAuthorizationFilter roleFilter;

	@Mock
	private RouteLocatorBuilder routeLocatorBuilder;

	@Mock
	private RouteLocatorBuilder.Builder builder;

	@Mock
	private GatewayFilter mockGatewayFilter;

	@InjectMocks
	private GatewayConfig gatewayConfig;

	@BeforeEach
	void setUp() {
		ReflectionTestUtils.setField(gatewayConfig, "authFilter", authFilter);
		ReflectionTestUtils.setField(gatewayConfig, "roleFilter", roleFilter);
	}


	@Test
	void testGetRoleFilterForAdmin() throws Exception {
		when(roleFilter.apply(any(RoleBasedAuthorizationFilter.Config.class))).thenReturn(mockGatewayFilter);

		java.lang.reflect.Method method = GatewayConfig.class.getDeclaredMethod("getRoleFilterForAdmin");
		method.setAccessible(true);
		GatewayFilter result = (GatewayFilter) method.invoke(gatewayConfig);

		assertNotNull(result);
	}

	@Test
	void testGetRoleFilterForAnyUser() throws Exception {
		when(roleFilter.apply(any(RoleBasedAuthorizationFilter.Config.class))).thenReturn(mockGatewayFilter);

		java.lang.reflect.Method method = GatewayConfig.class.getDeclaredMethod("getRoleFilterForAnyUser");
		method.setAccessible(true);
		GatewayFilter result = (GatewayFilter) method.invoke(gatewayConfig);

		assertNotNull(result);

	}


	@Test
	void testFiltersAreNotNull() {
		assertNotNull(ReflectionTestUtils.getField(gatewayConfig, "authFilter"));
		assertNotNull(ReflectionTestUtils.getField(gatewayConfig, "roleFilter"));
	}

	@Test
	void testConfigurationAnnotation() {
		assertTrue(GatewayConfig.class.isAnnotationPresent(org.springframework.context.annotation.Configuration.class));
	}

	@Test
	void testRoutesMethodHasBeanAnnotation() throws NoSuchMethodException {
		java.lang.reflect.Method routesMethod = GatewayConfig.class.getMethod("routes", RouteLocatorBuilder.class);
		assertTrue(routesMethod.isAnnotationPresent(org.springframework.context.annotation.Bean.class));
	}

	@Test
	void testAllFiltersInteractionCount() {
		when(authFilter.apply(any(AuthenticationFilter.Config.class))).thenReturn(mockGatewayFilter);
		when(roleFilter.apply(any(RoleBasedAuthorizationFilter.Config.class))).thenReturn(mockGatewayFilter);

		when(routeLocatorBuilder.routes()).thenReturn(builder);
		when(builder.route(anyString(), any())).thenReturn(builder);
		when(builder.build()).thenReturn(mock(RouteLocator.class));

		gatewayConfig.routes(routeLocatorBuilder);


		verify(authFilter, times(5)).apply(any(AuthenticationFilter.Config.class));

		verify(roleFilter, times(5)).apply(any(RoleBasedAuthorizationFilter.Config.class));
	}
}