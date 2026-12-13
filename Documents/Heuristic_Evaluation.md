# Heuristic evaluation – Sprint 7

I went through the app and checked it against Nielsen's 10 usability heuristics.
This isn't about whether things work, that was the acceptance testing. It's
about whether the app is easy to understand and use.

I looked at every screen I could reach: the account screen, log in, create
account, home, Status, Tools, all the forms behind Tools, Browse packages,
Translate package, Settings and the language dialog. I did this in English and
in Arabic. Where I wasn't sure what the app was doing, I read
`PackageManagerApp.java` to check, and I've said so in those findings.

Screenshots are in `UAT_evidence/images/`, since I collected most of them while
running the acceptance tests.

How I rated the problems:

- **3 – serious**: stops people or makes them lose work
- **2 – medium**: slows people down or confuses them
- **1 – small**: cosmetic, worth fixing when there's time

## Summary

| Heuristic | Problems | Worst rating |
|---|---|---|
| 1. Visibility of system status | 4 | 3 |
| 2. Match between the system and the real world | 3 | 2 |
| 3. User control and freedom | 1 | 3 |
| 4. Consistency and standards | 3 | 2 |
| 5. Error prevention | 3 | 3 |
| 6. Recognition rather than recall | 2 | 2 |
| 7. Flexibility and efficiency | 2 | 1 |
| 8. Aesthetic and minimalist design | 2 | 1 |
| 9. Help users with errors | 3 | 2 |
| 10. Help and documentation | 1 | 2 |

24 problems in total: 3 serious, 12 medium, 9 small.

---

## 1. Visibility of system status

The app should always tell you what is going on.

**What works.** Every save shows a confirmation with the name of what you just
created, like `Package added: uat-app`. You know it worked and you know what
was saved.

**H1-1 (rating 3) — "System: ONLINE" is not a real check.**
I found this in the code. The Status screen builds that line from a fixed
string, so it says ONLINE no matter what. It can never say anything else. A
status light that is always green tells you nothing.

**H1-2 (rating 2) — The database status is only read once, at startup.**
`databaseReady` is set when the app launches and the Status screen just reprints
it. If the database goes down while you're working, Status keeps saying online.
I saw the other half of this during testing: with the database stopped, saving
failed properly, but Status still claimed everything was fine.

**H1-3 (rating 2) — A very long ID gives no message at all.**
In Add package I typed a 20 digit ID and pressed Save. Nothing happened. The
Save button went grey, no message. Every other bad ID gives a proper message, so
this one looks like the app froze.
See `AT-13_overflow_id.png`. Also BUG-05.

**H1-4 (rating 2) — Run Tests says it's working when it isn't.**
Pressing Run Tests shows a progress message, but on Windows nothing runs. The
code starts `bash -c "mvn test"` and then prints the message as long as the
process launched, without ever checking whether it got anywhere. You only find
out from the terminal.
See `AT-34_run_tests_fail.png`. Also BUG-08.

---

## 2. Match between the system and the real world

The app should speak the user's language, not the developer's.

**H2-1 (rating 2) — Raw database errors on screen.**
When I reused an existing ID the app showed:
`Unable to add package: (conn=74) Duplicate entry '91001' for key 'PRIMARY'`.
Nobody outside the team knows what a primary key or conn=74 is. It should say
"That ID is already in use."
See `AT-14_dup_repo_id.png`. Also BUG-07.

**H2-2 (rating 2) — "Testis" and "päivittyy".**
A button called `Testis` means nothing in English, and the Update tool prints a
Finnish word while the app is in English. Also BUG-01 and BUG-02.

**H2-3 (rating 2) — You invent database IDs yourself.**
To create a repository you type an ID like `91001` by hand. Users don't think in
row numbers, and nothing tells you which ones are free. The app should generate
the ID.

---

## 3. User control and freedom

People make mistakes and need a clear way out.

**What works.** Every screen has a Back button and it always goes where you
expect. The language dialog can be cancelled and the app keeps the language you
were on.

**H3-1 (rating 3) — Delete happens immediately, with no undo.**
I checked this in the code to be sure: pressing Delete goes straight to the
delete call. There is no confirmation dialog anywhere in the app, for packages
or for files. For the file tool that means one click and a typo can remove a
real file from your machine.
This is the worst thing in this report.

---

## 4. Consistency and standards

The same things should look and behave the same way.

**H4-1 (rating 2) — The message doesn't match the screen you're on.**
The repository form and the remove form both say "Unable to add package" when
something fails, because they share the same error text. You end up reading
about a screen you aren't on.
Also BUG-07.

**H4-2 (rating 2) — "Add" and "Add package" sit next to each other.**
Tools has `Add`, `Remove`, `Add package` and `Remove package`. The first two
work on files on your computer, the other two work on the database. The names
are almost the same and nothing on the screen explains the difference.
See `AT-02_tools.png`.

