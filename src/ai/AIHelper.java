package ai;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import exception.AIServiceException;   
import service.FileManager;            

/**
 * The only class that talks to the AI server (owner: Yunxian).
 * Reads API_KEY / API_URL / MODEL from config.txt, sends prompts via
 * HttpURLConnection, parses the reply with indexOf/substring only
 * (no JSON library), and appends every successful reply to data/ai_log.txt.
 */
public class AIHelper {

    private String apiKey;
    private String apiUrl;
    private String model;

    public String getApiKey()  { return apiKey; }
    public String getApiUrl()  { return apiUrl; }
    public String getModel()   { return model; }

    /**
     * Reads config.txt (API_KEY / API_URL / MODEL, one per line).
     * Never throws: if the file is missing or a field is absent,
     * the fields stay null and ask() will report it later.
     */
    public AIHelper(String configPath) {
        String[] lines = FileManager.readLines(configPath);   // empty array if missing
        for(int i = 0; i < lines.length; i++){
            String line = lines[i];
            // skip blank lines and # comment lines
            if(line.trim().equals("") || line.trim().startsWith("#")){
                continue;
            }
            // split at the FIRST '=' : left is the key, right is the value
            int checkpos = line.indexOf("=");
            if(checkpos < 0){
                continue;    // malformed line (no '='): skip, never crash
            }
            String key = line.substring(0, checkpos).trim();
            String keyValue = line.substring(checkpos + 1).trim();
            if(key.equals("API_KEY") && !keyValue.trim().equals("")){
                apiKey = keyValue;
            }else if(key.equals("API_URL") && !keyValue.trim().equals("")){
                apiUrl = keyValue;
            }else if(key.equals("MODEL") && !keyValue.trim().equals("")){
                model = keyValue;
            }
        }
    }

    /** Extracts the answer text from the API reply JSON: the value of "content".
     *  @throws AIServiceException if the reply has no "content" field. */
    private String extractContent(String json) throws AIServiceException {
        // step 1: locate the "content" key, then the colon and the opening quote after it
        int indexContent = json.indexOf("\"content\"");
        // no "content" at all -> the reply is not a normal chat completion
        if (indexContent < 0) {
            throw new AIServiceException("AI reply has no content field.");
        }

        int colon = json.indexOf(':', indexContent);
        // the value must be a string: skip whitespace after the colon, then require '"'
        int p = colon + 1;
        while (p < json.length()) {
            char c = json.charAt(p);
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                p++;
            } else {
                break;
            }
        }
        if (p >= json.length() || json.charAt(p) != '"') {
            throw new AIServiceException("AI reply content is not text (null or refusal).");
        }
        int open = p;

        // step 2: scan forward for the closing quote.
        // A backslash means the next char is escaped (\" or \n) - skip the pair,
        // so a quote inside the answer never ends the scan early.
        int close = open + 1;
        boolean found = false;
        while (close < json.length() && !found) {
            if(json.charAt(close) == '\\') {
                close = close + 2;
            }else if (json.charAt(close) == '"') {
                found = true;                   // an unescaped quote is the real closing quote
            }else {
                close++;
            }
        }
        if (!found) {
            // scanned to the end without a closing quote -> the reply is truncated
            throw new AIServiceException("AI reply was truncated (no closing quote).");
        }

        // step 3: raw text between the quotes (escapes still encoded)
        String raw = json.substring(open + 1, close);

