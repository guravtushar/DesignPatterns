# Leaderboard – Requirements

This is the "clarify requirements" step of an interview. State the scope and your assumptions out loud before you draw any classes.

## 1. Questions to ask, and the answers assumed here
| Question | Assumed answer |
|---|---|
| One leaderboard or many? | **Many** (one per game or contest), each independent. |
| Is a submitted score **added** or **best-of**? | Both are supported. Each leaderboard picks one through `ScoringStrategy`. |
| What do clients read? | Top K, a player's rank, a player's score. |
| How are ties ranked? | Whoever **reached the score first** ranks higher, so ranks are unique (1, 2, 3, not 1, 1, 3). |
| Read-heavy or write-heavy? | Read-heavy. Many people view the board, fewer submit. |
| Do other systems need to react to changes? | Yes: live UI and "you're #1" notifications. |
| Time windows (daily or weekly), persistence, many servers? | **Out of scope.** See section 6. |

## 2. Functional requirements
| # | Requirement | Implemented by | Why this way |
|---|---|---|---|
| F1 | Create several independent leaderboards by id. | `LeaderboardManager.createLeaderboard` | A registry plus a simple factory. Duplicate ids are rejected atomically with `putIfAbsent`. |
| F2 | Submit a score for a player. A new player is added automatically. | `Leaderboard.submitScore` | One entry point for both "join" and "update". |
| F3 | Choose how scores combine: **cumulative** (sum) or **max** (best attempt). | `ScoringStrategy`, `CumulativeScoring`, `MaxScoring` | Strategy pattern. A new rule (for example "last score wins") is a new class, with no change to `Leaderboard`. |
| F4 | Get the **top K** players in order. If K is larger than the number of players, return everyone. | `Leaderboard.getTopK` | Walks the sorted set and stops after K. Returns a copy, so callers can't modify the board. |
| F5 | Get a player's **rank** (1-based). | `Leaderboard.getRank` | `headSet(entry).size() + 1` gives the number of players ahead, plus 1. |
| F6 | Get a player's **score**. | `Leaderboard.getScore` | O(1) lookup in the map. |
| F7 | **Remove** a player (ban or cheating). | `Leaderboard.removePlayer` | Removes from both structures under the lock. |
| F8 | **Reset** a board (new season). | `Leaderboard.reset` | Clears both structures under the lock. |
| F9 | **Notify** subscribers when a score changes and when a new player takes #1. | `LeaderboardListener`, `ConsoleNotifier`, `PushNotifier` | Observer pattern. The board doesn't know who is listening. |
| F10 | Under `MaxScoring`, a lower score changes nothing and fires no event. | `submitScore` early return | Avoids needless re-sorting and spam notifications. |

## 3. Validation and edge cases
| Case | Behaviour |
|---|---|
| Rank or score asked for an unknown player | `LeaderboardException` |
| Negative score, or a null or blank player id | `LeaderboardException` |
| `k <= 0` | `LeaderboardException` |
| `k` larger than the number of players | Returns every player |
| Two players with the same score | Whoever reached it first ranks higher. A tie only exists until someone moves |
| Cumulative submit of `0` for an existing player | No change, no event |
| Creating a board whose id already exists | `LeaderboardException` |

## 4. Non-functional requirements
| # | Requirement | How |
|---|---|---|
| N1 | **Thread-safe** under concurrent submits and reads. | A `synchronized` block on a private lock around every access to the map and the set. |
| N2 | **No lost updates** (two `+10`s must give `+20`). | Read, compute and write happen inside one lock. Verified in `Main`, scenario 4. |
| N3 | Readers **never see a half-done update**. | The map and the set change together inside one lock. Verified in `Main`, scenario 5. |
| N4 | Traffic on one board doesn't slow another. | One lock per `Leaderboard`, not one global lock. |
| N5 | Slow listeners don't block the board. | Listeners are called **after** the lock is released. |
| N6 | Fast top-K. | A `TreeSet` keeps players sorted, so top-K is O(k) and an update is O(log n). |

## 5. Concurrency issues considered
| Problem | What goes wrong without care | Fix used |
|---|---|---|
| **Lost update** | Threads A and B both read 50, both write 60, so one `+10` is gone. | Read-modify-write inside one `synchronized` block. |
| **Map and set out of sync** | An update is three steps (remove from the set, add to the set, put in the map). A reader between steps sees the player missing, or sees them twice. | All three steps run under the same lock that readers take. |
| **TreeSet is not thread-safe** | Concurrent writes can corrupt its red-black tree. | Only accessed under the lock. |
| **"Just use ConcurrentHashMap and ConcurrentSkipListSet"** | Each is safe on its own, but the compound operation across both still isn't atomic. | One lock covering both. Say this out loud in an interview. |
| **Mutating an entry inside the TreeSet** | The set's ordering breaks without any error. `remove` can no longer find the entry. | `ScoreEntry` is immutable: remove the old one, insert a new one. |
| **Calling listeners while holding the lock** | A slow listener blocks every writer and reader, and a listener calling back into the board risks a deadlock. | Capture the event inside the lock, notify after releasing it. |
| **Subscribing while events are being sent** | `ConcurrentModificationException` when iterating a plain `ArrayList`. | `CopyOnWriteArrayList`: subscribing is rare and iteration is frequent. |
| **Locking on `this`** | Outside code could `synchronized(board)` and block the board. | A private `lock` object. |
| **Two threads creating the same board** | Both succeed, and one board silently replaces the other. | `ConcurrentHashMap.putIfAbsent`. |

## 6. Out of scope (and how it would be added)
| Not implemented | Natural extension |
|---|---|
| Rank in O(log n) | An order-statistic tree (augmented BST) or a Redis sorted set (`ZREVRANK`). |
| Daily or weekly boards | One `Leaderboard` per window (for example the id `quiz-2026-W51`), created by a scheduler. |
| Shared ranks for ties (1, 1, 3) | Rank = number of players with a strictly higher score, plus 1. |
| Players near me (ranks around mine) | `ranking.headSet` and `tailSet` around the player's entry. |
| Persistence and several servers | Redis `ZADD`, `ZREVRANGE` and `ZREVRANK` as the shared store, sharded by board id. |
| Very high write rate | Buffer updates in a queue with a single writer thread, or batch the updates. |
| Player profile (name, avatar) | A `Player` class or a user service. Only the id is needed for ranking. |
