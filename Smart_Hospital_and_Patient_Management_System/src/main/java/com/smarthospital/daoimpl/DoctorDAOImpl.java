package com.smarthospital.daoimpl;

import com.smarthospital.dao.DoctorDAO;
import com.smarthospital.entity.Department;
import com.smarthospital.entity.Doctor;
import com.smarthospital.entity.Specialization;
import com.smarthospital.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class DoctorDAOImpl implements DoctorDAO {

    private static final String BASE_QUERY =
            "select distinct d from Doctor d join fetch d.department left join fetch d.specializations";

    @Override
    public Doctor save(Doctor doctor) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            attachReferences(session, doctor);
            session.persist(doctor);
            tx.commit();
            return doctor;
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public Doctor update(Doctor doctor) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            Doctor managed = session.get(Doctor.class, doctor.getId());
            if (managed == null) {
                throw new IllegalArgumentException("Doctor not found");
            }
            attachReferences(session, doctor);
            managed.setFirstName(doctor.getFirstName());
            managed.setLastName(doctor.getLastName());
            managed.setGender(doctor.getGender());
            managed.setPhone(doctor.getPhone());
            managed.setEmail(doctor.getEmail());
            managed.setQualification(doctor.getQualification());
            managed.setExperienceYears(doctor.getExperienceYears());
            managed.setConsultationFee(doctor.getConsultationFee());
            managed.setAvailableDays(doctor.getAvailableDays());
            managed.setAvailableFrom(doctor.getAvailableFrom());
            managed.setAvailableTo(doctor.getAvailableTo());
            managed.setStatus(doctor.getStatus());
            managed.setDepartment(doctor.getDepartment());
            managed.getSpecializations().clear();
            managed.getSpecializations().addAll(doctor.getSpecializations());
            tx.commit();
            return managed;
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    /** Replaces detached Department / Specialization references with managed instances. */
    private void attachReferences(Session session, Doctor doctor) {
        if (doctor.getDepartment() != null && doctor.getDepartment().getId() != null) {
            Department department = session.get(Department.class, doctor.getDepartment().getId());
            if (department == null) {
                throw new IllegalArgumentException("Selected department does not exist");
            }
            doctor.setDepartment(department);
        }
        Set<Specialization> managed = new LinkedHashSet<>();
        if (doctor.getSpecializations() != null) {
            for (Specialization specialization : doctor.getSpecializations()) {
                if (specialization != null && specialization.getId() != null) {
                    Specialization found = session.get(Specialization.class, specialization.getId());
                    if (found != null) {
                        managed.add(found);
                    }
                }
            }
        }
        doctor.setSpecializations(managed);
    }

    @Override
    public Doctor findById(Long id) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(BASE_QUERY + " where d.id = :id", Doctor.class)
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
            Doctor doctor = session.get(Doctor.class, id);
            if (doctor != null) {
                doctor.getSpecializations().clear();
                session.remove(doctor);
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
    public List<Doctor> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(BASE_QUERY + " order by d.firstName, d.lastName", Doctor.class).list();
        }
    }

    @Override
    public List<Doctor> search(String keyword, Long departmentId, Long specializationId) {
        try (Session session = HibernateUtil.openSession()) {
            StringBuilder hql = new StringBuilder(BASE_QUERY + " where 1 = 1");
            boolean hasKeyword = keyword != null && !keyword.isBlank();
            if (hasKeyword) {
                hql.append(" and (lower(d.firstName) like :kw")
                        .append(" or lower(d.lastName) like :kw")
                        .append(" or lower(concat(d.firstName, ' ', d.lastName)) like :kw")
                        .append(" or lower(d.doctorCode) like :kw")
                        .append(" or lower(coalesce(d.qualification, '')) like :kw)");
            }
            if (departmentId != null) {
                hql.append(" and d.department.id = :deptId");
            }
            if (specializationId != null) {
                hql.append(" and exists (select 1 from Doctor d2 join d2.specializations s")
                        .append(" where d2.id = d.id and s.id = :specId)");
            }
            hql.append(" order by d.firstName, d.lastName");
            var query = session.createQuery(hql.toString(), Doctor.class);
            if (hasKeyword) {
                query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
            }
            if (departmentId != null) {
                query.setParameter("deptId", departmentId);
            }
            if (specializationId != null) {
                query.setParameter("specId", specializationId);
            }
            return query.list();
        }
    }

    @Override
    public List<Specialization> findAllSpecializations() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("from Specialization s order by s.name", Specialization.class).list();
        }
    }

    @Override
    public List<Specialization> findSpecializationsByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("from Specialization s where s.id in :ids order by s.name", Specialization.class)
                    .setParameter("ids", ids)
                    .list();
        }
    }

    @Override
    public long count() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("select count(d) from Doctor d", Long.class).uniqueResult();
        }
    }

    @Override
    public String nextDoctorCode() {
        try (Session session = HibernateUtil.openSession()) {
            Long maxId = session.createQuery("select coalesce(max(d.id), 0) from Doctor d", Long.class).uniqueResult();
            return String.format("DOC-%03d", (maxId == null ? 0 : maxId) + 1);
        }
    }

    @Override
    public boolean hasAppointments(Long doctorId) {
        try (Session session = HibernateUtil.openSession()) {
            long count = session.createQuery(
                            "select count(a) from Appointment a where a.doctor.id = :id", Long.class)
                    .setParameter("id", doctorId)
                    .uniqueResult();
            return count > 0;
        }
    }

    private void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
    }
}
