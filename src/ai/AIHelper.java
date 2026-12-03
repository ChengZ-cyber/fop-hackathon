package ai;

import exception.AIServiceException;

/**
 * STUB - sends prompts to the AI API and returns the reply.
 * Owner: Yunxian
 */
public class AIHelper {

    private String configPath;

    /** e.g. new AIHelper("config.txt") */
    public AIHelper(String configPath) {
        this.configPath = configPath;
        // TODO(Yunxian): read API_KEY / API_URL / MODEL from config.txt
    }

    /**
     * feature = "PARSE" / "REACTION" / "STORY" / "REPORT" (2nd column of ai_log.txt)
     * On success, append timestamp|feature|reply to data/ai_log.txt.
     */
    public String ask(String feature, String prompt) throws AIServiceException {
        // TODO(Yunxian): HttpURLConnection (timeouts 10s / 30s), manual JSON, write ai_log.txt
        // The stub always fails, so every caller uses its fallback for now.
        throw new AIServiceException("(stub) AIHelper is not implemented yet.");
    }
}
