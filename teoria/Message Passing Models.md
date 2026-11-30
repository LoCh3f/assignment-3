# [module 3.1] Message Passing Models

Programmazione Concorrente e Distribuita  
Ingegneria e Scienze Informatiche - UNIBO  
a.a 2025/2026  
Prof. Alessandro Ricci  
v1.0.1 — 20260414

Source: PCD ISI - UNIBO, Message Passing Models. Original slide numbers are retained. Pseudocode is transcribed as printed, including apparent inconsistencies.


## SUMMARY

*Slide 2*

- Message passing communication model
    - basic primitives
    - synchronous/asynchronous
    - patterns
        - client-server interactions
        - active resource managers (vs monitors)
    - guarded communication
    - peer-to-peer interaction


## MESSAGE PASSING

*Slide 3*

- Basic idea
    - the only way for processes to interact is by exchanging messages
        - send and receive primitives
    - no other abstractions are allowed
        - no shared objects, no monitors, no locks, no semaphores, etc
- Natural model for distributed programming, but more and more considered also for concurrent programming in general in mainstream languages / frameworks / technologies
    - to avoid pitfalls introduced by multi-threaded programming& related synchronization & mutual exclusion mechanism
    - implemented in HTML5 Web Workers, actors frameworks, recent languages (Go, DART,…)


## ORIGIN OF THE MODEL

*Slide 4*

- Asynchronous message passing introduced by Brinch-Hansen in 1970
    - designing Operating Systems for the Danish RC4000 computer
- Bob Balzer in 1971 introduced the notion of communication port, which is at the base of modern async message passing
- Synchronous communication introduced by C.A.R. Hoare in 1978
    - CSP formalism
- In 1973 Carl Hewitt and the following years Gul Agha (Carl’s PhD student) introduce the actor model
    - based on asynchronous message passing
- Until recently, message passing has been explored almost in OS design & implementation
- With the multi-core and many-code, the model is getting a momentum as an alternative model to classic multi-threaded programming


## BASIC COMMUNICATION PRIMITIVES

*Slide 5*

- Channel type
    - chan ch(type id1, ..., type idn)
        - ch is the channel name
        - type and id are the types and the names of the data fields in messages transmitted via the channel
- Communication primitives:
    - send ch(expr1,expr2,...)
        - sending a message composed by expressions expr1, expr2,.... through the channel ch
        - expr are expressions whose type must be the same as those of the corresponding fields in the declaration of ch
    - receive ch(var1,var2,...varn)
        - receiving a message from a channel ch
        - var1,... are variables whose type must be the same as those of the corresponding fields in the declaration of ch


## ATOMICITY

*Slide 6*

- The access to the content of each channel is atomic
    - channels are declared global to processes


## SYNCHRONOUS VS. ASYNCHRONOUS COMMUNICATION

*Slide 7*

- Synchronous communication
    - a send of a msg on a channel is blocked until the message is received on the same channel
    - a receive is blocked until a message is inserted in the channel
    - most primitive model, used in process algebra
- Asynchronous communication
    - channels have a FIFO buffer where messages are enqueue
    - a send of a msg on a channel succeeds as soon as the message is enqueued in the channel
    - a receive is blocked until a message is available in the channel
    - in some models/systems, channels with asynchronous message passing are also called ports


## COMMUNICATION SCHEMES

*Slide 8*

- Simplest: one-to-one communication model
    - a channel can be used only by a couple of processes
    - typical in synchronous communication
        - e.g. Occam language, implemented on Transputers
- Most general: many-to-many
    - the same channel can be used by multiple senders and multiple receivers
        - competition in receiving messages
        - non-determinism
- many-one scheme
    - typically used with ports = each port can have only a single receiver, but multiple senders


## SIMPLE EXAMPLES

*Slide 9*




```text
chan requestA(int value)
chan requestB(int value)
chan response(int value)

P                       Q                        R

r1,r2: integer          r: integer               r: integer
...                     ...                      ...
send requestA(5)        receive requestA(r)      receive requestB(r)
send requestB(6)        send response(r*2)       send response(r+1)
receive response(r1)    ...                      ...
receive response(r2)
write(r1+r2)
...
```




## SIMPLE PRODUCER-CONSUMER

*Slide 10*

- A producer and a consumer interacting by means of a single channel


```text
   channel buf(int)
   PRODUCER                   CONSUMER
   integer x                  integer y

   loop forever:              loop forever:
   p1: x ← produce            q1: receive buf(y)
   p2: send buf(x)            q2: consume(y)
```




