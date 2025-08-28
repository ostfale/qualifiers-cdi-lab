# Mastering @Qualifier in Quarkus CDI

-> https://www.the-main-thread.com/p/quarkus-cdi-qualifier-multiple-implementations <br>
-> https://github.com/myfear/ejq_substack_articles/tree/main/qualifiers-lab

-> https://quarkus.io/guides/cdi <br>
-> https://jakarta.ee/specifications/cdi/4.0/ <br>
-> https://quarkus.io/guides/getting-started-testing

If you inject the interface directly, CDI has no idea which one to choose, and that’s where things get messy. You don’t want runtime guesswork or fragile 
string-based lookups that break during refactoring. What you need is a clean, type-safe mechanism to say: this injection point gets email, that one gets SMS.
That’s exactly what qualifiers give you. They’re CDI’s way of putting you in control of bean selection without sacrificing clarity or safety. In this tutorial, 
you’ll build a simple notification system with two implementations, email and SMS, and see how qualifiers let you choose your fighter at injection time. Along the way, 
you’ll pick up patterns that scale far beyond messaging, into areas like cloud integrations, test doubles, and modular service architectures.

Show in Swagger UI : http://localhost:8080/q/swagger-ui/#/Notification%20Resource/post_notify_sms

## Production notes, pitfalls, and variations

### Ambiguous injection

When you inject an interface that has multiple available implementations, CDI cannot decide which one to use. If you try to inject NotificationService 
directly without a qualifier in our example, the build will fail because both the email and SMS beans match. This might feel restrictive at first, 
but it is a feature, not a limitation. By failing early, Quarkus ensures that you do not end up with unintended wiring at runtime. It forces you to
be explicit about which implementation you actually want, and that saves you from subtle bugs later on when more beans are added to the system.

### @Default and @Any

Every CDI bean implicitly carries the @Any qualifier, which allows you to discover and inject collections of beans when needed. 
If you want one particular bean to be injected in situations where no qualifier is used, you can annotate it with @Default. This is useful when 
there is a “natural” implementation that most code should rely on, and the other beans are special cases. However, relying too much on defaults 
can make your wiring less explicit. It becomes easier to accidentally inject the wrong implementation simply because it happened to be marked as the default. 
For long-term maintainability, it is usually better to stay explicit about qualifiers even when a default exists.


### Qualifier members

Qualifiers are not limited to just being markers. They can also carry values, which gives you a more fine-grained way of selecting beans. 
A common example is something like @Channel("alerts") in reactive messaging, where the qualifier holds a channel name. These values must 
be compile-time constants to remain compatible with CDI Lite and Quarkus’s build-time optimizations. This restriction ensures that dependency 
resolution happens early and avoids reflective lookups at runtime. Using members in qualifiers is powerful but should be used with care to avoid 
overcomplicating your injection points.


### Producers

Another important feature in CDI is the ability to define producer methods or fields, which create and expose beans programmatically. 
Producers can also be qualified, which allows you to generate multiple variations of the same type with different configurations. 
For example, you might expose a qualified NotificationService that is backed by a test double for use in your test environment, or a 
qualified EntityManager with different persistence units. By combining producers with qualifiers, you can avoid heavy factory logic scattered 
throughout your code and let CDI take care of wiring different flavors of beans.

### Alternatives

Sometimes you need to swap implementations at the deployment level, without changing every injection point. That is where @Alternative comes in. 
You can mark a bean as an alternative and then activate it through configuration or your build profile. This is useful for replacing production 
code with mock implementations in tests, or swapping out a cloud provider integration depending on the environment. The key distinction is that 
qualifiers are about call-site decisions—where you want to be explicit at each injection point—while alternatives are about deployment decisions—where 
you want to control the wiring centrally. Both serve different purposes and are complementary.

### Avoid stringly-typed names

It is possible to disambiguate beans with @Named("email") and then inject by name. While this works, it comes with a major drawback: it is not refactor-safe. 
Renaming the bean string in one place but forgetting to update it in another will only fail at runtime. Custom qualifiers avoid this problem because they 
are types, not strings, and the compiler enforces consistency across your codebase. For this reason, qualifiers should be the preferred approach in production 
systems where maintainability and safety matter.

## Further reading

### Runtime Selection

Sometimes you need to make the choice of implementation at runtime rather than at compile time. For example, a user might select their preferred 
notification channel in a request header, or different tenants in a SaaS application might have different requirements. In these cases, 
you can inject multiple beans using Instance<NotificationService> with qualifiers and then programmatically select the right one based on context. 
Another option is to inject both concrete beans directly and branch in your code. While this works, it should be kept to a minimum. 
The real strength of qualifiers is in compile-time wiring, which ensures clarity and safety. Runtime branching should only be used where it is unavoidable.

### Extending to more channels

Adding new communication channels is straightforward with qualifiers. If you need to support push notifications, chat applications like Microsoft Teams, 
or any other channel, you simply define a new qualifier—such as @PushQualifier or @TeamsQualifier—and tag the corresponding bean implementation. 
This approach scales much better than using a central enum with switch statements because it keeps modules independent and decoupled. Each new channel 
is self-contained, and CDI resolves the wiring without requiring modifications to existing code. The result is a system that evolves more cleanly as 
new requirements emerge.

### Testing different beans

Testing becomes simpler with qualifiers because you can target each implementation explicitly. You can write integration tests that verify the behavior of each endpoint 
and the underlying bean it uses, ensuring correctness in isolation. For more advanced testing scenarios, CDI allows you to override beans within the test scope. 
You can mark mock implementations with @Alternative and activate them during tests. This makes it possible to simulate external systems, such as an email provider or SMS gateway, 
without depending on real services. By leveraging qualifiers and alternatives together, you can create a clean testing strategy that validates both production wiring and isolated 
component behavior.
