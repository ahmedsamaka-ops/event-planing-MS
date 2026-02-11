# Application Navigation Guide

## 🔐 Authentication Flow

### Registration
1. Navigate to `/register`
2. Fill in the form:
   - Username (required)
   - Email (required)
   - Password (required)
   - First Name (optional)
   - Last Name (optional)
3. Submit → Automatically logged in with JWT tokens
4. Redirected to home page (`/`)

### Login
1. Navigate to `/login`
2. Enter credentials:
   - **Email OR Username** (both work!)
   - Password
   - Optional: Check "Se souvenir de moi" (Remember me)
3. Submit → JWT tokens stored
4. Redirected to home page (`/`)

### Logout
- Click "Déconnexion" button on any page
- Clears tokens from storage
- Redirects to login page

---

## 🏠 Application Routes

### Public Routes (No Login Required)
| Route | Page | Description |
|-------|------|-------------|
| `/login` | Login | User authentication |
| `/register` | Register | New user registration |
| `/forgot-password` | Forgot Password | Password recovery |

### Protected Routes (Login Required)
| Route | Page | Description |
|-------|------|-------------|
| `/` | Home | Welcome page with quick links |
| `/events` | Events List | Browse all available events |
| `/events/:id` | Event Details | View specific event information |
| `/dashboard` | User Dashboard | Personal profile and reservations |
| `/manager` | Manager Dashboard | Admin/manager features |

---

## 📱 Main Features

### 🏠 Home Page (`/`)
**What you see after login:**
- Welcome message: "Bienvenue sur le système de gestion d'événements"
- Status: "Vous êtes connecté !"
- **Actions:**
  - 🔗 **"Voir les événements"** → Go to events list
  - 🚪 **"Déconnexion"** → Logout

> **Note:** The home page is intentionally simple. Main features are accessed through the events link or direct navigation.

---

### 🎉 Events Page (`/events`)
**Full-featured event browsing:**

#### Features:
- **Search & Filters** (sidebar):
  - Search by keyword
  - Filter by category
  - Filter by date range
  - Filter by price range
  - Filter by location

- **View Modes:**
  - Grid view (⊞)
  - List view (☰)

- **Sorting Options:**
  - By date (Date de début)
  - By price (Prix)
  - By popularity (Nombre de vues)
  - By title (Titre alphabétique)
  - Toggle ascending/descending

- **Pagination:**
  - Navigate through multiple pages
  - Page numbers at bottom

#### Event Cards Show:
- Event image
- Title
- Date and time
- Location
- Price
- Available spots
- Click to view details

---

### 📋 Event Details (`/events/:id`)
**Detailed view of a specific event:**
- Full event description
- Complete schedule
- Location details
- Pricing information
- Reservation options
- Capacity information

---

### 👤 User Dashboard (`/dashboard`)
**Personal user area with tabs:**

#### 1. **Profile Tab**
- View/edit personal information
- Username, email, name
- Account settings

#### 2. **Historique Réservations Tab**
- All your reservations
- Past and upcoming events
- Reservation status
- Cancellation options

#### 3. **Notifications Tab**
- System notifications
- Event updates
- Reservation confirmations
- Promotional messages

---

### 👨‍💼 Manager Dashboard (`/manager`)
**Administrative features (requires manager role):**

#### 1. **Vue d'ensemble Tab**
- Event statistics overview
- Key metrics
- Performance charts

#### 2. **Gestion Événements Tab**
- Create new events
- Edit existing events
- Delete events
- Manage event details
- Set pricing and capacity

#### 3. **Promotions Tab**
- Create promotional offers
- Manage discounts
- Promotional campaigns
- Special pricing

#### 4. **Calendrier Tab**
- Visual calendar view
- Event scheduling
- Date management
- Availability overview

#### 5. **Notifications Tab**
- Manager-specific notifications
- Event alerts
- System messages

---

## 🔧 Backend Services (Microservices Architecture)

### Running Services:
| Service | Port | Purpose |
|---------|------|---------|
| **API Gateway** | 8080 | Main entry point, routing |
| **Discovery Server** | 8761 | Service registry (Eureka) |
| **Auth Service** | 8085 | Authentication & authorization |
| **Event Service** | 8082 | Event management |
| **Reservation Service** | 8083 | Reservation handling |
| **Client Service** | 8084 | Client data management |
| **Frontend** | 5173 | React UI (Vite) |

### Infrastructure:
- **PostgreSQL** (5432-5434): Multiple databases for each service
- **Kafka** (9092): Event messaging
- **Zipkin** (9411): Distributed tracing
- **Prometheus** (9090): Metrics collection
- **Grafana** (3000): Monitoring dashboards
- **Loki** (3100): Log aggregation

---

## 🚀 Quick Start After Login

1. **After login**, you'll see the simple home page
2. **Click "Voir les événements"** to browse events
3. **Or navigate directly to:**
   - `http://localhost:5173/events` - Browse events
   - `http://localhost:5173/dashboard` - Your dashboard
   - `http://localhost:5173/manager` - Manager dashboard (if authorized)

---

## 🔑 User Roles

### CLIENT (Default)
- Browse events
- Make reservations
- View own dashboard
- Manage own profile

### MANAGER
- All CLIENT permissions
- Create/edit/delete events
- View analytics
- Manage promotions
- Access manager dashboard

---

## ✅ Current Implementation Status

### ✅ Working Features:
- User registration with email/username/password
- Login with email OR username
- JWT authentication
- Protected routes
- Session management (localStorage or sessionStorage)
- CORS properly configured
- Kafka event messaging
- Service discovery (Eureka)
- API Gateway routing

### 🎯 Expected Behavior:
- Registration → Auto-login → Redirect to home
- Login → Store tokens → Redirect to home
- Accessing protected routes without login → Redirect to login
- Logout → Clear tokens → Redirect to login

---

## 🐛 Troubleshooting

### "I see the login page again after logging in"
**Solution:** This was a bug in the PrivateRoute component. It only checked localStorage but the app uses sessionStorage by default (unless "Remember me" is checked). **Fixed now!**

### "Cannot access events"
1. Make sure you're logged in
2. Navigate to: `http://localhost:5173/events`
3. Check browser console for errors

### "Services not responding"
1. Check all services are running: `Get-NetTCPConnection -State Listen | Where-Object {$_.LocalPort -gt 8000 -and $_.LocalPort -lt 9000}`
2. Restart services: `.\start-all-services.ps1`
3. Set JAVA_HOME: `$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"`

---

## 📝 Notes

- The **home page is intentionally minimal** - it's just a landing page
- **Main features are in `/events` and `/dashboard`**
- User data is stored in **sessionStorage by default**, localStorage only if "Remember me" is checked
- All routes except login/register/forgot-password require authentication
- JWT tokens expire after 24 hours (configurable)

---

## 🎨 UI Components

### Available Components:
- `EventCard` - Event display card
- `EventDetails` - Detailed event view
- `EventManagement` - Admin event CRUD
- `EventSearch` - Search/filter sidebar
- `EventStats` - Analytics charts
- `UserProfile` - User profile editor
- `ReservationHistory` - User reservations
- `NotificationList` - Notification center
- `ManagerCalendar` - Event calendar
- `PromotionManagement` - Promotion admin

---

**Last Updated:** February 11, 2026
