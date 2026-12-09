/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repairjobscheduler;

/**
 * Stores one repair job and a link to the next node in the queue.
 * @author ASUS EXPERTBOOK
 */
public class JobNode {
    RepairJob data;
    JobNode next;

    /** Creates a node containing the given job with no next node linked yet. */
    public JobNode(RepairJob data) {
        this.data = data;
        this.next = null;
    }
}

