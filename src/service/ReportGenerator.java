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
 * weekly report: last 7 days of stats + AI advice, saved to reports/.
 * Owner: Jiahao
 */
public class ReportGenerator {

    private AIHelper ai;
    // false when the last generateWeekly() had to use the offline tips instead of AI advice
    private boolean lastAiAvailable = true;

    public ReportGenerator(AIHelper ai) {
        this.ai = ai;
    }

    /** True if the last report's advice came from the AI, false if it used the offline tips. */
    public boolean isLastAiAvailable() {
        return lastAiAvailable;
    }

    /** Returns the report text and also writes reports/weekly_<username>_day<N>.txt */
    public String generateWeekly(Student s, StudyLog[] allLogs) {
        // Last 7 game days: today - 6 .. today, only this student's logs
        int today = s.getDay();
        int fromDay = today - 6;
        String username = s.getUsername();
        int total = (allLogs == null) ? 0 : allLogs.length;

        // Statistics (no Map or other Collection)
        int totalMinutes = 0;
        int sessions = 0;
        int totalXp = 0;
        int happy = 0;
        int normal = 0;
        int tired = 0;
        boolean[] studied = new boolean[7];          // index 0 = fromDay

        for (int i = 0; i < total; i++) {
            StudyLog log = allLogs[i];
            if (!isInLastWeek(log, s)) {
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
        }

        // Minutes per subject, most minutes first (same order as the bars on the web page)
        String[] subjects = getWeekSubjects(s, allLogs);
        int[] minutes = getWeekMinutes(s, allLogs);
        int subjectCount = subjects.length;

        int studyDays = 0;
        for (int i = 0; i < 7; i++) {
            if (studied[i]) {
                studyDays++;
            }
        }

        StringBuilder stats = new StringBuilder();
        stats.append("Total study time: ").append(minutesText(totalMinutes)).append("\n");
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
            stats.append("  ").append(subjects[i]).append(": ").append(minutesText(minutes[i]))
                    .append("\n");
        }

        // AI advice; if the AI fails the report is still created, with 3 simple offline tips
        String advice = null;
        try {
            String prompt = "You are a friendly study coach. Here are a student's stats for the "
                    + "last 7 days:\n" + stats + s.profileForAI().trim()
                    + (s.getDailyTarget() > 0 ? " Their daily target is " + s.getDailyTarget() + " minutes." : "")
                    + "\nGive exactly 3 short, specific tips to "
                    + "improve next week. English, numbered 1-3, no extra text.";
            advice = ai.ask("REPORT", prompt);
        } catch (AIServiceException e) {
            advice = null;
        }
        lastAiAvailable = advice != null && !advice.trim().isEmpty();
        if (!lastAiAvailable) {
            advice = offlineTips(studyDays, subjects, minutes, happy, tired);
        }

        StringBuilder report = new StringBuilder();
        report.append("=== Weekly Study Report ===\n");
        report.append("Student: ").append(username).append("\n");
        report.append("Days: ").append(Math.max(1, fromDay)).append(" to ").append(today)
                .append("\n\n");
        report.append(stats).append("\n");
        report.append(lastAiAvailable ? "AI advice:\n" : "Tips (AI offline):\n")
                .append(advice.trim()).append("\n");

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

    /** Subjects studied in the last 7 days, no repeats, most minutes first. Length 0 if none. */
    public String[] getWeekSubjects(Student s, StudyLog[] allLogs) {
        int size = (allLogs == null) ? 0 : allLogs.length;
        String[] names = new String[size];
        int[] mins = new int[size];
        int count = collectWeekSubjects(s, allLogs, names, mins);

        // Copy into a new array with exactly count elements
        String[] result = new String[count];
        for (int i = 0; i < count; i++) {
            result[i] = names[i];
        }
        return result;
    }

    /** Total minutes of each subject, same order as getWeekSubjects. */
    public int[] getWeekMinutes(Student s, StudyLog[] allLogs) {
        int size = (allLogs == null) ? 0 : allLogs.length;
        String[] names = new String[size];
        int[] mins = new int[size];
        int count = collectWeekSubjects(s, allLogs, names, mins);

        int[] result = new int[count];
        for (int i = 0; i < count; i++) {
            result[i] = mins[i];
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Private helpers
    // ------------------------------------------------------------------

    /** "1 minute" or "45 minutes". */
    private String minutesText(int n) {
        return n + (n == 1 ? " minute" : " minutes");
    }

    /**
     * 3 simple tips made from this week's stats, used when the AI is not available.
     * subjects/minutes are sorted most minutes first, so the last one got the least time.
     */
    private String offlineTips(int studyDays, String[] subjects, int[] minutes, int happy, int tired) {
        String tip1;
        if (studyDays >= 5) {
            tip1 = "Great habit: you studied on " + studyDays + " of 7 days. Keep the streak going.";
        } else {
            tip1 = "You studied on " + studyDays + " of 7 days. Try short sessions on at least 5 days next week.";
        }

        String tip2;
        int count = subjects.length;
        if (count == 0) {
            tip2 = "Log your first session this week so your companion can start growing.";
        } else if (count == 1) {
            tip2 = "All your time went to " + subjects[0] + ". Try adding a second subject next week.";
        } else {
            tip2 = subjects[count - 1] + " only got " + minutesText(minutes[count - 1])
                    + ". Give it a little more time next week.";
        }

        String tip3;
        if (tired > happy) {
            tip3 = "You felt tired often. Shorter sessions with breaks can help you stay fresh.";
        } else {
            tip3 = "Take a short break every hour to keep your focus sharp.";
        }
        return "1. " + tip1 + "\n2. " + tip2 + "\n3. " + tip3;
    }

    /**
     * True if this log belongs to the student and is from the last 7 game days
     * (day s.getDay() - 6 to s.getDay(), both included).
     * generateWeekly, getWeekSubjects and getWeekMinutes all use this, so "last 7 days"
     * always means the same thing.
     */
    private boolean isInLastWeek(StudyLog log, Student s) {
        if (log == null || !log.getUsername().equals(s.getUsername())) {
            return false;
        }
        return log.getDay() >= s.getDay() - 6 && log.getDay() <= s.getDay();
    }

    /**
     * Fills the two parallel arrays with this week's subjects and their total minutes,
     * sorted from most to fewest minutes. Returns how many subjects were found.
     * names and mins must be at least allLogs.length long.
     * Subjects are compared with equalsIgnoreCase ("java" = "Java");
     * the spelling of the first log is kept.
     */
    private int collectWeekSubjects(Student s, StudyLog[] allLogs, String[] names, int[] mins) {
        int count = 0;
        int total = (allLogs == null) ? 0 : allLogs.length;

        for (int i = 0; i < total; i++) {
            StudyLog log = allLogs[i];
            if (!isInLastWeek(log, s)) {
                continue;
            }
            // Find this subject in the arrays
            int index = -1;
            for (int j = 0; j < count; j++) {
                if (names[j].equalsIgnoreCase(log.getSubject())) {
                    index = j;
                    break;
                }
            }
            if (index == -1) {
                names[count] = log.getSubject();
                mins[count] = 0;
                index = count;
                count++;
            }
            mins[index] += log.getMinutes();
        }

        // Selection sort, most minutes first. Both arrays swap together so they stay matched.
        for (int i = 0; i < count - 1; i++) {
            int maxIndex = i;
            for (int j = i + 1; j < count; j++) {
                if (mins[j] > mins[maxIndex]) {
                    maxIndex = j;
                }
            }
            if (maxIndex != i) {
                int tempMin = mins[i];
                mins[i] = mins[maxIndex];
                mins[maxIndex] = tempMin;

                String tempName = names[i];
                names[i] = names[maxIndex];
                names[maxIndex] = tempName;
            }
        }
        return count;
    }
}
