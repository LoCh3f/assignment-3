# Module 3.2 — ACTORS

Programmazione Concorrente e Distribuita  
Ingegneria e Scienze Informatiche - UNIBO  
a.a 2025/2026  
Prof. Alessandro Ricci  
Version: v1.1.0 (20260420)

> Transcription of slides 1–43. Slide order and headings retained. Repeated footers omitted. Code is reproduced as shown, including apparent source errors; diagrams are described in text.


## 2. ACTORS

- Originally introduced by Carl Hewitt and colleagues at MIT in 70ies
  - AI context
- Developed by Gul Agha, Akinori Yonezawa et al. in 80ies and 90ies as the unification of OOP and concurrency
  - Concurrent Object Oriented Programming
    - [YON-87][AGHA-90]
  - many languages & frameworks developed
    - ACT++, SALSA, Kilim, ABCL family, E, AmbientTalk, ActorFoundry,...
  - recent paper: [ACTORS][Hewitt’s pure perspective]
- Playing a major role in the mainstream nowadays
  - as an alternative model to multi-threaded programming
  - Erlang, Scala/Akka actors, HTML5 Web Workers, DART isolates, etc.

## 3. ACTOR MODEL

- The Actor Model is a mathematical theory that treats “Actors” as the universal primitives of concurrent digital computation
  - see “Actor Model of Computation: Scalable Robust Information Systems” by Carl Hewitt

## 4. ACTOR LIBRARIES AND FRAMEWORKS IN MAINSTREAM LANGUAGES

- Many actor frameworks based on familiar languages (from [KAR-2009]):
  - C/C++ (Act++ [8], Broadway [9], Thal [10]),
  - Smalltalk (Actalk [11]),
  - Python (Stackless Python [12], Parley [13]),
  - Ruby (Stage [14]),
  - .NET (Microsoft’s Asynchronous Agents Library [15], Retlang [16])
  - Java/Scala Actors library [17], Kilim [18], Jetlang [19], ActorFoundry [20], Actor Architecture [21], Actors Guild [22], JavAct [23], AJ [24], and Jsasb [25])
- Recent updates
  - http://en.wikipedia.org/wiki/Actor_model

## 5. ACTORS: CORE IDEA

- Asynchronous message passing among autonomous purely reactive objects called actors
  - everything is an actor
    - with a unique identifier
    - a unique mailbox where messages are enqueued
  - every interaction takes place as async message passing
  - strongly related to Alan Kay’s original OOP idea
    - the key point was message passing
      - http://lists.squeakfoundation.org/pipermail/squeak-dev/1998-October/017019.html
      - http://worrydream.com/EarlyHistoryOfSmalltalk/
- Everything - including traditional control structures, can be modeled as patterns of messages among actors
  - [HEW-77]

## 6. ACTORS AS AUTONOMOUS REACTIVE OBJECTS

- Actor abstraction
  - computational entities encapsulating a state, behaviour and a logical control flow (or thread of control)
    - classic objects in modern OOP do not encapsulate control flow
- Uncoupling physical vs. logical concurrency
  - actors do not necessarily own a physical thread of control (OS threads)
    - you can have a system of N actors (e.g. 100000) running on a machine using M cores/threads (e.g. 8)

## 7. ACTOR BASIC PRIMITIVES

- Only three primitives (actions) to compose an actor behaviour
  - send
    - asynchronously sending a message to a specified actor
    - it is to concurrent programming what procedure invocation is to sequential programming
  - create
    - create an actor with the specified behavior
    - it is to concurrent programming what procedure abstraction is to sequential programming
  - become
    - specify a new behavior (local state) to be used by actor to respond to the next message it processed
    - gives actors a history-sensitive behaviour necessary for shared, mutable data objects
- An actor can only communicate with actors to which it is connected
  - connected means the actor knows their identifiers
  - id can be exchanged in messages..

## 8. ACTOR MODEL

The diagram shows three actors, each containing a logical thread, state, methods and a mailbox. The mailbox feeds the methods, which can update state. The left actor creates the upper actor (solid arrow labeled `create`) and sends a message to the right actor (dashed arrow labeled `msg`).

## 9. KEY ASPECTS OF THE SEMANTICS

