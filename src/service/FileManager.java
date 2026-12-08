package service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Reads and writes the txt save files (UTF-8), one line at a time.
 * Also splits lines at '|', escapes/unescapes text, appends to ai_log.txt,
 * and copies the seed/ files into data/ on the first run.
 * Owner: Yunxian
 */
public class FileManager {

    /**
     * Splits one line at every '|' using only indexOf and substring.
     * "STUDENT|ali|1234" -> ["STUDENT", "ali", "1234"]
     */
    public static String[] splitByPipe(String line){

        // 1. count pipes
        int pipes = 0;
        for(int i = 0; i < line.length(); i++) {
            if(line.charAt(i) == '|') {
                pipes++;
            }
        }

        String[] parts = new String[pipes + 1];

        int j;      //index
        int pos;       //variable to save index of '|'
        int start = 0;   //start of the current segment
        for(j = 0; j < pipes; j++){
            pos = line.indexOf('|', start);        // indexOf("find Occ of item", start), if could not find, return -1. Use to save index of '|'
            parts[j] = line.substring(start, pos);       //substring(start, end) to get item and save into array
            start = pos + 1;                        // next index num after '|'
        }
        parts[j] = line.substring(start);           // last segment: from start to end of line

        return parts;
    }

    /**
     * Makes sure data/ exists and all 7 data files are present.
     * For each missing file, copies it from seed/ (never overwrites
     * an existing file - that would destroy the player's save data).
     * Called once at program start, before any loadAll().
     */
    public static void ensureDataFiles() {
        // 1. create the data/ folder if it does not exist yet
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();      // creates the folder (and any missing parent folders)
        }

        // 2. the 7 files every run needs (same names as in seed/)
        String[] names = {"users.txt", "companions.txt", "shop.txt",
                          "inventory.txt", "study_logs.txt", "stories.txt", "ai_log.txt"};

        for (int i = 0; i < names.length; i++) {
            File dataFile = new File("data" + File.separator + names[i]);
            if (dataFile.exists()) {
                continue;    // player's save: never overwrite
            }

            // copy = read from seed + write to data
            String seedPath = "seed" + File.separator + names[i];
            String dataPath = "data" + File.separator + names[i];

            // readLines returns an exact-size array (empty array if seed file is missing)
            String[] lines = readLines(seedPath);

            // guard: seed file itself missing -> warn and skip this one
            File seedFile = new File(seedPath);
            if (!seedFile.exists()) {
                System.out.println("Warning: seed file missing: " + seedPath);
                continue;
            }

            // write the seed content to data/ (lines.length = exact line count)
            writeLines(dataPath, lines, lines.length);
        }
    }

    /**
     * Reads a text file into a String[] (one entry per non-empty line).
     * Uses BufferedReader.readLine() in a while loop (no Collections allowed).
     */
    public static String[] readLines(String path){
        String[] lines = new String[2000];   // max capacity; count tracks real entries
        int count = 0;
        try{
            BufferedReader reader = new BufferedReader(new FileReader(path));
            try{
                String line = reader.readLine();       //read 1 line
                //loop to check continuous, break when nothing & prevent OutOfBoundsArray 2000.
                while (line != null && count < lines.length) {
                    // Skip empty lines (trim + equals ""), store the rest, count++
                    if(!line.trim().equals("")){
                        lines[count] = line;
                        count++;
                    }
                    line = reader.readLine();     //check next line
                }
            }finally {     
                reader.close();               // finally guarantees close even on error
            }
        }catch (IOException e) {
            // file missing or unreadable: return empty array.
            System.out.println("FileManager: cannot read " + path + " (" + e.getMessage() + ")");
            return new String[0];
        }
        // Copy into exact-size array (new String[count] + for loop) and return it
        String[] exactLines = new String[count];
        for(int i = 0; i < count; i++){
            exactLines[i] = lines[i];
        }

        return exactLines;
    }

    /**
     * Writes the first [count] lines of the array to the file (replaces the whole file).
     * writeLines("data/users.txt", lines, count)
     */
    public static void writeLines(String path, String[] lines, int count){
        try {                                        // Risky zone (disk full? bad path?)
            PrintWriter writer = new PrintWriter(new FileWriter(path));      // Hire the mover + foreman, hook up the conveyor belt to the file
            try {                                   // Inner try: pairs with finally to safely shut the gate
                for (int i = 0; i < count; i++) {   // Only ship 'count' boxes (actual valid entries)
                    //System.out.println() is for screen output while writter is for changing file.
                    writer.println(lines[i]);       // println sends to buffer; close() flushes it to disk
                }
            }finally {
                writer.close();         // No matter what: flush the rest + release the channel (most critical line!)
            }
        }catch (IOException e) {        // Something broke: translate into our own exception and throw it up
            // write failed: report and give up quietly (do not crash the caller)
            System.out.println("FileManager: cannot write " + path + " (" + e.getMessage() + ")");
        }
    }

    /**
     * Appends one line to the end of the file (keeps existing content).
     * Used for ai_log.txt.
     */
    public static void appendLine(String path, String line){
        try{
            PrintWriter writer = new PrintWriter(new FileOutputStream(path, true));     //true make it to append mode
            try{
                writer.println(line);
            }finally {
                writer.close();
            }
        }catch (IOException e) {
            System.out.println("FileManager: cannot append to " + path + " (" + e.getMessage() + ")");
        }
    }

    /**
     * Makes text safe to store in one line: backslash first, then newline, then pipe.
     * Call before saving to txt.
     */
    public static String escape(String text) {
        String result = text;
        result = result.replace("\\", "\\\\");   // ① \  → \\   （必须第一个！）
        result = result.replace("\r\n", "\\n");   // ② real newline → \n two string
        result = result.replace("\n", "\\n");
        result = result.replace("\r", "\\n");
        // note: | is replaced by / on purpose (one-way), so equals() can't be fully true here
        result = result.replace("|", "/");   // ③ | → /  
        return result;
    }

    /**
     * Restores escaped text: \\ becomes \, text \n becomes a real newline.
     */
    public static String unescape(String text) {
        String result = "";
        int i = 0;
        while (i < text.length()) {
            if(text.charAt(i) == '\\' && i + 1 < text.length()) {
                char next = text.charAt(i + 1);
                if(next == '\\') {
                    result = result + "\\";    
                    i = i + 2;
                }else if (next == 'n') {
                    result = result + "\n";    
                    i = i + 2;
                }else {
                    // Unrecognized escape sequences (e.g., \t): keep as-is
                    result = result + text.charAt(i);
                    i = i + 1;
                }
            }else {
                result = result + text.charAt(i);
                i = i + 1;
            }
        }
        return result;
    }
    
}
