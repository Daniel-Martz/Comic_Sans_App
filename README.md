# Comic Sans App

A desktop retail application for a shop that sells **comics, board games and collectible figures**, with a built-in **second-hand exchange marketplace** between customers.

It is written in **Java 21** with a **Swing** user interface, follows the **Model-View-Controller** pattern, and has a **JUnit 5** test suite for the domain model.

The app was built as the semester project for *Proyecto de Análisis y Diseño de Software* (PADSOF, Software Analysis and Design) at Universidad Autónoma de Madrid by a team of three:

- **Daniel Martínez Fernández**
- **Rodrigo Díaz-Regañón Ureña**
- **Matteo Artuñedo González**

The project went through the full cycle: requirements analysis, UML design (class, sequence and state diagrams), UI mockups, a domain model with unit tests, and finally the graphical application. All of those documents are in [`docs/`](docs/).

---

## Features

**Customers** (registered clients)
- Browse and search the catalogue (comics, figures, board games and packs), filter by category, price, rating and discount.
- Shopping cart, order checkout and simulated card payment, plus order history.
- Product reviews and ratings.
- Personalised recommendations based on each user's searches, purchases and cart activity.
- Notification centre (offers, order status, exchanges, new products in categories of interest).
- **Second-hand exchanges**: upload your own items, get them valued by staff (paid validation), search other users' items, make and accept/reject exchange offers.

**Employees** (each with granular permissions: `VALIDACIONES`, `PEDIDOS`, `INTERCAMBIOS`)
- Add products manually or in bulk from a text file, edit products, create and modify packs.
- Create time-limited discounts: percentage off a product, buy X pay Y, a percentage rebate above a spending threshold, and a free gift above a spending threshold.
- Manage orders through their lifecycle, validate and price second-hand items, approve exchanges.

**Manager**
- Create/delete employees and edit their permissions.
- Tune the recommendation engine weights.
- Generate statistics reports (monthly revenue, revenue by scope, sales per product, spending per customer).
- Control a **simulated clock** to fast-forward time and test expiring discounts, offers and reservations.

**Engineering highlights**
- Passwords stored as salted **PBKDF2** hashes (`modelo.aplicacion.Seguridad`).
- Application state is persisted with Java serialization when the window is closed and restored on the next launch.
- Singletons for app-wide services (`Aplicacion`, `SistemaPago`, `SistemaEstadisticas`, `GestorSolicitudes`, `TiempoSimulado`).
- A `Caducable` interface shared by everything that expires (discounts, offers, exchange requests).
- 500 unit tests across the model packages.

---

## Getting started

### Requirements
- **JDK 21** or newer
- **Maven 3.8+** (only needed for the command-line build; you can also just open the project in an IDE)

### Run the application

> Run every command **from the repository root**. The app loads images from `src/assets/` and sample data from `txt/` using paths relative to the working directory.

```bash
git clone https://github.com/Daniel-Martz/Comic_Sans_App.git
cd Comic_Sans_App
mvn compile exec:java
```

This launches `app.App`, which seeds the shop with demo data and opens the main window.

### Demo accounts

| Role     | Username   | Password     |
|----------|------------|--------------|
| Manager  | `gestor`   | `123456`     |
| Employee | `demo`     | `123456`     |
| Customer | `demoUser` | `Passw0rd!!` |

You can also browse as a guest or create a new customer account from the login screen.

> When you close the window, the app saves its state to `AppGuardada.txt` in the working directory and reloads it next time. Delete that file to start again from the demo data. It is git-ignored.

### Run the tests

```bash
mvn test
```

### Other entry points

```bash
# Console walkthrough of the domain model (no GUI): accounts, catalogue, orders, exchanges, statistics
mvn compile exec:java -Dexec.mainClass=modelo.main.Main

# Package a runnable jar (still run it from the repository root so assets resolve)
mvn package -DskipTests
java -jar target/comic-sans-app-1.0.0.jar
```

### Using an IDE
- **Eclipse**: *File → Import → Existing Projects into Workspace* and select the repository root (`.project` and `.classpath` are included), or import it as a Maven project.
- **IntelliJ IDEA / VS Code**: open the folder and import `pom.xml` as a Maven project. Set the run configuration's working directory to the repository root and the main class to `app.App`.

---

## Architecture

```
          ┌──────────────┐   user events   ┌────────────────┐   calls    ┌──────────────┐
          │    vista     │ ──────────────▶ │  controladores │ ─────────▶ │    modelo    │
          │ (Swing UI)   │ ◀────────────── │ (controllers)  │ ◀───────── │ (domain)     │
          └──────────────┘  refresh views  └────────────────┘   data     └──────────────┘
```

- **`modelo`** is the domain layer. It has no dependency on Swing and is fully unit-tested.
- **`vista`** contains only presentation code: frames, panels, dialogs and reusable widgets.
- **`controladores`** connects the two: one controller per screen or feature, listening to view events and calling the model.
- `vista.main.MainFrame` hosts every screen in a `CardLayout`. `controladores.MainController` handles navigation, login and permission checks.

---

## Repository layout

