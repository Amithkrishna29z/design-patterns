# Strategy Pattern — Study Notes

A complete walkthrough of the Strategy design pattern using the classic
*Head First Design Patterns* "Duck Simulator" example, mapped directly to the
code in this project.

---

## 1. The Problem It Solves

Imagine you're building a duck-pond simulator. You start with a base `Duck`
class and let every duck type extend it:

```java
abstract class Duck {
    void quack() { ... }   // all ducks quack
    void swim()  { ... }   // all ducks swim
    void display();        // each duck looks different
}
```

This works... until the requirements change.

### Attempt 1 — Inheritance

"Let's make ducks fly!" So you add `fly()` to the base class. Now **every**
subclass inherits it — including `RubberDuck` and `DecoyDuck`, which can't fly.
A rubber duck flying across the screen is a bug.

> ❌ **Inheritance forces behavior onto subclasses that shouldn't have it.**

### Attempt 2 — Interfaces

"Okay, make `Flyable` and `Quackable` interfaces, and only the right ducks
implement them." Now rubber ducks don't fly — good. But interfaces have **no
implementation**, so every single duck that flies must write its *own* `fly()`
code. Change how flying works and you edit dozens of files.

> ❌ **Interfaces kill code reuse. You duplicate behavior everywhere.**

### The real issue

The thing that keeps changing is **behavior** (how a duck flies, how it
quacks). Some ducks share behavior, some don't, and it changes at runtime.
Neither inheritance nor plain interfaces handle "varies independently and is
shared selectively" well.

---

## 2. The Core Design Principles

The Strategy pattern is really the application of three principles:

| Principle | Meaning | In this code |
|-----------|---------|--------------|
| **Identify what varies and encapsulate it** | Pull the changing parts out into their own classes | `fly()` and `quack()` behaviors are separated from `Duck` |
| **Program to an interface, not an implementation** | Depend on a supertype, not a concrete class | `Duck` holds a `FlyBehavior`, not a `FlyWithWings` |
| **Favor composition over inheritance** | "HAS-A" can be more flexible than "IS-A" | A duck *has a* flying behavior instead of *being* a flyer |

> 💡 **The big idea:** A duck doesn't *inherit* flying — it *has* a flying
> behavior object that it delegates to. Swap the object, swap the behavior —
> even while the program is running.

---

## 3. Formal Definition

> **The Strategy Pattern defines a family of algorithms, encapsulates each one,
> and makes them interchangeable. Strategy lets the algorithm vary
> independently from the clients that use it.**

- **Family of algorithms** → all the `FlyBehavior` classes (a family of ways to fly)
- **Encapsulates each one** → each is its own class
- **Interchangeable** → any `FlyBehavior` can be plugged into any `Duck`
- **Vary independently** → you can add/change fly behaviors without touching `Duck`

---

## 4. The Cast of Characters (Roles)

| Role in the pattern | Class(es) in this project |
|---------------------|---------------------------|
| **Strategy** (interface) | `FlyBehavior`, `QuackBehavior` |
| **Concrete Strategies** | `FlyWithWings`, `FlyNoWay`, `FlyRocketPowered`, `Quack`, `MuteQuack`, `Squeak` |
| **Context** (holds & uses a strategy) | `Duck` |
| **Concrete Contexts** | `MallardDuck`, `ModelDuck` |
| **Client** (wires it together) | `MiniDuckSimulator` |

---

## 5. Structure Diagram

