# Builder Pattern (User) - UML Class Diagram

The diagram is [uml.svg](uml.svg), hand-laid-out so lines don't cross. Open it directly, or open [uml.html](uml.html) in a browser.

![Builder pattern class diagram](uml.svg)

## How to read it
| Notation | Meaning |
|---|---|
| Open arrow | Association: "uses", "calls" or "returns". |
| Dashed open arrow `«create»` | Dependency: `build()` instantiates `User` (`new User(this)`). |
| Line with ⊕ | Nested class: the ⊕ sits on the outer class (`Builder` lives inside `User`). |
| Loop under `User.Builder` | Each setter returns `this`, which is what makes chaining work. |
| Underlined box title | An object at runtime, not a class (`b : User.Builder`, `user : User`). |
| Colours | Blue = client and product, green = builder. |

## Roles
- **Product** (`User`): the object being built. Its constructor is private (`-User(builder)`), so code outside can't call `new User(...)`.
- **Builder** (`User.Builder`): a static nested class with the same fields as `User`. Each setter stores one value and returns `this`. `build()` is the final step.
- **Client** (`main`): creates a builder, chains the setters it needs, calls `build()` and gets back a finished `User`.

## Runtime view
The bottom half shows what `main` actually builds. `.phone()` is never called, so `phone` stays `null`. That's how the Builder handles optional fields without a constructor overload for every combination.

## Possible refinements
- Validate required fields in `build()` (e.g. throw if `name` is null) so an incomplete `User` can never exist.
- Make `User`'s fields `final` and add getters, so the built object is immutable and readable.
