package de.bbs2wob.pixeldesaster.Stundenplan.service;

import de.bbs2wob.pixeldesaster.Stundenplan.model.ClassEntity;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.ClassRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ClassService {

    @Autowired
    private ClassRepository classRepository;

    public List<ClassEntity> getAllClasses() {
        List<ClassEntity> classes = classRepository.findAll();
        return classes;
    }
}