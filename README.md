# 193project-studyTracker

Study tracker
A simple study tracker were using cmd/powershell on windows you use commands to record study information 

The problem:
With finials coming up I thought this would be a useful tool to track how much and what I have studied

How it works:
Its a command line app
So you type the command and it records it to a json on your pc
It is split into 3 parts
The cli layer: uses picocli to read what was typed and print responses 
the service layer: is the main logic so it does stuff like filters and adding totals
the repository layer: reads and writes the json

they all share the studysession to deal with all the data

![System diagram](docs/UpdatedDiagram.png)

Tech Stack:
Java
Maven
picocli
Jackson
junit
javatime


Instructions:
Install java jdk25+ 
Install maven 3.9+ and follow there install instructions 
Run "mvn package" with powershell in program location 
commands start with "java -jar target/studytracker.jar"
use "--help" to see commands 

Example (
$ java -jar target/studytracker.jar log "Calc 2" 90 --note "series review" --date 2026-11-24
Logged 90 min of Calc 2 on 2026-11-24 (session #1).

$ java -jar target/studytracker.jar log Physics 45 --date 2026-11-25
Logged 45 min of Physics on 2026-11-25 (session #2).

$ java -jar target/studytracker.jar list --week
Week of 2026-11-23 to 2026-11-29
ID   DATE        COURSE   MINUTES  NOTE
1    2026-11-24  Calc 2        90  series review
2    2026-11-25  Physics       45
Total: 2h 15m across 2 sessions
)

Roadmap(

- [x] plan the project idea MVP matrix system diagram
- [x] set up the GitHub repo and readme
- [x] add the study session model and json storage
- [x] add "log" command
- [x] add "list" command
- [x] add "stats --week"
- [x] add input validation/unit tests
- [ ] edit/delete sessions
- [ ] weekly study goals
- [ ] study streaks
- [ ] csv export
      

Demo:
https://drive.google.com/drive/folders/1zxe4hTwJFhfzUh0OgRnbDBmkM7-7HQDL?usp=sharing