```
                 ┌──────────────────┐          ┌───────────────────┐
                 │   «interface»    │          │    «interface»    │
                 │   FlyBehavior    │          │   QuackBehavior   │
                 │   + fly()        │          │   + quack()       │
                 └────────▲─────────┘          └─────────▲─────────┘
                          │ implements                   │ implements
        ┌─────────────────┼─────────────────┐      ┌─────┼───────┬──────────┐
        │                 │                 │      │     │       │          │
 ┌──────────────┐ ┌────────────┐ ┌────────────────┐ ┌───────┐ ┌─────────┐ ┌────────┐
 │ FlyWithWings │ │  FlyNoWay  │ │FlyRocketPowered│ │ Quack │ │MuteQuack│ │ Squeak │
 └──────────────┘ └────────────┘ └────────────────┘ └───────┘ └─────────┘ └────────┘

                 ┌───────────────────────────────────┐
                 │            Duck (abstract)         │
                 │  - flyBehavior  : FlyBehavior   ◄──┼── HAS-A (composition)
                 │  - quackBehavior: QuackBehavior ◄──┼── HAS-A (composition)
                 │  + performFly()                    │
                 │  + performQuack()                  │
                 │  + setFlyBehavior(fb)              │
                 │  + setQuackBehavior(qb)            │
                 │  + swim()                          │
                 └─────────────────▲─────────────────┘
                                   │ extends (IS-A)
                        ┌──────────┴──────────┐
                 ┌────────────┐        ┌────────────┐
                 │ MallardDuck│        │  ModelDuck │
                 └────────────┘        └────────────┘
```

**Read the two relationship types:**
- `Duck` **IS-A** relationship only to its subtypes (`MallardDuck` extends `Duck`).
- `Duck` **HAS-A** relationship to behaviors (composition — the flexible part).

---

## 6. Walking Through the Code

### 6.1 The Strategy interfaces

`FlyBehavior.java` — defines the contract for "how to fly":
```java
public interface FlyBehavior {
    void fly();
}
```
`QuackBehavior.java` — defines the contract for "how to quack":
```java
public interface QuackBehavior {
    void quack();
}
```
These are the "family of algorithms" — every concrete behavior must fulfill
this one-method contract.

### 6.2 The Concrete Strategies

Each is a self-contained, reusable implementation:
```java
public class FlyWithWings implements FlyBehavior {
    public void fly() { System.out.println("I'm flying"); }
}

public class FlyNoWay implements FlyBehavior {
    public void fly() { System.out.println("I can't fly"); }
}

public class FlyRocketPowered implements FlyBehavior {
    public void fly() { System.out.println("I'm flying with a rocket!"); }
}
```
Because these are separate classes, `FlyWithWings` can be reused by *any* duck —
or even by non-ducks (a plane, a helicopter). That's the reuse the interface-only
approach failed to give us.

### 6.3 The Context — `Duck`

This is the heart of the pattern:
```java
public abstract class Duck {
    FlyBehavior flyBehavior;       // reference to the INTERFACE, not a concrete class
    QuackBehavior quackBehavior;

    public void performFly() {
        flyBehavior.fly();         // DELEGATION — Duck doesn't fly, it asks its behavior to
    }

    public void performQuack() {
        quackBehavior.quack();
    }

    public void swim() {           // shared by ALL ducks, so it stays in the base class
        System.out.println("All ducks float, even decoys!");
    }

    public void setFlyBehavior(FlyBehavior fb) {   // swap behavior at RUNTIME
        flyBehavior = fb;
    }

    public void setQuackBehavior(QuackBehavior qb) {
        quackBehavior = qb;
    }
}
```

**Key observations:**
- `Duck` never says `new FlyWithWings()`. It only knows the `FlyBehavior`
  *interface*. → *Program to an interface.*
- `performFly()` **delegates** — it doesn't contain flying logic, it forwards
  the call. This is the "composition + delegation" combo.
- The `setXxxBehavior()` setters are what make behavior changeable *while the
  program runs*, not just at construction.
- `swim()` is a genuinely shared, unchanging behavior, so it correctly lives in
  the base class. (Not everything must be a strategy — only what varies.)

### 6.4 The Concrete Contexts

Subclasses pick their *default* behaviors in the constructor:
```java
public class MallardDuck extends Duck {
    public MallardDuck() {
        quackBehavior = new Quack();       // a mallard quacks for real
        flyBehavior   = new FlyWithWings(); // and flies with wings
    }
    public void display() { System.out.println("I'm a real Mallard duck."); }
}

public class ModelDuck extends Duck {
    public ModelDuck() {
        flyBehavior   = new FlyNoWay();     // a model duck starts unable to fly
        quackBehavior = new Quack();
    }
    public void display() { System.out.println("I'm a model duck"); }
}
```
Note: it's fine for the subclass constructor to use `new` here — this is the
"client-ish" wiring point choosing defaults. A stricter design injects behaviors
via the constructor instead (see §9).