- Key aspects of the semantics defining the actor behavior
  - pure reactive behaviour
    - an actor works only when receiving a message
    - no messages => blocked
  - state encapsulation
    - an actor cannot directly access to the inner state of other actors
  - macro-step semantics (run-to-completion)
    - once received a message, the corresponding computation is executed completely before serving another message
  - fairness in message delivering & processing
    - a message sent to an actor is eventually delivered to its destination and processed by the actor
  - location transparency
    - to send a msg to an actor we don’t need to know its location, just its identity

## 10. REMARKS ABOUT MESSAGES

- Send semantics
  - in the basic model messages sent by a send are eventually delivered to the target actor, but no assumption can be done on how long it will take
- No ordering & msg exchange patterns
  - no assumption can be done on the order with which messages are received by the target actor
    - ...even when the two sends are done by the same sender actor, in sequence
  - every kind of ordering (as well as synch and coordinated behavior) must be achieved by means of patterns of message exchanges

## 11. ACTOR MODEL IMPLEMENTATIONS

- Implemented in many recent languages and frameworks
  - Erlang, Scala Actors, Vert.x Verticles, HTML5 Web Worker, Google DART (isolates)...
- However with slightly different features and semantics
  - see [KAR-09]
- Some main important differences
  - explicit vs. implicit message loop
  - pattern-driven receive

## 12. ENCAPSULATED EVENT LOOP & IMPLICIT RECEIVE

- Actor behaviour governed by an message-loop (event-loop)
```text
       loop {
         msg <- waitForMsg()
         handler <- selectHandler(msg)
         execute (handler)
       }
```

- Actor behavior defined by the handlers (body)
  - each handler is a sequence of actions modifying the inner state of the actor and possibly sending messages and creating other actors
- Actor explicit control architecture
  - embedding the loop out of programmers’code

## 13. ENCAPSULATED EVENT LOOP & IMPLICIT RECEIVE

- Macro-step semantics
  - an handler is executed completely before receiving the next message
  - handlers should have a non-blocking behavior
    - the only “blocking” point is managed by the event loop
- Same semantics of event-driven architectures
  - event-driven OS
    - e.g. GUI management
  - modern Web programming
    - e.g. JavaScript with callbacks
      - both client & server (e.g. node.js)

## 14. CONCRETE EXAMPLES: ACTOR FOUNDRY & AKKA

- ActorFoundry
  - Java-based academic-level framework developed by Agha’s group
    - http://osl.cs.uiuc.edu/software/actor-foundry/
    - it include some optimizations and idea developed by other research works, such as Kilim
    - see [KAR-09]
- Akka technology
  - rich-full industrial-oriented actor framework for Java and Scala environments
    - http://akka.io/
    - including many other features (e.g. Erlang-like fault tolerance,...)
  - superseding Scala Actor lib
    - see Philipp Haller invited at AGERE! workshop 2012 [AGERE]
    - http://docs.scala-lang.org/overviews/core/actors-migration-guide.html

## 15. TASTE OF ACTORS IN ACTOR-FOUNDRY


```java
public class PingActor extends Actor {
  ActorName otherPinger;
  @message
  public void start(ActorName other) {
    otherPinger = other;
    send(otherPinger, "ping", self(), Id.stamp()+"called from " + self());
  }
  @message
  public void ping(ActorName caller, String msg) {
    send(stdout, "println", Id.stamp()+"Received ping (" + msg +") from " + caller + "...");
    send(caller, "alive", Id.stamp()+self().toString() + " is alive");
  }
  @message
  public void alive(String reply) {
    send(stdout, "println", Id.stamp()+"Received " + reply + " from pinged actor");
  }
}
                     public class PingBoot extends Actor {

                         @message
                         public void boot() throws RemoteCodeException {
                           ActorName pinger1 = null;
                           ActorName pinger2 = null;

                             pinger1 = create(osl.examples.ping.PingActor.class);
                             pinger2 = create(osl.examples.ping.PingActor.class);

                             send(pinger1, "start", pinger2);
                         }
                     }
```


## 16. TASTE OF AKKA ACTORS IN JAVA - UNTYPED ACTORS