**H4-3 (rating 1) — Error messages come in three different styles.**
`Invalid input`, `ID must be a number` and a raw SQL dump can all appear in the
same form.

---

## 5. Error prevention

Better to stop the mistake than explain it afterwards.

**H5-1 (rating 3) — Nothing stops you deleting the wrong thing.**
Same as H3-1, but it belongs here too. One confirmation dialog fixes both of the
serious findings in this report.

**H5-2 (rating 2) — You type the repository ID from memory.**
Adding a package means typing the repository ID into a plain text box. I got
this wrong twice during testing: I put the package ID in the repository field
and got "You do not own this repository", which didn't tell me what I'd actually
done. A dropdown of the repositories you own would make the mistake impossible.

**H5-3 (rating 2) — Registration accepts a broken email.**
`not-an-email` and `user@` both create accounts. The project has a validator,
the screen just never calls it. Also BUG-04.

**What works.** Buttons a guest isn't allowed to use are greyed out instead of
failing after you press them. That's the right way round. The screen also trims
spaces off the username and email before registering, which is why BUG-03 only
showed up with an unusual space character rather than a normal one.

---

## 6. Recognition rather than recall

Don't make people remember things.

**H6-1 (rating 2) — To delete a package you must already know its ID.**
Remove package is a single empty box asking for a number. The package list lives
on a different screen, so you have to go and look, memorise the number, come
back and type it.
See `AT-16_removed.png`.

**H6-2 (rating 1) — The field hints disappear as soon as you click.**
Every form uses grey placeholder text instead of real labels. The moment you
click into a field the hint is gone, so while you're typing there's nothing
telling you what the field was for. On Add package that's four boxes that all
look the same once you start filling them in.

---

## 7. Flexibility and efficiency

**H7-1 (rating 1) — No keyboard shortcuts.**
Tab moves between fields, which is fine, but Enter doesn't submit a form. I
checked the code: the shared button helper only wires up a click handler, so
there is no default button and no accelerators anywhere.

**H7-2 (rating 1) — No search in Browse packages.**
It's one scrolling list. With eight packages that's fine. With two hundred it
won't be.
See `AT-43_browse_arabic.png`.

---

## 8. Aesthetic and minimalist design

**What works.** The screens are clean. Few buttons, no clutter, nothing fighting
for attention.

**H8-1 (rating 1) — The Tools screen is a mixed bag.**
Eight buttons covering files, packages, repositories and an update placeholder,
in one flat list. Grouping them would help.

**H8-2 (rating 1) — The window is small by default.**
It opens at 360 by 520 pixels. In Arabic the buttons reach the right edge, and
the package list only shows about five entries before you scroll. You can resize
the window and everything still works, so it's cosmetic.

---

## 9. Help users recognise, diagnose and recover from errors

**What works.** The file tools are genuinely good here. `Access is denied` and
`The system cannot find the path specified` tell you exactly what's wrong.
`That username is already taken.` is clear and says what to do next.

**H9-1 (rating 2) — "Wrong username or password" when both boxes are empty.**
Press Log in with nothing filled in and you get the same message as a wrong
password. It should say the fields are empty. Using one message for a wrong
username and a wrong password is deliberate and correct, that part shouldn't
change.
See `AT-06_blank.png`.

**H9-2 (rating 2) — Errors say what failed, not what to do.**
`Invalid input` doesn't say which field was wrong. With four boxes on screen you
have to guess.

**H9-3 (rating 1) — The SQL text again.**
Same as H2-1, repeated here because it fails this heuristic too: it describes
the problem in a way the user can't act on.

---

## 10. Help and documentation

**H10-1 (rating 2) — There is no working help anywhere in the app.**
No help screen, no explanation of what a repository or a package is, nothing
about the ID format. The README covers some of it, but that's in the repo, not
in the app.

There is exactly one tooltip in the whole codebase, "Log in to use this", and
it's attached to the buttons that are disabled for guests. JavaFX doesn't show
tooltips on disabled controls, so the one piece of in-app help that exists is on
the controls where it can't appear.

---

## What I'd fix first

If we only have time for a few things:

1. **Add a confirmation before any delete** (H3-1, H5-1). One dialog clears two
   of the three serious findings.
2. **Make Status tell the truth** (H1-1, H1-2). Right now it's decoration.
3. **Replace the raw SQL errors with plain sentences** (H2-1, H4-1, H9-3). The
   same text shows up in three places.
4. **Fix "Testis" and "päivittyy"** (H2-2). Two lines in a properties file.
5. **Turn the ID fields into dropdowns** (H5-2, H6-1). Bigger job, but it
   removes a whole class of mistakes.

## How this overlaps with the bug list

Some of these are already in `Bug_Tracking.md` because I hit them during the
acceptance tests: BUG-01, BUG-02, BUG-04, BUG-05, BUG-07 and BUG-08. I've kept
them here too, because a bug and a usability problem aren't the same thing and
the fix isn't always the same either. The rest of the findings here are new.
