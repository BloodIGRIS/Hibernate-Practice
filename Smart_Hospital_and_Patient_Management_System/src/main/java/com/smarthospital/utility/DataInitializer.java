package com.smarthospital.utility;

import com.smarthospital.dao.AppointmentDAO;
import com.smarthospital.dao.PaymentDAO;
import com.smarthospital.daoimpl.AppointmentDAOImpl;
import com.smarthospital.daoimpl.PaymentDAOImpl;
import com.smarthospital.entity.Appointment;
import com.smarthospital.entity.Department;
import com.smarthospital.entity.Doctor;
import com.smarthospital.entity.Invoice;
import com.smarthospital.entity.Patient;
import com.smarthospital.entity.Payment;
import com.smarthospital.entity.Prescription;
import com.smarthospital.entity.PrescriptionItem;
import com.smarthospital.entity.Specialization;
import com.smarthospital.service.AppointmentService;
import com.smarthospital.service.AuthService;
import com.smarthospital.service.BillingService;
import com.smarthospital.service.DepartmentService;
import com.smarthospital.service.DoctorService;
import com.smarthospital.service.PatientService;
import com.smarthospital.service.PrescriptionService;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Creates the SessionFactory at startup and inserts demo data the first time the
 * application runs against an empty database.
 *
 * Login accounts created: admin / admin123 (ADMIN), doctor / doctor123 (DOCTOR)
 * and reception / reception123 (RECEPTIONIST).
 */
@WebListener
public class DataInitializer implements ServletContextListener {

