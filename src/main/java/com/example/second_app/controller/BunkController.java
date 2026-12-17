package com.example.second_app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.second_app.model.Student;
import com.example.second_app.repository.StudentRepository;
import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class BunkController {

    private final StudentRepository repo;
    public BunkController(StudentRepository repo) { this.repo = repo; }

    private Map<String, Long> lastSeen = new ConcurrentHashMap<>();
    private Map<String, String> liveStatus = new ConcurrentHashMap<>();
    private Set<String> pending = ConcurrentHashMap.newKeySet();
    private Set<String> approved = ConcurrentHashMap.newKeySet();

   @PostConstruct
public void add10Students() {
    if (repo.count() == 0) {
        String[] names = {"Gunal","Gowtham","Hari","Karthi","Vijay","Arun","Priya","Divya","Suresh","Meena"};
        for (int i = 0; i < names.length; i++) {
            Student s = new Student();
            s.setName(names[i]);
            s.setRollNo("CSE-" + (100 + i));
            s.setDept("CSE");
            s.setTotalClasses(0);
            s.setAttendedClasses(0);
            s.setPercentage(100.0);
            s.setStatus("Not Joined");
            s.setCanBunk(0);
            s.setPin("100" + (i+1));
            repo.save(s);
        }
    }
    for (Student s : repo.findAll()) {
        if (!liveStatus.containsKey(s.getName())) {
            liveStatus.put(s.getName(), "Not Joined ⚪");
        }
    }
}

    @GetMapping("/")
    public String home() {
        return "redirect:/student";
    }

    // STUDENT LINK - Aana File index thaan!
    @GetMapping("/student")
    public String studentPage(Model model) {
        model.addAttribute("students", repo.findAll());
        return "index";
    }

    // TEACHER LINK - Aana File index thaan!
    @GetMapping("/teacher")
    public String teacherPage(Model model) {
        model.addAttribute("students", repo.findAll());
        return "index";
    }

    @GetMapping("/teacher-login")
    @ResponseBody
    public String teacherLogin(@RequestParam String password) {
        if (password.equals("teacher123")) return "OK";
        return "WRONG";
    }

    @GetMapping("/request-join")
    @ResponseBody
    public String requestJoin(@RequestParam String name, @RequestParam String pin) {
        for (Student s : repo.findAll()) {
            if (s.getName().equalsIgnoreCase(name)) {
                if (!s.getPin().equals(pin)) return "WRONG_PIN";
                pending.add(name);
                liveStatus.put(name, "Waiting for Teacher Approval ⏳");
                return "WAITING";
            }
        }
        return "NOT_FOUND";
    }

    @GetMapping("/pending")
    @ResponseBody
    public Set<String> getPending() { return pending; }

    @GetMapping("/approve/{name}")
    @ResponseBody
    public String approve(@PathVariable String name) {
        pending.remove(name);
        approved.add(name);
        lastSeen.put(name, System.currentTimeMillis());
        liveStatus.put(name, "JOINED - In Class 🟢");
        return "Approved " + name;
    }

    @GetMapping("/reject/{name}")
    @ResponseBody
    public String reject(@PathVariable String name) {
        pending.remove(name);
        approved.remove(name);
        liveStatus.put(name, "Rejected ❌ - Proxy?");
        return "Rejected " + name;
    }

    @GetMapping("/heartbeat")
    @ResponseBody
    public String heartbeat(@RequestParam String name) {
        if (!approved.contains(name)) return "NOT_APPROVED";
        lastSeen.put(name, System.currentTimeMillis());
        liveStatus.put(name, "JOINED - In Class 🟢");
        return "OK";
    }

    @GetMapping("/live")
    @ResponseBody
    public Map<String, String> live() {
        long now = System.currentTimeMillis();
        for (String name : liveStatus.keySet()) {
            if (pending.contains(name)) {
                liveStatus.put(name, "Waiting for Teacher Approval ⏳");
                continue;
            }
            Long last = lastSeen.get(name);
            if (last == null) {
                if (!approved.contains(name)) liveStatus.put(name, "Not Joined ⚪");
            } else if (now - last > 15000) {
                liveStatus.put(name, "LEFT - BUNK! 🔴");
            } else if (approved.contains(name)) {
                liveStatus.put(name, "JOINED - In Class 🟢");
            }
        }
        return liveStatus;
    }

    @GetMapping("/mark/{name}/{type}")
    @ResponseBody
    public String markAttendance(@PathVariable String name, @PathVariable String type) {
        for (Student s : repo.findAll()) {
            if (s.getName().equalsIgnoreCase(name)) {
                s.setTotalClasses(s.getTotalClasses() + 1);
                if (type.equals("present")) s.setAttendedClasses(s.getAttendedClasses() + 1);
                double p = (double) s.getAttendedClasses() * 100 / s.getTotalClasses();
                s.setPercentage(Math.round(p * 100.0) / 100.0);
                s.setStatus(p >= 75 ? "Safe" : "Risk");
                repo.save(s);
                return name + " ku " + type + " potachu! %: " + p;
            }
        }
        return "Student Not Found";
    }
}