package service;

import exception.AuthException;
import exception.InvalidInputException;
import model.Admin;
import model.Capybara;
import model.Companion;
import model.Frog;
import model.Ghost;
import model.HighlandCow;
import model.Seal;
import model.Student;
import model.User;

/**
 * All accounts: register, login, find, create companions,
 * and load/save users.txt + companions.txt.
 * Owner: Yunxian
 */
public class UserManager {

    private User[] users;      //capacity 100
    private int userCount;

    public UserManager() {
        this.users = new User[100]; 
        this.userCount = 0;
    }

    /** Finds any user (Student OR Admin) by username. Returns null if not found. */
    private User findUser(String username) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equals(username)) {
                return users[i];
            }
        }
        return null;
    }

    public Student register(String username, String password) throws AuthException, InvalidInputException {
        // five gates: reject invalid input before creating the account
        int usernameLen = username.length();
        // gate 1: username length
        if(usernameLen < 3 || usernameLen > 15){
            throw new InvalidInputException("Username must be 3-15 characters.");
        }

        // gate 2: only letters and digits (checked char by char)
        for(int i = 0; i < usernameLen; i++){
            char c = username.charAt(i);
            if(!Character.isLetterOrDigit(c)){
                throw new InvalidInputException("Username can only contain letters and digits.");
            }
        }

        // gate 3: password rules (length, no '|' or line breaks)
        checkPassword(password);

        // gate 4: username taken (uses findUser: admins occupy names too)
        if(findUser(username) != null){
            throw new AuthException("This username is already taken.");
        }

        // gate 5: capacity
        if (userCount >= users.length) {
            throw new InvalidInputException("User storage is full.");
        }

        // all gates passed -> create and store
        Student s = new Student(username, password);
        users[userCount] = s;
        userCount++;
        return s;
    }

    public User login(String username, String password) throws AuthException {
        // same message for wrong username AND wrong password (prevents username enumeration)
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equals(username)) {
                if (users[i].checkPassword(password)) {
                    return users[i];
                }
                // right person, wrong password
                throw new AuthException("Wrong username or password.");
            }
        }
        // nobody in the whole array matched
        throw new AuthException("Wrong username or password.");
    }

    /** Returns null if not found */
    public Student findStudent(String username) {
        // linear search; Admins are skipped (they are not Students)
        for(int i = 0; i < userCount; i++){
            if(users[i] instanceof Student && users[i].getUsername().equals(username)){
                return (Student) users[i];     // verified by instanceof, safe to cast
            }
        }
        return null;     // not found (or it was an Admin)
    }

    /** New array with exactly the number of students */
    public Student[] getAllStudents() {
        // two passes: count, then fill an exact-size array
        int total = 0;
        for (int i = 0; i < userCount; i++) {
            if (users[i] instanceof Student) {    
                total++;
            }
        }
        Student[] result = new Student[total];
        int studentIndex = 0;                            // studentIndex counts packed boxes, not scanned rooms
        for (int i = 0; i < userCount; i++) {
            if (users[i] instanceof Student) {
                result[studentIndex] = (Student) users[i];
                studentIndex++;
            }
        }
        return result;
    }

    /**
     * Saves the answers from the questions after choosing a companion (in memory only).
     * dailyTarget: 0 = no target, else 10-600 minutes. studyLevel: one of
     * Student.STUDY_LEVELS or "" (skipped). examInDays: 0 = no exam, else 1-365 game days from today.
     */
    public void saveProfile(Student s, int dailyTarget, String studyLevel, int examInDays)
            throws InvalidInputException {
        if (dailyTarget != 0 && (dailyTarget < 10 || dailyTarget > 600)) {
            throw new InvalidInputException("Daily target must be between 10 and 600 minutes.");
        }
        if (studyLevel == null) {
            studyLevel = "";
        }
        boolean knownLevel = studyLevel.isEmpty();
        for (int i = 0; i < Student.STUDY_LEVELS.length; i++) {
            if (Student.STUDY_LEVELS[i].equals(studyLevel)) {
                knownLevel = true;
            }
        }
        if (!knownLevel) {
            throw new InvalidInputException("Please choose where you are in your studies.");
        }
        if (examInDays < 0 || examInDays > 365) {
            throw new InvalidInputException("Exam must be between 1 and 365 days away.");
        }
        s.setDailyTarget(dailyTarget);
        s.setStudyLevel(studyLevel);
        s.setExamDay(examInDays == 0 ? 0 : s.getDay() + examInDays);
        s.setOnboarded(true);
    }

    /**
     * Sets the password of every ADMIN account (from ADMIN_PASSWORD in config.txt at start-up),
     * so the public seed password admin123 stops working once StudyPal is online.
     */
    public void setAdminPassword(String plain) {
        for (int i = 0; i < userCount; i++) {
            if (users[i] instanceof Admin) {
                users[i].setPassword(plain);
            }
        }
    }

    // ----- recovery code (reset a forgotten password) -----

    /** Letters and digits that are hard to mix up when copied by hand (no 0/O, 1/I/L). */
    private static final String CODE_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private java.security.SecureRandom codeRandom = new java.security.SecureRandom();

    /**
     * Makes a new recovery code like "K7QF-2MXD-9PZA" for a student, saves it hashed and
     * returns the plain code so it can be shown once. Any older code stops working.
     */
    public String newRecoveryCode(Student s) {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            if (i > 0 && i % 4 == 0) {
                code.append('-');
            }
            code.append(CODE_CHARS.charAt(codeRandom.nextInt(CODE_CHARS.length())));
        }
        s.setRecoveryCode(normalizeCode(code.toString()));
        return code.toString();
    }

    /** True if the typed code is the student's recovery code (case, spaces and dashes don't matter). */
    public boolean checkRecoveryCode(Student s, String typed) {
        return s.checkRecoveryCode(normalizeCode(typed));
    }

    /** "k7qf 2mxd-9pza" -> "K7QF2MXD9PZA" */
    private String normalizeCode(String code) {
        if (code == null) {
            return "";
        }
        return code.toUpperCase().replace("-", "").replace(" ", "");
    }

    /** Sets a new password after a password reset code was checked (same rules as register). */
    public void resetPassword(Student s, String newPassword) throws InvalidInputException {
        if (newPassword == null) {
            newPassword = "";
        }
        checkPassword(newPassword);
        s.setPassword(newPassword);
    }

    // ----- settings page -----

    /** Saves the student's page theme (one of Student.THEMES). */
    public void setTheme(Student s, String theme) throws InvalidInputException {
        if (!isTheme(theme)) {
            throw new InvalidInputException("Please choose one of the themes.");
        }
        s.setTheme(theme);
    }

    /** True if text is one of Student.THEMES. */
    private boolean isTheme(String text) {
        for (int i = 0; i < Student.THEMES.length; i++) {
            if (Student.THEMES[i].equals(text)) {
                return true;
            }
        }
        return false;
    }

    /** Changes the password after checking the old one; the new one follows the register rules. */
    public void changePassword(User u, String oldPassword, String newPassword)
            throws AuthException, InvalidInputException {
        if (!u.checkPassword(oldPassword)) {
            throw new AuthException("Your current password is not correct.");
        }
        if (newPassword == null) {
            newPassword = "";
        }
        checkPassword(newPassword);
        if (u.checkPassword(newPassword)) {
            throw new InvalidInputException("The new password is the same as the old one.");
        }
        u.setPassword(newPassword);
    }

    /** Password rules shared by register, changePassword and the password reset (also checked early by ApiServer). */
    public void checkPassword(String password) throws InvalidInputException {
        if (password.length() < 4) {
            throw new InvalidInputException("Password must be at least 4 characters.");
        }
        // '|' would corrupt the save file line, and a line break breaks it too
        if (password.indexOf('|') != -1 || password.indexOf('\n') != -1 || password.indexOf('\r') != -1) {
            throw new InvalidInputException("Password cannot contain '|' or line breaks.");
        }
    }

    /** Gives the companion a new name (same rules as createCompanion). */
    public void renameCompanion(Student s, String name) throws InvalidInputException {
        if (s.getCompanion() == null) {
            throw new InvalidInputException("You don't have a companion yet.");
        }
        s.getCompanion().setName(checkPetName(name));
    }

    /** Pet name rules shared by createCompanion and renameCompanion; returns the trimmed name. */
    private String checkPetName(String name) throws InvalidInputException {
        if (name == null) {
            name = "";
        }
        // trim first, so a name of only spaces fails the length check
        name = name.trim();
        if (name.length() < 1 || name.length() > 12) {
            throw new InvalidInputException("Pet name must be 1-12 characters.");
        }
        if (name.indexOf('|') != -1 || name.indexOf('\n') != -1 || name.indexOf('\r') != -1) {
            throw new InvalidInputException("Pet name cannot contain '|' or line breaks.");
        }
        return name;
    }

    /** The companions a student can choose (the species names saved in companions.txt). */
    public static final String[] SPECIES = { "CAPYBARA", "HIGHLAND", "FROG", "GHOST", "SEAL" };

    /**
     * Makes the companion object for a species (polymorphism: each subclass has its own
     * XP bonus, stage names and voice). Returns null for an unknown species.
     */
    private Companion makeCompanion(String species, String name, int totalXp) {
        if (species.equals("CAPYBARA")) {
            return new Capybara(name, totalXp);
        } else if (species.equals("HIGHLAND")) {
            return new HighlandCow(name, totalXp);
        } else if (species.equals("FROG")) {
            return new Frog(name, totalXp);
        } else if (species.equals("GHOST")) {
            return new Ghost(name, totalXp);
        } else if (species.equals("SEAL")) {
            return new Seal(name, totalXp);
        }
        return null;
    }

    public void createCompanion(Student s, String species, String name) throws InvalidInputException {
        // creates the student's one and only companion (S2: once per student)
        // gate 1: already has one (S2: only once per student)
        if(s.getCompanion() != null){
            throw new InvalidInputException("You already have a companion.");
        }

        // gate 2: species must be one of SPECIES
        if (species == null || makeCompanion(species.trim().toUpperCase(), "x", 0) == null) {
            throw new InvalidInputException("Please choose one of the companions.");
        }

        // gate 3: name rules (shared with renameCompanion)
        name = checkPetName(name);

        // all gates passed -> create the companion and attach it
        s.setCompanion(makeCompanion(species.trim().toUpperCase(), name, 0));
        
    }

    /**
     * Restores all users from data/users.txt, then attaches companions
     * from data/companions.txt. Bad lines are warned and skipped, never crash.
     */
    public void loadAll() {
        // task A: rebuild the users array from users.txt
        String[] lines = FileManager.readLines("data/users.txt");

        for(String x : lines){
            if (userCount >= users.length) {
                System.out.println("Warning: users.txt has more than " + users.length + " lines, stopped loading.");
                break;
            }
            try{
                String[] parts = FileManager.splitByPipe(x);

                if(parts[0].equals("STUDENT")){
                    // 10 fields = saved before the onboarding questions existed (asked on next login),
                    // 15 = before themes existed (default theme), 16 = before recovery codes,
                    // 17 = current format (18 = a short-lived test version with an email field)
                    if (parts.length != 10 && (parts.length < 15 || parts.length > 18)){
                        System.out.println("Warning: bad STUDENT line in users.txt, skipped: " + x);
                        continue;
                    }

                    // constructor makes a factory-new student; restore the saved values one by one
                    Student s = new Student(parts[1], parts[2]);
                    s.setCoins(Integer.parseInt(parts[3]));
                    s.setDay(Integer.parseInt(parts[4]));
                    s.setTodayMinutes(Integer.parseInt(parts[5]));
                    s.setStreak(Integer.parseInt(parts[6]));
                    s.setXpBoost(Boolean.parseBoolean(parts[7]));
                    s.setCoinBoost(Boolean.parseBoolean(parts[8]));
                    s.setStreakShield(Boolean.parseBoolean(parts[9]));
                    if (parts.length >= 15) {
                        s.setOnboarded(Boolean.parseBoolean(parts[10]));
                        s.setDailyTarget(Integer.parseInt(parts[11]));
                        s.setStudyLevel(parts[12]);
                        s.setExamDay(Integer.parseInt(parts[13]));
                        s.setTargetBonusGiven(Boolean.parseBoolean(parts[14]));
                    }
                    if (parts.length >= 16 && isTheme(parts[15])) {
                        s.setTheme(parts[15]);
                    }
                    if (parts.length >= 17) {
                        s.setRecoveryHash(parts[parts.length - 1]);   // always the last field
                    }

                    users[userCount] = s;
                    userCount++;
                }else if(parts[0].equals("ADMIN")){

                    if (parts.length != 3){
                        System.out.println("Warning: bad ADMIN line in users.txt, skipped: " + x);
                        continue;
                    }

                    // admin lines only store the credentials
                    Admin a = new Admin(parts[1], parts[2]);
                    users[userCount] = a;
                    userCount++;
                }else{
                    // unknown line -> warn and skip, never crash
                    System.out.println("Warning: unknown line in users.txt, skipped: " + x);
                }
            }catch(NumberFormatException e){
                // bad number in this line -> warn and skip, never crash
                System.out.println("Warning: bad number in users.txt, skipped: " + x);
            }
        }
        // task B: attach each companion to its owner (companions.txt)
        String[] companionLines = FileManager.readLines("data/companions.txt");
        for(String x : companionLines){
            try{
                String[] parts = FileManager.splitByPipe(x);
                // parts: [0]username [1]species [2]name [3]totalXp
                
                if(parts.length != 4){
                    System.out.println("Warning: bad line in companions.txt, skipped: " + x);
                    continue;
                }

                Student owner = findStudent(parts[0]);
                
                if(owner == null){
                    System.out.println("Warning: companion has no owner, skipped: " + x);
                    continue;
                }

                // saves from before the new companions: the cat becomes a capybara and the
                // dragon a frog (name and XP are kept); they are written back in the new form
                String species = parts[1];
                if (species.equals("CAT")) {
                    species = "CAPYBARA";
                } else if (species.equals("DRAGON")) {
                    species = "FROG";
                }
                Companion c = makeCompanion(species, parts[2], Integer.parseInt(parts[3]));
                if (c == null) {
                    System.out.println("Warning: unknown species in companions.txt, skipped: " + x);
                    continue;
                }
                owner.setCompanion(c);
            }catch(NumberFormatException e){
                // bad number in this line -> warn and skip, never crash
                System.out.println("Warning: bad number in companions.txt, skipped: " + x);
            }
        }
    }

    /**
     * Writes every user (toFileLine) and every companion to
     * data/users.txt and data/companions.txt.
     */
    public void saveAll() {
        // one loop fills both containers: one line per user, one line per companion
        String[] lines = new String[userCount];
        String[] companionLines = new String[userCount];   // at most one companion per student
        int companionCount = 0;

        for(int i = 0; i < userCount; i++){
            lines[i] = users[i].toFileLine();
            if(users[i] instanceof Student){
                Student s = (Student) users[i];
                if(s.getCompanion() != null){
                    // companions.txt line: username|SPECIES|name|totalXp
                    String companionsTxt = s.getUsername() + "|" + s.getCompanion().getSpecies() + "|"
                                           + s.getCompanion().getName() + "|" + s.getCompanion().getTotalXp();
                    companionLines[companionCount] = companionsTxt;
                    companionCount++;
                }
            }
        }

        // write both files after the loop (one disk write each, not per iteration)
        FileManager.writeLines("data/users.txt", lines, userCount);
        FileManager.writeLines("data/companions.txt", companionLines, companionCount);
    }
}
