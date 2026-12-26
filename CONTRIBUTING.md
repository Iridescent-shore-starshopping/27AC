# Write a check

You pick a cheat, you write the check that catches it, and your name goes on it. You don't need to know how Minecraft or anticheats work inside.

```mermaid
flowchart LR
  A[Pick an<br/>open check] --> B[Copy the<br/>fly folder] --> C[Change<br/>the code] --> D[Run<br/>the tests] --> E[Open a<br/>pull request]
```

## 4 steps

1. **Pick** a check from [OPEN_CHECKS.md](docs/OPEN_CHECKS.md) and say so in its issue. If it has no issue yet, open one.
2. **Copy** two folders and rename them after your check. The area is `movement`, `combat`, `world` or `protocol`.
   - `src/main/java/ac27/examples/fly` → `src/main/java/ac27/checks/<area>/<yourcheck>`
   - `src/test/java/ac27/examples/fly` → `src/test/java/ac27/checks/<area>/<yourcheck>`
3. **Change** the package, the class name, the rule, the README, and the name and author in `@CheckInfo`. 27AC finds the check by itself, so there is no list to edit.
4. **Test** with `./gradlew build` (on Windows: `.\gradlew.bat build`), then open a pull request.

You need [Git](https://git-scm.com) and Java 17 or newer. Gradle downloads everything else.

## Never written code before?

Do steps 1 and 2, then paste this into an AI assistant such as Claude, together with your copied `FlyCheck.java` and `FlyCheckTest.java` and the file [OPEN_CHECKS.md](docs/OPEN_CHECKS.md):

```text
I want to contribute a check to 27AC, an open-source anticheat for Minecraft Paper servers.
My check is: <name>. It should catch a player who: <description from OPEN_CHECKS.md>.

I pasted FlyCheck.java and its test as an example, and OPEN_CHECKS.md, which lists the data a
check can use. Please:
1. Explain in simple words how you would detect this cheat, and what honest players might do that
   looks similar.
2. Write the check in the same style as FlyCheck.java. Use only the events and data listed in
   OPEN_CHECKS.md. If something you need is missing, tell me instead of inventing it.
3. Write a test with at least one honest player who isn't flagged and one cheater who is.
4. Write a README like the one in the fly folder: one sentence, a Mermaid diagram, known issues.

Write original code. Don't copy from other anticheats. Explain each part so that I can answer
questions about it.
```

Using an AI is fine. You should still understand your check, because we'll ask about it in the review.

## What we look for

- **Honest players come first.** Missing a cheater is a known issue. Flagging an honest player is a bug.
- At least one honest test and one cheating test. A [recording](docs/RECORDING.md) is even better.
- Original code. Don't copy from other anticheats, and don't include Minecraft code or assets.
- A check only flags. It never kicks, bans or moves a player.
- Changes in `ac27/core` need a separate pull request, because they affect every check.

**One new check per GitHub account**, so that more people get a turn. Fixes and improvements are always welcome.

We aim to review every pull request within 48 hours.

## Cheat clients

Please don't write, link or upload cheat clients or bypasses here. If you test with one, do it only on your own private server.
