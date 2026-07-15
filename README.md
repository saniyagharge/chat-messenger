# Peer-to-Peer Chat Messenger with Log Facility

A real-time, two-way chat application built with Java socket programming
over TCP/IP, with all conversations logged to a timestamped file.

## What it does

- Establishes a direct TCP connection between a server and a client
- Both sides can send and receive messages simultaneously (each side runs
  a separate thread for listening, so sending and receiving don't block
  each other)
- Every message — sent or received — is written to `chat_log.txt` with a
  timestamp, on both the server and client side independently

## Why I built this

To understand socket programming fundamentals: how a `ServerSocket` accepts
a connection, how a `Socket` connects to it, and why real-time two-way
communication needs concurrent reading and writing (hence separate threads
for the receive loop vs. the send loop).

## Tech stack

Java, `java.net.Socket` / `ServerSocket`, multithreading, file I/O

## How to run

Open two terminal windows in this folder.

**Terminal 1 — start the server:**
```bash
javac ChatServer.java ChatClient.java
java ChatServer
```

**Terminal 2 — start the client:**
```bash
java ChatClient
```

Type messages in either terminal — they appear in real time in the other.
Type `/exit` in either terminal to end the session gracefully.

## Example

```
Server: hey, connection working?
Client: yep, got it!
Server: /exit
```

`chat_log.txt` (generated in both folders):
```
[2026-07-15 14:02:11] CLIENT: Connected to server
[2026-07-15 14:02:20] SERVER: hey, connection working?
[2026-07-15 14:02:24] CLIENT: yep, got it!
[2026-07-15 14:02:30] SERVER: /exit
```

## Design notes

- Server listens on port `5050` and accepts exactly one client connection
- A dedicated thread handles incoming messages so the main thread stays free
  to read user input and send messages — this avoids blocking on `readLine()`
- Log files are opened in append mode, so history persists across sessions

## Possible extensions

- Support multiple simultaneous clients (would need a `Thread` per client
  on the server plus a broadcast mechanism)
- Add a simple Swing GUI instead of console I/O
- Encrypt messages before sending over the socket

## Author

Saniya Gharge
