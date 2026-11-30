# fop-hackathon

# StudyBuddy - AI Learning Companion

WIX1002 FOP Hackathon project (Track 6: Creative Content & Media).

## Requirements
- JDK 8 or later

## How to run (VS Code)
1. Open the project root folder (the one containing `src`) in VS Code.
2. Install "Extension Pack for Java".
3. Open `src/gui/Main.java` and click Run.

## How to run (command line)
    javac -d out src/backend/*.java src/gui/*.java
    java -cp out gui.Main

## How to run (NetBeans)
File > New Project > Java with Ant > "Java Project with Existing Sources",
then select the `src` folder as the source package folder.

## AI setup (optional)
1. Copy `config.txt.example` to `config.txt` in the project root.
2. Replace `PUT_YOUR_KEY_HERE` with your API key.
3. If there is no key or no internet, the program still works:
   it switches to manual input and preset messages.