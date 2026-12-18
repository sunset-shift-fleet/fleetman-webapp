package com.virtualpairprogrammers;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.cloud.client.circuitbreaker.EnableCircuitBreaker;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.StompWebSocketEndpointRegistration;

/**
 * Covers WebSocketConfig, TomcatWARApplication, FleetmanApplication and CloudConfiguration
 * without starting a full application context.
 */
public class ApplicationConfigurationCharacterizationTest {

	@Test
	public void webSocketBrokerUsesVehiclePositionsTopicAndAppPrefix() {
		MessageBrokerRegistry registry = mock(MessageBrokerRegistry.class);
		new WebSocketConfig().configureMessageBroker(registry);
		verify(registry).enableSimpleBroker("/vehiclepositions");
		verify(registry).setApplicationDestinationPrefixes("/app");
	}

	@Test
	public void webSocketEndpointIsUpdatesWithAnyOriginAndSockJs() {
		StompEndpointRegistry registry = mock(StompEndpointRegistry.class);
		StompWebSocketEndpointRegistration registration = mock(StompWebSocketEndpointRegistration.class);
		when(registry.addEndpoint("/updates")).thenReturn(registration);
		when(registration.setAllowedOrigins("*")).thenReturn(registration);

		new WebSocketConfig().registerStompEndpoints(registry);

		verify(registry).addEndpoint("/updates");
		verify(registration).setAllowedOrigins("*");
		verify(registration).withSockJS();
	}

	@Test
	public void webSocketConfigAnnotations() {
		assertNotNull(WebSocketConfig.class.getAnnotation(Configuration.class));
		assertNotNull(WebSocketConfig.class.getAnnotation(EnableWebSocketMessageBroker.class));
	}

	@Test
	public void tomcatWarConfigureAddsItselfAsSource() {
		SpringApplicationBuilder builder = new SpringApplicationBuilder();
		SpringApplicationBuilder result = new TomcatWARApplication().configure(builder);
		assertSame(builder, result);
		SpringApplication application = result.build();
		assertEquals(Collections.<Object>singleton(TomcatWARApplication.class), application.getAllSources());
	}

	@Test
	public void tomcatWarApplicationAnnotations() {
		SpringBootApplication boot = TomcatWARApplication.class.getAnnotation(SpringBootApplication.class);
		assertNotNull(boot);
		// unlike FleetmanApplication, security auto-configuration is not excluded here
		assertEquals(0, boot.exclude().length);
		assertNotNull(TomcatWARApplication.class.getAnnotation(EnableScheduling.class));
	}

	@Test
	public void fleetmanApplicationExcludesSecurityAndEnablesScheduling() {
		SpringBootApplication boot = FleetmanApplication.class.getAnnotation(SpringBootApplication.class);
		assertNotNull(boot);
		assertArrayEquals(new Class<?>[] { SecurityAutoConfiguration.class }, boot.exclude());
		assertNotNull(FleetmanApplication.class.getAnnotation(EnableScheduling.class));
	}

	@Test
	public void cloudConfigurationOnlyForProductionAndDocker() {
		assertNotNull(CloudConfiguration.class.getAnnotation(Configuration.class));
		assertArrayEquals(new String[] { "production", "docker" },
				CloudConfiguration.class.getAnnotation(Profile.class).value());
		assertNotNull(CloudConfiguration.class.getAnnotation(EnableCircuitBreaker.class));
		assertNotNull(CloudConfiguration.class.getAnnotation(EnableDiscoveryClient.class));
		assertNotNull(CloudConfiguration.class.getAnnotation(EnableFeignClients.class));
		new CloudConfiguration();
	}
}
