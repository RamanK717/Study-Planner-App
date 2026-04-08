package com.example.studyplannerapp;

public class Task {

    int id, status;
    String subject, task, priority, time;

    public Task(int id, String subject, String task, String priority, String time, int status) {
        this.id = id;
        this.subject = subject;
        this.task = task;
        this.priority = priority;
        this.time = time;
        this.status = status;
    }

    public int getId() { return id; }
    public String getSubject() { return subject; }
    public String getTask() { return task; }
    public String getPriority() { return priority; }
    public String getTime() { return time; }
    public int getStatus() { return status; }

    public void setStatus(int status) {
        this.status = status;
    }
}