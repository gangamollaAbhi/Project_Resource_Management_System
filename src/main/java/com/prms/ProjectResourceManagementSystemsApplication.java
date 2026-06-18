package com.prms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

// Added exclude parameter to stop the MySQL startup error completely
@SpringBootApplication(exclude = {org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration.class})
public class ProjectResourceManagementSystemsApplication {

<<<<<<< HEAD
    public static void main(String[] args) {

        SpringApplication.run(
                ProjectResourceManagementSystemsApplication.class,
                args
        );
    }
=======
	public static void main(String[] args) {
		System.setProperty("java.awt.headless", "false");
		SpringApplication.run(ProjectResourceManagementSystemsApplication.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void launchBrowserOnStartup() {
		// Matches your port configuration
		String dashboardUrl = "http://localhost:8080/view/employee/dashboard";
		
		if (Desktop.isDesktopSupported()) {
			Desktop desktop = Desktop.getDesktop();
			try {
				desktop.browse(new URI(dashboardUrl));
				System.out.println("🚀 Browser launched successfully to: " + dashboardUrl);
			} catch (IOException | URISyntaxException e) {
				System.err.println("❌ Failed to automatically launch browser: " + e.getMessage());
			}
		} else {
			System.out.println("⚠️ Desktop environment not supported. Please visit: " + dashboardUrl);
		}
	}
>>>>>>> 3c505a7 (Added Employee Dashboard module UI)
}