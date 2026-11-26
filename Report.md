# ST2APR Spring Boot Workshop

### Part 1: Create and run your project

**Q 1.7 When you click the green button, what does the IDE do before and
while starting your application?**
The IDE calls Maven for it to download dependiex from (pom.xml file), then it compiles
the java files into bytecode using **javac** the java compiler, then it calls the JRE which 
contains the JVM and other tools for java execution.resources such as `application.properties`. Then it launches a new 
The JVM which contains class loader, JITR and others loads classes and executes the instructions
from the code and eventually starts the app and the tomcat server.

operating-system process, equivalent to `java -cp <target/classes + 
dependency jars> st2apr.workshop.WorkshopApplication`. 
While running, the JVM (which belongs to the JRE, itself included in the JDK)
loads the classes, executes `main`, Spring builds its context, the
embedded server starts, and the process stays alive waiting for requests. 
The compiler `javac` belongs to the JDK, whereas the JRE only runs code
(JVM + standard class libraries).

**Q 1.8 What does `Tomcat started on port 8080 (http) with context path '/'`
mean? Who installed Tomcat?**
It means that the app has a server which listens to incoming requests at port 8080 and the root 
location or url is '/'.
Maven did install it via the code in pom.xml.

**Q 1.10 What is the role of `@SpringBootApplication` and of 
`SpringApplication.run(...)`?**
@SpringBootApplication combines three annotations: 
@SpringBootConfiguration - Give the app default springboot configurations 
@EnableAutoConfiguration - Give the app to be ability to be configured automatically
@ComponentScan - enable the classes to be scanned for @Component annotations like @Service, 
@Controller, @Repository.
SpringApplication.run(WorkshopApplication.class, args) - creates the ApplicationContext 
(container holding all beans), uses "WorkshopApplication" as the primary configuration class, 
applies auto-configuration and component scanning and starts the embedded web server.

**Q 1.11 After each code change you must restart the application. Why?**
A change in a `.java` file must first be recompiled into bytecode, because the JVM executes
bytecode and not source code. Restarting creates a new JVM and a new Spring context with the 
new code.


### Part 2: Your first endpoint

**Q 2.3 Which annotations do you need on the class and on the method? What happens"under the 
hood" when you add them?**
The class needs `@RestController` and the method needs `@GetMapping("/programmers")`. 
`@RestController` is `@Controller` + `@ResponseBody`: it declares a web controller whose 
return values are written directly into the body of the HTTP response 
`@GetMapping` binds the HTTP verb GET and the URL to the method which returns the requested resource.

**Q 2.4 We could have printed these three values in the main method instead. Why is this a bad 
idea? What risks do you see in putting code in the entry point?**
The `main` method runs only once, at startup, and not for each request, so a browser can never 
call it.
Putting logic there also breaks the Single Responsibility Principle, since the entry point should only
bootstrap the application.

**Q 2.7 Your method returns Java objects, yet the browser shows JSON. Who did the conversion, 
and when?**
The conversion is done by Jackson, through Spring's HTTP message converters, at runtime, 
right after my controller method returns and before the response is sent to the client. 
And this is thanks to the "RestController" which includes  "ResponseBody" - prompts serialisation.


### Part 3: Persistence

**Q 3.1 Before configuring anything, restart the application. It fails. What is Spring Boot
trying to do that it could not? What does that tell you about what a starter does?**
Spring Boot detected `spring-boot-starter-data-jpa` on the classpath dependencies, so its
auto-configuration tried to create a `DataSource` (a pool of database connections)  
but it could not because no `spring.datasource.url`.
This shows that a starter is not just a bundle of jars: it is a set of dependencies
plus auto-configuration that activates as soon as they are present.

**Q 3.2 Where does `jakarta.persistence` come from? Which dependency brought it? 
Why `jakarta` and not `javax`?**
The package comes from the `spring-boot-starter-data-jpa`.
It is `jakarta` and not `javax` because Oracle donated Java EE to the Eclipse Foundation
but kept the `javax` trademark, so Jakarta EE 9 renamed the packages from `javax.*` to 
`jakarta.*`.

