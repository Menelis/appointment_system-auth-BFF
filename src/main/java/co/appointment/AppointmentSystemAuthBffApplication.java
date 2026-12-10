package co.appointment;

import co.appointment.config.ApplicationConfigurationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@SuppressWarnings({"HideUtilityClassConstructor"})
@EnableConfigurationProperties({ApplicationConfigurationProperties.class})
public class AppointmentSystemAuthBffApplication {

    static void main(final String[] args) {
        SpringApplication.run(AppointmentSystemAuthBffApplication.class, args);
    }
}
