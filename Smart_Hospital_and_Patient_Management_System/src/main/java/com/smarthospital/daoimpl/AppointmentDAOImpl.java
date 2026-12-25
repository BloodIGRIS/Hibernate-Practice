package com.smarthospital.daoimpl;

import com.smarthospital.dao.AppointmentDAO;
import com.smarthospital.entity.Appointment;
import com.smarthospital.entity.Doctor;
import com.smarthospital.entity.Patient;
import com.smarthospital.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AppointmentDAOImpl implements AppointmentDAO {

    private static final String BASE_QUERY =
            "select distinct a from Appointment a join fetch a.patient"
                    + " join fetch a.doctor d left join fetch d.department";

    @Override
    public Appointment save(Appointment appointment) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            attachReferences(session, appointment);
            session.persist(appointment);
            tx.commit();
            return appointment;
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public Appointment update(Appointment appointment) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            Appointment managed = session.get(Appointment.class, appointment.getId());
            if (managed == null) {
                throw new IllegalArgumentException("Appointment not found");
            }
            attachReferences(session, appointment);
            managed.setPatient(appointment.getPatient());
            managed.setDoctor(appointment.getDoctor());
            managed.setAppointmentDate(appointment.getAppointmentDate());
            managed.setAppointmentTime(appointment.getAppointmentTime());
            managed.setReason(appointment.getReason());
            managed.setNotes(appointment.getNotes());
            managed.setStatus(appointment.getStatus());
            tx.commit();
            return managed;
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    private void attachReferences(Session session, Appointment appointment) {
        if (appointment.getPatient() != null && appointment.getPatient().getId() != null) {
            Patient patient = session.get(Patient.class, appointment.getPatient().getId());
            if (patient == null) {
                throw new IllegalArgumentException("Selected patient does not exist");
            }
            appointment.setPatient(patient);
        }
        if (appointment.getDoctor() != null && appointment.getDoctor().getId() != null) {
            Doctor doctor = session.get(Doctor.class, appointment.getDoctor().getId());
            if (doctor == null) {
                throw new IllegalArgumentException("Selected doctor does not exist");
            }
            appointment.setDoctor(doctor);
        }
    }

    @Override
    public Appointment findById(Long id) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(BASE_QUERY + " where a.id = :id", Appointment.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    @Override
    public void delete(Long id) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            Appointment appointment = session.get(Appointment.class, id);
            if (appointment != null) {
                session.remove(appointment);
            }
            tx.commit();
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public List<Appointment> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            BASE_QUERY + " order by a.appointmentDate desc, a.appointmentTime desc",
                            Appointment.class)
                    .list();
        }
    }

    @Override
    public List<Appointment> search(String keyword, String status, LocalDate date) {
        try (Session session = HibernateUtil.openSession()) {
            StringBuilder hql = new StringBuilder(BASE_QUERY + " where 1 = 1");
            boolean hasKeyword = keyword != null && !keyword.isBlank();
            boolean hasStatus = status != null && !status.isBlank();
            if (hasKeyword) {
                hql.append(" and (lower(concat(a.patient.firstName, ' ', a.patient.lastName)) like :kw")
                        .append(" or lower(concat(a.doctor.firstName, ' ', a.doctor.lastName)) like :kw")
                        .append(" or lower(a.patient.patientCode) like :kw")
                        .append(" or lower(coalesce(a.reason, '')) like :kw)");
            }
            if (hasStatus) {
                hql.append(" and a.status = :status");
            }
            if (date != null) {
                hql.append(" and a.appointmentDate = :date");
            }
            hql.append(" order by a.appointmentDate desc, a.appointmentTime desc");
            var query = session.createQuery(hql.toString(), Appointment.class);
            if (hasKeyword) {
                query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
            }
            if (hasStatus) {
                query.setParameter("status", status);
            }
            if (date != null) {
                query.setParameter("date", date);
            }
            return query.list();
        }
    }

    @Override
    public List<Appointment> findByPatient(Long patientId) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            BASE_QUERY + " where a.patient.id = :id"
                                    + " order by a.appointmentDate desc, a.appointmentTime desc",
                            Appointment.class)
                    .setParameter("id", patientId)
                    .list();
        }
    }

    @Override
    public List<Appointment> findByDoctor(Long doctorId) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            BASE_QUERY + " where a.doctor.id = :id"
                                    + " order by a.appointmentDate desc, a.appointmentTime desc",
                            Appointment.class)
                    .setParameter("id", doctorId)
                    .list();
        }
    }

    @Override
    public List<Appointment> findUpcoming(int limit) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            BASE_QUERY + " where a.status = 'SCHEDULED' and a.appointmentDate >= :today"
                                    + " order by a.appointmentDate asc, a.appointmentTime asc",
                            Appointment.class)
                    .setParameter("today", LocalDate.now())
                    .setMaxResults(limit)
                    .list();
        }
    }

    @Override
    public long count() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("select count(a) from Appointment a", Long.class).uniqueResult();
        }
    }

    @Override
    public boolean hasConflict(Long doctorId, LocalDate date, LocalTime time, Long excludeAppointmentId) {
        try (Session session = HibernateUtil.openSession()) {
            String hql = "select count(a) from Appointment a where a.doctor.id = :doctorId"
                    + " and a.appointmentDate = :date and a.appointmentTime = :time"
                    + " and a.status <> 'CANCELLED'";
            if (excludeAppointmentId != null) {
                hql += " and a.id <> :excludeId";
            }
            var query = session.createQuery(hql, Long.class)
                    .setParameter("doctorId", doctorId)
                    .setParameter("date", date)
                    .setParameter("time", time);
            if (excludeAppointmentId != null) {
                query.setParameter("excludeId", excludeAppointmentId);
            }
            Long count = query.uniqueResult();
            return count != null && count > 0;
        }
    }

    private void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
    }
}
