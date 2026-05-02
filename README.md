#  Token-Based Bidirectional Chat Application

A Java socket programming project that simulates **TCP-like communication** between two parties using a custom segment protocol, token-passing for turn control, Caesar cipher encryption, and file-based session logging.

---

##  Overview

This project implements a simple two-party chat system (Client A ↔ Server B) where:
- Only **one side can send at a time**, controlled by a **token-passing mechanism**
- All messages are **encrypted** before transmission and **decrypted** on receipt
- Every segment exchanged is **logged to a file** with a timestamp
- The communication follows a **custom segment format** inspired by TCP headers

---

##  Project Structure

```
├── ClientA.java      # Client-side application (starts with the token)
├── ServerB.java      # Server-side application (listens on port 5003)
└── Utils.java        # Shared utilities: encrypt, decrypt, segment builder, logger, parser
```

---

##  How It Works

### Custom Segment Protocol
Every message is sent as a structured segment string:

```
SRC:<port> | DST:<port> | SEQ:<num> | ACK:<num> | FLAG:<type> | DATA:<payload>
```

| Field | Description |
|-------|-------------|
| `SRC` | Source port |
| `DST` | Destination port |
| `SEQ` | Sequence number |
| `ACK` | Acknowledgement number |
| `FLAG` | Message type: `DATA`, `ACK`, `TOKEN`, `FIN` |
| `DATA` | Encrypted message payload |

---

### FLAG Types

| FLAG | Meaning |
|------|---------|
| `DATA` | A regular chat message |
| `ACK`  | Acknowledgement of received data |
| `TOKEN` | Pass the send-turn to the other party |
| `FIN` | Close the connection |

---

### Token-Passing Mechanism
- **Client A** starts with the token (send privilege)
- When a party types `PASS`, the token is transferred to the other side
- Only the token holder can send messages — the other side listens
- This simulates **half-duplex communication**

---

### Encryption
Messages are encrypted using a **Caesar cipher** (character shift by +1) before being embedded in the segment, and decrypted on the receiver's end.

```java
// Encrypt: each character shifted +1
encrypt("hello") → "ifmmp"

// Decrypt: each character shifted -1
decrypt("ifmmp") → "hello"
```

---

### Session Logging
Every segment (sent or received) is appended to a log file with a timestamp:
- `logA.txt` — Client A's session log
- `logB.txt` — Server B's session log

---

##  How to Run

### Prerequisites
- Java JDK 8 or above
- Terminal / Command Prompt

### Steps

**1. Compile all files**
```bash
javac Utils.java ServerB.java ClientA.java
```

**2. Start the Server first (in one terminal)**
```bash
java ServerB
```

**3. Start the Client (in a second terminal)**
```bash
java ClientA
```

### Usage
```
You have TOKEN
Enter message OR PASS:
```
- Type any message and press Enter to send it
- Type `PASS` to transfer the token to the other party
- Type `exit` to close the connection

---

##  Example Session

**Client A terminal:**
```
You have TOKEN
Enter message OR PASS: Hello from Client!
[ACK RECEIVED]
Enter message OR PASS: PASS

[TOKEN RECEIVED]
Received: Hi back from Server!
```

**Server B terminal:**
```
Server waiting...
Received: Hello from Client!
[TOKEN RECEIVED]
You have TOKEN
Enter message OR PASS: Hi back from Server!
[ACK RECEIVED]
Enter message OR PASS: PASS
```

---

##  Concepts Demonstrated

- Java **Socket Programming** (`Socket`, `ServerSocket`)
- Custom **application-layer protocol** design
- **Half-duplex communication** via token passing
- Basic **symmetric encryption** (Caesar cipher)
- **Acknowledgement-based** reliable messaging
- **Connection lifecycle management** (SYN-like setup, FIN teardown)
- File I/O for **session logging**

---

##  Possible Improvements

- Replace Caesar cipher with AES encryption
- Add multi-client support using threads
- Implement proper sequence number tracking for packet reordering
- Add a GUI using Java Swing or JavaFX
- Persist chat history to a database

---

##  Author

**Mohammad Fuzail**  
MCA Student — Jamia Millia Islamia, New Delhi  
 fuzailshafi12@gmail.com  


