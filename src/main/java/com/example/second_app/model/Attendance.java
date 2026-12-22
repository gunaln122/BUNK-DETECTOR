package com.example.second_app.model;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Attendance {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private LocalDate date;
    private String status;
    public Long getId(){return id;}
    public String getName(){return name;}
    public void setName(String name){this.name=name;}
    public LocalDate getDate(){return date;}
    public void setDate(LocalDate date){this.date=date;}
    public String getStatus(){return status;}
    public void setStatus(String status){this.status=status;}
}
