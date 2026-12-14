# Factory Pattern (Notification) - UML Class Diagram

The diagram is [uml.svg](uml.svg), hand-laid-out so lines don't cross. Open it directly, or open [uml.html](uml.html) in a browser.

![Factory pattern class diagram](uml.svg)

## How to read it
| Notation | Meaning |
|---|---|
| Open arrow | Association: "uses" or "calls". |
| Dashed open arrow `«create»` | Dependency: the factory instantiates that class (`new ...`). |
| Dashed line, hollow triangle | Implements an interface. |
| Underlined method | Static method (`NotificationFactory.createNotification` is called on the class, not an object). |
| Sequence view (bottom) | The order of calls for the first line of `main`. |
| Colours | Blue = client and factory, orange = interface (product), green = concrete products. |

## Roles
- **Product** (`Notification`): the interface the client works with.
- **Concrete products** (`EmailNotification`, `SMSNotification`, `PushNotification`): the real implementations. Only the factory creates them.
- **Factory** (`NotificationFactory`): maps a type string (`"EMAIL"`, `"SMS"`, `"PUSH"`) to the right class. An unknown type throws `IllegalArgumentException`.
- **Client** (`main`): asks the factory for a `Notification` and calls `send()`. It never names a concrete class.

## Why it helps
Adding `WhatsAppNotification` means one new class and one new branch in the factory. The client code doesn't change.

## Possible refinement
This is the **Simple Factory** (one static method with `if` checks). The `if` chain grows with every new type. Common next steps are a `Map<String, Supplier<Notification>>` registry, or the full **Factory Method** pattern, where each creator subclass decides which product to build.
