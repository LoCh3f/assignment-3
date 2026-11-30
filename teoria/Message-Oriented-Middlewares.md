# [Lab Notes] Message-Oriented Middleware (MOM)

Programmazione Concorrente e Distribuita  
Ingegneria e Scienze Informatiche - UNIBO  
a.a. 2025/2026  
Prof. Alessandro Ricci  
Version: v1.0.2 — 20260516

> Conversion note: Original slide order and bullet hierarchy are retained. Diagram descriptions and image-based tables are transcribed in place. Repeated slide footers are omitted.

## REFERENCES
<!-- Original page 2 -->

- Message-Oriented Middleware. Edward Curry. National University of Ireland, Galway, Ireland. Chapter 1 of “Middleware for Communications”. Wiley

## INTRODUCTION
<!-- Original page 3 -->

- Need of messaging services enabling the flexible communication among different applications
    - with some QoS related to reliability, security, performance

=> Message-Oriented Middlewares (MOM)

    - any middleware infrastructure that provides messaging capabilities
    - one of the cornerstone foundations of modern distributed enterprise systems
- A client of a MOM system can send messages to / receive messages from other clients of the messaging system
    - both centralised and distributed implementations

## MOM ARCHITECTURE AT A GLANCE
<!-- Original page 4 -->


**Figure / table content (from original slide):**

Sending host (application, messaging interface, local buffer, OS) connects over a local network to a communication server (routing program, buffers independent of communicating hosts, OS). Communication servers exchange messages over an internetwork, including other remote communication servers. The receiving communication server forwards incoming messages over its local network to the receiving host (local buffer, OS, application).

## BASIC MESSAGING CONCEPTS
<!-- Original page 5 -->

- Channels
    - medium to communicate
- Messages
    - piece of data exchanged
- Pipes and Filters
    - processing stages of messages
- Routing
    - channels composability
- Transformation
    - translating messages for adjusting heterogeneous data formats
- Endpoint
    - connecting an app to a messaging channel

**Figure / table content (from original slide):**

Diagram: Application → endpoint → message → channel → routing → translation → application. Systems management connects to the channel, routing and translation stages.

## INTERACTION MODELS
<!-- Original page 6 -->

- Synchronous interaction model

**Figure / table content (from original slide):**

Caller → Called: Call Remote Procedure. Caller is blocking and must wait for control to return. Called → Caller: Remote Procedure Returns.

## INTERACTION MODELS
<!-- Original page 7 -->

- Asynchronous interaction model

**Figure / table content (from original slide):**

Producer → MOM/Queue: Send Message. Producer does not need to block, retaining control and continuing processing. MOM/Queue → Consumer: Pull or Push Message. Consumer → MOM/Queue: Send Reply. MOM/Queue → Producer: Pull or Push Reply.

## TRANSIENT VS. PERSISTENT
<!-- Original page 8 -->

- Transient
    - supporting the communication of processes executing at the same time
        - sockets, RPC, RMI/CORBA, MPI (Message-Passing Interface)
    - not suitable for middleware that integrates applications in widely dispersed and large-scale distributed systems
- Persistent (=> MOM)
    - supporting the communication of processes that are not necessarily executing at the same time
        - message queues and brokers
    - this is the choice in large distributed heterogeneous systems
        - specifying policy about message delivery, message priorities, logging facilities, load balancing, fault tolerance, etc.

## INTERFACE IN PERSISTENT MODELS
<!-- Original page 9 -->

- Put
    - append a message to a specified queue
- Get
    - Block until the specified queue is nonempty, and remove the first message
- Poll
    - Check a specified queue for messages, and remove the first. Never block.
- Notify
    - Install a handler to be called when a message is put into the specified queue

## PERSISTENCE AND SYNCHRONICITY
<!-- Original page 10 -->

- (a) persistent, asynchronous communication
- (b) persistent, synchronous

**Figure / table content (from original slide):**

- (a) A sends a message and continues; A may stop running. B is not running initially, then starts and receives the message.
- (b) A sends a message and waits until accepted. The message is stored at B’s location for later delivery; acceptance is returned to A. A may stop running before B starts and receives the message.