**Q 3.3 What is the difference between the first Programmer (a POJO) and this one? 
Which table and columns does Hibernate map `lastName` and `favoriteBook` to, and why does it 
work without `@Table` or `@Column(name=...)`?**
The first `Programmer` is a plain Java object that nobody manages, whereas the new one is an 
entity: a class mapped to a table and managed by the JPA persistence context, so Hibernate can 
load it, track its changes and save it.
`lastName` is mapped to the column `last_name` and `favoriteBook` to `favorite_book` of the 
table `programmer`. 
It works without `@Table` or `@Column(name=...)` because of the naming strategy, not because of 
`@Entity` itself: by default Spring Boot converts camelCase names into snake_case, so class 
`Programmer` gives table `programmer`.

**Q 3.4 This interface has no body and no implementation class, yet it offers `findAll()`, 
`findById()`, `save()`, `deleteById()`. Where do these methods come from? Who creates the 
implementation at runtime?**
The methods are declared in `JpaRepository` and in the interfaces it extends (`CrudRepository`), 
which my interface inherits. Since an interface contains no code, 
Spring Data detects at startup the interfaces extending `Repository` and implements the methods.

**Q 3.5 Why do we prefer constructor injection to `@Autowired` on a field?**
Because it reduces tight coupling between layers, removes hiddens operations @Autowired introduces and 
enables testing with mocks.

## Session 2

### Part 4: Full CRUD

**Q 4.1 PUT and PATCH can both "modify" a resource. What is the difference? Which one fits
this operation better?**
PUT replaces the entire representation of the resource: the fields that are omitted become
null or default values, and the operation is idempotent. 
PATCH applies a partial modification and sends only the fields that change; it is not
guaranteed to be idempotent. 
For this operation PUT fits better, because the task says to replace the data of an existing 
programmer, and the client sends the complete representation.

**Q 4.2 Research `@Transactional`. On which methods of the service layer does it make sense, and 
on which does it not? What happens under the hood? Why does it matter most for the update operation?**
`@Transactional` makes the method run in a database transaction: either all its operations 
succeed and are committed, or one fails and everything is rolled back.  
It matters most for the update because Hibernate detects the setter changes on the loaded entity 
(dirty checking) and writes the `UPDATE` at commit, so without a transaction the entity is
detached right after loading and the setters would have no effect on the database; it also 
keeps the read-modify-write sequence consistent.

### Part 5: REST done right

**Q 5.1 Why is this considered an RPC style rather than REST? Rewrite the four routes.**
RPC (Remote Procedure Call) means that the client calls a remote function by name: the 
URL is an action, so `/getProgrammers`, `/addProgrammer`, `/deleteProgrammer/3` and 
`/modifyProgrammer/3` look like a list of methods, and even `POST /deleteProgrammer/3` is 
RPC. In REST the URL identifies a resource (a plural noun, with the identifier in the path) 
and the HTTP verb carries the action, so the same URL is reused with different verbs and there
is no verb in the URL. The four routes become `GET /programmers`, `POST /programmers`, 
`DELETE /programmers/3` and `PUT /programmers/3` (or `PATCH` for a partial change). 
My controller follows these rules with `@RequestMapping("/programmers")` on the class and
`/{id}` on the methods that target one programmer.

**5.2.2 Status codes table**

| Situation | Status code | Body? |
|---|---|---|
| One or several programmers retrieved | 200 | Yes (the resource or the list; an empty list `[]` is still 200) |
| The requested programmer does not exist | 404 | Yes (ProblemDetail) |
| A programmer is created | 201 + `Location` header | Yes (the created resource) |
| A programmer is updated | 200 (204 is also acceptable) | Yes (the updated resource) |
| A programmer is deleted | 204 | No |
| Update or deletion of a programmer that does not exist | 404 | Yes (ProblemDetail) |
| Invalid data sent by the client (e.g. empty last name) | 400 | Yes (ProblemDetail with the field errors) |

### Part 6: Clean error handling

**Q 6.1 What did you gain compared with handling the missing programmer in each controller method?
What should an error response never contain?**
Centralising the error handling in a `@RestControllerAdvice` removes the repeated `if/else` 
blocks from the controller, which now only translates HTTP into a use case, keeps the services 
independent of HTTP (they simply throw `ProgrammerNotFoundException`), guarantees one consistent
format and message for every error (RFC 9457 `ProblemDetail`), and means that a change of error
policy touches a single class. An error response must never contain internal details such as 
stack traces, SQL messages, internal class names or sensitive data: the client gets a readable 
message and the technical details stay in the logs only.