## A PIPELINE

*Slide 11*

- A process assembling lines of characters
    - functioning as a filter in pipeline architecture


```text
       chan input(char), output(char[MAXLINE])

       process    CharToLine {
         char line[MAXLINE+1];
         int i = 0;
         while (true) {
           receive input(line[i]);
           while (line[i]!=CR and i<MAXLINE){
             i = i + 1;
             receive input(line[i]);
           }
           line[i] = EOL;
           send output(line)
           i = 0;
         }
       }
```




## CLIENT-SERVER INTERACTION

*Slide 12*

- General client-server architecture using channels


```text
    chan request(int,kind,arg_type);
    chan[NCLIENTS] reply(arg_result);

    process Client[i = 0...N-1] {
      arg_type myargs;
      res_type myres;

        <init args>
        send request(i,opXXX, myargs);
        receive reply[i](myres);

    }
```




## SERVER SIDE: ACTIVE-MONITORS

*Slide 13*

- Server process waiting request op on a request channel and providing a result on a dedicated channel
    - functioning as active monitor
    - typically used for implementing resource allocator processes


```text
    chan request(int,kind,arg_type);
    chan[NCLIENTS] reply(arg_result);

    process Server {
      int clientID; op_kind kind;
      arg_type args; res_type res;

      <init code>
      while (true) {
        receive request(clientID,kind,args);
        if (kind == op1){
          body of op1
        } else ...
        } else if (kind == opN){
          body of opN
        }
        send reply[clientID](results);
      }
```




## PASSIVE AND ACTIVE RESOURCE ALLOCATORS

*Slide 14*




```text
                                    chan request(int cliendID,int type)
                                    chan[N] reply(res_id id)

                                    process ResAllocator {
monitor ResAllocator {                int clientID;
  int avail = MAXUNITS;               int avail = MAXUNITS;
  set units = <initial value>;        queue pending; # initially empty
  cond free;                          set units = <initial value>;
                                      op_kind kind; res_id id;
    procedure res_id acquire(){
      res_id id                       while (true) {
      if (avail == 0)                   receive request(clientID,kind);
         waitC(free);                   if (kind == ACQUIRE){
      else                                if (avail > 0)
         avail = avail - 1;                   avail = avail - 1;
      id = remove(units);                     id = remove(units);
      return id                               send reply[clientID](id);
    }                                     } else insert(pending,clientID);
                                        } else if (kind == RELEASE){
    procedure release(res_id id){         if empty(pending){
      insert(units,id);                      insert(units,id);
      if (emptyC(free))                      avail = avail + 1;
         avail = avail + 1;                } else {
      else                                    remove(pending,clientID);
        signalC(free);                        send reply[clientID](id);
    }                                      }
                                                             process Client[i = 0...N-1] {
}                                       }
                                                               arg_type myargs; res_id id;
                                      }
                                                               ...
                                    }
                                                               send request(i,ACQUIRE);
                                                               receive reply[i](id);
                                                               #...use resource
                                                               send request(i,RELEASE);
            PCD ISI - UNIBO                                  }
                                                 Message Passing Models            14
```




## PASSIVE AND ACTIVE RESOURCE ALLOCATORS

*Slide 15*


| Monitor-Based | Process-Based |
|---|---|
| Permanent variables | Local server variables |
| Procedure identifiers | `request` channel and op kinds |
| Procedure call | `send request(...)`, `receive reply(...)` |
| Monitor entry | `receive request(...)` |
| Procedure return | `send reply(...)` |
| `wait` statement | Save pending requests |
| `signal` statement | Retrieve and process pending reqs |
| Procedure bodies | cases in switch statement on op kind |


## GUARDED COMMUNICATION

*Slide 16*

- Problem: how to receive messages that can arrive on multiple channels at the same time?
- Using guards
    - introduced by Dijkstra in 1974
    - both in the synchronous and asynchronous case
- mechanism used to realize selective receive using a select statements
    - e.g. sockets, Java NIO library,...


## GUARDED COMMUNICATION STATEMENT

*Slide 17*

- Guarded communication statement:


```text
                       B ; C → S
```

    - B is a boolean expression
        - if omitted, the value is true
    - C is a communication statement (typically receive)
    - S is a statement block or list
- Together B and C comprise what is called the guard
    - A guard succeeds if B is true and executing C would not cause a delay
    - A guard fails if B is false
    - A guard blocks if C cannot yet be executed


## SELECTION + GUARDED COMMUNICATION

*Slide 18*

- With if statements:


