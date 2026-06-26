package com.ariadna.vetclinic.repository;

import com.ariadna.vetclinic.model.Appointment;
import com.ariadna.vetclinic.model.Appointment.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByVetId(Long vetId);

    List<Appointment> findByPetId(Long petId);

    List<Appointment> findByEstado(Status estado);

    @Query("""
        SELECT a FROM Appointment a
        WHERE a.vet.id = :vetId
        AND a.estado != 'CANCELADA'
        AND a.fechaHora < :fechaHoraFin
        AND FUNCTION('TIMESTAMPADD', MINUTE, a.duracionMinutos, a.fechaHora) > :fechaHoraInicio
    """)
    List<Appointment> findOverlappingAppointments(
        @Param("vetId") Long vetId,
        @Param("fechaHoraInicio") LocalDateTime fechaHoraInicio,
        @Param("fechaHoraFin") LocalDateTime fechaHoraFin
    );
}