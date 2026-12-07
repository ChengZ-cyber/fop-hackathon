package service;

import exception.AIServiceException;
import model.Student;
import model.StudyLog;
import java.io.File;

/** Builds the weekly report (last 7 game days) and writes it to reports/. Arrays only. */
public class ReportGenerator {
    private AIHelper ai;

    public ReportGenerator(AIHelper ai) {
        this.ai = ai;
    }

    public String generateWeekly(Student s, StudyLog[] allLogs) {
        int endDay = s.getDay();
        int startDay = endDay - 6;

        int totalMinutes = 0, sessions = 0, totalXp = 0;
        int happy = 0, normal = 0, tired = 0;
        String[] subjects = new String[allLogs.length];   // parallel arrays instead of a Map (subjects[i] <-> subjMinutes[i])
        int[] subjMinutes = new int[allLogs.length];
        int subjCount = 0;
        boolean[] studied = new boolean[7];

        for (int i = 0; i < allLogs.length; i++) {
            StudyLog l = allLogs[i];
            if (!l.getUsername().equals(s.getUsername())) continue;
            if (l.getDay() < startDay || l.getDay() > endDay) continue;

            totalMinutes += l.getMinutes();
            sessions++;
            totalXp += l.getXp();
            studied[l.getDay() - startDay] = true;
            if (l.getMood().equals("HAPPY")) happy++;
            else if (l.getMood().equals("TIRED")) tired++;
            else normal++;

            int idx = -1;
            for (int j = 0; j < subjCount; j++) {
                if (subjects[j].equalsIgnoreCase(l.getSubject())) { idx = j; break; }
            }
            if (idx == -1) { idx = subjCount++; subjects[idx] = l.getSubject(); }
            subjMinutes[idx] += l.getMinutes();
        }
        int activeDays = 0;
        for (int i = 0; i < 7; i++) if (studied[i]) activeDays++;

        String subjectLines = "";
        for (int j = 0; j < subjCount; j++) {
            subjectLines += "  - " + subjects[j] + ": " + subjMinutes[j] + " min\n";
        }
        if (subjCount == 0) subjectLines = "  (no study sessions)\n";

        String stats = "Total minutes: " + totalMinutes + "\nSessions: " + sessions
                + "\nDays studied: " + activeDays + " of 7\nTotal XP: " + totalXp
                + "\nCurrent streak: " + s.getStreak() + " days\n"
                + "Mood: HAPPY " + happy + ", NORMAL " + normal + ", TIRED " + tired + "\n"
                + "Minutes per subject:\n" + subjectLines;

        String advice;
        try {
            advice = ai.ask("REPORT", "A student's weekly study stats are below. Give exactly 3 short, "
                    + "specific suggestions for next week. English only.\n" + stats).trim();
        } catch (AIServiceException e) {
            advice = "AI advice unavailable";
        }

        String report = "Weekly Study Report - " + s.getUsername() + "\n"
                + "Game days " + Math.max(1, startDay) + " to " + endDay + "\n\n"
                + stats + "\nAI advice:\n" + advice + "\n";

        new File("reports").mkdirs();
        String path = "reports/weekly_" + s.getUsername() + "_day" + endDay + ".txt";
        FileManager.writeLines(path, report.split("\n", -1));
        return report;
    }
}