```java
import akka.actor.UntypedActor;
import akka.event.Logging;
import akka.event.LoggingAdapter;

public class MyUntypedActor extends UntypedActor {
  LoggingAdapter log = Logging.getLogger(getContext().system(), this);

    public void onReceive(Object message) throws Exception {
      if (message instanceof String){
        log.info("Received String message: {}", message);
        getSender().tell(“received”);
      } else
        unhandled(message);
    }
}
```


## 17. TASTE OF AKKA ACTORS IN SCALA - TYPED ACTORS


```scala
import akka.actor.Actor
import akka.actor.Props
import akka.event.Logging

class MyActor extends Actor {
  val log = Logging(context.system, this)

    def receive = {
      case "test" => log.info("received test")
      case _      => log.info("received unknown message")
    }
}
```


## 18. ENCAPSULATED EVENT LOOP &

IMPLICIT RECEIVE: REMARKS
- Macro-step semantics - consequences
  - this avoids race conditions and simplifies reasoning about programs
  - ...but it strongly complicates programming
    - “asynchronous spaghetti” problem
    - see [RS-12]

## 19. “ASYNCHRONOUS SPAGHETTI”

- Problem affecting more generally modern event-driven architectures based on callbacks and event loops
  - see module about asynchronous programming
- Application logic broken in a unstructured set of handlers (or callbacks)
  - each reacting to some event
    - e.g. receipt of a message
- example
  - actor program to evaluate the expression sin(x)*cos(y) exploiting multiple actors
    - hp: x and y are known to one initial actor and we have sin actor and cos actor
- Proposed solutions
  - promises, promise pipelines

## 20. SYNCHRONIZATION & MSG ORDERING

- Synchronization in actors is achieved through communication
- Two commonly used communication patterns:
  - Remote Procedure Call (RPC) -like messaging
    - sending a request and waiting the reply before proceeding
  - local synchronization constraints
    - selecting when (=guards) receiving messages
- Language constructs are typically provided to actor programmers to specify such patterns
  - such lang constructs are definable anyway in terms of primitive actor constructs
  - ... but providing them as first-class linguistic objects simplifies programming

## 21. RPC-like MESSAGING

- Can be implemented as a protocol.
  - e.g [ACTORS]:
    - the client actor sends a request;
    - the client then checks incoming messages;
    - if the incoming message corresponds to the reply to its request, the client takes the appropriate action
    - if an incoming message does not correspond to the reply to its request, the message must be handled
      - for example, by being buffered for later processing
    - the client continues to check messages for the reply
- Direct support provided by frameworks
  - call primitive in ActorFoundry

## 22. MESSAGE ORDERING PROBLEM

- Asynchrony => the number of possible orderings in which messages may arrive is exponential in the number of messages that are ‘pending’ at any time
  - i.e., messages that have been sent but have not been received
- A sender may be unaware of the state of the actor receiver of the message => the recipient may not be in a state where it can process the message it is receiving.
  - e.g. a spooler may not have a job when some printer requests one.
- The need for such orderings leads to considerable complexity in concurrent programs
  - often introducing bugs or inefficiencies due to suboptimal implementation strategies

## 23. LOCAL SYNCHRONIZATION CONSTRAINTS

- If pending messages are buffered explicitly inside the body of an actor, the code specifying the functionality (the how or representation) of the actor is mixed with the logic determining the order in which the actor processes the messages (the when)
  - such mixing violates the software principle of separation of concerns.
- Researchers have proposed various constructs to enable programmers to specify the correct orderings in a modular and abstract way
  - specifically, as logical formulae (predicates) over the state of an actor and the type of messages.
- Many actor languages and frameworks provide such constructs
  - local synchronization constraints in ActorFoundry

## 24. LSC IN ACTOR FOUNDRY

- Enabling/disabling condition specified for handlers by means of annotations.

```java
@Disable(messageName = "put")
public Boolean disablePut(Integer x) {
    if (bufferReady) {
        return (tail == bufferSize);
    } else return true; }
```

In this code, the constraint returns true if the put message cannot be processed in the actor’s current state. At runtime, a message is processed if it is not disabled i.e., no constraint returns true for the message. A disabled message is placed in a queue called save queue for later processing.

**Diagram:** Incoming messages enter the Message Queue (m1, m3). The Message Processor picks a message to process using the actor State. Enabled m1 goes to the Message Executor; disabled m2 goes to the Saved Queue.

