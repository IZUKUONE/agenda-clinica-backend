package com.agendaclinica.agenda_clinica_api.config;
import com.agendaclinica.agenda_clinica_api.model.HealthInsurance;
import com.agendaclinica.agenda_clinica_api.model.Specialty;
import com.agendaclinica.agenda_clinica_api.repository.HealthInsuranceRepository;
import com.agendaclinica.agenda_clinica_api.repository.SpecialtyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.List;

@Configuration
public class DataLoader {

    @Bean
    @Order(1)
    CommandLineRunner seed(HealthInsuranceRepository insurances, SpecialtyRepository specialties) {
        return args -> {
            if (insurances.count() == 0) {
                insurances.saveAll(List.of(
                        new HealthInsurance("Unimed"),
                        new HealthInsurance("Amil"),
                        new HealthInsurance("Bradesco Saúde"),
                        new HealthInsurance("SulAmérica")));
            }
            if (specialties.count() == 0) {
                specialties.saveAll(List.of(
                        new Specialty("Cardiologia", "Coração e vasos"),
                        new Specialty("Neurologia", "Sistema nervoso"),
                        new Specialty("Hematologia", "Sangue e doenças"),
                        new Specialty("Pneumologia", "Respiração"),
                        new Specialty("Ortopedia", "Osso e movimento"),
                        new Specialty("Endocrinologia", "Hormônios"),
                        new Specialty("Oftalmologia", "Visão"),
                        new Specialty("Odontologia", "Saúde bucal"),
                        new Specialty("Pediatria", "Crianças"),
                        new Specialty("Gastroenterologia", "Sistema digestivo"),
                        new Specialty("Clínica Geral", "Avaliação inicial"),
                        new Specialty("Dermatologia", "Pele e alergias")));
            }
        };
    }
}
