/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repairjobscheduler;

/**
 * A linked FIFO queue that stores repair jobs in the order they were registered.
 * @author ASUS EXPERTBOOK
 */
public class RepairQueue {
    private JobNode front;
    private JobNode rear;
    private int size;

    /** Creates an empty queue for repair jobs. */
    public RepairQueue() {
        front = null;
        rear = null;
        size = 0;
    }

    /** Checks whether the queue currently has no jobs. */
    public boolean isEmpty() {
        return front == null;
    }

    /** Adds a job to the back of the queue so jobs stay in arrival order. */
    public void enqueue(RepairJob job) {
        JobNode node = new JobNode(job);
        if (isEmpty()) {
            front = node;
            rear = node;
        } else {
            rear.next = node;
            rear = node;
        }
        size++;
    }

    /** Removes and returns the next job, or returns null when the queue is empty. */
    public RepairJob dequeue() {
        if (isEmpty()) {
            return null;
        }
        RepairJob job = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return job;
    }

    /** Returns the number of jobs currently waiting in the queue. */
    public int size() {
        return size;
    }

    /** Returns the next job without removing it, or null if the queue is empty. */
    public RepairJob peek() {
        return isEmpty() ? null : front.data;
    }

    /** Copies pending jobs into an array in the order they will be processed. */
    public RepairJob[] toArray() {
        RepairJob[] jobs = new RepairJob[size];
        JobNode current = front;
        int index = 0;
        while (current != null) {
            jobs[index] = current.data;
            index++;
            current = current.next;
        }
        return jobs;
    }

    /** Finds a pending job by ID, ignoring letter case; returns null if none matches. */
    public RepairJob searchById(String id) {
        JobNode current = front;
        while (current != null) {
            if (sameText(current.data.getJobId(), id)) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    /** Compares two strings without considering whether their letters are uppercase. */
    private boolean sameText(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        for (int i = 0; i < a.length(); i++) {
            if (Character.toUpperCase(a.charAt(i)) != Character.toUpperCase(b.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** Finds a job's 1-based position in the queue, or returns -1 if it is not present. */
    public int positionOf(String id) {
        JobNode current = front;
        int position = 1;
        while (current != null) {
            if (sameText(current.data.getJobId(), id)) {
                return position;
            }
            current = current.next;
            position++;
        }
        return -1;
    }

    /** Formats pending jobs as numbered lines for display in the scheduler window. */
    public String toDisplayString() {
        StringBuilder sb = new StringBuilder();
        JobNode current = front;
        int n = 1;
        while (current != null) {
            sb.append(n).append(". ").append(current.data).append("\n");
            current = current.next;
            n++;
        }
        return sb.toString();
    }
}