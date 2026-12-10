package org.firstinspires.ftc.teamcode.utils;

import com.qualcomm.robotcore.util.RobotLog;
import android.os.Environment;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CsvLogger {
    private BufferedWriter writer;
    private File logFile;
    private long startTimeMs;

    public CsvLogger(String prefix, String... headers) {
        File externalRoot = Environment.getExternalStorageDirectory();
        File logDir = new File(externalRoot, "FIRST/logs");
        if (!logDir.exists() && !logDir.mkdirs()) {
            RobotLog.ee("CsvLogger", "Failed to create log directory: %s", logDir.getAbsolutePath());
        }

        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        logFile = new File(logDir, prefix + "_" + stamp + ".csv");
        startTimeMs = System.currentTimeMillis();

        try {
            writer = new BufferedWriter(new FileWriter(logFile, true), 8192);
            writer.write("elapsed_sec");
            for (String header : headers) {
                writer.write("," + sanitize(header));
            }
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            RobotLog.ee("CsvLogger", e, "Error opening log file");
            writer = null;
        }
    }

    public void log(Object... values) {
        if (writer == null) {
            return;
        }
        try {
            double elapsedSec = (System.currentTimeMillis() - startTimeMs) / 1000.0;
            writer.write(String.format(Locale.US, "%.3f", elapsedSec));
            for (Object val : values) {
                writer.write("," + sanitize(val == null ? "" : String.valueOf(val)));
            }
            writer.newLine();
        } catch (IOException e) {
            RobotLog.ee("CsvLogger", e, "Error writing log row");
        }
    }

    public void flush() {
        if (writer == null) {
            return;
        }
        try {
            writer.flush();
        } catch (IOException e) {
            RobotLog.ee("CsvLogger", e, "Error flushing log file");
        }
    }

    public void close() {
        if (writer == null) {
            return;
        }
        try {
            writer.flush();
            writer.close();
        } catch (IOException e) {
            RobotLog.ee("CsvLogger", e, "Error closing log file");
        } finally {
            writer = null;
        }
    }

    public String getFilePath() {
        return logFile != null ? logFile.getAbsolutePath() : "";
    }

    private String sanitize(String field) {
        String cleaned = field.replace("\r", " ").replace("\n", " ");
        if (cleaned.contains(",") || cleaned.contains("\"")) {
            return "\"" + cleaned.replace("\"", "\"\"") + "\"";
        }
        return cleaned;
    }
}