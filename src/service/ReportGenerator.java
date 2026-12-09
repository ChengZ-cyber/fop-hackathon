package service;

import ai.AIHelper;
import exception.AIServiceException;
import exception.InvalidInputException;
import model.StudyLog;
import model.Student;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;

/**
 * Weekly reports: one report per game week (Week 1 = Day 1-7, Week 2 = Day 8-14, ...).
 * A report is only written when the student asks for it: the current week can be updated
 * once per game day, a finished week can be written once if it never was.
 * Each report = that week's stats + AI advice (or 3 offline tips), kept in memory,
 * saved to data/reports.txt (saveAll) and also written to reports/weekly_<user>_week<N>.txt.
 * Owner: Jiahao
 */
public class ReportGenerator {

    /** Days in one report week. */
    public static final int WEEK_DAYS = 7;
    private static final int MAX_REPORTS = 2000;
    private static final String REPORTS_FILE = "data/reports.txt";

    private AIHelper ai;
    // false when the last generated report had to use the offline tips instead of AI advice
    private boolean lastAiAvailable = true;

    // Saved reports: parallel arrays + counter (no Collections)
    private String[] reportUser = new String[MAX_REPORTS];
    private int[] reportWeek = new int[MAX_REPORTS];
    private int[] reportDay = new int[MAX_REPORTS];          // the game day it was last written
    private boolean[] reportAi = new boolean[MAX_REPORTS];   // advice came from the AI
    private String[] reportText = new String[MAX_REPORTS];
    private int reportCount = 0;

    public ReportGenerator(AIHelper ai) {
        this.ai = ai;
    }

    /** True if the last report's advice came from the AI, false if it used the offline tips. */
    public boolean isLastAiAvailable() {
        return lastAiAvailable;
    }

    // ------------------------------------------------------------------
    // Weeks
    // ------------------------------------------------------------------

    /** The week a game day belongs to: Day 1-7 = 1, Day 8-14 = 2, ... */
    public static int weekOf(int day) {
        return (day - 1) / WEEK_DAYS + 1;
    }

    /** First game day of a week. */
    public static int weekStart(int week) {
        return (week - 1) * WEEK_DAYS + 1;
    }

    /** Last game day of a week. */
    public static int weekEnd(int week) {
        return week * WEEK_DAYS;
    }

    // ------------------------------------------------------------------
    // Writing a report
    // ------------------------------------------------------------------

    /** Writes (or updates) the report of the student's current week. Same as generateWeek(s, logs, current week). */
    public String generateWeekly(Student s, StudyLog[] allLogs) throws InvalidInputException {
        return generateWeek(s, allLogs, weekOf(s.getDay()));
    }

    /**
     * Writes the report of one week and returns its text.
     * Rules: the week must have started; the current week can be updated once per game day;
     * a finished week keeps the report it already has (written once).
     */
    public String generateWeek(Student s, StudyLog[] allLogs, int week) throws InvalidInputException {
        int today = s.getDay();
        int current = weekOf(today);
        if (week < 1 || week > current) {
            throw new InvalidInputException("That week has not started yet.");
        }
        int index = findReport(s.getUsername(), week);
        if (index != -1 && week < current) {
            throw new InvalidInputException("Week " + week + " is over, and its report is already saved.");
        }
        if (index != -1 && reportDay[index] == today) {
            throw new InvalidInputException("You already updated this week's report today. "
                    + "Come back after Next Day for a fresh one.");
        }
        if (index == -1 && reportCount >= MAX_REPORTS) {
            throw new InvalidInputException("The report storage is full.");
        }

        int fromDay = weekStart(week);
        int toDay = Math.min(weekEnd(week), today);   // the current week only counts up to today
        String text = buildReport(s, allLogs, week, fromDay, toDay);

        if (index == -1) {
            index = reportCount;
            reportCount++;
            reportUser[index] = s.getUsername();
            reportWeek[index] = week;
        }
        reportDay[index] = today;
        reportAi[index] = lastAiAvailable;
        reportText[index] = text;
        writeReportFile(s.getUsername(), week, text);
        return text;
    }

    /** The saved report of a week, or "" if it was never written. */
    public String getReportText(String username, int week) {
        int i = findReport(username, week);
        return i == -1 ? "" : reportText[i];
    }

