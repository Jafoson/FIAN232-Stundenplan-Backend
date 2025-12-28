package de.bbs2wob.pixeldesaster.Stundenplan.controller;

import de.bbs2wob.pixeldesaster.Stundenplan.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;

public abstract class BaseControllerTest {

    @Autowired
    protected JwtUtil jwtUtil;

    protected String getAdminToken() {
        return "Bearer " + jwtUtil.generateAccessToken("admin@test.de", "ADMIN");
    }

    protected String getTeacherToken() {
        return "Bearer " + jwtUtil.generateAccessToken("lehrer@test.de", "TEACHER");
    }

    protected String getStudentToken() {
        return "Bearer " + jwtUtil.generateAccessToken("student@test.de", "STUDENTS");
    }
}