## 25. AKKA SOLUTION: STASHING

- Using a separate implicit queue
  - stash primitive to store received messages for later processing
  - unstash to bring back stashed msgs in the main queue import akka.actor.Stash
```scala
 class ActorWithProtocol extends Actor with Stash {
   def receive = {
     case "open" =>
       unstashAll()
       context.become({
         case "write" => // do writing...
         case "close" =>
           unstashAll()
           context.unbecome()
         case msg => stash()
       }, discardOld = false) // stack on top instead of replacing
     case msg => stash()
   }
 }
```


## 26. ACTOR IDIOMS

- Recurrent design schema involving multiple interacting actors
  - Future
  - Serializer
  - Fork-Join
  - …
- An overview
  - “Actor Idioms” by Dale Schumacher - AGERE! 2012 - http://dl.acm.org/citation.cfm?id=2414655

## 27. FUTURES

- Generally speaking, future (and promises) refer to objects that acts as a proxy for a result that is initially unknown because the computation of its value is yet incomplete.
  - setting the value of a future is also called resolving, fulfilling, or binding it
  - promise is the mechanism which sets the Future
- In the actor model, a future is represented by an actor, featuring three states:
  - Initially, the future has no value and no customers waiting for the value
  - If Customers arrive to read the value, they are queued until the value is available
  - When the value is available, any waiting Customers are notified, and any subsequent
- The identifier of the future actor is released immediately to a Customer
- Once set, the value of a future never changes

## 28. FUTURE: KEY POINTS

- Enhancing parallelism
- Mechanism used to implement synchronous forms of communication using asynch msg passing maximizing concurrency
  - the future can be passed to other actors - which may send message to it - before it is resolved
- Actor languages providing a direct support to futures/promises
  - E language, AmbientTalk

## 29. MESSAGING PATTERNS

- Messaging Patterns [VER16]
  - Messaging Channels
    - Point-to-Point, Publish-Subscribe, Invalid Message, Dead Letter, Channel adapter, Message Bridge, Message Bus
  - Message Construction
    - Command Message, Document Message, Event Message, Request-Reply, Correlation Identifier, Message Sequence,…
  - Message Routing
    - Content-based Filter, Message Filter, Process Manager, Message Broker,…
  - Message Transformation
    - Envelope Wrapper, Content Enricher, Content Filter,…

## 30. PRO-ACTIVITY PROBLEM

- Actors are purely reactive entity
  - a main question is: how to model pro-active behaviours?
    - that is: behaviours that are oriented to achieve some tasks, by means of some plan of actions
  - how to properly integrate pro-active and re-active behaviour?
    - simple example:
      - computing and printing the first 100 prime numbers, eventually stopping if/when receiving a stop message
- (Partial) solutions
  - splitting the actor into multiple interacting actors
  - message self-sending

## 31. EXPLICIT LOOP / EXPLICIT RECEIVE

- No explicit control architecture (and implicit event loops)
  - receiving loops must be explicitly handled by programmers
  - receive primitive
    - typically provided with some support for a selective receive with guards
  - this approach is the like direct asynchronous message passing discussed previously
- Concrete examples
  - Erlang language

## 32. TASTE OF ACTORS IN ERLANG


```erlang
      account(Balance) ->
          receive
            {deposit, Amount, Whom} ->
               Whom ! {deposit_receipt, Amount},
               account(Balance + Amount);
            {balance, Whom} ->
               Whom ! {balance, Balance},
               account(Balance);
            {withdrawal, Amount, Whom} when Amount > Balance ->
               Whom ! overdraft,
               account(Balance);
            {withdrawal, Amount, Whom} ->
               Whom ! {withdrawal_receipt, Amount},
               account(Balance - Amount)
          end.

        ...
        Account = spawn(fun () -> account(0) end).

        Account ! {withdrawal, 200}.
        receive
          {withdrawal_receipt, Amount} -> ok,
          overdraft -> not_ok
        end.

        Account ! {deposit, 300}.
        receive {deposit_receipt, A} -> A end.
```


## 33. MORE ABOUT ERLANG

- Functional language providing a native support for concurrent programming
  - based on processes and process asynchronous communication through message passing
