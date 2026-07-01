package com.fitness.ApiGateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Arrays;

@SpringBootApplication
public class ApiGatewayApplication {
	public static void main(String[] args) {
		ConfigurableApplicationContext context = SpringApplication.run(ApiGatewayApplication.class, args);

		// Check if RouteDefinitionRouteLocator is loaded
		String[] beanNames = context.getBeanNamesForType(org.springframework.cloud.gateway.route.RouteDefinitionRouteLocator.class);
		System.out.println("RouteDefinitionRouteLocator beans: " + Arrays.toString(beanNames));

		// Check route definitions
		try {
			Object routes = context.getBean("org.springframework.cloud.gateway.route.RouteDefinitionRouteLocator");
			System.out.println("Route locator found: " + routes);
		} catch (Exception e) {
			System.out.println("Route locator NOT found: " + e.getMessage());
		}
	}
}