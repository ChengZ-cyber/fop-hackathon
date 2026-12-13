# StudyPal - AI Study Companion

WIX1002 FOP Hackathon · Track 6 Creative Content & Media · SDG 4 Quality Education

Raise an AI study companion (a capybara, highland calf, frog, ghost or seal). Every study session you log gives
your companion XP; it levels up, evolves, and with every new level the AI writes
the next chapter of your companion's own story book.

## Features
- **Home**: log a study session (subject, minutes, mood) or use the study timer; see XP, coins, level and streak
- **Daily target**: set your own daily study goal; the companion reminds you to take a rest after a long session
- **Story Book**: a new AI-written chapter for every level your companion reaches
- **Shop**: spend coins on food and toys for your companion
- **Weekly Reports**: one report per week with minutes per subject and AI study advice
- **Settings**: colour themes, study goals, companion name, password and recovery code
- **Admin**: manage shop items and view all students

## Requirements
- **JDK 25** (no other libraries, no internet needed to run)
- Any modern web browser

## 1. (Optional) Set up the AI key
1. Copy `config.example.txt` to `config.txt` in the project root.
2. Fill in `API_KEY`, `API_URL` and `MODEL`.

**No key? No internet? It still works.** Every AI feature has an offline fallback
(preset companion lines, offline story chapters, a report without AI advice, and a
manual study form), and the page clearly shows when offline content is being used.

Never commit `config.txt`: it holds the real API key and is already in `.gitignore`.

## 2. Compile and run
Run these from the project root:

```
javac -encoding UTF-8 -d out src/Main.java src/*/*.java
java -cp out Main
```

Then open **http://localhost:8080** (the program also tries to open it for you;
add `--no-browser` to skip that).

On the first run, missing files in `data/` are copied from `seed/`.

## 3. Accounts
| Role | Username | Password | Notes |
|---|---|---|---|
| Student (demo) | `demo` | `demo123` | Day 8, 6-day streak, Lv4 capybara close to evolving, has study history and story chapters |
| Admin | `admin` | `admin123` | Manage shop items, view all students |

You can also register a new student account on the login page. After registering you
get a one-time **recovery code**: save it, it is the only way to reset a forgotten
password (**Forgot password?** on the login page).

## 4. (Optional) Running online for other people
Set these extra values in `config.txt`:

| Key | What it does |
|---|---|
| `ADMIN_PASSWORD` | Replaces the public seed password `admin123` every time StudyPal starts |
| `PORT` | Port to listen on (default 8080; a `PORT` environment variable wins) |
| `COOKIE_SECURE` | `true` when the site is served over HTTPS, so the login cookie is HTTPS-only |

Each browser gets its own login session, and passwords are stored hashed.

## Project structure
```
src/          Java source (Main, model/, service/, ai/, exception/, web/)
web/          HTML / CSS / JS pages and companion images
seed/         Initial data, copied into data/ on first run
data/         Runtime data (created automatically)
reports/      Weekly report text files (created automatically)
```
