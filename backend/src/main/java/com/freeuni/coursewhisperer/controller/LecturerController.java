package com.freeuni.coursewhisperer.controller;

import com.freeuni.coursewhisperer.data.api.dto.CreatedLecturerDTO;
import com.freeuni.coursewhisperer.data.api.dto.LecturerDTO;
import com.freeuni.coursewhisperer.data.api.dto.LecturerResponse;
import com.freeuni.coursewhisperer.service.LecturerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lecturer")
public class LecturerController {

    private final LecturerService lecturerService;

    public LecturerController(LecturerService lecturerService) {
        this.lecturerService = lecturerService;
    }

    @GetMapping("/all")
    public ResponseEntity<List<LecturerResponse>> getAllLecturers() {
        return ResponseEntity.ok().body(lecturerService.getAllLecturers());
    }

    @GetMapping("/get/{email}")
    public ResponseEntity<LecturerResponse> getLecturerByEmail(@PathVariable String email) {
        return ResponseEntity.ok().body(lecturerService.getLecturerByEmail(email));
    }

    @PostMapping("/create")
    public ResponseEntity<CreatedLecturerDTO> createLecturer(@RequestBody LecturerDTO lecturer) {
        return ResponseEntity.ok().body(lecturerService.createLecturer(lecturer));
    }

    @PutMapping("/update/{email}")
    public ResponseEntity<LecturerResponse> updateLecturer(@PathVariable String email, @RequestBody LecturerDTO lecturer) {
        return ResponseEntity.ok().body(lecturerService.updateLecturer(email, lecturer));
    }

    @DeleteMapping("/delete/{email}")
    public ResponseEntity<String> deleteLecturer(@PathVariable String email) {
        lecturerService.deleteLecturer(email);
        return ResponseEntity.ok().body("Lecturer deleted successfully");
    }
}
