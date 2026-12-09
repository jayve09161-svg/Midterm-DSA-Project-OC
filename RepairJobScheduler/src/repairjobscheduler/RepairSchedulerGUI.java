package repairjobscheduler;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
/**
 *
 * @author ASUS
 */
import java.awt.Color;
import java.io.IOException;
import javax.swing.JOptionPane;

public class RepairSchedulerGUI extends javax.swing.JFrame {

    private final RepairQueue queue = new RepairQueue();
    private final RepairJobStorage jobStorage = new RepairJobStorage();
    private RepairJob[] processedJobs = new RepairJob[0];
    private int nextJobNumber = 1;
    private boolean storageReady;


    /** Initializes the scheduler, restores saved jobs, and prepares the display. */
    public RepairSchedulerGUI() {
        initComponents();
        loadJobs();
        setSize(820, 520);
        setLocationRelativeTo(null);
        refreshDisplay();
    }

    /** Restores saved jobs and history; reports an error if the file cannot be loaded. */
    private void loadJobs() {
        try {
            RepairJobStorage.State savedState = jobStorage.load();
            for (int i = 0; i < savedState.jobs.length; i++) {
                queue.enqueue(savedState.jobs[i]);
            }
            processedJobs = savedState.processedJobs;
            nextJobNumber = savedState.nextJobNumber;
            storageReady = true;
        } catch (IOException ex) {
            showError("Could not load saved jobs: " + ex.getMessage());
        }
    }

    /** Updates the pending-job list and the label showing the next job and queue size. */
    private void refreshDisplay() {
        pendingArea.setText(queue.toDisplayString());
        RepairJob next = queue.peek();
        if (next == null) {
            nextLabel.setText("Next repair: none  |  Pending: 0");
        } else {
            nextLabel.setText("Next repair: " + next.getJobId() + " (" + next.getCustomerName()
                    + ")  |  Pending: " + queue.size());
        }
    }

    /** Displays a successful operation message using the status label's success color. */
    private void showOk(String msg) {
        statusLabel.setForeground(new Color(0, 120, 0));
        statusLabel.setText(" " + msg);
    }

    /** Displays an error message using the status label's error color. */
    private void showError(String msg) {
        statusLabel.setForeground(Color.RED);
        statusLabel.setText(" " + msg);
    }

    /** Builds a job ID with a numeric portion padded to at least three digits. */
    private String makeJobId(int n) {
        String num = "" + n;
        while (num.length() < 3) {
            num = "0" + num;
        }
        return "JOB-" + num;
    }

