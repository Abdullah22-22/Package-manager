# Bugs and issues – Sprint 7

These are the problems I found while running the acceptance tests on 19 and 20
November. The full test results and the screenshots are in
`UAT_evidence/UAT_Results.md` and `UAT_evidence/images/`.

I tested on Windows with MariaDB on `localhost:3307`, using a separate test
database called `otp1_pacman_uat`.

How I rated them:

- **Critical**: data gets lost, or someone can change data they shouldn't
- **Major**: a main feature doesn't work
- **Minor**: looks wrong or confusing, but you can still use the app

Nothing is fixed yet, so everything is still Open. We'll update this list once
we decide what to fix.

| ID | What's wrong | How bad | Found in | Status |
|---|---|---|---|---|
| BUG-01 | Update shows a Finnish word in English mode | Minor | AT-02, AT-25 | Open |
| BUG-02 | The "Testis" button is never translated | Minor | AT-04, AT-25 | Open |
| BUG-03 | You can register with blank-looking fields | Major | AT-07 | Open |
| BUG-04 | You can register with a broken email | Major | AT-08 | Open |
| BUG-05 | A very long ID gives no message at all | Minor | AT-13 | Open |
| BUG-06 | Extra spaces are saved instead of removed | Minor | AT-14, AT-16 | Open |
| BUG-07 | Error messages are wrong and show raw SQL | Minor | AT-14, AT-18, AT-33 | Open |
| BUG-08 | Run Tests does nothing on Windows but says it's working | Minor | AT-34 | Open |

## BUG-01 — Finnish text in the English app

Start the app in English, open Tools and press Update. It prints `päivittyy`,
which is Finnish.

I looked at `messages.properties` and the line `tools.updating=päivittyy` is
sitting in the English file. So it's not a translation bug, the English text
itself is wrong.

Screenshot: `UAT_evidence/images/AT-02_update.png`

## BUG-02 — "Testis" button

In Settings there's a button that says `Testis`. It says that in English, in
Arabic and in Japanese. It should probably say "Run Tests".

Same reason as BUG-01: `settings.runTests=Testis` is in the English file, and
the other language files don't have this key at all, so they fall back to the
English one. There's a third line like this too: `settings.empty` is Finnish
slang in the English file.

Screenshot: `UAT_evidence/images/AT-25_arabic_settings.png`

## BUG-03 — Registration with blank-looking fields

I opened Create account, typed a space into each of the three fields, and
pressed the button. It created the account. In the database the username and
the email are each two whitespace characters.

This one surprised me, because `AuthService.register` does check `isBlank()`.
So whatever I typed, Java didn't count it as whitespace. The check needs to
catch it anyway.

Screenshot: `UAT_evidence/images/AT-07_whitespace_row.png`

## BUG-04 — Registration with a broken email

I tried registering three accounts with `not-an-email`, `user@` and
`user name@example.com`. All three went through, no warning, three new rows in
the database.

The project already has an email validator in `InputValidator`, but the
registration screen never calls it. The README says malformed emails are
rejected, so the README is wrong too.

Screenshot: `UAT_evidence/images/AT-08_invalid_emails.png`

## BUG-05 — No message for a very long ID

In Add package I typed `99999999999999999999` as the ID and pressed Save.
Nothing happened. No message, and the Save button just turned grey.

No row was created, so no harm to the data, but you have no idea what went
wrong. Every other bad ID I tried gave a proper message.

Screenshot: `UAT_evidence/images/AT-13_overflow_id.png`

## BUG-06 — Spaces are not removed

I created a repository called `uat-repo-spaces` with spaces before and after.
The database saved it with the spaces still there. The package form does the
same thing.

Screenshot: `UAT_evidence/images/AT-14_repo_not_trimmed.png`

## BUG-07 — Wrong message, and raw SQL on screen

I tried to create a repository with an ID that already exists. The app showed:

```
Unable to add package: (conn=74) Duplicate entry '91001' for key 'PRIMARY'
```

Two things wrong here. It says "add package" but I was on the repository form.
And the raw database error is shown to the user, which nobody outside the team
will understand. The same message appears on the remove form and when the
database connection drops.

The good news is that the app did refuse correctly and nothing was damaged.

Screenshots: `UAT_evidence/images/AT-14_dup_repo_id.png`,
`UAT_evidence/images/AT-18_fk_blocked.png`

## BUG-08 — Run Tests doesn't run on Windows

I pressed the Run Tests button in Settings. The app showed a message that looks
like something is happening, but in the terminal I saw:

```
execvpe(/bin/bash) failed: No such file or directory
```

So it tried to use bash, which doesn't exist on Windows, and nothing ran. The
user can't tell. It also shows the "updating" message instead of a message of
its own.

Screenshot: `UAT_evidence/images/AT-34_run_tests_fail.png`

## Things we need to decide, not bugs

Section 7 of the acceptance test plan lists these as decisions for the Product
Owner. I ran into all four during testing.

- A guest can see every user's name and email through Query. Is that what we
  want? (AT-02, AT-20)
- A guest can create and delete files anywhere on the machine. (AT-24)
- Arabic text shows correctly, but the layout is still left to right. Do we
  need a proper right-to-left layout? (AT-26)
- The window title always says "pakettimies". Should it be translated, or is
  that just the product name? (AT-28)

## What I didn't get to

- **AT-09**: I checked that the buttons are greyed out for a guest, but not
  that the controller itself refuses. That needs a small harness I didn't
  build.
- **AT-35**: I never ran the old CLI from IntelliJ. Reading the code,
  `Main.addPackage()` writes to the database without any login check, but I
  didn't test it, so I'm not calling it a result.
- **AT-20**: the empty database variant needs a second database with no users
  in it.
- **AT-42**: I couldn't test the arm64 Docker image, I don't have an arm64
  machine.
