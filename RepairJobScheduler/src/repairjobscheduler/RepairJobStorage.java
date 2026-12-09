package repairjobscheduler;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/** Reads and writes pending jobs and processed history in the user's data folder. */
final class RepairJobStorage {
    private static final int FILE_VERSION = 2;
    private final File file;

    /** Sets the saved-jobs file location in the user's home directory. */
    RepairJobStorage() {
        File folder = new File(System.getProperty("user.home"), ".repairjobscheduler");
        file = new File(folder, "pending-jobs.dat");
    }

    /** Loads pending jobs, processed history, and the next ID number from disk. */
    State load() throws IOException {
        if (!file.exists()) {
            return new State(new RepairJob[0], new RepairJob[0], 1);
        }

        try (DataInputStream input = new DataInputStream(new FileInputStream(file))) {
            int version = input.readInt();
            if (version != 1 && version != FILE_VERSION) {
                throw new IOException("The saved jobs file has an invalid version.");
            }

            int nextJobNumber = input.readInt();
            int count = input.readInt();
            if (nextJobNumber < 1 || count < 0) {
                throw new IOException("The saved jobs file has invalid data.");
            }

            RepairJob[] jobs = new RepairJob[count];
            for (int i = 0; i < count; i++) {
                jobs[i] = readJob(input);
            }

            // Version 1 files contain only pending jobs, so their history starts empty.
            RepairJob[] processedJobs = new RepairJob[0];
            if (version >= 2) {
                int processedCount = input.readInt();
                if (processedCount < 0) {
                    throw new IOException("The saved jobs file has invalid data.");
                }
                processedJobs = new RepairJob[processedCount];
                for (int i = 0; i < processedCount; i++) {
                    processedJobs[i] = readJob(input);
                }
            }
            return new State(jobs, processedJobs, nextJobNumber);
        }
    }

    /** Reads one job's fields in the order used by the storage file format. */
    private RepairJob readJob(DataInputStream input) throws IOException {
        return new RepairJob(input.readUTF(), input.readUTF(), input.readUTF(),
                input.readUTF(), input.readUTF());
    }

    /** Saves pending jobs, processed history, and the next job number to disk. */
    void save(RepairJob[] jobs, RepairJob[] processedJobs, int nextJobNumber) throws IOException {
        File folder = file.getParentFile();
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Could not create the saved-jobs folder.");
        }
        if (!folder.isDirectory()) {
            throw new IOException("The saved-jobs path is not a folder.");
        }

        try (DataOutputStream output = new DataOutputStream(new FileOutputStream(file))) {
            output.writeInt(FILE_VERSION);
            output.writeInt(nextJobNumber);
            output.writeInt(jobs.length);
            writeJobs(output, jobs);
            output.writeInt(processedJobs.length);
            writeJobs(output, processedJobs);
        }
    }

    /** Writes each job's fields to the data file in a consistent order. */
    private void writeJobs(DataOutputStream output, RepairJob[] jobs) throws IOException {
        for (int i = 0; i < jobs.length; i++) {
            RepairJob job = jobs[i];
            output.writeUTF(job.getJobId());
            output.writeUTF(job.getCustomerName());
            output.writeUTF(job.getContactNumber());
            output.writeUTF(job.getDeviceType());
            output.writeUTF(job.getIssue());
        }
    }

    /** Groups the data loaded from storage, including the next job number. */
    static final class State {
        final RepairJob[] jobs;
        final RepairJob[] processedJobs;
        final int nextJobNumber;

        /** Creates a storage result containing both job lists and the next ID number. */
        State(RepairJob[] jobs, RepairJob[] processedJobs, int nextJobNumber) {
            this.jobs = jobs;
            this.processedJobs = processedJobs;
            this.nextJobNumber = nextJobNumber;
        }
    }
}
