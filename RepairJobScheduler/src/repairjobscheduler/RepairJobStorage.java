package repairjobscheduler;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

final class RepairJobStorage {
    private static final int FILE_VERSION = 1;
    private final File file;

    RepairJobStorage() {
        File folder = new File(System.getProperty("user.home"), ".repairjobscheduler");
        file = new File(folder, "pending-jobs.dat");
    }

    State load() throws IOException {
        if (!file.exists()) {
            return new State(new RepairJob[0], 1);
        }

        try (DataInputStream input = new DataInputStream(new FileInputStream(file))) {
            if (input.readInt() != FILE_VERSION) {
                throw new IOException("The saved jobs file has an invalid version.");
            }

            int nextJobNumber = input.readInt();
            int count = input.readInt();
            if (nextJobNumber < 1 || count < 0) {
                throw new IOException("The saved jobs file has invalid data.");
            }

            RepairJob[] jobs = new RepairJob[count];
            for (int i = 0; i < count; i++) {
                jobs[i] = new RepairJob(input.readUTF(), input.readUTF(),
                        input.readUTF(), input.readUTF(), input.readUTF());
            }
            return new State(jobs, nextJobNumber);
        }
    }

    void save(RepairJob[] jobs, int nextJobNumber) throws IOException {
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
            for (int i = 0; i < jobs.length; i++) {
                RepairJob job = jobs[i];
                output.writeUTF(job.getJobId());
                output.writeUTF(job.getCustomerName());
                output.writeUTF(job.getContactNumber());
                output.writeUTF(job.getDeviceType());
                output.writeUTF(job.getIssue());
            }
        }
    }

    static final class State {
        final RepairJob[] jobs;
        final int nextJobNumber;

        State(RepairJob[] jobs, int nextJobNumber) {
            this.jobs = jobs;
            this.nextJobNumber = nextJobNumber;
        }
    }
}