```text
                       if B1;C1 → S1;
                       [] B2;C2 → S2;
                       [] B3;C3 → S3;
                       fi
```

    - Semantics
        - first: evaluate the boolean expressions in the guards
    - if all fails, then the if terminates with no effect
    - if at least one succeeds, choose one of them non- deterministically
    - if all guards block, then wait until one guard succeeds
        - second: execute the C statement for the chosen guard
        - third: execute the S block


## EXAMPLE

*Slide 19*

- Guarded command example:


```text
    if nReqs < max; receive computeSum(a,b,i)
       → nReqs+=1; send result[i](a+b)
    [] nReqs < max; receive computeMul(a,b,i)
       → nReqs+=1; send result[i](a*b)
    fi
```




## LOOP + GUARDED COMMUNICATION

*Slide 20*

- With loop statements (represented by do statement):


```text
                       do B1;C1 → S1;
                       [] B2;C2 → S2;
                       [] B3;C2 → S3;
                       od
   – in this case the selection process is repeated until all
     guards fail
       process Copy(chan in(char), chan out(char)) {
         char buffer[10];
         int front = 0, rear = 0, count = 0;
         do count < 10; receive in(buffer[rear])
            → count++; rear = (rear+1)%10;
         [] count > 0; send out(buffer[front])
            → count--; front = (front+1)%10;
         od
       }
```




## PRODUCERS / CONSUMERS

*Slide 21*

        - Wrapping the bounded-buffer with a resource allocator process


```text
process BoundedBufferManager {                          process Producer(chan myChan){
  int nItems = 0;                                         boolean ack;
  int maxElems = ...;
  Queue<ItemType> queue = ...;                              loop {
  ItemType item;                                              ItemType el = produce();
  boolean ack = true;                                         send put(el,myChan);
  chan replyChan;                                             receive myChan(ack);
                                                            }
    do nitems < maxElems; receive put(item,replyChan)   }
       → queue.add(item);
          nItems++;                                     process Consumer(chan myChan){
          send replyChan(ack);
    [] nItems > 0; receive get(replyChan)                   loop {
        → ItemType el = queue.remove();                       ItemType el;
         nItems--;                                            send get(myChan);
         send replyChan(el);                                  receive myChan(el);
    od                                                        consume(el);
}                                                           }
                                                        }
```




## PEER-TO-PEER INTERACTION

*Slide 22*

- Decentralization of the responsibilities among the interacting parts (peers)
    - coordination by means of proper message-based interaction protocols among the peers
- An example
    - “The exchanging values problem”
        - N processes, each one with a local integer value v
        - the goal for every process is to learn the smallest and the largest of the n local values
    - three different solution types
        - centralized
        - symmetric
        - ring


## CENTRALIZED SOLUTION

*Slide 23*

- One coordinator process receiving values from any other process and establishing the minimum and maximum


```text
chan values(int), results[n](int smallest, int largest);

process P[0] { #coordinator
  int v = ....;
  int new, smallest = v, largest = v; # initial state
  for i in [ 1... n-1] {
    receive values(new);                         - small number of msgs
    if (new < smallest)
      smallest = new;                            - bottleneck with coordinator
    if (new > largest)                             process
       largest = new;                            - coordinator’s receive delayed
  }
  # send the result to the other processes
  for i in [1...n-1]{
    send results[i](smallest,largest);
  }
}

process P[i]{
  int v = ..., smallest, largest;
  send values(v);
  receive results[i](smallest, largest);
}
```




**Diagram (text description):** Star topology: one central coordinator connected to four peripheral processes.


## SYMMETRIC SOLUTION

*Slide 24*

- Each process executes the same algorithm
    - first it sends its value to all the others
    - each process in parallel computes the min max


```text
    chan values[n](int);

    process P[i = 0 to n - 1] {
      int v = ....;
      int new, smallest = v, largest = v; # initial state
      # send my values to other processes
      for j in [0...n-1], j != i {
        send values[j](v);
      # gather values and save the smallest and largest
      for k in [1...n-1]{
        receive values[i](new);
        if (new < smallest)
          smallest = new;                  - large number of msgs N*(N-1)
        if (new > largest)                 - maximizing distribution
          largest = new;                     concurrency
      }
    }
```




**Diagram (text description):** Fully connected topology: five processes, each connected to every other process.


## RING SOLUTION

*Slide 25*

- Organizing processes into a logical ring
    - each process P[i] receives msg from its predecessor and sends messages to its successor
    - 2 stages: determining the global min and max, spreading min and max


