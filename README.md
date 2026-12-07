# CS 314H Final Prep: Data Structures

**13 short lessons with diagrams + ~75 methods you write yourself, each checked by JUnit tests.** Built from the CS 314H lectures, the TA discussion decks, the three practice-question PDFs, and the midterm. **Trees get the most space**, because the TA said to focus on them.

Each lesson explains one data structure with pictures and step-by-step traces, then sends you to an exercise file where you implement it. The tests tell you when you've got it right.

---

## Quick start (5 minutes)

**1. You need Java 11 or newer (a JDK).** Check in a terminal:
```
javac -version
```
If that prints a version, you're set. If not, install the JDK from [adoptium.net](https://adoptium.net) (any version 11+), then open a new terminal.

**2. Get the code.**
```
git clone https://github.com/Mdav07/cs314h-final-prep.git
cd cs314h-final-prep
```
(No git? On this page click **Code → Download ZIP** and unzip it.)

**3. Run the tests.** Everything starts red; that's the point.

| | Mac / Linux | Windows (Command Prompt) | Windows (PowerShell) |
|---|---|---|---|
| Scoreboard for every topic | `./test.sh` | `test` | `.\test` |
| One topic, with why each test failed | `./test.sh IntList` | `test IntList` | `.\test IntList` |
| Run the reference solution instead | `./test.sh IntList --solutions` | `test IntList --solutions` | `.\test IntList --solutions` |

Or, on any system: `java Run.java IntList`. Topic names aren't case sensitive (`bst` works). Nothing else to install: JUnit is in `lib/`.

**4. Start [Lesson 0](lessons/00-big-o.md).**

### Seeing the diagrams

- **On GitHub** (easiest): click any lesson below and the diagrams draw automatically.
- **In VS Code:** open the folder, accept the recommended extensions when asked (Java support and Markdown Mermaid), then open a lesson and press **Cmd+Shift+V** (Ctrl+Shift+V on Windows) for the preview.

---

## Lessons

Read the lesson, then do its exercise file. Times include both.

| # | Lesson | You'll learn | Exercise | Time |
|---|---|---|---|---|
| 0 | [Algorithm analysis](lessons/00-big-o.md) | Big-O from code, exact T(N), amortized cost, estimating runtimes | practice at the bottom | 45 min |
| 1 | [Linked lists](lessons/01-linked-lists.md) | pointer rewiring, edge cases, reversing | `src/IntList.java` | 1.5 h |
| 2 | 🌳 [Binary trees](lessons/02-binary-trees.md) | the recursion recipe, traversals, full/complete | `src/IntTree.java` | 1.5 h |
| 3 | 🌳 [Binary search trees](lessons/03-bst.md) | `x = change(x)`, the four remove cases, pruning | `src/BST.java` | 1.5 h |
| 4 | 🌳 [Heaps and priority queues](lessons/04-heaps.md) | trees in arrays, bubble up/down, two-heap median | `src/MinHeap.java`, `src/HeapApplications.java` | 1.75 h |
| 5 | [Hash tables](lessons/05-hash-tables.md) | hashing, chaining vs probing, tombstones, resizing, the iterator | `src/ChainingHashSet.java`, `src/ProbingHashSet.java` | 2 h |
| 6 | [Recursive backtracking](lessons/06-backtracking.md) | choose / explore / un-choose, decision trees | `src/Backtracking.java` | 1.5 h |
| 7 | [Graphs](lessons/07-graphs.md) | BFS, DFS, path backtracking, cycles, Dijkstra | `src/Graph.java` | 2 h |
| 8 | 🌳 [Huffman coding](lessons/08-huffman.md) | building the tree, prefix codes, headers | `src/Huffman.java` | 1.25 h |
| 9 | 🌳 [Balanced trees](lessons/09-balanced-trees.md) | AVL rotations, red-black rules | `src/AVLTree.java` | 1 h |
| 10 | 🌳 [Tree drills](lessons/10-tree-drills.md) | the 8 patterns behind tree questions, plus paper drills | `src/TreeDrills.java` | 2 h |
| 11 | [Midterm topics, short version](lessons/11-midterm-topics.md) | which method runs, casting, generics, `equals`, circular queue | `src/ArrayQueue.java`, `src/ListStack.java` | 1 h |
| 12 | [Review and cheat sheet](lessons/12-review.md) | decision chart, every trap, short-answer drill, practice exams | | 1 h + PDFs |

