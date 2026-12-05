# ⚽ Comprehensive Football Club Ticketing & Fan Management System

![Java](https://img.shields.io/badge/Java-21+-orange?logo=openjdk)
![JUnit](https://img.shields.io/badge/Tests-JUnit%205-green?logo=junit5)
![Architecture](https://img.shields.io/badge/Architecture-N--Tier-blue)

A backend-focused Java system that digitizes stadium ticketing and fan operations. It covers
T.C. ID verification, season-ticket allocation, single-match ticket sales, seat locking during
high demand, controlled transfers of ticket rights, and refunds. The project is built on
**Object-Oriented Analysis & Design** principles and a layered **N-tier architecture**.

> OOAD Term Project, **Mert Bıyık · Ensar Bulut · Arda Bilgi**

---

## 🏗️ Architecture (N-Tier)

```
presentation  ──►  application (Facade + Services)  ──►  domain  ◄──  infrastructure
                                 ╲                         ╱
                                  └──── shared (validators, Response) ────┘
```

| Layer | Package | Responsibility |
|---|---|---|
| Presentation | `presentation`, `Main` | Console menu and controllers (`AdminController`, `MatchController`, `TicketController`) |
| Application | `application` | Use-case orchestration: purchase, transfer, season ticket, refund, admin reports |
| Domain | `domain.*` | Entities, value objects, enums, exceptions, factory, repository interfaces |
| Infrastructure | `infrastructure` | In-memory repositories and a simulated payment gateway |
| Shared | `shared` | `TCKimlikValidator`, `PaymentValidator`, generic `Response` |

## 📁 Project Structure

```
src/
├── Main.java                    # Entry point & console menu
├── presentation/                # Controllers
├── application/                 # Services + TicketManagementFacade
├── domain/
│   ├── entity/                  # User, RegisteredFan, SeasonTicketHolder, SystemAdmin, Match, Seat, Ticket, SeasonPass
│   ├── value/                   # Team, MatchSlot
│   ├── enums/                   # SeatStatus, TicketStatus
│   ├── exception/               # PaymentFailedException, RefundRejectedException
│   ├── factory/                 # TicketFactory
│   ├── service/                 # LeagueFixtureGenerator
│   └── repository/              # Repository interfaces
├── infrastructure/              # InMemory*Repository, PaymentGatewayAPI
└── shared/                      # Validators, Response
test/                            # JUnit 5 tests + TestRunner
docs/
├── report.txt                   # Project report (text)
└── diagrams/                    # UML diagrams
```

## 🎟️ Modules

- **Ticketing**: `TicketPurchaseService`, seat locking via `Seat`/`SeatStatus`, ticket lifecycle via `TicketStatus`, `RefundService`
- **Season tickets**: `SeasonTicketService`, `SeasonPass`, `SeasonTicketHolder`
- **Secondary market**: `TicketTransferService` lets a holder transfer a single-match right to a verified fan
- **Fan & user management**: `User` → `RegisteredFan` → `SeasonTicketHolder`, plus `SystemAdmin`
- **Match & fixtures**: `Match`, `MatchSlot`, `Team`, `LeagueFixtureGenerator`
- **Administration**: `AdminService` (weekly and season-ticket reports)

## 🧩 Design Patterns & Principles

| Pattern | Where |
|---|---|
| Facade | `TicketManagementFacade` |
| Factory | `TicketFactory` |
| Repository | `domain.repository.*` interfaces + `infrastructure.InMemory*Repository` |
| Dependency Injection (constructor) | Services wired in `Main` |
| Value Object | `Team`, `MatchSlot` |
| Gateway / Adapter | `PaymentGatewayAPI` |

The code also applies SOLID principles, inheritance in the user hierarchy, and custom domain exceptions.

## 🚀 Build & Run

**Requirements:** JDK 21 or newer

Linux / macOS:
```bash
javac -d bin $(find src -name "*.java")
java -cp bin Main
```

Windows (PowerShell):
```powershell
javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin Main
```

**Eclipse / IntelliJ:** import the folder as a Java project, mark `src` and `test` as source folders, add JUnit 5, and run `Main`.

## 🧪 Tests (JUnit 5)

Download [`junit-platform-console-standalone`](https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/) into `lib/`, then:

```bash
javac -d bin -cp "lib/*" $(find src test -name "*.java")
java -cp "bin:lib/*" TestRunner
```
On Windows, use `;` instead of `:` as the classpath separator.

## 📐 UML Diagrams

| Use Case | Class |
|---|---|
| ![](docs/diagrams/usecase1.png) | ![](docs/diagrams/class1.png) |

| Sequence | Statechart | Activity |
|---|---|---|
| ![](docs/diagrams/sequence1.png) | ![](docs/diagrams/statechart1.png) | ![](docs/diagrams/activity1.png) |

All diagrams are in [`docs/diagrams/`](docs/diagrams/).