    /** The game day a week's report was last written, or 0 if never. */
    public int getReportDay(String username, int week) {
        int i = findReport(username, week);
        return i == -1 ? 0 : reportDay[i];
    }

    /** True if that week's saved report has AI advice (false = offline tips or no report). */
    public boolean isReportAiAvailable(String username, int week) {
        int i = findReport(username, week);
        return i != -1 && reportAi[i];
    }

    /** True if the student may write that week's report right now (same rules as generateWeek). */
    public boolean canGenerate(Student s, int week) {
        int today = s.getDay();
        int current = weekOf(today);
        if (week < 1 || week > current) {
            return false;
        }
        int i = findReport(s.getUsername(), week);
        if (i == -1) {
            return true;
        }
        return week == current && reportDay[i] != today;
    }

    // ------------------------------------------------------------------
    // Week numbers for the bars on the Report page
    // ------------------------------------------------------------------

    /** Total minutes the student studied in a week. */
    public int getWeekTotalMinutes(Student s, StudyLog[] allLogs, int week) {
        int total = 0;
        int count = (allLogs == null) ? 0 : allLogs.length;
        for (int i = 0; i < count; i++) {
            if (isInRange(allLogs[i], s, weekStart(week), weekEnd(week))) {
                total += allLogs[i].getMinutes();
            }
        }
        return total;
    }

    /** Subjects studied in the current week, no repeats, most minutes first. Length 0 if none. */
    public String[] getWeekSubjects(Student s, StudyLog[] allLogs) {
        return getWeekSubjects(s, allLogs, weekOf(s.getDay()));
    }

    /** Total minutes of each subject in the current week, same order as getWeekSubjects. */
    public int[] getWeekMinutes(Student s, StudyLog[] allLogs) {
        return getWeekMinutes(s, allLogs, weekOf(s.getDay()));
    }

    /** Subjects studied in one week, no repeats, most minutes first. Length 0 if none. */
    public String[] getWeekSubjects(Student s, StudyLog[] allLogs, int week) {
        int size = (allLogs == null) ? 0 : allLogs.length;
        String[] names = new String[size];
        int[] mins = new int[size];
        int count = collectSubjects(s, allLogs, weekStart(week), weekEnd(week), names, mins);

        // Copy into a new array with exactly count elements
        String[] result = new String[count];
        for (int i = 0; i < count; i++) {
            result[i] = names[i];
        }
        return result;
    }

