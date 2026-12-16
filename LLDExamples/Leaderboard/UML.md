# Leaderboard - UML Class Diagram

The diagram is [uml.svg](uml.svg). Open it directly, or open [uml.html](uml.html) in a browser.

![Leaderboard class diagram](uml.svg)

## How to read it
| Notation | Meaning |
|---|---|
| Filled diamond | Composition: score entries exist only inside their leaderboard. |
| Hollow diamond | Aggregation: the manager holds boards, and a board holds listeners that live on their own. |
| Open arrow | Association: "uses" or "knows about". |
| Dashed line, hollow triangle | Implements an interface. |
| Colours | Blue = classes, orange = interfaces, green = implementations. |

## Layers
- **Registry and factory**: `LeaderboardManager` creates boards and looks them up by id.
- **Core**: `Leaderboard` keeps `scores` (map) and `ranking` (sorted set) in sync under one lock.
- **Domain**: `ScoreEntry`, which is immutable because it lives inside a `TreeSet`.
- **Strategy**: `ScoringStrategy`, implemented by `CumulativeScoring` and `MaxScoring`.
- **Observer**: `LeaderboardListener`, implemented by `ConsoleNotifier` and `PushNotifier`. Adding a notifier is a new class; `Leaderboard` is unchanged.

## Sequence: `submitScore` (the concurrency-critical path)
```mermaid
sequenceDiagram
    participant C as Caller thread
    participant L as Leaderboard
    participant S as ScoringStrategy
    participant O as Listeners

    C->>L: submitScore(playerId, score)
    L->>L: validate (no lock needed)
    rect rgb(255, 240, 220)
    note over L: synchronized(lock)
    L->>L: old = scores.get(playerId)
    L->>S: newScore(old.score, score)
    S-->>L: next
    alt next == old.score
        L-->>C: return (no change, no event)
    end
    L->>L: ranking.remove(old)
    L->>L: entry = new ScoreEntry(playerId, next, ++sequence)
    L->>L: ranking.add(entry), scores.put(playerId, entry)
    L->>L: leaderChanged = (ranking.first() == entry and the leader was someone else)
    end
    note over L: lock released
    L->>O: onScoreUpdated(boardId, entry)
    opt leaderChanged
        L->>O: onNewLeader(boardId, entry)
    end
```
