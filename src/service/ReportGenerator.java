package service;

import ai.AIHelper;
import model.StudyLog;
import model.Student;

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
        // TODO(Jiahao): stats for the last 7 days, ai.ask("REPORT", ...) or "AI advice unavailable", write file
        return "(stub) Weekly report for " + s.getUsername();
    }
}