- Developed in Ericsson since 1987 for building telecom applications
  - along with ADA, it can be considered the most used and robust concurrent programming language adopted by the industry
- BEAM concurrent virtual machine
  - BEAM stands for Bogdan/Björn's Erlang Abstract Machine
  - completely abstract / virtual notion of process
    - not related to OS process or OS threads
  - extremely efficient process management
    - hundred of thousands processes can be created on a single host

## 34. ERLANG AS A FUNCTIONAL LANGUAGE

- An Erlang program describes a series of functions
  - operators as special kind of functions
  - each function uses pattern matching to determine which function to execute
    - variables start with upper-case (like Prolog)
  - no global variables
```erlang
fact(0) -> 1;
fact(N) -> N * fact(N - 1).

fib(1) -> 1;
fib(2) -> 1;
fib(N) -> fib(N-1) + fib(N-2).
```

- Modules are used to package functions
  - example: math.erl source file

```erlang
-module(math).
-export([fact/1]).
-export([fib/1]).

fact(0) -> 1;
fact(N) -> N * fact(N - 1);

fib(1) -> 1;
fib(2) -> 1;
fib(N) -> fib(N-1) + fib(N-2);
```


## 35. ERLANG AS A FUNCTIONAL LANGUAGE

- Calling functions

```erlang
X = math:fact(100).
```

- Compiling and executing programs (..is calling functions..)

```text
    Erlang (BEAM) emulator version 5.6.4 [source] [smp:2] [async-
    threads:0] [kernel-poll:false]

    Eshell V5.6.4 (abort with ^G)
    1> c(math).
    {ok,math}
    2> Res = math:fact(15).
    1307674368000
```


## 36. DATA STRUCTURES

- Tuple and list as primitive structured data structures
  - besides atomic data structures (atoms), such as symbols, constants, numbers and strings
- Tuples
  - record-like ordered structure with a fixed number of elements
    - e.g. Point = { point, 10, 20 }
  - support for pattern matching
    - e.g. {point, X, Y } = Point
      - X is bound to 10 and Y to 20
- Lists
  - to store a variable number of data items
    - e.g. ThingsToBuy = [ { apples, 10 }, { pears, 6 }, { juice, 2 } ]
  - head and tail notation: [ H | T ]
    - e.g. ThingsToBuy = [ {apples, X} | T ]
      - X is bound to 10 and T to [{ pears, 6 }, { juice, 2 } ]

## 37. DEFINING PROCESSES (= ACTORS)

- A process (actor in Erlang) is a computational activity whose computational behavior is given by some specific function
- The spawn primitive to launch a process, getting its PID
  - specifying the function module, function name and parameters Pid = spawn(math, fact,[999]).
- Processes are logical entities
  - the BEAM maps logical processes to physical threads
  - programs can have thousands of processes
  - process creation is very cheap

## 38. EXAMPLE:


```erlang
-module(processes).
-export([max/1]).
%% max(N)
%% Create N processes then destroy them
%% See how much time this takes
max(N) ->
  Max = erlang:system_info(process_limit),
  io:format("Maximum allowed processes:~p~n",[Max]),
  statistics(runtime),
  statistics(wall_clock),
  L = for(1, N, fun() -> spawn(fun() -> wait() end) end),
  {_, Time1} = statistics(runtime),
  {_, Time2} = statistics(wall_clock),
  lists:foreach(fun(Pid) -> Pid ! die end, L),
  U1 = Time1 * 1000 / N,
  U2 = Time2 * 1000 / N,
  io:format("Process spawn time=~p (~p) microseconds~n",[U1, U2]).
wait() ->
  receive
    die -> void
  end.
for(N, N, F) -> [F()];
for(I, N, F) -> [F()|for(I+1, N, F)].
```

**Console output:**

```text
1> processes:max(20000).
Maximum allowed processes:32768
Process spawn time=5.5 (9.4) microseconds
ok
```


## 39. ASYNCHRONOUS MESSAGE PASSING

- Processes (actors) can communicate solely through message passing
  - each process has a mailbox, where msg are enqueued
- Sending messages: ! operator
  - syntax:   Pid ! Message
- Receiving messages: receive construct
```erlang
     – specifying a pattern
     – syntax:
                   receive
                    Pattern1 [when Guard1 ] -> Expression1;
                    Pattern2 [when Guard2 ] -> Expression2;
```

