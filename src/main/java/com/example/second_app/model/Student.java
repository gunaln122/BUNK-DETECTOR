package com.example.second_app.model;

import jakarta.persistence.*;

@Entity
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String rollNo;
    private String dept;
    private int totalClasses;
    private int attendedClasses;
    private double percentage;
    private String status;
    private int canBunk;
    private String pin;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String n){this.name=n;}
    public String getRollNo(){return rollNo;} public void setRollNo(String r){this.rollNo=r;}
    public String getDept(){return dept;} public void setDept(String d){this.dept=d;}
    public int getTotalClasses(){return totalClasses;} public void setTotalClasses(int t){this.totalClasses=t;}
    public int getAttendedClasses(){return attendedClasses;} public void setAttendedClasses(int a){this.attendedClasses=a;}
    public double getPercentage(){return percentage;} public void setPercentage(double p){this.percentage=p;}
    public String getStatus(){return status;} public void setStatus(String s){this.status=s;}
    public int getCanBunk(){return canBunk;} public void setCanBunk(int c){this.canBunk=c;}
    public String getPin(){return pin;} public void setPin(String p){this.pin=p;}
}