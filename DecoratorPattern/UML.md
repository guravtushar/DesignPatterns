# Decorator Pattern (Coffee) - UML Class Diagram

The diagram is [uml.svg](uml.svg), hand-laid-out so lines don't cross. Open it directly, or open [uml.html](uml.html) in a browser.

![Decorator pattern class diagram](uml.svg)

## How to read it
| Notation | Meaning |
|---|---|
| Hollow diamond | Aggregation: each decorator holds one `Coffee` it wraps, but didn't create it. |
| Open arrow | Association: "uses" or "knows about". |
| Dashed line, hollow triangle | Implements an interface. |
| Nested boxes (bottom) | Runtime view: how the objects wrap each other after `main` runs. |
| Colours | Blue = concrete component, orange = interface, green = decorators. |

## Roles
- **Component** (`Coffee`): the interface everyone shares, so clients only ever see a `Coffee`.
- **Concrete component** (`SimpleCoffee`): the base object at the center. It wraps nothing, so its constructor takes no `Coffee`.
- **Decorators** (`MilkDecorator`, `SugarDecorator`, `WhippedCreamDecorator`): each one **is-a** `Coffee` (implements it) and **has-a** `Coffee` (wraps one). They forward the call to the wrapped coffee and add their own part (`+20`, `+10`, `+30`).

## Possible refinement
The three decorators repeat the same `coffee` field and constructor. Textbook versions move that into an abstract `CoffeeDecorator implements Coffee` class, and each decorator `extends` it.
