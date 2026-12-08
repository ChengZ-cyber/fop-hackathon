package service;

import ai.AIHelper;
import exception.AIServiceException;
import model.StudyLog;
import model.Student;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;

/**
 * STUB - weekly report: last 7 days of stats + AI advice, saved to reports/.
 * Owner: Jiahao
 */
public class ReportGenerator {

    private AIHelper ai;

    public ReportGenerator(AIHelper ai) {
        this.ai = ai;
    }

    /** Returns the report text and also writes reports/weekly_<username>_day<N>.txt */
    public String generateWeekly(Student s, StudyLog[] allLogs) {
        // Last 7 game days: today - 6 .. today, only this student's logs
        int today = s.getDay();
        int fromDay = today - 6;
        String username = s.getUsername();
        int total = (allLogs == null) ? 0 : allLogs.length;

        // Statistics (no Map or other Collection: subjects use two parallel arrays)
        int totalMinutes = 0;
        int sessions = 0;
        int totalXp = 0;
        int happy = 0;
        int normal = 0;
        int tired = 0;
        boolean[] studied = new boolean[7];          // index 0 = fromDay
        String[] subjects = new String[total + 1];   // subject names
        int[] minutes = new int[total + 1];          // minutes for subjects[i]
        int subjectCount = 0;

        for (int i = 0; i < total; i++) {
            StudyLog log = allLogs[i];
            if (log == null || !log.getUsername().equals(username)
                    || log.getDay() < fromDay || log.getDay() > today) {
                continue;
            }
            sessions++;
            totalMinutes += log.getMinutes();
            totalXp += log.getXp();
            studied[log.getDay() - fromDay] = true;

            String mood = log.getMood();
            if (mood.equals("HAPPY")) {
                happy++;
            } else if (mood.equals("TIRED")) {
                tired++;
            } else {
                normal++;
            }

            // Find this subject in the parallel arrays (case-insensitive)
            int index = -1;
            for (int j = 0; j < subjectCount; j++) {
                if (subjects[j].equalsIgnoreCase(log.getSubject())) {
                    index = j;
                }
            }
            if (index == -1) {
                subjects[subjectCount] = log.getSubject();
                minutes[subjectCount] = 0;
                index = subjectCount;
                subjectCount++;
            }
            minutes[index] += log.getMinutes();
        }

        int studyDays = 0;
        for (int i = 0; i < 7; i++) {
            if (studied[i]) {
                studyDays++;
            }
        }

        StringBuilder stats = new StringBuilder();
        stats.append("Total study time: ").append(totalMinutes).append(" minutes\n");
        stats.append("Study sessions: ").append(sessions).append("\n");
        stats.append("Days with study: ").append(studyDays).append(" of 7\n");
        stats.append("Total XP earned: ").append(totalXp).append("\n");
        stats.append("Current streak: ").append(s.getStreak()).append("\n");
        stats.append("Mood: HAPPY ").append(happy).append(", NORMAL ").append(normal)
                .append(", TIRED ").append(tired).append("\n");
        stats.append("Minutes per subject:\n");
        if (subjectCount == 0) {
            stats.append("  (no study recorded)\n");
        }
        for (int i = 0; i < subjectCount; i++) {
            stats.append("  ").append(subjects[i]).append(": ").append(minutes[i])
                    .append(" minutes\n");
        }

        // AI advice; if the AI fails the report is still created
        String advice;
        try {
            String prompt = "You are a friendly study coach. Here are a student's stats for the "
                    + "last 7 days:\n" + stats + "Give exactly 3 short, specific tips to "
                    + "improve next week. English, numbered 1-3, no extra text.";
            advice = ai.ask("REPORT", prompt);
            if (advice == null || advice.trim().isEmpty()) {
                advice = "AI advice unavailable";
            }
        } catch (AIServiceException e) {
            advice = "AI advice unavailable";
        }

        StringBuilder report = new StringBuilder();
        report.append("=== Weekly Study Report ===\n");
        report.append("Student: ").append(username).append("\n");
        report.append("Days: ").append(Math.max(1, fromDay)).append(" to ").append(today)
                .append("\n\n");
        report.append(stats).append("\n");
        report.append("AI advice:\n").append(advice.trim()).append("\n");

        // Write reports/weekly_<username>_day<N>.txt (create reports/ first if needed)
        File dir = new File("reports");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(dir, "weekly_" + username + "_day" + today + ".txt");
        // try-with-resources closes the writer automatically (beyond the course)
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), "UTF-8")) {
            w.write(report.toString());
        } catch (IOException e) {
            report.append("\n(The report file could not be saved.)\n");
        }
        return report.toString();
    }
}
