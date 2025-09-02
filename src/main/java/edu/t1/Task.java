package edu.t1;

public class Task implements Runnable {
    String name;

    public Task (String name) {
        this.name = name;
    }

    @Override
    public void run() {
        System.out.println("In progress: " + name);
    }

    public String toString() {
        return name;
    }
}