... end
- semantics: blocked until a msg in the message queue is found matching a pattern and the corresponding guard is true

## 40. A SIMPLE EXAMPLE


```erlang
-module(area_server0).
-export([loop/0]).
loop() ->
  receive
    { rectangle, Width, Ht} ->
         io:format("Area of rectangle is ~p~n",[Width*Ht]),
         loop();
    { circle, R } ->
         io:format("Area of rectangle is ~p~n",[3.14159*R*R]),
         loop();
    Other ->
         io:format("I don't know what the area of a ~p is ~n",[Other]),
         loop()
  end.
```

**Console output:**

```text
20> c(area_server0).
{ok,area_server0}
21> Pid = spawn(fun area_server0:loop/0).
<0.79.0>
22> Pid ! {rectangle, 3, 4}.
Area of rectangle is 12
{rectangle,3,4}
23> Pid ! {circle,1}.
Area of rectangle is 3.14159
{circle,1}
24> Pid ! {triangle,1,4}.
I don't know what the area of a triangle is
40
{triangle,1,4
```


## 41. “COUNTER” EXAMPLE IN ERLANG


```erlang
-module(counter).
-export([start/0]).
start() -> loop(0).
loop(Sum) ->
  receive
    {inc} ->
       loop(Sum+1);
    {getValue, Pid} ->
       Pid ! {count_value, Sum},
       loop(Sum)
  end.
```

```erlang
-module(counter_user).
-export([start/2]).
start(Counter,N) -> loop(Counter,0,N).
loop(_,N,N).
loop(Counter,I,N) ->
Counter ! {inc},
loop(Counter,I+1,N).
```

```erlang
1> Pid = spawn(counter,start,[]),
   spawn(counter_user,start,[Pid,100)), spawn(counter_user,start,[Pid,100]).
```

- Note the “everything is a process” philosophy
  - no shared memory, then a counter is a process...

## 42. ACTORS IN THE MAINSTREAM

- Some links
  - Akka technology
  - Enterprise level
    - Book: “Reactive Messaging Patterns with the Actor Model” (V. Vernon) [VER16]

## 43. BIBLIOGRAPHY

- [HEW-77] C. Hewitt. Viewing Control Structures as Pattern of Passing Messages. Journal of Artificial Intelligence, 8(3):323-364, 1977
- [AGH-86] Gul Agha. Actors: A model of concurrent computation in distributed systems. MIT Press, 1986.
- [AGHA-90] Gul Agha, “Concurrent Object Oriented Programming”, Communication of ACM, Sept 1990, Vol 33, No 9
- [YON-87] Yonezawa, Tokoro Editors. “Concurrent Object Oriented Programming”. MIT Press. 1987
- [KAR-09] Rajesh K. Karmani, Amin Shali, Gul Agha, “Actor Frameworks for the JVM Platform: A Comparative Analysis” - PPPJ’09 - 2009
- [ACTORS] Rajesh K. Karmani, Gul Agha: Actors. Encyclopedia of Parallel Computing 2011: 1-11
  - http://www.cs.ucla.edu/~palsberg/course/cs239/papers/karmani-agha.pdf
- [ERLANG] Joe Armstrong. 2010. Erlang. Commun. ACM 53, 9 (September 2010), 68-75. DOI=10.1145/1810891.1810910 http://doi.acm.org/10.1145/1810891.1810910
- [RS-12] A. Ricci and A. Santi. 2012. Programming abstractions for integrating autonomous and reactive behaviors: an agent-oriented approach. In Proceedings of AGERE! '12. ACM, New York, NY, USA, 83-94.
- [AGERE] AGERE! Workshop at SPLASH Conference - 2011, 2012, 2013, 2014, 2015, 2016
  - agere2011.apice.unibo.it, agere2012.apice.unibo.it, http://agents.usask.ca/agere2013/
- [VER16] V. Vernon. Reactive Messaging Patterns with the Actor Model. Addison Wesley
- [Schu12] D. Schumacher. “Actor Idioms” - http://dl.acm.org/citation.cfm?id=2414655
- [Hewitt’s pure perspective] Actor Model of Computation: Scalable Robust Information Systems
