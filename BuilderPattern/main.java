/*
The Builder Pattern is used when:
An object has many fields (some required, some optional), and you want to create it step by step
in a readable way, instead of calling one huge constructor.

The problem it solves (telescoping constructors):
    new User("Tushar", 27, null, null, "Bangalore");   // which value is which? what is null here?

With a Builder:
    new User.Builder()
        .name("Tushar")
        .age(27)
        .city("Bangalore")
        .build();                                       // every value is labelled, optional ones skipped

How it works:

        new User.Builder()
               │
               ▼
     ┌───────────────────┐   .name()  .age()  .city() ...
     │      Builder      │ ◀──────────────────────────────┐
     │  (collects values)│   each setter returns "this"   │
     └─────────┬─────────┘ ───────────────────────────────┘
               │
               │ .build()  →  new User(this)
               ▼
     ┌───────────────────┐
     │       User        │   final object, created in one go
     └───────────────────┘

Real-world example
Think about ordering a burger.
You don't get all options at once. You add things one at a time, then say "done":

        Order ─▶ add bun ─▶ add patty ─▶ add cheese ─▶ skip onions ─▶ "build" ─▶ Burger

3 Important concepts:
1. Product
    The complex object being built i.e class User.
    Its constructor is private, so the only way to create it is through the Builder.

2. Builder
    A static nested class i.e User.Builder.
    It holds the same fields as User, has one setter-style method per field,
    and each method returns "this" so the calls can be chained.

3. build()
    The final step. It calls new User(this): "this" is the Builder,
    and the User constructor copies the Builder's values into the new object.
*/

package BuilderPattern;

class User{
    private String name;
    private int age;
    private String email;
    private String phone;
    private String city;
    
    private User(Builder builder){
        this.name = builder.name;
        this.age = builder.age;
        this.email = builder.email;
        this.phone = builder.phone;
        this.city = builder.city;
    }

    public static class Builder{
        private String name;
        private int age;
        private String email;
        private String phone;
        private String city;

        public Builder name(String name){
            this.name = name;
            return this;
        }
        public Builder age(int age){
            this.age = age;
            return this;
        }
        public Builder email(String email){
            this.email = email;
            return this;
        }
        public Builder phone(String phone){
            this.phone = phone;
            return this;
        }
        public Builder city(String city){
            this.city = city;
            return this;
        }
        
        public User build(){
            return new User(this);
        }
    }
}

public class main {
    public static void main(String[] args){
        User user = new User.Builder()
                    .name("Tushar")
                    .age(27)
                    .email("tushar@gmail.com")
                    .city("Bangalore")
                    .build();
    }
}
