package com.remication.backend;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/poc")
public class PocController {
    private final JdbcTemplate jdbcTemplate;

    public PocController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/medication")
    public Medication getTestMedication() {
        // Every request runs a query against the local MySQL database.
        return jdbcTemplate.queryForObject(
            "SELECT id, name FROM medications WHERE id = ?",
            (rs, rowNum) -> new Medication(rs.getLong("id"), rs.getString("name")),
            1
        );
    }

    public record Medication(long id, String name) {}
}
