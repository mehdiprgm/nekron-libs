package com.emperor.nekron.libs.system.software.partition;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Provides utilities for querying storage partitions and total storage space
 * on the host system.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @since 25
 * @version 1.0
 */
public class PartitionManager {
    private static List<String> executeDfCommand() throws IOException, InterruptedException {
        Process process = new ProcessBuilder("df", "-P", "-T", "-B1")
                .redirectErrorStream(true)
                .start();

        List<String> output = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;

            while ((line = reader.readLine()) != null) {
                output.add(line);
            }

        } catch (IOException exception) {
            process.destroyForcibly();
            throw exception;
        }

        if (!process.waitFor(10, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IOException("df command timed out.");
        }

        if (process.exitValue() != 0) {
            throw new IOException("df command failed: " + output);
        }

        return output;
    }

    private static Partition createPartition(String line) throws IOException {
        String[] parts = line.trim().split("\\s+", 7);
        if (parts.length != 7) {
            throw new IOException("Invalid df output: " + line);
        }

        String name = parts[0], fileSystem = parts[1];
        long totalSpace = Long.parseLong(parts[2]), usedSpace = Long.parseLong(parts[3]),
                freeSpace = Long.parseLong(parts[4]);

        String mountPoint = parts[6];
        Path path = Path.of(mountPoint);

        return new Partition(
                name,
                fileSystem,
                mountPoint,
                totalSpace,
                freeSpace,
                usedSpace,
                Files.isReadable(path),
                Files.isWritable(path)
        );
    }

    /**
     * Retrieves the list of storage partitions currently available on the system.
     *
     * @return a list of {@code Partition} objects representing the detected partitions
     * @throws IOException          if the underlying system command fails or its output cannot be read
     * @throws InterruptedException if the operation is interrupted while waiting for the system command
     */
    public static List<Partition> getPartitions() throws IOException, InterruptedException {
        List<Partition> partitions = new ArrayList<>();
        List<String> output = executeDfCommand();

        for (int i = 1; i < output.size(); i++) {
            String line = output.get(i).trim();

            if (line.isEmpty()) {
                continue;
            }

            try {
                partitions.add(createPartition(line));
            } catch (IOException | NumberFormatException exception) {
                System.err.println("Failed to parse df output: " + line
                );
            }
        }

        return partitions;
    }

    /**
     * Calculates the total storage space across all physical block devices on the system,
     * expressed in bytes.
     *
     * @return the total storage space in bytes
     * @throws IOException          if the underlying system command fails or its output cannot be read
     * @throws InterruptedException if the operation is interrupted while waiting for the system command
     */
    public static long getStorageTotalSpace() throws IOException, InterruptedException {
        Process process = new ProcessBuilder("lsblk", "-b", "-d",
                "-n", "-o", "SIZE",
                "-e", "7"
        ).start();

        long totalSpace = 0;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (!line.isEmpty()) {
                    totalSpace += Long.parseLong(line);
                }
            }
        }

        if (!process.waitFor(10, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IOException("lsblk command timed out.");
        }

        if (process.exitValue() != 0) {
            throw new IOException("lsblk command failed.");
        }


        return totalSpace;
    }
}