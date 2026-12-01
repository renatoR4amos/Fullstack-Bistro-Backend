package cl.duoc.bistro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BistroBackendApplication {

	public static void main(String[] args) {
		sanitizeUrlEnv("DB_URL");
		sanitizeTrimEnv("DB_USER");
		sanitizeTrimEnv("DB_PASSWORD");
		sanitizeTrimEnv("JWT_SECRET");
		SpringApplication.run(BistroBackendApplication.class, args);
	}

	private static void sanitizeUrlEnv(String key) {
		String val = System.getenv(key);
		if (val != null && !val.isBlank()) {
			String clean = val.trim().split("\\s+")[0];
			System.setProperty(key, clean);
		}
	}

	private static void sanitizeTrimEnv(String key) {
		String val = System.getenv(key);
		if (val != null) {
			System.setProperty(key, val.trim());
		}
	}
}