## PERSISTENCE AND SYNCHRONICITY
<!-- Original page 11 -->

- (c) Transient, asynchronous
- (d) Receipt-based transient, synchronous

**Figure / table content (from original slide):**

- (c) A sends a message and continues. The message can be sent only if B is running; B receives the message.
- (d) A sends a request and waits until received. B is running but doing something else; the request is received and an ACK is returned before B processes the request.

## PERSISTENCE AND SYNCHRONICITY
<!-- Original page 12 -->

- (e) Delivery-based transient synchronous communication at message delivery
- (f) Response-based transient synchronous communication

**Figure / table content (from original slide):**

- (e) A sends a request and waits until accepted. B receives the request while doing something else, then accepts it and processes it.
- (f) A sends a request and waits for a reply. B receives the request while doing something else, processes it, and returns the reply (labelled Accepted in the diagram).

## TRADITIONAL RPC
<!-- Original page 13 -->

- Fundamental concept of distributed computing.
    - used in middleware platforms including CORBA, Java RMI, Microsoft DCOM, and XML-RPC.
- The objective of RPC is to allow two processes to interact, following the procedure-call synchronous model
    - RPC creates the facade of making both processes believe they are in the same process space (i.e., are the one process).
    - On the basis of the synchronous interaction model, RPC is similar to a local procedure call
        - whereby control is passed to the called procedure in a sequential synchronous manner while the calling procedure blocks waiting for a reply to its call.

## TRADITIONAL RPC - PROBLEMS
<!-- Original page 14 -->

- Tight coupling
    - any change to to interfaces must be propagated to every system
- Reliability
    - the synchronous model makes it hard to support a certain degree of reliability when failures occur
- Scalability
    - blocking nature can affect performances
- Availability
    - transient model => requires the simultaneous availability of participants => fragile to failures

## TIGHT COUPLING
<!-- Original page 15 -->


**Figure / table content (from original slide):**

Diagram: six applications A–F are interconnected directly through bidirectional connections (full mesh).

## FROM RPC TO MOM
<!-- Original page 16 -->

- Message-Oriented communication model
    - making messages explicit
    - asynchronous interaction model
        - nonblocking
    - loose coupling & persistence
- MOM Middleware
    - message management, persistence and QoS
    - middle layer decoupling participants

## MOM LOOSE COUPLING
<!-- Original page 17 -->


**Figure / table content (from original slide):**

Diagram: six applications A–F each have a bidirectional connection to the central MOM layer, rather than direct connections to one another.

## MOM BENEFITS
<!-- Original page 18 -->

- Benefits
    - reliability
        - improved by message persistence typically implemented in MOM nodes
    - scalability
        - decoupling performance characteristics of the subsystems, which can be scaled independently
        - coping with unpredictable spikes in activities of subsystems
        - load balancing
    - availability
        - introducing high-availability allowing for continuous operation and smoother handling of system outages
- Drawbacks
    - complexity of asynchronous interactions management
    - coordination based on message passing
        - the users are responsible of ensuring correct order of events

## MESSAGE QUEUE
<!-- Original page 19 -->

- Fundamental concept in MOM
- Queues provide the ability to store messages on a MOM platform

**Figure / table content (from original slide):**

Diagram: Message Producers 1 through N send messages (M) into a First In First Out (FIFO) queue; messages leave the queue for Message Consumers 1 through N.

## MESSAGE QUEUE TYPES
<!-- Original page 20 -->

- Different kinds of queue type

**Figure / table content (from original slide):**

| Queue type | Purpose |
|---|---|
| Public Queue | Public open access queue. |
| Private Queue | Requires clients to provide a valid username and password for authentication and authorization. |
| Temporary Queue | Created for a finite period; lasts only for the duration of a particular condition or a set time period. |
| Journal Queues | Keep a record of messages or events, maintaining a copy of every message placed within them, effectively creating a journal of messages. |
| Connector/Bridge Queue | Enables proprietary MOM implementations to interoperate by mimicking a proxy to an external MOM provider. A bridge translates message formats between different MOM providers, allowing a client of one provider to access the queues/messages of another. |
| Dead-Letter/Dead-Message Queue | Messages that have expired or are undeliverable (e.g., invalid queue name or undeliverable addresses) are placed in this queue. |

