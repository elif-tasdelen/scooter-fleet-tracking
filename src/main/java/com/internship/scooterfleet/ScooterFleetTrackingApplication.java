package com.internship.scooterfleet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication = @Configuration + @EnableAutoConfiguration + @ComponentScan.
// The @ComponentScan part is the important one for us: Spring only looks for
// @Service/@Repository/@RestController etc. INSIDE this class's package and below
// (com.internship.scooterfleet.*) — that's why controller/service/repository/... all
// live under this same package instead of somewhere else.
@SpringBootApplication
public class ScooterFleetTrackingApplication {

	// Every Java program starts here — this isn't Spring-specific, it's how the JVM
	// finds where to begin (like Program.cs's Main in a C# console/ASP.NET app).
	public static void main(String[] args) {
		// This one line boots the whole application: starts the embedded Tomcat
		// server, scans for @Component-annotated classes, wires them together (DI),
		// and reads application.properties.
		SpringApplication.run(ScooterFleetTrackingApplication.class, args);
	}

}
 