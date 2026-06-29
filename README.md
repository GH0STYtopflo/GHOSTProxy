# GhostProxy

<div align="center">

![Java](https://img.shields.io/badge/Java-21+-ED8B00?style=for-the-badge&logo=java)
![License](https://img.shields.io/badge/License-GPL--3.0-blue?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Active%20Development-yellow?style=for-the-badge)

A lightweight and extensible **SOCKS5 proxy server** written in pure Java.

**Experimental. Built for learning and researching modern proxy technologies.**

[Features](#features) • [Quick Start](#quick-start) • [Architecture](#architecture) • [Roadmap](#roadmap)

</div>

---

## Overview

GhostProxy is an experimental networking project focused on implementing modern proxy technologies from first principles. It provides a flexible platform for researching and experimenting with tunneling, traffic manipulation, and advanced transport mechanisms.

Built with simplicity, transparency, and protocol correctness in mind—no bloat, just core networking fundamentals.

## Features

- ✅ **SOCKS5 Protocol Support** — Full SOCKS5 handshake implementation
- ✅ **Multi-Address Support** — IPv4, IPv6, and domain name addressing
- ✅ **Bidirectional TCP Relay** — Efficient data forwarding between clients and remote servers
- ✅ **Virtual Threads** — Concurrent connection handling using Java 21+ Virtual Threads for high performance
- ✅ **Minimal Dependencies** — Pure Java implementation with zero external networking libraries

## Quick Start

### Requirements

- **Java 21** or later

### Installation

Clone the repository:

```bash
git clone https://github.com/GH0STYtopflo/GhostProxy.git
cd GhostProxy
```

### Running the Server

```bash
# Compile
javac -d out src/main/java/ai/ghosty/**/*.java

# Run
java -cp out ai.ghosty.Main
```

The server will start and listen on:

```
127.0.0.1:10888
```

### Testing the Connection

Test your SOCKS5 proxy with any SOCKS5-compatible client:

```bash
# Example using curl (if compiled with SOCKS support)
curl --socks5 127.0.0.1:10888 https://example.com
```

## Architecture

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │
       ▼
┌─────────────────────────────┐
│   SOCKS5 Server             │
├─────────────────────────────┤
│ • Handshake Negotiation     │
│ • Request Parsing & Parsing │
│ • Outbound Connection Setup │
└──────┬──────────────────────┘
       │
       ▼
┌─────────────────────────────┐
│  Bidirectional Relay        │
│  (Virtual Thread per conn)  │
└──────┬──────────────────────┘
       │
       ▼
┌─────────────────────────────┐
│   Remote Server             │
└─────────────────────────────┘
```

### Core Components

| Component | File | Responsibility |
|-----------|------|-----------------|
| **Server** | `Server.java` | Accepts and manages client connections |
| **SOCKS Request** | `SOCKSReq.java` | Parses SOCKS5 protocol messages |
| **Relay** | `Relay.java` | Handles bidirectional data forwarding |

## Project Structure

```
GhostProxy/
├── src/
│   └── main/
│       └── java/
│           └── ai/ghosty/
│               ├── Main.java          # Entry point
│               └── server/
│                   ├── Server.java     # SOCKS5 server
│                   ├── SOCKSReq.java   # Protocol parsing
│                   └── Relay.java      # TCP relay logic
├── README.md
└── LICENSE
```

## Design Principles

GhostProxy is built with these core principles:

- **Simplicity** — Straightforward, readable code over complex abstractions
- **Extensibility** — Modular design enabling easy feature additions
- **Transparency** — Clear protocol implementation without magic
- **Protocol Correctness** — Strict adherence to SOCKS5 specification
- **Minimalism** — Only include what's necessary

## Roadmap

### Completed ✅
- [x] SOCKS5 handshake
- [x] Address parsing (IPv4, IPv6, domain)
- [x] TCP relay
- [x] Concurrent connection handling

### Planned 🚧
- [ ] Username/password authentication
- [ ] Configuration file management
- [ ] Structured logging (JSON output)
- [ ] Graceful shutdown with connection draining
- [ ] TLS tunneling support
- [ ] SNI (Server Name Indication) manipulation
- [ ] Traffic statistics and monitoring
- [ ] Performance optimizations
- [ ] Docker support

## Development Status

⚠️ **This project is currently under active development and should be considered experimental.**

While the core SOCKS5 implementation is functional, breaking changes may occur. For production use, consider more mature alternatives like Shadowsocks, Trojan, or commercial solutions.

## Performance Characteristics

- **Concurrency Model:** Java Virtual Threads (1 thread per active connection)
- **Memory Footprint:** Minimal (baseline ~50MB JVM)
- **Protocol Overhead:** SOCKS5 handshake ~20-30ms per connection

## Contributing

Contributions are welcome! This is an experimental project meant for learning and research.

To contribute:
1. Fork the repository
2. Create a feature branch (`git checkout -b feature/cool-feature`)
3. Commit your changes (`git commit -m 'Add cool feature'`)
4. Push to the branch (`git push origin feature/cool-feature`)
5. Open a Pull Request

## License

This project is licensed under the **GPL-3.0 License** — see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- SOCKS5 Protocol Specification: [RFC 1928](https://tools.ietf.org/html/rfc1928)
- Java Virtual Threads: [JEP 453](https://openjdk.org/jeps/453)

## Disclaimer

GhostProxy is provided for educational and research purposes. Users are responsible for complying with applicable laws and regulations when using proxy technology. The authors assume no liability for misuse or illegal activity.

---

<div align="center">

**The packet never disappears. It goes GHOST**

[⭐ Star the repo](https://github.com/GH0STYtopflo/GhostProxy) if you find it useful!

</div>