    /** Total minutes of each subject in one week, same order as getWeekSubjects(s, logs, week). */
    public int[] getWeekMinutes(Student s, StudyLog[] allLogs, int week) {
        int size = (allLogs == null) ? 0 : allLogs.length;
        String[] names = new String[size];
        int[] mins = new int[size];
        int count = collectSubjects(s, allLogs, weekStart(week), weekEnd(week), names, mins);

        int[] result = new int[count];
        for (int i = 0; i < count; i++) {
            result[i] = mins[i];
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Saving (FRAMEWORK 6.1: ApiServer calls saveAll after every successful POST)
    // ------------------------------------------------------------------

    /** Reads data/reports.txt: username|week|day|aiAvailable|escaped text. Bad lines are skipped. */
    public void loadAll() {
        reportCount = 0;
        if (!new File(REPORTS_FILE).exists()) {
            return;   // no report written yet
        }
        String[] lines = FileManager.readLines(REPORTS_FILE);
        for (int i = 0; i < lines.length && reportCount < MAX_REPORTS; i++) {
            String[] p = lines[i].split("\\|", 5);   // 5: the text is last and stays in one piece
            if (p.length != 5) {
                System.out.println("Warning: bad line in reports.txt, skipped: " + lines[i]);
                continue;
            }
            try {
                reportUser[reportCount] = p[0];
                reportWeek[reportCount] = Integer.parseInt(p[1]);
                reportDay[reportCount] = Integer.parseInt(p[2]);
                reportAi[reportCount] = Boolean.parseBoolean(p[3]);
                reportText[reportCount] = FileManager.unescape(p[4]);
                reportCount++;
            } catch (NumberFormatException e) {
                System.out.println("Warning: bad line in reports.txt, skipped: " + lines[i]);
            }
        }
    }

    /** Writes every saved report to data/reports.txt (the text is escaped so it stays on one line). */
    public void saveAll() {
        String[] lines = new String[reportCount];
        for (int i = 0; i < reportCount; i++) {
            lines[i] = reportUser[i] + "|" + reportWeek[i] + "|" + reportDay[i] + "|"
                    + reportAi[i] + "|" + FileManager.escape(reportText[i]);
        }
        FileManager.writeLines(REPORTS_FILE, lines, reportCount);
    }

    // ------------------------------------------------------------------
    // Private helpers
    // ------------------------------------------------------------------

    /** Index of a student's report for a week, or -1. */
    private int findReport(String username, int week) {
        for (int i = 0; i < reportCount; i++) {
            if (reportWeek[i] == week && reportUser[i].equals(username)) {
                return i;
            }
        }
        return -1;
    }

    /** The report text: stats for Day fromDay..toDay, then AI advice (or offline tips). */
    private String buildReport(Student s, StudyLog[] allLogs, int week, int fromDay, int toDay) {
        int total = (allLogs == null) ? 0 : allLogs.length;

        // Statistics (no Map or other Collection)
        int totalMinutes = 0;
        int sessions = 0;
        int totalXp = 0;
        int happy = 0;
        int normal = 0;
        int tired = 0;
        boolean[] studied = new boolean[WEEK_DAYS];          // index 0 = fromDay

        for (int i = 0; i < total; i++) {
            StudyLog log = allLogs[i];
            if (!isInRange(log, s, fromDay, toDay)) {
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
        String[] subjects = getWeekSubjects(s, allLogs, week);
        int[] minutes = getWeekMinutes(s, allLogs, week);
        int subjectCount = subjects.length;

        int studyDays = 0;
        for (int i = 0; i < WEEK_DAYS; i++) {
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
            String prompt = "You are a friendly study coach. Here are a student's stats for week "
                    + week + " (game days " + fromDay + " to " + toDay + "):\n" + stats
                    + s.profileForAI().trim()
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
        report.append("=== Week ").append(week).append(" Study Report ===\n");
        report.append("Student: ").append(s.getUsername()).append("\n");
        report.append("Days: ").append(fromDay).append(" to ").append(toDay)
                .append(toDay < weekEnd(week) ? " (week still going)" : "").append("\n\n");
        report.append(stats).append("\n");
        report.append(lastAiAvailable ? "AI advice:\n" : "Tips (AI offline):\n")
                .append(advice.trim()).append("\n");
        return report.toString();
    }

    /** Writes reports/weekly_<username>_week<N>.txt (creates reports/ first if needed). */
    private void writeReportFile(String username, int week, String text) {
        File dir = new File("reports");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(dir, "weekly_" + username + "_week" + week + ".txt");
        // try-with-resources closes the writer automatically (beyond the course)
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), "UTF-8")) {
            w.write(text);
        } catch (IOException e) {
            System.out.println("Warning: could not write " + file.getPath());
        }
    }

    /** "1 minute" or "45 minutes". */
    private String minutesText(int n) {
        return n + (n == 1 ? " minute" : " minutes");
    }

    /**
     * 3 simple tips made from the week's stats, used when the AI is not available.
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

    /** True if this log is the student's and from game day fromDay to toDay (both included). */
    private boolean isInRange(StudyLog log, Student s, int fromDay, int toDay) {
        if (log == null || !log.getUsername().equals(s.getUsername())) {
            return false;
        }
        return log.getDay() >= fromDay && log.getDay() <= toDay;
    }

    /**
     * Fills the two parallel arrays with the subjects of Day fromDay..toDay and their total
     * minutes, most minutes first. Returns how many subjects were found.
     * names and mins must be at least allLogs.length long.
     * Subjects are compared with equalsIgnoreCase ("java" = "Java"); the first spelling is kept.
     */
    private int collectSubjects(Student s, StudyLog[] allLogs, int fromDay, int toDay,
                                String[] names, int[] mins) {
        int count = 0;
        int total = (allLogs == null) ? 0 : allLogs.length;

        for (int i = 0; i < total; i++) {
            StudyLog log = allLogs[i];
            if (!isInRange(log, s, fromDay, toDay)) {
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