```text
    chan values(int), results[n](int smallest, int largest);

    process P[0] { #coordinator
      int v = ....;
      int new, smallest = v, largest = v; # initial state
      send values[1](smallest,largest);
      receive values[0](smallest,largest);
      send values[1](smallest,largest);
    }

    process P[i = 1 to n - 1]{
      int v = ..., smallest, largest;
      receive values[i](smallest, largest);
                                                 - small number of msgs
      if (v < smallest)
        smallest = v;                            - limited concurrency
      if (v > largest)
        largest = v;
      send values[(i+1)%n](smallest,largest);
      receive values[i](smallest, largest);
      send values[(i+1)%n](smallest,largest);
```




**Diagram (text description):** Ring topology: five processes connected in a cycle.


## DINING PHILOSOPHERS

*Slide 26*

- Dining philosopher problems in a distributed environment
    - each philosopher is running on a different network node
    - forks (resources) can be distributed as well
- General problem
    - resolving conflicts between processes in distributed systems


## CENTRALIZED SOLUTION

*Slide 27*

- Using a Waiter process acting as resource (forks) allocator
    - responsible for deadlock avoidance and fairness


**Diagram (text description):** Star topology: a central waiter (W) connected to five philosophers (Ph).


## CENTRALIZED SOLUTION

*Slide 28*




```text
chan getForks(int,int,chan);
chan releaseForks(int,int,chan);
                                                             process Philo[i:0..N-1,chan reply]{
process Waiter[i:0..N-1] {
                                                               int first = i;
  List<Request> pending = ...;
                                                               int second = (i+1)%N;
  boolean availForks[0..N-1] = {false,...};
                                                                     loop {
    do receive getForks(fork1,fork2, ReplyChanID)
                                                                       think();
       → if availForks[fork1] && availForks[fork2]
                                                                       send getForks(first,second,reply)
           availForks[fork1] = false;
                                                                       receive reply(first,second)
           availForks[fork2] = false;
                                                                       eat();
           send ReplyChanID(fork1,fork2)
                                                                       send releaseForks(fork1,fork2)
         else
                                                                 }
           pending.add(new Request(Reply,fork,fork2));
                                                             }
    [] receive releaseForks(fork1,fork2)
       →
         availForks[fork1] = true;
         availForks[fork2] = true;
         foreach Request r in pending
           if (availForks[r.fork1] && availForks[r.fork2])
            pending.remove(r);
            availForks[r.fork1] = true;
            availForks[r.fork2] = true;
            send req.ReplyChanID(req.fork1,req.fork2)
    od
}
```




## DISTRIBUTED SOLUTION

*Slide 29*

- Introducing a waiter managing each fork
    - a resource allocator for each fork
- Adopting a proper coordination protocol between philosophers and waiters to avoid deadlock
    - resource hierarchy strategy


**Diagram (text description):** Ring topology: five philosophers (Ph) alternating with five waiters (W), each waiter managing a fork between adjacent philosophers.


## DISTRIBUTED SOLUTION

*Slide 30*




```text
                                    process Philosopher[i:0..N-1] {
                                      int first = i; second = (i+1)%N;

                                            if (second < first){
chan getFork[0..N-1];                         first = second;
chan getForkReply[0..N-1];                    second = i;
chan releaseFork[0..N-1];                   }
chan releaseForkReply[0..N-1];
                                            loop {
                                              think();

process Waiter[i:0..N-1] {                    send getFork[first]()
    loop {                                    receive getForkReply[first]()
      receive getFork[i]();                   send getFork[second]()
      send getForkReply[i]();                 receive getForkReply[second]()
      receive releaseFork[i]();
      send releaseForkReply[i]();             eat();
  }
}                                             send releaseFork[first]()
                                              receive releaseForkReply[first]()
                                              send releaseFork[second]()
                                              receive releaseForkReply[second]()
                                        }
                                    }
```




## SYNCHRONOUS MESSAGE PASSING

*Slide 31*

- Synchronous semantics
    - send blocked until the message has been received on the channel
        - no need of buffers


```text
    SENDER                           RECEIVER
    ...                              ...
    p(i): send ch(msg)               q(j): receive ch(msg)
    ...                              ...
```

    - communication is atomic (inter)-action
        - the data transfer on a channel ch takes place only when control pointer of the sender is on the send instruction on ch and the control pointer of the receiver is on the receive instruction on ch


## SYNCHRONOUS MESSAGE PASSING

*Slide 32*

- Abstract syntax frequently used
    - for send ch(msg): ch ! msg
    - for receive ch(msg): ch ? msg


