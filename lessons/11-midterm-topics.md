# Lesson 11: Midterm Topics, the Short Version

> **Exercises:** `src/ArrayQueue.java`, `src/ListStack.java` · **Run:** `./test.sh ArrayQueue`, `./test.sh ListStack` · **Time:** ~1 h
> **Previous:** [← Lesson 10: Tree drills](10-tree-drills.md) · **Next:** [Lesson 12: Review →](12-review.md)

The final is cumulative, but the course has covered a lot since the midterm, so **don't spend long here**. This lesson is only the midterm ideas that cost the most points: which method runs, casting, generics at runtime, `equals`, and the circular queue. The Big-O parts are in [Lesson 0](00-big-o.md#exact-tn-and-other-midterm-style-questions).

---

## Which method runs? Two steps

**Step 1, compile time:** the compiler looks at the **static types** (the declared types of the variable and of each argument) and picks a **signature**: the most specific method that fits. If none fits: compile error.

**Step 2, run time:** Java looks at the **dynamic type** (the actual object) of the variable the method is called on, and runs **that class's version of the chosen signature** (or the nearest ancestor's).

Two exceptions to step 2: `super.method(...)` always runs the parent's version, and a **cast never changes the object**, only the static type the compiler sees.

```java
class Drink {}
class Coffee extends Drink {}
class Latte extends Coffee {}

class Barista {
    void serve(Coffee c) { System.out.println("Barista.serve(Coffee)"); }
    void serve(Drink d)  { System.out.println("Barista.serve(Drink)"); }
}
class Cafe extends Barista {
    void serve(Latte l) {
        super.serve(l);
        this.serve((Drink) l);
        System.out.println("Cafe.serve(Latte)");
    }
}
class Kiosk extends Cafe {
    void serve(Drink d) { System.out.println("Kiosk.serve(Drink)"); }   // overrides serve(Drink)
}

Cafe c = new Kiosk();
c.serve(new Latte());
```

| Call | Step 1: signature (static types) | Step 2: whose version (dynamic type Kiosk) | Prints |
|---|---|---|---|
| `c.serve(new Latte())` | Cafe has serve(Latte), serve(Coffee), serve(Drink): most specific is **serve(Latte)** | Kiosk doesn't override serve(Latte): **Cafe's** | (runs Cafe.serve) |
| `super.serve(l)` | Barista's serve(Coffee) or serve(Drink): Latte fits **serve(Coffee)** best | `super`: always Barista's | Barista.serve(Coffee) |
| `this.serve((Drink) l)` | the argument's static type is Drink: only **serve(Drink)** fits | `this` is a Kiosk, which overrides serve(Drink) | **Kiosk.serve(Drink)** |
| | | | Cafe.serve(Latte) |

The cast `(Drink) l` is an **upcast**: it can never fail. All it does is make the compiler pick `serve(Drink)`.

### Casting, `getClass()` and `==`

```java
Latte l1 = new Latte();
Coffee c1 = l1;
Drink d1 = (Drink) c1;     // l1, c1 and d1 all point to the SAME Latte object
Coffee c2 = new Coffee();
```

| Expression | Result | Why |
|---|---|---|
| `l1.getClass() == d1.getClass()` | `true` | same object; `getClass()` is the dynamic type, Latte |
| `d1 == l1` | `true` | `==` on objects: the same object? Yes |
| `((Coffee) d1).getClass() == c2.getClass()` | `false` | the cast doesn't change the object: Latte vs Coffee |
| `(Latte) c2` | **runtime error** (ClassCastException) | a downcast is checked when it runs, and the object is only a Coffee |
| `(String) d1` | **compile error** | String and Drink aren't related at all |
| `d1`'s types | static **Drink**, dynamic **Latte** | casts and assignments never change an object's dynamic type |

---

## Generics only exist at compile time

The compiler checks the `<...>` types, then **erases** them. At run time an `ArrayList<String>` and an `ArrayList<Integer>` are both just `ArrayList`.

```java
Object obj = new ArrayList<String>();
```

| Code | Result | Why |
|---|---|---|
| `obj instanceof ArrayList<?>` | compiles | `<?>` doesn't claim anything about the elements |
| `(ArrayList<?>) obj` | compiles, no warning | same |
| `obj instanceof ArrayList<String>` | **compile error** | can't be checked at run time: `<String>` is erased |
| `(ArrayList<String>) obj` | compiles with an **unchecked warning** | allowed, but only the `ArrayList` part is checked |
| `new ArrayList<String>().getClass() == new ArrayList<Integer>().getClass()` | `true` | both are `ArrayList` at run time |
| raw `ArrayList list` → `list.get(0).length()` | **compile error** | a raw type's `get` returns `Object`, which has no `length()` |
| `List<Object> objs = new ArrayList<String>();` | **compile error** | `ArrayList<String>` is **not** a `List<Object>` |
| `E[] a = new E[10];` | **compile error** | use `(E[]) new Object[10]` (an unchecked warning) |

What an element *is* doesn't depend on the list's type: if `list3` is a `List<Object>` holding `"CS"`, then `list3.get(0).getClass()` is still `String.class`.

---

## equals and hashCode

The recipe:

