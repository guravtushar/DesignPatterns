# Leaderboard – LLD

## Requirements
Full detail, including every concurrency issue considered: [REQUIREMENTS.md](REQUIREMENTS.md)

- Many independent leaderboards (one per game or contest).
- Submit a score; read the top K, a player's rank and a player's score.
- Scoring is swappable: cumulative (sum) or max (best attempt).
- Subscribers are notified when a score changes or a new player takes #1.
- Safe under concurrent submits and reads.

## UML
See [UML.md](UML.md) for the class diagram, or open [uml.svg](uml.svg) directly.

## Package layout
| Package | Contents |
|---|---|
| `model` | `ScoreEntry` (immutable: player, score, tie-break sequence) |
| `service` | `Leaderboard` (core), `LeaderboardManager` (registry and factory) |
| `strategy` | `ScoringStrategy` and its `CumulativeScoring` and `MaxScoring` implementations |
| `observer` | `LeaderboardListener`, with `ConsoleNotifier` (every event) and `PushNotifier` (new leader only) |
| `exception` | `LeaderboardException` |

## Run
From the `DesignPatterns` folder:
```
javac -d out $(find LLDExamples/Leaderboard -name "*.java")
java -cp out LLDExamples.Leaderboard.Main
```
`Main` covers the happy path, ties, the edge cases, and two multithreaded checks: 1000 concurrent `+1`s on one player, and 5000 writes with readers running at the same time.

## Core idea: two structures, one lock
```
scores  : HashMap<playerId, ScoreEntry>      -> O(1) "what is this player's entry?"
ranking : TreeSet<ScoreEntry> (rank order)   -> O(log n) update, O(k) top-K
```
An update is **remove the old entry from the set, add the new entry, put it in the map**. These three steps must look like one step to every other thread, so they run inside one `synchronized` block.

| Operation | Cost |
|---|---|
| `submitScore` | O(log n) |
| `getTopK(k)` | O(k) |
| `getRank` | O(n), because `TreeSet` doesn't track subtree sizes |
| `getScore` | O(1) |

## Design decisions (good interview talking points)
| Decision | Why |
|---|---|
| **Strategy** for scoring | Cumulative versus best-of is the real difference between boards. A new rule is a new class (Open/Closed). |
| **Observer** for updates | Live UI and notifications react to changes without `Leaderboard` depending on them. |
| **Simple factory and registry** (`LeaderboardManager`) | One place to create and look up boards. Duplicate ids are rejected atomically with `putIfAbsent`. |
| **No Singleton** | The manager is created in `Main` and passed in, which makes it testable. Several instances are possible. |
| **`synchronized` on a private lock, per board** | Simple and correct for a compound update across two structures. Per board, so games don't block each other. A private lock means outside code can't hold it. |
| **Immutable `ScoreEntry`** | Changing an element inside a `TreeSet` silently breaks the ordering. Remove, create a new entry, insert. |
| **Tie-break by sequence number, not by time** | A counter that increases under the lock is unique and deterministic. Two updates in the same millisecond can't tie. |
| **Listeners called outside the lock** | A slow or re-entrant listener can't block the board or deadlock it. |
| **`CopyOnWriteArrayList` for listeners** | Subscribing is rare and notifying is frequent, so this is the textbook fit. |
| **`getTopK` returns a copy** | Callers get a consistent snapshot and can't change the internal set. |
| **No `Player` class** | Ranking needs only an id. Profiles belong to a user service. |

## Why `synchronized` and not ...
- **`ReentrantReadWriteLock`**: lets readers run in parallel, which helps on a read-heavy board. It's the first upgrade to mention if asked. `synchronized` was chosen for simplicity, and its critical sections are short.
- **`ConcurrentHashMap` and `ConcurrentSkipListSet` with no lock**: each is thread-safe on its own, but *remove from the set, insert into the set, update the map* across both is still not atomic. You get lost updates and readers that see a player missing.
- **`AtomicLong` per player**: fixes the lost update on the number, but the sorted set still has to be re-ordered, so you need the lock anyway.

## Known simplifications / follow-ups if asked
- Events from two different threads can reach listeners out of order, because they're sent outside the lock. If order matters, send events through a single-threaded executor.
- `removePlayer` and `reset` don't fire events.
- `PushNotifier` must implement `onScoreUpdated` with an empty body, although it only cares about new leaders. Fix: make the interface methods `default` no-ops, or split the interface into `ScoreUpdateListener` and `LeaderChangeListener` (Interface Segregation).
- Adding a notifier (email, WebSocket, achievements) means writing a class that implements `LeaderboardListener` and calling `subscribe`. `Leaderboard` doesn't change.
- `getRank` is O(n). Use an order-statistic tree or Redis `ZREVRANK` for O(log n).
- Everything is in memory. Across several servers, Redis sorted sets are the standard answer.