## PRODUCER-CONSUMER EXAMPLE

*Slide 33*




```text
     chan ch(int)
     PRODUCER                      CONSUMER
     x: integer                    y: integer

     loop forever:                 loop forever:
     p1: x ← produce               q1: receive ch(y)
     p2: send ch(x)                q2: consume(y)
```

- With the synchronous semantics the data transfer takes place only when:
    - control pointer for P = p2
    - control pointer for Q = q1


## SYNC COMMUNICATION: GO LANGUAGE

*Slide 34*

- Statically-typed language initially developed at Google in 2007 by Robert Griesemer, Rob Pike, and Ken Thompson, also commonly referred to as "golang"
    - syntax loosely derived from that of C, adding garbage collection, type safety, some dynamic-typing capabilities, additional built-in types such as variable-length arrays and key-value maps, and a large standard library
    - nowadays quite widespread as a “system”, very fast language
- Built-in concurrency primitives: light-weight processes (goroutines), channels, and the select statement.
    - concurrency originates in Hoare's Communicating Sequential Processes (CSP),
    - "Do not communicate by sharing memory; instead, share memory by communicating"
    - ...but when needed it includes also support for mutex & classic sync mechanisms
- http://golang.org/doc/effective_go.html#sharing


## RENDEZ-VOUS

*Slide 35*

- Extended synchronization
    - with the sender waiting not only that the receiver would receive the request, but also the reply of a result
    - The name rendez-vous invokes the image of two people who chose a place to meet
        - the first one to arrive must wait for the arrival of the second
- Two roles
    - calling processes
        - process calling an entry on an accepting process
        - needs to know the identity of the accepting process and the name of the entry
        - call primitive
    - accepting process
        - process accepting requests on specific entries and sending results with a reply
        - need not to know the identity of the calling process


## CALL AND ACCEPT

*Slide 36*




```text
CLIENT                                   SERVER

integer parm, result                     integer p, r

   loop forever                             loop forever
p1: param ← ...                          q1: accept service(p,r)
p2: call server.service(parms,result)    q2: <do the service with p>
p3: use(result)                          qX: ...
                                         qN:    r ← <result>
```




## RENDEZ-VOUS IN ADA

*Slide 37*

- Direct support by means of entry call
    - basic communication mechanism among tasks
- Accept statement
    - entries declared in the task public interface
    - entries implemented in the task body by means of accept statement


```text
    Calling Task                   Called Task

                                     task T;
                                       entry E(formals);
                                       :        -- declaration
                                     begin
      :                                :
      T.E(actuals) -- calls the        accept E(formals);
                      rendezvous          : -- body of rendezvous
                                       end accept;
                                       :
                                     end;
```




## EXAMPLE

*Slide 38*




```text
with Ada.Text_IO;
use Ada.Text_IO;

procedure HotDog is

   task Gourmet is
      entry Make_A_Hot_Dog;
   end Gourmet;
                                                          -- Result of execution
   task body Gourmet is
   begin
                                                          I am ready to make a hot dog for you
      Put_Line("I am ready to make a hot dog for you");
                                                          Put hot dog in bun and add mustard
      for Index in 1..4 loop
                                                          Eat the resulting hot dog
         accept Make_A_Hot_Dog do
            delay 0.8;
                                                          Put hot dog in bun and add mustard
            Put("Put hot dog in bun ");
                                                          Eat the resulting hot dog
            Put_Line("and add mustard");
         end Make_A_Hot_Dog;
                                                          Put hot dog in bun and add mustard
      end loop;
                                                          Eat the resulting hot dog
      Put_Line("I am out of hot dogs");
   end Gourmet;
                                                          Put hot dog in bun and add mustard
                                                          I am out of hot dogs
begin
                                                          Eat the resulting hot dog
   for Index in 1..4 loop
      Gourmet.Make_A_Hot_Dog;
                                                          I am not hungry any longer
      delay 0.1;
      Put_Line("Eat the resulting hot dog");
      New_Line;
   end loop;
   Put_Line("I am not hungry any longer");
end HotDog;
```




## BIBLIOGRAPHY

*Slide 39*

- [BEN-ARI] “Principle of Concurrent and Distributed Programming”, Ben-Ari, Addison-Wesley
- [AND] “Foundation of Multithreaded, Parallel and Distributed Programming”, Gregory R. Andrews, Addison Wesley
- Dijkstra, Edsger W. "EWD472: Guarded commands, non-determinacy and formal. derivation of programs."
