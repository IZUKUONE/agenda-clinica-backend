package com.agendaclinica.agenda_clinica_api.repository;
import com.agendaclinica.agenda_clinica_api.model.AppointmentType;
import com.agendaclinica.agenda_clinica_api.model.ClinicUnit;
import com.agendaclinica.agenda_clinica_api.model.Doctor;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class DoctorSpecs {

    private DoctorSpecs() {}

    public static Specification<Doctor> search(AppointmentType type, String specialty, String healthInsurance,
                                               String unit, String neighborhood, String city) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (type == AppointmentType.TELEHEALTH) {
                predicates.add(cb.isTrue(root.get("telehealth")));
            } else {
                predicates.add(cb.isTrue(root.get("inPerson")));
            }

            if (specialty != null) {
                predicates.add(cb.equal(root.get("specialty").get("name"), specialty));
            }

            if (healthInsurance != null) {
                predicates.add(cb.equal(root.join("healthInsurances").get("name"), healthInsurance));
            }

            if (type != AppointmentType.TELEHEALTH && (unit != null || neighborhood != null || city != null)) {
                Join<Doctor, ClinicUnit> u = root.join("clinicUnit", JoinType.INNER);
                if (unit != null) predicates.add(cb.equal(u.get("name"), unit));
                if (neighborhood != null) predicates.add(cb.equal(u.get("neighborhood"), neighborhood));
                if (city != null) predicates.add(cb.equal(u.get("city"), city));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}