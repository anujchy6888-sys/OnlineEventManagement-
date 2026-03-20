# 🗓 Online Event Management System
### BSc (Hons) Software Engineering — CIS096-1
**Student:** Anuj Chaudhary | **Roll No:** 2542151 | **University of Bedfordshire**

---

## 🚀 Running in VSCode (Recommended)

### Prerequisites
1. **Java 21 JDK** — https://adoptium.net/
2. **Maven 3.8+** — https://maven.apache.org/download.cgi
3. **VSCode** with **Extension Pack for Java** (`vscjava.vscode-java-pack`)

### Steps
```bash
# Option A — Terminal (always works)
cd EventManagementSystem
mvn javafx:run

# Option B — VSCode
# 1. File → Open Folder → select EventManagementSystem/
# 2. Wait for Java extension to finish indexing
# 3. Open MainApp.java → click ▶ Run  (or press F5)
```

> The SQLite database `event_management.db` is created automatically on first run.

## 🔑 Demo Credentials
| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Participant | `ram` | `ram123` |

---

## 🏗 Architecture

```
FXML Views (9 screens) + style.css
        ↓  FXMLLoader / @FXML
FXML Controllers  (LoginFXMLController, DashboardFXMLController, ...)
        ↓  calls
Business Controllers  (LoginController, EventController, UserController)
        ↓  calls
DAOs  (UserDAO, EventDAO, RegistrationDAO)
        ↓  JDBC
SQLite Database  (users, events, registrations)
```

## OOP & Data Structures
| Concept | Where Used |
|---|---|
| **Abstraction** | `User.java` abstract base class |
| **Inheritance** | `Admin`, `Participant` extend `User` |
| **Polymorphism** | `getDashboardTitle()` overridden |
| **Encapsulation** | Private fields + getters/setters |
| **MVC** | model / controller / fxml+css packages |
| **ArrayList** | EventDAO, UserDAO, RegistrationDAO |
| **HashMap** | `UserDAO.credentialsCache` — fast login |
| **LinkedList** | `EventDAO.bookingQueue` — booking queue |

## 📁 Key Files
```
src/main/
  java/com/eventms/
    model/        User, Admin, Participant, Event, Registration
    database/     DatabaseManager, UserDAO, EventDAO, RegistrationDAO
    controller/   LoginController, EventController, UserController
    util/         Session, StyleUtil
    view/         MainApp, SceneManager, *FXMLController (x9)
  resources/com/eventms/
    css/style.css
    fxml/         Login, Register, Dashboard, HomePanel,
                  EventList, EventDetail, CreateEvent,
                  RegistrationsPanel, MyRegistrations,
                  ParticipantsPanel, ReportsPanel
.vscode/
  launch.json     Run/Debug config
  settings.json   Java project settings
  extensions.json Recommended extensions
```
