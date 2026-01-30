package com.fileorganizer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;

/**
 * Scheduler for automatic file organization.
 * Uses Java Timer for periodic execution.
 */
public class Scheduler {

    public enum Frequency {
        HOURLY(TimeUnit.HOURS.toMillis(1), "Every hour"),
        DAILY(TimeUnit.DAYS.toMillis(1), "Every day"),
        WEEKLY(TimeUnit.DAYS.toMillis(7), "Every week");

        private final long intervalMs;
        private final String displayName;

        Frequency(long intervalMs, String displayName) {
            this.intervalMs = intervalMs;
            this.displayName = displayName;
        }

        public long getIntervalMs() {
            return intervalMs;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private Timer timer;
    private Path scheduledPath;
    private boolean recursive;
    private Frequency frequency;
    private boolean isRunning;
    private SchedulerCallback callback;

    public interface SchedulerCallback {
        void onScheduledRun(FileOrganizer.OrganizeResult result);
        void onError(String error);
    }

    public Scheduler() {
        this.isRunning = false;
    }

    /**
     * Starts the scheduler with the given configuration.
     */
    public void start(Path path, boolean recursive, Frequency frequency, SchedulerCallback callback) {
        stop(); // Stop any existing schedule

        this.scheduledPath = path;
        this.recursive = recursive;
        this.frequency = frequency;
        this.callback = callback;

        timer = new Timer("FileOrganizer-Scheduler", true);
        
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                executeOrganization();
            }
        };

        // Schedule with fixed rate
        timer.scheduleAtFixedRate(task, frequency.getIntervalMs(), frequency.getIntervalMs());
        isRunning = true;

        System.out.println("Scheduler started: " + frequency.getDisplayName() + " for " + path);
    }

    /**
     * Runs the organization immediately (one-time).
     */
    public void runNow() {
        executeOrganization();
    }

    private void executeOrganization() {
        if (scheduledPath == null) {
            if (callback != null) {
                callback.onError("No path configured");
            }
            return;
        }

        try {
            FileOrganizer organizer = new FileOrganizer(scheduledPath, recursive);
            FileOrganizer.OrganizeResult result = organizer.organize();
            
            if (callback != null) {
                callback.onScheduledRun(result);
            }
        } catch (IOException e) {
            if (callback != null) {
                callback.onError("Organization failed: " + e.getMessage());
            }
        }
    }

    /**
     * Stops the scheduler.
     */
    public void stop() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        isRunning = false;
        System.out.println("Scheduler stopped.");
    }

    public boolean isRunning() {
        return isRunning;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public Path getScheduledPath() {
        return scheduledPath;
    }

    /**
     * Gets the next scheduled run time as a formatted string.
     */
    public String getNextRunInfo() {
        if (!isRunning || frequency == null) {
            return "Not scheduled";
        }
        long nextRunMs = System.currentTimeMillis() + frequency.getIntervalMs();
        java.util.Date nextRun = new java.util.Date(nextRunMs);
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(nextRun);
    }
}