### 6.5 The Client — `MiniDuckSimulator`

```java
public static void main(String[] args) {
    Duck mallard = new MallardDuck();
    mallard.performQuack();   // Quack
    mallard.performFly();     // I'm flying   (FlyWithWings)

    Duck model = new ModelDuck();
    model.performFly();       // I can't fly  (FlyNoWay)

    model.setFlyBehavior(new FlyRocketPowered());  // ← THE PAYOFF
    model.performFly();       // I'm flying with a rocket!
}
```

---

## 7. The "Aha!" Moment — Runtime Behavior Change

These two lines are the entire reason the pattern exists:
```java
model.setFlyBehavior(new FlyRocketPowered());
model.performFly();   // now prints "I'm flying with a rocket!"
```

The **same `model` object** — no new object, no new class, no `if/else` — just
*changed how it flies mid-execution*. With inheritance this is impossible: a
class's behavior is fixed at compile time. With Strategy, behavior is data you
can swap.

**Expected full output:**
```
Quack
I'm flying
I can't fly
I'm flying with a rocket!
```

---

## 8. Why This Beats the Alternatives

| Concern | Inheritance | Interfaces only | **Strategy** |
|---------|-------------|-----------------|--------------|
| Rubber duck accidentally flies? | Yes ❌ | No ✅ | No ✅ |
| Reuse fly code across ducks? | Yes ✅ | No ❌ | Yes ✅ |
| Change behavior at runtime? | No ❌ | No ❌ | Yes ✅ |
| Add new behavior without editing `Duck`? | No ❌ | No ❌ | Yes ✅ |

Strategy is the only column with all ✅ — it gets reuse *and* flexibility.

---

## 9. Things to Notice / Possible Improvements

- **Composition + delegation** is the mechanism: `Duck` *composes* a behavior
  object and *delegates* work to it.
- **Open/Closed Principle**: you can add `FlySuperFast` without modifying any
  existing class. The design is *open for extension, closed for modification*.
- **Null-safety gap**: if a `Duck` subclass forgot to set `flyBehavior`,
  `performFly()` would throw `NullPointerException`. A more defensive version
  injects behaviors through the constructor and rejects `null`.
- **Dependency injection variant**: instead of `new Quack()` inside the
  subclass, pass behaviors in: `new Duck(new FlyWithWings(), new Quack())`.
  This decouples the duck from concrete behavior classes entirely.

---

## 10. Real-World Uses of Strategy

You've already used this pattern many times without naming it:

- **`java.util.Comparator`** — you pass different sorting "strategies" to
  `Collections.sort(list, comparator)`.
- **Payment processing** — `CreditCardPayment`, `PayPalPayment`, `UpiPayment`
  all implementing a `PaymentStrategy`.
- **Compression** — `ZipStrategy`, `RarStrategy`, `GzipStrategy`.
- **Route planning** — "fastest", "shortest", "avoid tolls" in a maps app.
- **Java's `LayoutManager`** in Swing — swap how components are arranged.

---

## 11. One-Sentence Takeaway

> **Don't hard-code behavior into a class — pull it into its own object and let
> the class hold and delegate to it, so you can swap behavior freely, even at
> runtime.**

---

## 12. Self-Check Questions

Test your understanding (answers require re-reading the code):

1. Why is `swim()` a normal method in `Duck` instead of a strategy?
2. What would break if `performFly()` called `new FlyWithWings().fly()` directly?
3. Why does `Duck` reference `FlyBehavior` (the interface) and never a concrete class?
4. Could a non-duck class reuse `FlyRocketPowered`? Why does that matter?
5. What line in `MiniDuckSimulator` demonstrates runtime behavior change, and why is it impossible with inheritance?
6. Which design principle does the `setFlyBehavior()` method most directly enable?
