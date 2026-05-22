# Java Web Server: Single Threaded vs Multi Threaded

A side by side comparison of a single threaded and a multi threaded TCP server in Java, demonstrating why thread pools matter under concurrent load.

---

## The Idea

When multiple clients connect to a server at the same time, a single threaded server handles them **one at a time** , every client waits in line. A multi threaded server with a thread pool handles many clients **in parallel**, dramatically reducing wait time.

This repo shows both implementations so you can see the difference in code and behaviour.

---

## Project Structure

```
java-web-server-comparison/
├── SingleThreadedServer/
│   └── src/
│       └── Server.java       # Handles one client at a time
│       └── Client.java       
│
├── MultiThreadedServer/
│   └── src/
│       └── Server.java       # Uses threads to handle requests (not using thread pool)
│       └── Client.java
|       └── ThreadPoolServer
|           └── Server.java   # Uses a fixed thread pool of 10 threads    
│
└── README.md
```

---

## How Each Works

### SingleThreaded Server
The server accepts a client connection and fully handles it **before** accepting the next one. If 100 clients connect at once, client #2 waits for client #1 to finish, client #3 waits for #2, and so on. Under load, response times get worse and worse the more clients there are.

```
Client connects → Server handles it → Server accepts next client → ...
```

### MultiThreaded Server (Demonstration with and without using Thread Pool)
The server accepts a connection and immediately hands it off to a thread from the pool, then goes straight back to accepting the next client. Up to 10 clients can be handled simultaneously. Under the same load, response times stay much more consistent.

```
Client connects → Handed to thread pool → Server immediately accepts next client
                        ↓
                 Thread handles client in parallel
```

---

## Running the Project

### Prerequisites
- Java 21+

### Start the server (pick one)
```bash
# Single threaded
cd SingleThreadedServer
javac src/Server.java
java -cp src Server

# Multi threaded
cd MultiThreadedServer
javac src/Server.java
java -cp src MultiThreadedServer.Server
```

### Run the client (in a separate terminal)
```bash
javac src/Client.java
java -cp src Client
```

The client spawns **100 threads** simultaneously, each connecting to `localhost:8010`. Watch how the single threaded server queues them up vs how the thread pool server handles them in parallel.

---

## Load Testing with JMeter

The multi threaded server was load tested using [Apache JMeter](https://jmeter.apache.org/) to measure real performance under concurrent connections.

### How the test works
1. **Thread Group** — 100 threads (simulated users), ramp up 1 second
2. **TCP Sampler** — connects to `localhost:8010` and sends a message (same as the Client class, but with metrics)
3. **Listeners** — Summary Report and View Results Tree capture response time, throughput, and error rate

### What to observe
- With a **pool size of 2** → requests queue up, response times increase
- With a **pool size of 10** → requests handled in parallel, response times stay low
- This shows that thread pool sizing directly impacts server performance under load

---

## Key Concepts Demonstrated

| Concept | Where |
|---|---|
| `ServerSocket` / `Socket` | Both servers (raw TCP communication) |
| Blocking I/O | Single threaded server (one client blocks the next) |
| `ExecutorService` / `Executors.newFixedThreadPool()` | Multi threaded server (bounded concurrency) |
| `threadPool.execute()` with a lambda | Dispatching client handling to a worker thread |
| `Runnable` via anonymous class | Client (each simulated user runs on its own thread) |

---

## Notes

- The server sends back a greeting with the client's IP and closes the connection
- `setSoTimeout(10000)` means the server stops after 10 seconds of no new connections (intentional for demos)
- No external dependencies just pure Java standard library

---

## Author

**Nakhat Parveen** — [GitHub](https://github.com/nakhat-parveen)