    private static final String DEFAULT_PASSWORD = "admin123";
    private static final String STAFF_PASSWORD = "reception123";
    private static final String DOCTOR_PASSWORD = "doctor123";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            boolean seeded = seedIfEmpty();
            sce.getServletContext().log(seeded
                    ? "Smart Hospital: demo data seeded successfully."
                    : "Smart Hospital: database already contains data.");
        } catch (Throwable ex) {
            sce.getServletContext().log("Smart Hospital: could not initialise demo data", ex);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        HibernateUtil.shutdown();
    }

    /**
     * Seeds demo data only when the users table is empty. Returns true if data was inserted.
     */
    public static boolean seedIfEmpty() {
        AuthService authService = new AuthService();
        if (new com.smarthospital.daoimpl.UserDAOImpl().count() > 0) {
            return false;
        }

        /* ---------- 1. Users ---------- */
        authService.register("admin", DEFAULT_PASSWORD, DEFAULT_PASSWORD, "Hospital Administrator", "admin@smarthospital.local");
        com.smarthospital.dao.UserDAO userDAO = new com.smarthospital.daoimpl.UserDAOImpl();
        com.smarthospital.entity.User admin = userDAO.findByUsername("admin");
        com.smarthospital.service.UserService userService = new com.smarthospital.service.UserService();
        userService.updateUser(admin.getId(), admin.getUsername(), admin.getFullName(), admin.getEmail(),
                "ADMIN", true, null);
        userService.createUser("reception", STAFF_PASSWORD, "Priya Sharma", "priya.sharma@smarthospital.local",
                "RECEPTIONIST", true);
        userService.createUser("doctor", DOCTOR_PASSWORD, "Dr. Rajesh Kulkarni",
                "rajesh.kulkarni@smarthospital.local", "DOCTOR", true);

        /* ---------- 2. Departments ---------- */
        DepartmentService departmentService = new DepartmentService();
        Department cardiology = departmentService.createDepartment(new Department(
                "CARD", "Cardiology", "Heart and vascular care, including ECG, ECHO and angiography.",
                "Block A, 2nd Floor", "020-2654 1201"));
        Department neurology = departmentService.createDepartment(new Department(
                "NEUR", "Neurology", "Brain, spine and nervous system disorders.",
                "Block B, 3rd Floor", "020-2654 1202"));
        Department orthopedics = departmentService.createDepartment(new Department(
                "ORTH", "Orthopedics", "Bone, joint and spine care with physiotherapy support.",
                "Block C, 1st Floor", "020-2654 1203"));
        Department pediatrics = departmentService.createDepartment(new Department(
                "PEDI", "Pediatrics", "Child and newborn care, vaccination and growth monitoring.",
                "Block A, 1st Floor", "020-2654 1204"));
        Department dermatology = departmentService.createDepartment(new Department(
                "DERM", "Dermatology", "Skin, hair and nail treatments.",
                "Block D, 2nd Floor", "020-2654 1205"));

        /* ---------- 3. Specializations ---------- */
        DoctorService doctorService = new DoctorService();
        Map<String, Long> specIds = new LinkedHashMap<>();
        for (Specialization existing : doctorService.getSpecializations()) {
            specIds.put(existing.getName(), existing.getId());
        }
        if (specIds.isEmpty()) {
            seedSpecializations();
            for (Specialization existing : doctorService.getSpecializations()) {
                specIds.put(existing.getName(), existing.getId());
            }
        }

        /* ---------- 4. Doctors ---------- */
        Doctor rajesh = doctorService.createDoctor(doctor(
                "Rajesh", "Kulkarni", "Male", "98220 11001", "rajesh.kulkarni@smarthospital.local",
                "MD, DM (Cardiology)", 18, "900", "Mon, Wed, Fri", "09:00", "14:00", "ACTIVE",
                cardiology), specList(specIds, "Cardiology", "Interventional Cardiology"));
        Doctor sneha = doctorService.createDoctor(doctor(
                "Sneha", "Deshmukh", "Female", "98220 11002", "sneha.deshmukh@smarthospital.local",
                "MD (Medicine), DM (Neurology)", 12, "800", "Tue, Thu, Sat", "10:00", "16:00", "ACTIVE",
                neurology), specList(specIds, "Neurology", "General Medicine"));
        Doctor amit = doctorService.createDoctor(doctor(
                "Amit", "Joshi", "Male", "98220 11003", "amit.joshi@smarthospital.local",
                "MS (Orthopedics)", 15, "700", "Mon - Sat", "09:00", "13:00", "ACTIVE",
                orthopedics), specList(specIds, "Orthopedics"));
        Doctor kavita = doctorService.createDoctor(doctor(
                "Kavita", "Iyer", "Female", "98220 11004", "kavita.iyer@smarthospital.local",
                "MD (Pediatrics)", 9, "600", "Mon - Fri", "09:30", "15:30", "ACTIVE",
                pediatrics), specList(specIds, "Pediatrics", "General Medicine"));
        Doctor rohit = doctorService.createDoctor(doctor(
                "Rohit", "Patil", "Male", "98220 11005", "rohit.patil@smarthospital.local",
                "MD (Dermatology)", 7, "550", "Tue, Thu, Sat", "11:00", "17:00", "ACTIVE",
                dermatology), specList(specIds, "Dermatology"));
        Doctor meera = doctorService.createDoctor(doctor(
                "Meera", "Nair", "Female", "98220 11006", "meera.nair@smarthospital.local",
                "MD (Medicine), DNB (Cardiology)", 11, "850", "Wed - Sat", "10:00", "16:00", "ACTIVE",
                cardiology), specList(specIds, "Cardiology", "General Medicine"));

        /* ---------- 5. Patients with their one-to-one medical records ---------- */
        PatientService patientService = new PatientService();
        Patient aarav = patientService.registerPatient(patient(
                "Aarav", "Sharma", "Male", "1990-04-12", "98765 43210", "aarav.sharma@example.com",
                "Flat 402, Shanti Residency, Kothrud, Pune 411038", "O+",
                "Sunita Sharma", "98765 43211"), 
                "No known drug allergies", "Hypertension (diagnosed 2023)",
                "Appendectomy in 2012. On Telmisartan 40 mg daily since 2023.",
                "Father has hypertension; mother is diabetic.", "Non-smoker, occasional alcohol.");
        Patient ananya = patientService.registerPatient(patient(
                "Ananya", "Kulkarni", "Female", "1986-09-03", "98765 43220", "ananya.kulkarni@example.com",
                "12, Lake View Apartments, Baner, Pune 411045", "A+",
                "Vikram Kulkarni", "98765 43221"),
                "Penicillin", "Migraine without aura",
                "Recurrent migraine for 4 years, about 2 episodes per month.",
                "Mother has migraine.", "Works as a software architect; screen time is high.");
        Patient vivaan = patientService.registerPatient(patient(
                "Vivaan", "Patil", "Male", "2019-01-22", "98765 43230", "patil.family@example.com",
                "House 7, Ganesh Nagar, Aundh, Pune 411007", "B+",
                "Snehal Patil", "98765 43231"),
                "No known allergies", "-",
                "Immunisation up to date. Chickenpox in 2024.",
                "No significant family history.", "Active child, no chronic illness.");
        Patient diya = patientService.registerPatient(patient(
                "Diya", "Deshmukh", "Female", "1998-06-18", "98765 43240", "diya.deshmukh@example.com",
                "B-604, Green Meadows, Wakad, Pune 411057", "AB+",
                "Mohan Deshmukh", "98765 43241"),
                "Dust mite allergy", "Atopic dermatitis (childhood)",
                "Eczema flares during winter; managed with topical steroids.",
                "Brother has asthma.", "College student, plays badminton.");
        Patient arjun = patientService.registerPatient(patient(
                "Arjun", "Iyer", "Male", "1975-11-05", "98765 43250", "arjun.iyer@example.com",
                "9, Saraswat Colony, Shivajinagar, Pune 411005", "O-",
                "Lakshmi Iyer", "98765 43251"),
                "Sulfa drugs", "Lumbar spondylosis, Type 2 diabetes",
                "Type 2 diabetes since 2016 on Metformin 500 mg twice daily. Lower back pain since 2022.",
                "Father had coronary artery disease.", "Bank manager, sedentary desk job.");
        Patient isha = patientService.registerPatient(patient(
                "Isha", "Joshi", "Female", "1993-02-27", "98765 43260", "isha.joshi@example.com",
                "303, Sunrise Towers, Pimple Saudagar, Pune 411027", "A-",
                "Ramesh Joshi", "98765 43261"),
                "No known allergies", "Hypothyroidism",
                "Hypothyroidism on Thyroxine 50 mcg every morning since 2021.",
                "Mother has hypothyroidism.", "Marketing executive, regular exerciser.");

        /* ---------- 6. Appointments (past, today and upcoming) ---------- */
        AppointmentDAO appointmentDAO = new AppointmentDAOImpl();
        LocalDate today = LocalDate.now();

        Appointment aaravToday = appointment(aarav, rajesh, today, "10:00", "Routine cardiac check-up", Appointment.SCHEDULED, appointmentDAO);
        appointment(ananya, sneha, today, "11:00", "Recurring migraine", Appointment.SCHEDULED, appointmentDAO);
        appointment(vivaan, kavita, today.plusDays(1), "10:30", "Fever and cough", Appointment.SCHEDULED, appointmentDAO);
        appointment(diya, rohit, today.plusDays(2), "11:30", "Skin allergy and itching", Appointment.SCHEDULED, appointmentDAO);
        appointment(arjun, amit, today.plusDays(3), "09:30", "Knee and lower back pain", Appointment.SCHEDULED, appointmentDAO);
        appointment(isha, rajesh, today.plusDays(4), "12:00", "Palpitations and fatigue", Appointment.SCHEDULED, appointmentDAO);

        appointment(aarav, rajesh, today.minusDays(12), "10:00", "Follow-up BP review", Appointment.COMPLETED, appointmentDAO);
        appointment(ananya, sneha, today.minusDays(25), "11:00", "Migraine follow-up", Appointment.COMPLETED, appointmentDAO);
        appointment(vivaan, kavita, today.minusDays(40), "10:00", "Vaccination review", Appointment.COMPLETED, appointmentDAO);
        appointment(diya, rohit, today.minusDays(8), "12:00", "Rash on right arm", Appointment.CANCELLED, appointmentDAO);
        appointment(arjun, amit, today.minusDays(70), "10:00", "Lower back pain", Appointment.COMPLETED, appointmentDAO);
        appointment(isha, meera, today.minusDays(95), "11:00", "Chest tightness on exertion", Appointment.COMPLETED, appointmentDAO);
        appointment(aarav, meera, today.minusDays(128), "10:30", "ECG review", Appointment.COMPLETED, appointmentDAO);
        appointment(vivaan, kavita, today.minusDays(20), "10:00", "Cold and mild fever", Appointment.CANCELLED, appointmentDAO);
        appointment(arjun, rajesh, today.minusDays(55), "12:30", "Chest discomfort while walking", Appointment.COMPLETED, appointmentDAO);
        appointment(diya, rohit, today.minusDays(100), "11:30", "Eczema flare-up", Appointment.COMPLETED, appointmentDAO);

        /* ---------- 7. Prescriptions with medicines ---------- */
        PrescriptionService prescriptionService = new PrescriptionService();
        prescriptionService.createPrescription(prescription(aarav, rajesh,
                "Stage 1 hypertension", "Low-salt diet, 30 minutes brisk walk daily. Monitor BP twice a week.",
                today.plusDays(10), items(
                        new PrescriptionItem("Telmisartan", "40 mg", "1-0-0", "30 days", "After breakfast"),
                        new PrescriptionItem("Metoprolol Succinate", "25 mg", "0-0-1", "30 days", "At bedtime"))));
        prescriptionService.createPrescription(prescription(ananya, sneha,
                "Migraine without aura", "Maintain a headache diary. Avoid skipped meals and limit screen time before sleep.",
                today.plusDays(20), items(
                        new PrescriptionItem("Naproxen", "500 mg", "1-1-1", "3 days", "After food"),
                        new PrescriptionItem("Domperidone", "10 mg", "1-0-1", "3 days", "Before food, only if nauseous"))));
        prescriptionService.createPrescription(prescription(arjun, amit,
                "Lumbar sprain with mild spondylosis", "Avoid lifting heavy weights. Start physiotherapy after 5 days.",
                today.plusDays(15), items(
                        new PrescriptionItem("Aceclofenac", "100 mg", "1-0-1", "5 days", "After food"),
                        new PrescriptionItem("Thiocolchicoside", "4 mg", "1-0-1", "5 days", "After food"),
                        new PrescriptionItem("Calcium Carbonate + Vitamin D3", "500 mg", "0-0-1", "30 days", "After dinner"))));
        prescriptionService.createPrescription(prescription(vivaan, kavita,
                "Acute viral pharyngitis", "Warm saline gargles, plenty of fluids and rest.",
                today.plusDays(5), items(
                        new PrescriptionItem("Paracetamol Syrup", "250 mg / 5 ml", "5 ml", "3 days", "Three times a day after food"),
                        new PrescriptionItem("Cetirizine Syrup", "5 mg / 5 ml", "5 ml", "5 days", "At bedtime"))));
        prescriptionService.createPrescription(prescription(isha, meera,
                "Suspected angina, under evaluation", "Avoid strenuous activity until the stress test report is reviewed.",
                today.plusDays(7), items(
                        new PrescriptionItem("Aspirin", "75 mg", "1-0-0", "30 days", "After lunch"),
                        new PrescriptionItem("Atorvastatin", "10 mg", "0-0-1", "30 days", "At bedtime"))));
        prescriptionService.createPrescription(prescription(diya, rohit,
                "Atopic dermatitis flare", "Use a mild cleanser and apply moisturiser twice daily.",
                today.plusDays(14), items(
                        new PrescriptionItem("Hydrocortisone Cream", "1%", "Apply thin layer", "7 days", "Twice daily on affected area"),
                        new PrescriptionItem("Cetirizine", "10 mg", "0-0-1", "7 days", "At bedtime"))));

        /* ---------- 8. Invoices and payments ---------- */
        BillingService billingService = new BillingService();
        PaymentDAO paymentDAO = new PaymentDAOImpl();
        String staff = "Priya Sharma";

        Invoice inv1 = billingService.createInvoice(invoice(aarav, today.minusDays(128), today.minusDays(118),
                "850", "0", "250", "0", "Cardiology consultation with ECG"));
        pay(paymentDAO, inv1, "1100", "CARD", "TXN-CARD-88410", today.minusDays(128), staff);

        Invoice inv2 = billingService.createInvoice(invoice(diya, today.minusDays(100), today.minusDays(93),
                "550", "320", "0", "0", "Dermatology consultation and medicines"));
        pay(paymentDAO, inv2, "870", "UPI", "UPI-7721903412", today.minusDays(100), staff);

        Invoice inv3 = billingService.createInvoice(invoice(isha, today.minusDays(95), today.minusDays(88),
                "850", "60", "400", "0", "Cardiology consultation, ECG and lipid profile"));
        pay(paymentDAO, inv3, "600", "UPI", "UPI-5531089276", today.minusDays(95), staff);
        pay(paymentDAO, inv3, "300", "CASH", null, today.minusDays(70), staff);

        Invoice inv4 = billingService.createInvoice(invoice(arjun, today.minusDays(70), today.minusDays(60),
                "700", "420", "300", "0", "Orthopedic consultation, X-ray and medicines"));
        pay(paymentDAO, inv4, "1420", "NET_BANKING", "NEFT-AXIS-990217", today.minusDays(68), staff);

        Invoice inv5 = billingService.createInvoice(invoice(arjun, today.minusDays(55), today.minusDays(45),
                "900", "310", "650", "100", "Cardiology consultation, TMT and medicines"));
        pay(paymentDAO, inv5, "1000", "CARD", "TXN-CARD-90233", today.minusDays(55), staff);

        Invoice inv6 = billingService.createInvoice(invoice(vivaan, today.minusDays(40), today.minusDays(33),
                "600", "0", "150", "50", "Pediatric consultation and vaccination"));
        pay(paymentDAO, inv6, "700", "CASH", null, today.minusDays(40), staff);

        Invoice inv7 = billingService.createInvoice(invoice(ananya, today.minusDays(25), today.minusDays(18),
                "800", "180", "0", "0", "Neurology consultation and medicines"));
        pay(paymentDAO, inv7, "500", "CARD", "TXN-CARD-91337", today.minusDays(25), staff);

        Invoice inv8 = billingService.createInvoice(invoice(aarav, today.minusDays(12), today.minusDays(5),
                "900", "240", "150", "50", "Cardiology follow-up, ECG and medicines"));
        pay(paymentDAO, inv8, "1240", "UPI", "UPI-8129054731", today.minusDays(12), staff);

        billingService.createInvoice(invoice(diya, today.minusDays(2), today.plusDays(6),
                "550", "260", "0", "0", "Dermatology consultation and medicines"));

        billingService.createInvoice(invoice(isha, today.minusDays(1), today.plusDays(9),
                "850", "120", "650", "0", "Cardiology consultation, TMT and medicines"));

        Invoice cancelled = billingService.createInvoice(invoice(arjun, today.minusDays(6), today.plusDays(4),
                "700", "0", "200", "0", "Duplicate billing entry"));
        billingService.cancelInvoice(cancelled.getId());

        return true;
    }

    /** Specializations are inserted directly through Hibernate (no dedicated service is needed). */
    private static void seedSpecializations() {
        String[][] rows = {
                {"Cardiology", "Heart and blood vessel disorders"},
                {"Interventional Cardiology", "Angioplasty, stenting and catheter procedures"},
                {"Neurology", "Brain, spinal cord and nerve disorders"},
                {"Orthopedics", "Bones, joints, ligaments and spine"},
                {"Pediatrics", "Child health, growth and vaccination"},
                {"Dermatology", "Skin, hair and nail conditions"},
                {"Oncology", "Cancer diagnosis and treatment"},
                {"General Medicine", "Primary care and internal medicine"}
        };
        try (org.hibernate.Session session = HibernateUtil.openSession()) {
            org.hibernate.Transaction tx = session.beginTransaction();
            for (String[] row : rows) {
                Specialization specialization = new Specialization(row[0], row[1]);
                session.persist(specialization);
            }
            tx.commit();
        }
    }

    private static Doctor doctor(String firstName, String lastName, String gender, String phone, String email,
                                 String qualification, int experience, String fee, String days,
                                 String from, String to, String status, Department department) {
        Doctor doctor = new Doctor();
        doctor.setFirstName(firstName);
        doctor.setLastName(lastName);
        doctor.setGender(gender);
        doctor.setPhone(phone);
        doctor.setEmail(email);
        doctor.setQualification(qualification);
        doctor.setExperienceYears(experience);
        doctor.setConsultationFee(new BigDecimal(fee));
        doctor.setAvailableDays(days);
        doctor.setAvailableFrom(LocalTime.parse(from));
        doctor.setAvailableTo(LocalTime.parse(to));
        doctor.setStatus(status);
        doctor.setDepartment(department);
        return doctor;
    }

    private static List<Long> specList(Map<String, Long> specIds, String... specializationNames) {
        List<Long> ids = new ArrayList<>();
        for (String name : specializationNames) {
            Long id = specIds.get(name);
            if (id != null) {
                ids.add(id);
            }
        }
        return ids;
    }

    private static Patient patient(String firstName, String lastName, String gender, String dob, String phone,
                                   String email, String address, String bloodGroup,
                                   String emergencyName, String emergencyPhone) {
        Patient patient = new Patient();
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setGender(gender);
        patient.setDateOfBirth(LocalDate.parse(dob));
        patient.setPhone(phone);
        patient.setEmail(email);
        patient.setAddress(address);
        patient.setBloodGroup(bloodGroup);
        patient.setEmergencyContactName(emergencyName);
        patient.setEmergencyContactPhone(emergencyPhone);
        patient.setActive(true);
        return patient;
    }

    private static Prescription prescription(Patient patient, Doctor doctor, String diagnosis, String advice,
                                             LocalDate followUp, List<PrescriptionItem> items) {
        Prescription prescription = new Prescription();
        prescription.setPatient(patient);
        prescription.setDoctor(doctor);
        prescription.setDiagnosis(diagnosis);
        prescription.setAdvice(advice);
        prescription.setFollowUpDate(followUp);
        for (PrescriptionItem item : items) {
            prescription.addItem(item);
        }
        return prescription;
    }

    private static List<PrescriptionItem> items(PrescriptionItem... items) {
        List<PrescriptionItem> list = new ArrayList<>();
        for (PrescriptionItem item : items) {
            list.add(item);
        }
        return list;
    }

    private static Invoice invoice(Patient patient, LocalDate issueDate, LocalDate dueDate, String consultation,
                                   String medicine, String other, String discount, String notes) {
        Invoice invoice = new Invoice();
        invoice.setPatient(patient);
        invoice.setIssueDate(issueDate);
        invoice.setDueDate(dueDate);
        invoice.setConsultationFee(new BigDecimal(consultation));
        invoice.setMedicineCharges(new BigDecimal(medicine));
        invoice.setOtherCharges(new BigDecimal(other));
        invoice.setDiscount(new BigDecimal(discount));
        invoice.setNotes(notes);
        return invoice;
    }

    private static void pay(PaymentDAO paymentDAO, Invoice invoice, String amount, String method,
                            String reference, LocalDate date, String receivedBy) {
        Payment payment = new Payment();
        payment.setInvoice(invoice);
        payment.setAmount(new BigDecimal(amount));
        payment.setPaymentMethod(method);
        payment.setTransactionReference(reference);
        payment.setPaymentDate(date.atTime(11, 30));
        payment.setReceivedBy(receivedBy);
        paymentDAO.save(payment);
    }

    private static Appointment appointment(Patient patient, Doctor doctor, LocalDate date, String time,
                                           String reason, String status, AppointmentDAO dao) {
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(date);
        appointment.setAppointmentTime(LocalTime.parse(time));
        appointment.setReason(reason);
        appointment.setStatus(status);
        return dao.save(appointment);
    }

    /** Allows running {@code java com.smarthospital.utility.DataInitializer} to create tables + demo data. */
    public static void main(String[] args) {
        boolean seeded = seedIfEmpty();
        System.out.println(seeded ? "Database seeded with demo data." : "Database already contains data.");
        HibernateUtil.shutdown();
    }
}
