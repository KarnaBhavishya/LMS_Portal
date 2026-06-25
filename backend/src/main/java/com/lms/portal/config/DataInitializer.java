package com.lms.portal.config;

import com.lms.portal.model.User;
import com.lms.portal.model.Subject;
import com.lms.portal.repository.UserRepository;
import com.lms.portal.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create Admin if not exists
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User(
                "admin",
                "admin@lms.com",
                passwordEncoder.encode("admin123"),
                "ADMIN",
                "System Administrator"
            );
            userRepository.save(admin);
        }

        // Create Lecturer if not exists
        User lecturer = null;
        if (!userRepository.existsByUsername("lecturer")) {
            lecturer = new User(
                "lecturer",
                "lecturer@lms.com",
                passwordEncoder.encode("lecturer123"),
                "LECTURER",
                "Dr. John Doe"
            );
            lecturer = userRepository.save(lecturer);
        } else {
            lecturer = userRepository.findByUsername("lecturer").orElse(null);
        }

        // Create Student if not exists
        if (!userRepository.existsByUsername("student")) {
            User student = new User(
                "student",
                "student@lms.com",
                passwordEncoder.encode("student123"),
                "STUDENT",
                "Alice Smith"
            );
            userRepository.save(student);
        }

        // Seed some subjects if none exist
        if (subjectRepository.count() == 0 && lecturer != null) {
            Subject javaSub = new Subject(
                "CS101",
                "Java Programming",
                "Introduction to Java programming language, OOP concepts, exceptions, and collections.",
                lecturer
            );
            subjectRepository.save(javaSub);

            Subject webSub = new Subject(
                "CS102",
                "Web Development",
                "Full-stack web development using HTML, CSS, JavaScript, and React.",
                lecturer
            );
            subjectRepository.save(webSub);

            Subject dbSub = new Subject(
                "CS103",
                "Database Systems",
                "Fundamentals of database design, SQL, normalization, and transactions.",
                lecturer
            );
            subjectRepository.save(dbSub);
        }
    }
}