```
.
├── README.md              ← you are here
├── USAGE.txt              ← plain-text quick start
├── pom.xml                ← Maven build (compile, test, run, package)
├── .classpath / .project / .settings/   ← Eclipse project files
├── src/                   ← all Java sources (production code + unit tests)
│   ├── app/               ← App.java: entry point, seeds demo data and starts the GUI
│   ├── modelo/            ← domain model (see table below)
│   ├── vista/             ← Swing views
│   ├── controladores/     ← MVC controllers
│   ├── utils/             ← small UI helpers (DialogUtils)
│   └── assets/            ← icons and product images used by the UI
├── txt/                   ← sample input file for bulk product loading + example statistics reports
└── docs/
    ├── reports/           ← project reports (PDF) and traceability matrix
    ├── diagrams/          ← UML sources (.uxf, UMLet) and exported images
    └── mockups/           ← UI mockups for customer, employee and manager
```

### `src/modelo`: domain model

Each package keeps its unit tests in a `test` sub-package (for example `modelo.producto.test`).

| Package        | Responsibility | Key classes |
|----------------|----------------|-------------|
| `aplicacion`   | App facade and system-wide services | `Aplicacion` (singleton facade: accounts, sessions, persistence), `Catalogo`, `GestorSolicitudes`, `SistemaPago`, `SistemaEstadisticas`, `ConfiguracionRecomendacion`, `Seguridad` |
| `usuario`      | Users, roles and per-user state | `Usuario`, `ClienteRegistrado`, `Empleado`, `Gestor`, `Permiso`, `Carrito`, `Cartera` (exchange wallet), `Interes` (recommendation scoring) |
| `producto`     | Products for sale and second-hand items | `Producto`, `LineaProductoVenta`, `Comic`, `Figura`, `JuegoDeMesa`, `Pack`, `ProductoSegundaMano`, `Reseña`, `EstadoConservacion` |
| `categoria`    | Product categories | `Categoria` |
| `descuento`    | Discount types (all expire) | `Descuento` (abstract), `Precio` (% off), `Cantidad` (buy X pay Y), `UmbralGasto` (abstract), `RebajaUmbral` (% off above a threshold), `Regalo` (gift above a threshold), `DePorcentaje` (interface) |
| `filtro`       | Catalogue and exchange search filters | `FiltroVenta`, `FiltroVentaCliente`, `FiltroIntercambio`, `TipoProducto`, `TipoDescuento` |
| `solicitud`    | Orders, exchanges, offers and validations | `SolicitudPedido`, `EstadoPedido`, `Pago`, `SolicitudIntercambio`, `Oferta`, `CodigoIntercambio`, `SolicitudValidacion`, `Caducable` |
| `notificacion` | Notifications to customers and staff | `Notificacion` + one subclass per event type |
| `tiempo`       | Simulated clock | `TiempoSimulado`, `DateTimeSimulado` |
| `main`         | Console demo and test suite | `Main` (model walkthrough), `AllTests` (JUnit suite) |

### `src/vista`: user interface

| Package          | Contents |
|------------------|----------|
| `main`           | `MainFrame` (main window, `CardLayout` host) |
| `userPanels`     | Customer screens: home, search results, cart, order history, notifications, second-hand items, exchange search and proposals, profile |
| `clienteWindows` | Customer dialogs: login, sign-up, filters, product details, payment, reviews, exchange options |
| `empleadoPanel`  | Employee screens: products, packs, discounts, orders, validations, exchanges, statistics, bulk load |
| `empleadoWindow` | Employee dialogs: add/edit product or pack, add discount, validate item, view or update an order |
| `GestorPanel` / `GestorWindow` | Manager screens: employee accounts, permissions, recommendation settings, simulated time |
| `elements`       | Reusable widgets (table button editors/renderers, discount badge) |

### `src/controladores`
One controller per feature (`LoginController`, `ControladorCarrito`, `ControladorPagoPedido`, `ControladorManageOrders`, `ControladorProposals`, and so on). `MainController` coordinates navigation and permissions.

### `txt/`
- `cargarDesdeFichero1.txt`: example input for the employee *Load products from file* feature.
- `estadisticas*.txt`: example reports produced by the statistics module.

### `docs/`

| File | Content |
|------|---------|
| `reports/01-requirements-analysis.pdf` | Requirements analysis (scope, objectives, functional and non-functional requirements) |
| `reports/02-design-p2.pdf` (+ `p2-design-source/main.tex`) | Design report: class diagram walkthrough per package, recommendation system |
| `reports/03-model-implementation-p3.pdf` | Model milestone report: recommendation system, simulated time, orders, security, statistics |
| `reports/04-test-plan.pdf` | Test plan for the application |
| `reports/traceability-matrix.ods` | Requirements to classes and tests traceability matrix |
| `diagrams/class-diagram.uxf` | Final UML class diagram (open with [UMLet](https://www.umlet.com/)). `class-diagram-v2-legacy.uxf` is the earlier version |
| `diagrams/sequence-*.uxf`, `diagrams/state-*.uxf` | Sequence diagrams (search new products, pay order) and state diagrams (cart, exchange) |
| `diagrams/images/` | Exported images: class diagram per package, sequence and state diagrams |
| `mockups/client/` | Customer UI mockups. Open `index.html` for a clickable overview |
| `mockups/employee/`, `mockups/manager/` | Employee and manager UI mockups (`.epgz` / `.odt`) |

---

## Authors

Daniel Martínez Fernández, Rodrigo Díaz-Regañón Ureña and Matteo Artuñedo González. Universidad Autónoma de Madrid, 2025/26.