🌳 = a tree lesson.

### What the final looks like

- **Cumulative**, but the midterm only covered Big-O, OOP/generics, lists, stacks and queues. Everything since is new, so spend most of your time on Lessons 2–10, and only about an hour on Lesson 11.
- **The TA said to focus on trees.** Six lessons are tree lessons (🌳), and [Lesson 10](lessons/10-tree-drills.md) drills the patterns tree questions use.
- **The practice PDFs:** handwritten Java with strict rules ("no other classes", "no helper methods", "no new data structures"), plus short runtime analysis. Backtracking is 4 of their 7 code questions (Lessons 6–7).
- **The midterm's question types will probably repeat:**
  - exact T(N) counting and Big-O with an explanation (Lesson 0)
  - "find the bugs, then rewrite it" (Lesson 11's `equals`)
  - implement a structure under rules like "O(1), never resize" (Lesson 11's queue)
  - tracing which method runs (Lesson 11)

---

## How to work through a lesson

1. Read the lesson (10–15 minutes). Try the "Check yourself" questions before clicking.
2. Open the exercise file. Each method has the problem, examples and hints in its comment. Fill in each `// TODO`, one method at a time.
3. Run that topic's tests after each method. Ignore failures for methods you haven't written yet. A test that runs over 5 seconds fails (usually an infinite loop), and the failure points at the line in your code. `System.out.println` output shows up in the test output.
4. Only after you're green, or stuck for ~25 minutes, compare with `solutions/<Topic>.java`.
5. **The exam is on paper.** Rewrite one or two methods by hand without running them, then type them in to check.

## Suggested plan (final is Saturday, Dec 12)

About 3 to 4 hours a day. Trees come first and get three days.

| Day | Lessons |
|---|---|
| Day 1 (Mon) | [0](lessons/00-big-o.md), [1](lessons/01-linked-lists.md), 🌳 [2](lessons/02-binary-trees.md) |
| Day 2 (Tue) | 🌳 [3](lessons/03-bst.md), 🌳 [9](lessons/09-balanced-trees.md), start 🌳 [10](lessons/10-tree-drills.md) (10a–10e) |
| Day 3 (Wed) | 🌳 [4](lessons/04-heaps.md), 🌳 [8](lessons/08-huffman.md), finish 🌳 [10](lessons/10-tree-drills.md) (10f–10j and the paper drills) |
| Day 4 (Thu) | [6](lessons/06-backtracking.md), [7](lessons/07-graphs.md): most of the practice PDFs' code questions |
| Day 5 (Fri) | [5](lessons/05-hash-tables.md) (ChainingHashSet), [11](lessons/11-midterm-topics.md) (1 h max), [12](lessons/12-review.md): the practice PDFs on paper, timed |
| Exam morning | the checklist at the end of [Lesson 12](lessons/12-review.md#exam-morning-checklist) |

Short on time? Skip the challenge problems (`fromPreAndInOrder`, `heapify`, `kthSmallest`), `ProbingHashSet`, the AVL code (learn the rotation cases on paper instead), `dijkstra` if it wasn't covered in your lecture, and Lesson 11's exercises (just read it). Don't skip Lessons 2, 3, 6 or 10.

## Studying as a group

- **Everyone writes their own code.** Keep your work on your own computer and don't push it back here, so everyone always clones blank exercises.
- Good format: everyone does the same lesson for 45 minutes, then swap files and review each other's code. Finding bugs in someone else's linked-list code is good practice for checking your own on the exam.
- Quiz each other with the [short-answer drill](lessons/12-review.md#short-answer-drill-click-to-reveal), the [tree paper drills](lessons/10-tree-drills.md#paper-drills-no-code-just-draw-click-to-check) and the timing problems in [Lesson 0](lessons/00-big-o.md#practice-click-to-reveal).
- Do the practice PDFs together, timed, on paper, **before** reading their solutions.

---

## What's in here

```
README.md      this page
lessons/       the 13 lessons
src/           YOUR files: every method to write, with the problem, examples and hints in a comment
test/          JUnit tests for each topic (don't edit)
solutions/     reference solutions: look only after your tests pass or you're truly stuck
test.sh/.bat   runners (they call Run.java)
lib/           JUnit
```