```java
@Override                                        // the compiler checks you overrode it
public boolean equals(Object obj) {              // 1. the parameter is Object
    if (!(obj instanceof Card)) {                // 2. false for null AND for other types
        return false;
    }
    Card other = (Card) obj;
    return rank == other.rank                    //    primitives: ==
        && suit.equals(other.suit);              // 3. objects: .equals
}                                                // 4. never change this or obj

@Override
public int hashCode() {                          // equal objects MUST get equal hash codes
    return 31 * rank + suit.hashCode();
}
```

The four classic bugs, all on the midterm:

| Bug | What goes wrong |
|---|---|
| `equals(Card other)` instead of `equals(Object obj)` | it **overloads** instead of overriding: `HashSet`, `contains`, `assertEquals` call `equals(Object)` and never reach yours |
| no `instanceof` check | `equals(null)` or `equals("hello")` throws instead of returning false |
| changing either object (`pop`, `removeFirst`) | `equals` must be read-only |
| `==` on objects | compares references: `new String("a") == new String("a")` is `false` |

Also:
- **`private` is per class, not per object.** Inside `Card`, `other.rank` is legal even though `rank` is private.
- Override `equals` without `hashCode` and a `HashSet` loses your objects (it looks in the wrong bucket, [Lesson 5](05-hash-tables.md)).
- Comparing two `LinkedList`s with a `get(i)` loop is O(N²): use two iterators.

---

## The circular queue

The front of a queue doesn't have to stay at index 0. Keep `front` and `size`; **the back is `(front + size) % length`**, wrapping around to the start.

```
capacity 4                     con              front  size
enqueue a, b, c            [a][b][c][ ]           0     3     c went to (0 + 2) % 4 = 2
dequeue, dequeue           [ ][ ][c][ ]           2     1     front moves forward, nothing shifts
enqueue d                  [ ][ ][c][d]           2     2     (2 + 1) % 4 = 3
enqueue e                  [e][ ][c][d]           2     3     (2 + 2) % 4 = 0  ← wrapped
dequeue → c                [e][ ][ ][d]           3     2     front = (2 + 1) % 4
```

```java
con[(front + size) % con.length] = value;      // enqueue (after the "full?" check)
size++;

E result = con[front];                         // dequeue (after the "empty?" check)
con[front] = null;                             // let go of the object
front = (front + 1) % con.length;
size--;
```

Both O(1) worst case. Full means `size == con.length`; empty means `size == 0` (not "the slot is null": the queue may hold null).

---

## ArrayList vs LinkedList short answers

When the question says "give a specific example using code", write code.

- **Memory:** a LinkedList stores two extra pointers per element, but an ArrayList can have a lot of unused capacity right after it doubles. So a LinkedList doesn't *always* use more memory.
- **Why a LinkedList anyway:** O(1) at the front, and O(1) removal through an iterator.
  ```java
  while (!list.isEmpty()) { process(list.remove(0)); }   // LinkedList: O(N) total. ArrayList: O(N²)
  ```
- **What the `List` interface gives you:** write code against `List`, and you can swap the implementation without changing anything else.
  ```java
  List<String> names = new ArrayList<>();   // change to new LinkedList<>() and nothing else changes
  public static int countEmpty(List<String> list) { ... }   // accepts either
  ```

---

## Exercises

| File | # | What | Practices |
|---|---|---|---|
| `ArrayQueue` | 11a | constructor, `size`, `isEmpty`, `enqueue`, `dequeue`, `peek` | generic arrays, wraparound, O(1) |
| `ListStack` | 11b | `equals`, `hashCode` | the four bugs, iterators |
| `TreeDrills` | 10d | `equals` on a tree | the same recipe, recursively |

## Check yourself (click to reveal)

<details><summary>1. In the Barista example, change the line to <code>this.serve((Coffee) l);</code>. Output?</summary>

The argument's static type is Coffee, so the signature is serve(Coffee). Kiosk doesn't override serve(Coffee), so Barista's runs:
**Barista.serve(Coffee)**, **Barista.serve(Coffee)**, **Cafe.serve(Latte)**.
</details>

<details><summary>2. Change it to <code>this.serve(l);</code>. Output?</summary>

serve(Latte) is the most specific, and the object (a Kiosk) uses Cafe's serve(Latte): the method calls itself forever. It prints "Barista.serve(Coffee)" over and over, then throws a **StackOverflowError** (a runtime error).
</details>

<details><summary>3. <code>Drink d = new Coffee(); d.brew();</code> where only Coffee has <code>brew()</code>. What happens?</summary>

**Compile error.** Step 1 uses the static type, Drink, which has no `brew()`. The object being a Coffee doesn't matter yet. `((Coffee) d).brew()` would compile and run.
</details>

<details><summary>4. Capacity 5, front = 3, size = 4. Which index does the next enqueue use? Which does dequeue read?</summary>

Enqueue: (3 + 4) % 5 = **2**. Dequeue reads index **3** (the front).
</details>

<details><summary>5. Find the bugs: <code>public boolean equals(Card other) { return rank == other.rank &amp;&amp; suit == other.suit; }</code></summary>

(1) The parameter must be `Object`: this overloads instead of overriding. (2) No `instanceof` check, so null would crash it once the signature is fixed. (3) `suit` is a String: compare it with `.equals`, not `==`. And there's no matching `hashCode`.
</details>

---

**Next:** [Lesson 12: Review →](12-review.md)
