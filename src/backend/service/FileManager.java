package backend.service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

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
    public static void main(String[] args) throws Exception {
        String[] lines = readLines("data/users.txt");
        System.out.println("read " + lines.length + " lines");
        for (int i = 0; i < lines.length; i++) {
            System.out.println(lines[i]);
        }
        // 顺手还能测 splitByPipe 组合技：
        String[] parts = splitByPipe(lines[0]);
        System.out.println("first line has " + parts.length + " fields");
    }
}
