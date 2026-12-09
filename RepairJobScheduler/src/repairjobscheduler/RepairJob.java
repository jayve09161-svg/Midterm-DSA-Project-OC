/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repairjobscheduler;

/**
 * Holds the identifying and repair details for one customer's job.
 * @author ASUS EXPERTBOOK
 */
public class RepairJob {
    private final String jobId;
    private final String customerName;
    private final String contactNumber;
    private final String deviceType;
    private final String issue;

    /** Creates a repair job from its ID, customer contact, device, and issue details. */
    public RepairJob(String jobId, String customerName, String contactNumber,
                     String deviceType, String issue) {
        this.jobId = jobId;
        this.customerName = customerName;
        this.contactNumber = contactNumber;
        this.deviceType = deviceType;
        this.issue = issue;
    }

    /** Returns this repair job's unique ID. */
    public String getJobId(){ 
        return jobId; 
    }

    /** Returns the customer's name associated with this repair job. */
    public String getCustomerName(){ 
        return customerName; 
    }

    /** Returns the customer's contact number. */
    public String getContactNumber(){ 
        return contactNumber; 
    }

    /** Returns the type of device submitted for repair. */
    public String getDeviceType(){ 
        return deviceType; 
    }

    /** Returns the reported issue that needs repair. */
    public String getIssue(){ 
        return issue; 
    }

    /** Formats the job details as a single pipe-separated line for display. */
    @Override
    public String toString() {
        return jobId + " | " + customerName + " | " + contactNumber
                + " | " + deviceType + " | " + issue;
    }
}