    /** Checks that a contact number contains between 7 and 11 digits. */
    private boolean isValidContact(String s) {
        if (s.length() < 7 || s.length() > 11) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** Validates the form, saves a new job, and adds it to the end of the queue. */
    private void registerJob() {
        if (!storageReady) {
            showError("Saved jobs could not be loaded; no changes were made.");
            return;
        }

        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();
        String device = deviceField.getText().trim();
        String issue = issueField.getText().trim();

        if (name.length() == 0 || device.length() == 0 || issue.length() == 0) {
            showError("Name, device, and issue are required.");
            return;
        }
        if (!isValidContact(contact)) {
            showError("Contact number must be 7 to 11 digits (numbers only).");
            return;
        }

        String id = makeJobId(nextJobNumber);
        RepairJob job = new RepairJob(id, name, contact, device, issue);
        RepairJob[] currentJobs = queue.toArray();
        RepairJob[] updatedJobs = new RepairJob[currentJobs.length + 1];
        for (int i = 0; i < currentJobs.length; i++) {
            updatedJobs[i] = currentJobs[i];
        }
        updatedJobs[updatedJobs.length - 1] = job;
        try {
            jobStorage.save(updatedJobs, processedJobs, nextJobNumber + 1);
        } catch (IOException ex) {
            showError("Could not save the job: " + ex.getMessage());
            return;
        }

        nextJobNumber++;
        queue.enqueue(job);
        nameField.setText("");
        contactField.setText("");
        deviceField.setText("");
        issueField.setText("");

        showOk("Registered " + id + " for " + name + ". Position in queue: " + queue.size());
        refreshDisplay();

    }

    /** Saves the next queued job as processed, then removes it from the pending queue. */
    private void processNext() {
        if (!storageReady) {
            showError("Saved jobs could not be loaded; no changes were made.");
            return;
        }

        RepairJob nextJob = queue.peek();
        if (nextJob == null) {
            showError("No pending jobs to process.");
            return;
        }
        RepairJob[] currentJobs = queue.toArray();
        RepairJob[] updatedJobs = new RepairJob[currentJobs.length - 1];
        for (int i = 1; i < currentJobs.length; i++) {
            updatedJobs[i - 1] = currentJobs[i];
        }

        // Build the new history before saving so the pending and processed lists stay in sync.
        RepairJob[] updatedProcessedJobs = new RepairJob[processedJobs.length + 1];
        for (int i = 0; i < processedJobs.length; i++) {
            updatedProcessedJobs[i] = processedJobs[i];
        }
        updatedProcessedJobs[updatedProcessedJobs.length - 1] = nextJob;

        try {
            jobStorage.save(updatedJobs, updatedProcessedJobs, nextJobNumber);
        } catch (IOException ex) {
            showError("Could not save the queue: " + ex.getMessage());
            return;
        }

        // Only remove the job from the queue after its move to history is safely saved.
        RepairJob job = queue.dequeue();
        processedJobs = updatedProcessedJobs;
        refreshDisplay();
        showOk("Processing " + job.getJobId() + " (" + job.getCustomerName() + ")");
        JOptionPane.showMessageDialog(this,
                "Now repairing:\n\nJob ID: " + job.getJobId()
                + "\nCustomer: " + job.getCustomerName()
                + "\nContact: " + job.getContactNumber()
                + "\nDevice: " + job.getDeviceType()
                + "\nIssue: " + job.getIssue(),
                "Process Next Repair", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Finds a pending job by the entered ID and reports its queue position. */
    private void searchJob() {
        String id = searchField.getText().trim().toUpperCase();
        if (id.length() == 0) {
            showError("Enter a Job ID to search.");
            return;
        }
        RepairJob found = queue.searchById(id);
        if (found == null) {
            showError("NOT FOUND: no pending job with ID " + id
                    + " (it may already be processed).");
        } else {
            int pos = queue.positionOf(found.getJobId());
            showOk("FOUND: " + found + "  | queue position: " + pos);
        }
    }

    /** Opens the history window with the jobs that have already been processed. */
    private void showProcessedJobs() {
        if (!storageReady) {
            showError("Saved jobs could not be loaded; processed history is unavailable.");
            return;
        }

        ProcessedJobsFrame historyFrame = new ProcessedJobsFrame();
        historyFrame.setProcessedJobs(processedJobs);
        historyFrame.setLocationRelativeTo(this);
        historyFrame.setVisible(true);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollBar1 = new javax.swing.JScrollBar();
        formPanel = new javax.swing.JPanel();
        lblName = new javax.swing.JLabel();
        nameField = new javax.swing.JTextField();
        lblContact = new javax.swing.JLabel();
        contactField = new javax.swing.JTextField();
        lblDevice = new javax.swing.JLabel();
        deviceField = new javax.swing.JTextField();
        lblIssue = new javax.swing.JLabel();
        issueField = new javax.swing.JTextField();
        registerBtn = new javax.swing.JButton();
        processBtn = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        searchBtn = new javax.swing.JButton();
        pendingPanel = new javax.swing.JPanel();
        nextLabel = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        pendingArea = new javax.swing.JTextArea();
        statusPanel = new javax.swing.JPanel();
        statusLabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Computer Repair Job Scheduler");

        formPanel.setBackground(new java.awt.Color(0, 255, 255));
        formPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Register Repair Job"));
        formPanel.setPreferredSize(new java.awt.Dimension(280, 400));
        formPanel.setLayout(new java.awt.GridLayout(14, 1, 0, 4));

        lblName.setText("Customer name:");
        formPanel.add(lblName);

        nameField.addActionListener(this::nameFieldActionPerformed);
        formPanel.add(nameField);

        lblContact.setText("Contact number (digits only):");
        formPanel.add(lblContact);
        formPanel.add(contactField);

        lblDevice.setText("Device (e.g. Laptop, Desktop):");
        formPanel.add(lblDevice);
        formPanel.add(deviceField);

        lblIssue.setText("Issue description:");
        formPanel.add(lblIssue);
        formPanel.add(issueField);

        registerBtn.setBackground(new java.awt.Color(0, 102, 255));
        registerBtn.setForeground(new java.awt.Color(255, 255, 255));
        registerBtn.setText("Register Job");
        registerBtn.addActionListener(this::registerBtnActionPerformed);
        formPanel.add(registerBtn);

        processBtn.setText("Process Next Repair");
        processBtn.addActionListener(this::processBtnActionPerformed);
        formPanel.add(processBtn);

        jLabel1.setText("Search by Job ID (e.g. JOB-001):");
        formPanel.add(jLabel1);

        searchField.addActionListener(this::searchFieldActionPerformed);
        formPanel.add(searchField);

        jButton1.setText("Processed Jobs");
        jButton1.addActionListener(this::jButton1ActionPerformed);
        formPanel.add(jButton1);

        searchBtn.setText("Search");
        searchBtn.addActionListener(this::searchBtnActionPerformed);
        formPanel.add(searchBtn);

        getContentPane().add(formPanel, java.awt.BorderLayout.WEST);

        pendingPanel.setBackground(new java.awt.Color(204, 255, 255));
        pendingPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Pending Jobs"));
        pendingPanel.setLayout(new java.awt.BorderLayout());

        nextLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        nextLabel.setText("Next repair: none  |  Pending: 0");
        pendingPanel.add(nextLabel, java.awt.BorderLayout.PAGE_START);

        pendingArea.setEditable(false);
        pendingArea.setColumns(20);
        pendingArea.setFont(new java.awt.Font("Monospaced", 0, 13)); // NOI18N
        pendingArea.setRows(5);
        jScrollPane1.setViewportView(pendingArea);

        pendingPanel.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        getContentPane().add(pendingPanel, java.awt.BorderLayout.CENTER);

        statusPanel.setLayout(new java.awt.BorderLayout());

        statusLabel.setText(" ");
        statusPanel.add(statusLabel, java.awt.BorderLayout.CENTER);

        getContentPane().add(statusPanel, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /** Leaves Enter in the name field without triggering a separate action. */
    private void nameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_nameFieldActionPerformed
    }//GEN-LAST:event_nameFieldActionPerformed

    /** Leaves Enter in the search field to the Search button's action. */
    private void searchFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchFieldActionPerformed
    }//GEN-LAST:event_searchFieldActionPerformed

    /** Runs job registration when the Register Job button is pressed. */
    private void registerBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_registerBtnActionPerformed
        registerJob();
    }//GEN-LAST:event_registerBtnActionPerformed

    /** Processes the next queued repair when the button is pressed. */
    private void processBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_processBtnActionPerformed
        processNext();
    }//GEN-LAST:event_processBtnActionPerformed

    /** Searches pending jobs when the Search button is pressed. */
    private void searchBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBtnActionPerformed
        searchJob();
    }//GEN-LAST:event_searchBtnActionPerformed

    /** Opens the processed-jobs history when its button is pressed. */
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        showProcessedJobs();
    }//GEN-LAST:event_jButton1ActionPerformed

    /** Starts the scheduler window on Swing's event-dispatch thread. */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
             ex.printStackTrace();
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new RepairSchedulerGUI().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField contactField;
    private javax.swing.JTextField deviceField;
    private javax.swing.JPanel formPanel;
    private javax.swing.JTextField issueField;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollBar jScrollBar1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblContact;
    private javax.swing.JLabel lblDevice;
    private javax.swing.JLabel lblIssue;
    private javax.swing.JLabel lblName;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel nextLabel;
    private javax.swing.JTextArea pendingArea;
    private javax.swing.JPanel pendingPanel;
    private javax.swing.JButton processBtn;
    private javax.swing.JButton registerBtn;
    private javax.swing.JButton searchBtn;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel statusLabel;
    private javax.swing.JPanel statusPanel;
    // End of variables declaration//GEN-END:variables
}
