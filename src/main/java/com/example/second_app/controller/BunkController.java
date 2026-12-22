package com.example.second_app.controller;

import com.example.second_app.model.Attendance;
import com.example.second_app.model.LeaveRequest;
import com.example.second_app.model.Student;
import com.example.second_app.repository.AttendanceRepository;
import com.example.second_app.repository.LeaveRepository;
import com.example.second_app.repository.StudentRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class BunkController {

    private final StudentRepository repo;
    private final AttendanceRepository attendanceRepo;
    private final LeaveRepository leaveRepo;

    public BunkController(StudentRepository repo, AttendanceRepository attendanceRepo, LeaveRepository leaveRepo) {
        this.repo = repo;
        this.attendanceRepo = attendanceRepo;
        this.leaveRepo = leaveRepo;
    }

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
                s.setPin("100" + (i + 1));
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

    @GetMapping("/student")
    public String studentPage(Model model) {
        model.addAttribute("students", repo.findAll());
        return "index";
    }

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
    public Set<String> getPending() {
        return pending;
    }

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
            if (liveStatus.get(name).contains("On Leave")) {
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
        if (type.equals("present") && !approved.contains(name)) {
            return name + " join pannala, Present poda mudiyadhu!";
        }
        Attendance a = attendanceRepo.findByNameIgnoreCaseAndDate(name, LocalDate.now())
                .orElse(new Attendance());
        a.setName(name);
        a.setDate(LocalDate.now());
        a.setStatus(type);
        attendanceRepo.save(a);
        return name + " ku " + type + " save aayiduchu! " + LocalDate.now();
    }

    @GetMapping("/history/{name}")
    @ResponseBody
    public Map<String, Object> history(@PathVariable String name) {
        List<Attendance> list = attendanceRepo.findByNameIgnoreCaseOrderByDateDesc(name);
        long present = list.stream().filter(a -> a.getStatus().equals("present")).count();
        long absent = list.stream().filter(a -> a.getStatus().equals("absent")).count();
        long leave = list.stream().filter(a -> a.getStatus().equals("leave")).count();
        return Map.of("name", name, "present", present, "absent", absent, "leave", leave, "records", list);
    }

    // ---------- LEAVE REQUEST ----------
    @GetMapping("/leave-request")
    @ResponseBody
    public String leaveRequest(@RequestParam String name, @RequestParam String pin,
                               @RequestParam String date, @RequestParam String reason) {
        for (Student s : repo.findAll()) {
            if (s.getName().equalsIgnoreCase(name)) {
                if (!s.getPin().equals(pin)) return "❌ Wrong PIN!";
                LeaveRequest l = new LeaveRequest();
                l.setName(s.getName());
                l.setDate(LocalDate.parse(date));
                l.setReason(reason);
                l.setStatus("PENDING");
                leaveRepo.save(l);
                return "✅ Leave request teacher ku poayiduchu!";
            }
        }
        return "❌ Name not in the list!";
    }

    @GetMapping("/leave-pending")
    @ResponseBody
    public List<LeaveRequest> leavePending() {
        return leaveRepo.findByStatusOrderByDateAsc("PENDING");
    }

    @GetMapping("/leave-approve/{id}")
    @ResponseBody
    public String leaveApprove(@PathVariable Long id) {
        LeaveRequest l = leaveRepo.findById(id).orElse(null);
        if (l == null) return "Not found";
        l.setStatus("APPROVED");
        leaveRepo.save(l);
        Attendance a = attendanceRepo.findByNameIgnoreCaseAndDate(l.getName(), l.getDate())
                .orElse(new Attendance());
        a.setName(l.getName());
        a.setDate(l.getDate());
        a.setStatus("leave");
        attendanceRepo.save(a);
        liveStatus.put(l.getName(), "On Leave 📝");
        return l.getName() + " leave approved!";
    }

    @GetMapping("/leave-reject/{id}")
    @ResponseBody
    public String leaveReject(@PathVariable Long id) {
        LeaveRequest l = leaveRepo.findById(id).orElse(null);
        if (l == null) return "Not found";
        l.setStatus("REJECTED");
        leaveRepo.save(l);
        return l.getName() + " leave rejected!";
    }
}
