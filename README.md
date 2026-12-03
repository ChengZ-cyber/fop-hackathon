# StudyPal - AI Study Companion

WIX1002 FOP Hackathon · Track 6 Creative Content & Media · SDG 4 Quality Education

Raise an AI study companion (a cat or a dragon). Every study session you log gives
your companion XP; it levels up, evolves, and with every new level the AI writes
the next chapter of your companion's own story book.

## Requirements
- **JDK 25** (no other libraries, no internet needed to run)
- Any modern web browser

## 1. (Optional) Set up the AI key
1. Copy `config.example.txt` to `config.txt` in the project root.
2. Fill in `API_KEY`, `API_URL` and `MODEL`.

**No key? No internet? It still works.** Every AI feature has an offline fallback
(preset companion lines, offline story chapters, a report without AI advice, and a
manual study form), and the page clearly shows when offline content is being used.

## 2. Compile and run
Run these from the project root:

```
javac -encoding UTF-8 -d out src/Main.java src/*/*.java
java -cp out Main
```

Then open **http://localhost:8080** (the program also tries to open it for you).

On the first run, missing files in `data/` are copied from `seed/`.

## 3. Accounts
| Role | Username | Password | Notes |
|---|---|---|---|
| Student (demo) | `demo` | `demo123` | Day 8, 6-day streak, Lv4 cat close to evolving, has study history and story chapters |
| Admin | `admin` | `admin123` | Manage shop items, view all students |

You can also register a new student account on the login page.

## Project structure
```
src/          Java source (Main, model/, service/, ai/, exception/, web/)
web/          HTML / CSS / JS pages and companion images
seed/         Initial data, copied into data/ on first run
data/         Runtime data (created automatically)
reports/      Generated weekly reports
docs/         Team design documents
```