## GENERAL ARCHITECTURE OF MOM WITH PERSISTENCE
<!-- Original page 21 -->


**Figure / table content (from original slide):**

Diagram: Sender and receiver each have a queuing layer above the local OS. The sender uses an address look-up database to look up the transport-level address of the queue. Messages travel over the network to the receiver’s transport-level address, then through its queue at the queue-level address to the receiver.

## GENERAL ARCHITECTURE OF MOM WITH PERSISTENCE
<!-- Original page 22 -->

- With routers

**Figure / table content (from original slide):**

Diagram: Sender A has an application, receive queue and send queue. Messages are forwarded through routers (R1, R2 and another router), which contain queues and connect multiple applications, including Receiver B. Applications have send and receive queues.

## GENERAL ARCHITECTURE OF MOM WITH PERSISTENCE
<!-- Original page 23 -->

- With brokers

**Figure / table content (from original slide):**

Diagram: Source client → network → message broker → network → destination client. The broker contains a queuing layer, broker program and database with conversion rules. The broker program accesses the database and processes messages from incoming queues into outgoing queues. Each host has an OS.

## MESSAGING MODELS
<!-- Original page 24 -->

- Point-to-Point
- Publish/Subscribe

## POINT-TO-POINT
<!-- Original page 25 -->

- Pure asynchronous message passing between software entities
    - typically more clients publishing a message in a queue and single consuming clients
    - FIFO queues

**Figure / table content (from original slide):**

Diagram: Producers 1 through N send to a point-to-point queue connected to Consumers 1 through N. Only one consumer receives each message (solid arrow to Consumer N, dashed arrows to other consumers).

## PUBLISH-SUBSCRIBE
<!-- Original page 26 -->

- To disseminate information between anonymous message consumers and producers
    - one-to-many and many-to-many
- Two roles
    - publishers as clients publishing messages to a specific topic/channel
    - subscribers as clients subscribing topics wishing to consume messages, possibly specifying filters
    - various kinds of P/S systems with different features and techniques (filtering,…)

**Figure / table content (from original slide):**

Diagram: Publishers 1 through N publish to a Publish/Subscribe Topic, which distributes messages to Subscribers 1 through N.

## PUSH AND PULL
<!-- Original page 27 -->

- A consuming client has two methods of receiving messages from the MOM provider
    - pull
        - a consumer can poll the provider to check for any messages, effectively pulling them from the provider
    - push
        - alternatively, a consumer can request the provider to send on relevant messages as soon as the provider receives them
        - they instruct the provider to push messages to them

## MESSAGE FILTERING
<!-- Original page 28 -->

- MOM feature that allows message consumer/receiver to be selective about the messages it receives from a channel

**Figure / table content (from original slide):**

| Filter type | Description |
|---|---|
| Channel-based | Categorizes events into predefined groups. Consumers subscribe to groups of interest and receive all messages sent to those groups. |
| Subject-based | Messages have a tag describing their subject. Subscribers declare interests using string pattern matching on the subject, e.g. all messages with a subject starting with “Car for Sale”. |
| Content-based | Overcomes limitations on subscription declarations by allowing flexible query languages to express interests in message contents. Example: price of stock SUN when volume is over 10,000. SQL-92 example: `stock.symbol = 'SUN' AND stock.volume > 10,000`. |
| Content-based with Patterns (Composite Events) | Also known as composite events [10]; enhances content-based filtering with functionality for expressing interests across multiple messages. Example: price of stock SUN when the price of stock Microsoft is less than $50. |

## HIERARCHICAL CHANNEL NAMESPACES
<!-- Original page 29 -->

- Grouping mechanism in pub/sub messaging model.
    - channels structured in a hierarchical fashion, so that they may be nested under other channels.
    - each subchannel offers a more granular selection of the messages contained in its parent.
