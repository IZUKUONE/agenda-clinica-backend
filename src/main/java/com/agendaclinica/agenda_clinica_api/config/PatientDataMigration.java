package com.agendaclinica.agenda_clinica_api.config;

import com.agendaclinica.agenda_clinica_api.security.Cpf;
import com.agendaclinica.agenda_clinica_api.security.DataProtector;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Slf4j
@Configuration
public class PatientDataMigration {

    @Bean
    @Order(0)
    CommandLineRunner protectPatientData(DataSource dataSource, DataProtector protector) {
        return args -> {
            JdbcTemplate jdbc = new JdbcTemplate(dataSource);
            Set<String> columns = readColumns(jdbc);
            if (columns.isEmpty()) return;
            widenColumns(jdbc);
            migrateRows(jdbc, protector, columns.contains("cpf"), columns.contains("birth_date"));
        };
    }

    private static Set<String> readColumns(JdbcTemplate jdbc) {
        try {
            return new HashSet<>(jdbc.queryForList(
                    "select column_name from information_schema.columns where table_name = 'patient' and table_schema = current_schema()",
                    String.class));
        } catch (RuntimeException e) {
            log.warn("Não foi possível inspecionar a tabela de pacientes: {}", e.getMessage());
            return Set.of();
        }
    }

    private static void widenColumns(JdbcTemplate jdbc) {
        for (String column : List.of("name", "email", "phone")) {
            try {
                jdbc.execute("alter table patient alter column " + column + " type text");
            } catch (RuntimeException e) {
                log.warn("Não foi possível ajustar a coluna patient.{}: {}", column, e.getMessage());
            }
        }
    }

    private static void migrateRows(JdbcTemplate jdbc, DataProtector protector, boolean legacyCpf, boolean legacyBirth) {
        String select = "select id, name, " + (legacyCpf ? "cpf" : "null") + " as cpf, email, phone, "
                + (legacyBirth ? "birth_date" : "null") + " as birth_date from patient where name not like 'v1:%'";
        String update = "update patient set name = ?, email = ?, phone = ?, email_hash = ?, cpf_hash = ?, birth_date_enc = ?"
                + (legacyCpf ? ", cpf = null" : "") + (legacyBirth ? ", birth_date = null" : "") + " where id = ?";
        List<Map<String, Object>> rows = jdbc.queryForList(select);
        for (Map<String, Object> row : rows) {
            String name = String.valueOf(row.get("name"));
            String email = row.get("email") == null ? null : String.valueOf(row.get("email")).trim().toLowerCase(Locale.ROOT);
            String phone = row.get("phone") == null ? null : String.valueOf(row.get("phone"));
            String cpf = row.get("cpf") == null ? "" : Cpf.digits(String.valueOf(row.get("cpf")));
            String birth = row.get("birth_date") == null ? null : String.valueOf(row.get("birth_date"));
            jdbc.update(update,
                    protector.encrypt(name),
                    email == null ? null : protector.encrypt(email),
                    phone == null ? null : protector.encrypt(phone),
                    email == null ? null : protector.hash(email),
                    cpf.isEmpty() ? null : protector.hash(cpf),
                    birth == null ? null : protector.encrypt(birth),
                    row.get("id"));
        }
        if (!rows.isEmpty()) log.info("Dados pessoais de {} paciente(s) protegidos.", rows.size());
    }
}
