package de.bbs2wob.pixeldesaster.Stundenplan.service;

import de.bbs2wob.pixeldesaster.Stundenplan.dto.ClassRequest;
import de.bbs2wob.pixeldesaster.Stundenplan.model.ClassEntity;
import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.ClassRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ClassService {

        @Autowired
        private ClassRepository classRepository;

        @Autowired
        private UserRepository userRepository;

        public List<ClassEntity> getAllClasses() {
                List<ClassEntity> classes = classRepository.findAll();
                return classes;
        }

        public List<ClassEntity> getDividedClasses() {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                String username = userDetails.getUsername();

                User user = userRepository.findByEmail(username)
                                .orElseThrow(() -> new UsernameNotFoundException("Benutzer nicht gefunden"));

                // Für Lehrer und Schüler nur die zugewiesenen Klassen zurückgeben
                return classRepository.findClassesForUser(user.getId());
        }

        public ClassEntity createClass(ClassEntity classEntity) {
                return classRepository.save(classEntity);
        }

        public ClassEntity updateClass(Long id, ClassRequest request) {
                ClassEntity classToUpdate = classRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException("Klasse nicht gefunden"));
                classToUpdate.setName(request.getName());

                Set<User> teachers = request.getTeachers().stream()
                                .map(teacherId -> userRepository.findById(teacherId)
                                                .orElseThrow(() -> new EntityNotFoundException(
                                                                "Lehrer nicht gefunden: " + teacherId)))
                                .collect(Collectors.toSet());

                Set<User> students = request.getStudents().stream()
                                .map(studentId -> userRepository.findById(studentId)
                                                .orElseThrow(() -> new EntityNotFoundException(
                                                                "Schüler nicht gefunden: " + studentId)))
                                .collect(Collectors.toSet());

                classToUpdate.setTeachers(teachers);
                classToUpdate.setStudents(students);
                return classRepository.save(classToUpdate);
        }

        public void deleteClass(Long id) {
                classRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException("Klasse nicht gefunden"));
                classRepository.deleteById(id);
        }
}