        // step 4: decode escapes: \\ -> \, \n -> newline, \" -> quote.
        // (unicode escapes like u2019 can be added later if the API sends emoji.)
        String contentItem = "";
        int i = 0;
        while (i < raw.length()) {
            if(raw.charAt(i) == '\\' && i + 1 < raw.length()) {
                char next = raw.charAt(i + 1);
                if(next == '\\') {
                    contentItem = contentItem + "\\";
                    i = i + 2;
                }else if (next == 'n') {
                    contentItem = contentItem + "\n";
                    i = i + 2;
                }else if (next == '"') {
                    contentItem = contentItem + "\"";    // \" → "
                    i = i + 2;
                }else if (next == 't') {
                    contentItem = contentItem + "\t";     // \t -> tab character
                    i = i + 2;
                }else if (next == '/') {
                    contentItem = contentItem + "/";      // \/ -> forward slash
                    i = i + 2;
                }else if(next == 'u' && i + 5 < raw.length()){
                    // unicode escape: the next 4 chars are hex digits of a character code
                    String hex = raw.substring(i + 2, i + 6);
                    try{
                        int code = Integer.parseInt(hex, 16);       // 16 = hex base
                        contentItem = contentItem + (char) code;    // code -> character (casting!)
                        i = i + 6;
                    }catch (NumberFormatException e) {
                        contentItem = contentItem + raw.charAt(i);  // not real hex: keep as-is
                        i = i + 1;
                    }
                }else{
                    // Unrecognized escape sequences (e.g., \t): keep as-is
                    contentItem = contentItem + raw.charAt(i);
                    i = i + 1;
                }
            }else {
                contentItem = contentItem + raw.charAt(i);
                i = i + 1;
            }
        }

        return contentItem;
    }

    /**
     * Sends one prompt to the AI API and returns the answer text.
     * feature = "PARSE" / "REACTION" / "STORY" / "REPORT" (2nd column of ai_log.txt).
     * On success, appends one line "timestamp|feature|reply" to data/ai_log.txt.
     * @throws AIServiceException when not configured, network/timeout, or bad reply format.
     */
    public String ask(String feature, String prompt) throws AIServiceException {
        // fail fast if config.txt was missing or incomplete
        if (apiKey == null || apiUrl == null || model == null) {
            throw new AIServiceException("AI is not configured (check config.txt).");
        }

        // clean the prompt so it cannot break the JSON we build:
        // backslash FIRST (or it would escape the escapes we add below),
        // then quote, then newlines -> each becomes its safe 2-char form.
        String promptClean;
        promptClean = prompt.replace("\\", "\\\\");
        promptClean = promptClean.replace("\"", "\\\"");
        promptClean = promptClean.replace("\r\n","\\n");
        promptClean = promptClean.replace("\n","\\n");

        // build the request body (chat completion format, no JSON library)
        String json = "{\"model\":\"" + model + "\",\"messages\":[{\"role\":\"user\",\"content\":\"" + promptClean + "\"}]}";

        try{
            // open the connection and configure the request:
            // POST + JSON body + Bearer key + timeouts (fail fast instead of hanging)
            HttpURLConnection conn = (HttpURLConnection) URI.create(apiUrl).toURL().openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(30000);
            conn.setDoOutput(true);   // allow writing the request body

            // send the request body as UTF-8 bytes
            OutputStream out = conn.getOutputStream();
            out.write(json.getBytes("UTF-8"));
            out.close();

            // an HTTP error code (wrong key, server problem) gets a message the user can understand
            int code = conn.getResponseCode();
            if (code == 401 || code == 403) {
                throw new AIServiceException("The AI service refused the API key (check config.txt).");
            } else if (code != 200) {
                throw new AIServiceException("The AI service had a problem (HTTP " + code + "). Please try again later.");
            }

            // read the whole reply body line by line (same loop shape as readLines)
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line = reader.readLine();
            while (line != null) {
                sb.append(line);
                line = reader.readLine();
            }
            reader.close();

            // pull the answer out of the reply JSON;
            // translate any parsing failure into AIServiceException (one exception type for callers)
            String answer;
            try{
                answer = extractContent(sb.toString());
            }catch(AIServiceException e){
                throw new AIServiceException("The AI sent a reply we could not read.");
            }

            // log it: timestamp|feature|escaped reply (escape keeps it on one line)
            String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(new java.util.Date());
            FileManager.appendLine("data/ai_log.txt", timestamp + "|" + feature + "|" + FileManager.escape(answer));
            return answer;

        } catch (java.net.SocketTimeoutException e) {
            // no answer within the timeouts set above
            throw new AIServiceException("The AI took too long to answer.");
        } catch (java.io.IOException e) {
            // no internet, or the server could not be reached
            throw new AIServiceException("Could not reach the AI service. Check your internet connection.");
        }
    }
    
}