- Clients of hierarchical channels subscribe to the most appropriate level of channel in order to receive the most relevant messages.
- Important mechanisms helping to manage large volumes of different messages

## MOM QUALITY OF SERVICE
<!-- Original page 30 -->

- MOM can provide different forms of quality of services
- Common one is about message delivery guarantees (in the case of failures)
    - at-least-once
    - at-most-once
    - exactly-once

## MOM IMPLEMENTATIONS AND STANDARDS
<!-- Original page 31 -->

- Large number of implementations exist
    - WebSphere MQ (formerly MQSeries), TIBCO, SonicMQ, Herald, Hermes, SIENA, Gryphon, JEDI, REBECCA and OpenJMS
- Proposed Standards
    - Advanced Message Queuing Protocol (AMQP)
        - OASIS standard that defines the protocol and formats used between participating application components, so implementations are interoperable.
    - The eXtensible Messaging and Presence Protocol (XMPP)
        - a communications protocol for message-oriented middleware based on XML (Extensible Markup Language).
    - Java Message Service (JMS)
    - the CORBA Event Service, CORBA Notification Service

## OPEN SOURCE IMPLEMENTATIONS
<!-- Original page 32 -->

- Apache ActiveMQ
    - http://activemq.apache.org
    - message broker which supports multiple wire level protocols for maximum interoperability
        - AMQP, MQTT, OpenWire, REST, RSS and Atom, Stomp, WSIF, WS Notification, XMPP
- RabbitMQ
    - http://www.rabbitmq.com/
- MQTT
    - for IoT contexts
- …

## FROM MESSAGES TO EVENTS AND EVENT BROKERS
<!-- Original page 33 -->

- Middleware/platforms specialised in managing events and supporting event- driven interactions
- “Events”
    - an event can be anything that has happened within the scope of the business communication structure, anything important to the business
        - e.g. receiving an invoice, booking a meeting room, hiring a new employee,..
    - an event is a recording of what happened
    - once events start being captured, event-driven systems can be created to harness and use them across the organization
- Event brokers enable an immutable, append-only log of facts that preserves the state of event ordering.
    - consumers can pick up and reprocess from anywhere in the log at any time
    - single source of truth for all applications

## EVENT BROKERS VS. MESSAGE BROKERS
<!-- Original page 34 -->

- Event brokers can be used in place of a message broker, but a message broker cannot fulfill all the functions of an event broker.
    - message brokers (in MOM) enable systems to communicate across a network through publish/subscribe message queues
        - producers write messages to a queue, while a consumer consumes these messages and processes them accordingly.
        - messages are then acknowledged as consumed and deleted either immediately or shortly thereafter
- Event brokers are designed around providing an ordered log of facts.
    - unlike the message broker, the event broker maintains a single ledger of records and manages individual access via indices, so each independent consumer can access all required events
    - a message broker deletes events after acknowledgment, whereas an event broker retains them for as long as the organization needs.
        - the deletion of the event after consumption makes a message broker insufficient for providing the indefinitely stored, globally accessible, replayable, single source of truth for all applications.

## DISTRIBUTED EVENT STREAMING PLATFORMS
<!-- Original page 35 -->

- Event brokers are the core of modern distributed event streaming platforms
- Important element of modern data-driven architectures
    - both batch + real-time data analysis

**Figure / table content (from original slide):**

Diagram: Producers (transaction records, IoT data, business metrics, operational metrics) send events to an Event Stream Platform. The platform sends events to consumers (data warehouse, elastic search, stream processing, real-time applications).

## APACHE KAFKA
<!-- Original page 36 -->

- Example of distributed event stream platform (open-source): Apache Kafka
    - https://kafka.apache.org/
    - based on publish/subscribe messaging
- Main concepts: topics, managed by brokers, organised in clusters
    - high scalability, low latency

(images from https://www.cloudkarafka.com/blog/part1-kafka-for-beginners-what-is-apache-kafka.html)


**Figure / table content (from original slide):**

Diagrams: (1) Application → Apache Kafka broker containing a topic and partitions → application. (2) Multiple producers → Apache Kafka cluster containing multiple brokers → multiple consumers.
