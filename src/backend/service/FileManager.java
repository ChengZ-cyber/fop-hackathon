package backend.service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import java.io.PrintWriter;
import java.io.FileWriter;
import java.io.FileOutputStream;

import backend.exception.InvalidInputException;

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
     * Reads a text file into a String[] (one entry per non-empty line).
     * Uses BufferedReader.readLine() in a while loop (no Collections allowed).
     */
    public static String[] readLines(String path) throws InvalidInputException {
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
            // file missing or unreadable -> our own exception type
            throw new InvalidInputException("Cannot read " + path + ": " + e.getMessage());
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
    public static void writeLines(String path, String[] lines, int count) throws InvalidInputException {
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
            throw new InvalidInputException("Cannot write " + path + ": " + e.getMessage());
        }
    }

    /**
     * Appends one line to the end of the file (keeps existing content).
     * Used for ai_log.txt.
     */
    public static void appendLine(String path, String line) throws InvalidInputException {
        try{
            PrintWriter writer = new PrintWriter(new FileOutputStream(path, true));     //true make it to append mode
            try{
                writer.println(line);
            }finally {
                writer.close();
            }
        }catch (IOException e) {
            throw new InvalidInputException("Cannot append to " + path + ": " + e.getMessage());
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

    /*public static void main(String[] args) throws Exception {
        String[] lines = readLines("data/users.txt");
        System.out.println("read " + lines.length + " lines");
        for (int i = 0; i < lines.length; i++) {
            System.out.println(lines[i]);
        }
        // 顺手还能测 splitByPipe 组合技：
        String[] parts = splitByPipe(lines[0]);
        System.out.println("first line has " + parts.length + " fields");
        // 追加到 main 里：
        String[] test = {"HELLO|WORLD", "SECOND|LINE"};
        writeLines("data/test.txt", test, 2);        // overwriting 2 row
        appendLine("data/test.txt", "THIRD|APPENDED");  // append extra 1 row

        String[] back = readLines("data/test.txt");  // read back to checking
        System.out.println("round trip: " + back.length + " lines");   // should be 3
        for (int i = 0; i < back.length; i++) {
            System.out.println(back[i]);
        }
        // 再跑一次 writeLines("data/test.txt", test, 2) 然后读——验证"覆盖"语义，应该只剩 2 行
        writeLines("data/test.txt", test, 2);
        String[] check = readLines("data/test.txt");  // read back to checking
        System.out.println("round trip: " + check.length + " lines");   //  should be 2 now (overwrite test)
        for (int i = 0; i < check.length; i++) {
            System.out.println(check[i]); 
        }
        // 1. 基本往返
        String original = "Mochi\nfound | fish";
        String stored = escape(original);   // 存档形态
        System.out.println(stored.replace("\n", "[NEWLINE]"));  // 看清它确实变一行了
        String restored = unescape(stored);
        System.out.println(restored.equals(original));          // 必须是 true！

        // 2. 顺序坑验证（这个就是 framework 警告的场景）
        String tricky = "back\\slash and \n newline";   // 原文自带 \n 两个字符 + 真换行
        System.out.println(unescape(escape(tricky)).equals(tricky));   // 也必须是 true
        System.out.println(escape("a\\b"));        // 输入：a \ b（一个反斜杠）
        System.out.println(unescape(escape("a\\b")));   // 应该还原成 a \ b
    }
    */
}
