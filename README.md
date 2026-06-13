# CampusTrace - Smart Lost & Found System

CampusTrace is a full-stack Smart Lost & Found System designed for a college campus. The application helps students report lost items, report found items, search listed items, and discover possible matches between lost and found reports.

The system is built using React, Spring Boot, and SQL. It is designed as a practical campus-focused application that can later scale across multiple colleges.

## Project Overview

Students often lose personal belongings such as ID cards, wallets, keys, books, laptops, chargers, water bottles, bags, and other valuables on campus. Traditional lost and found systems usually depend on manual notice boards, WhatsApp groups, security desks, or office registers. These methods are slow, unstructured, and difficult to search.

CampusTrace solves this problem by providing a centralized digital platform where:

- Students can report lost items.
- Students or staff can report found items.
- Users can search and filter items.
- The system suggests possible matches between lost and found reports.
- Owners can contact the finder through a controlled workflow.
- Items can be marked as resolved after being returned.
- Admins can monitor reports and prevent misuse.

## Problem Understanding

The main problem is not only storing lost and found reports, but also identifying possible relationships between them.

For example:

```text
Lost report:
A student lost a black wallet near the library on June 10.

Found report:
Another student found a black wallet near the library on June 10.

Expected system behavior:
The system should suggest this as a possible match.
```

The system should reduce the time and effort required to reconnect lost belongings with their owners.

## Assumptions

- Each user belongs to a college or campus.
- Users must login before reporting or claiming items.
- A user may report both lost and found items.
- Admins or campus staff can review suspicious reports.
- Exact matching is not always possible, so the system suggests possible matches with a confidence score.
- Location may be entered from a predefined campus location list or as free text.
- Images are optional but improve matching accuracy.
- Final handover is handled offline after verification.

## Limitations and Constraints

- Matching is based on available user-provided information, so poor descriptions may reduce accuracy.
- The system does not guarantee ownership; it only suggests possible matches.
- Sensitive items such as ID cards or wallets require careful verification before return.
- Image-based matching is optional and can be added later.
- The first implementation uses SQL search and scoring logic, not advanced AI.

## Tech Stack

### Frontend

- React
- JavaScript
- CSS / responsive UI
- Axios or Fetch API
- Role-based screens for students and admins

### Backend

- Spring Boot
- Java 17
- Spring Web
- Spring Security
- Spring Data JPA
- REST APIs
- Validation

### Database

- SQL database
- MySQL or PostgreSQL
- Relational schema with indexes for search and matching

## Core Features

### Student Features

- Register and login
- Report a lost item
- Report a found item
- Upload item image
- Search lost and found items
- Filter by category, location, date, and status
- View item details
- View possible matches
- Claim a found item
- Mark an item as resolved
- Receive notifications for possible matches

### Admin Features

- View all lost and found reports
- Review reported or suspicious items
- Manage categories and campus locations
- Resolve disputes
- View system analytics
- Disable inappropriate or fake reports

### Matching Features

- Match lost items with found items
- Match based on category, keywords, color, location, and date
- Generate confidence score
- Show possible matches to the reporter
- Notify users when strong matches are found

## User Roles

### Student

Students can create reports, search items, view matches, claim items, and mark their reports as resolved.

### Admin

Admins manage the platform, moderate reports, verify disputes, and monitor system usage.

## Application Workflow

### Lost Item Workflow

```text
Student logs in
  -> Opens Report Lost Item page
  -> Enters item category, title, description, location, date/time, and optional image
  -> Submits report
  -> Backend stores lost item
  -> Matching service searches found items
  -> Possible matches are returned
  -> Student can view matching found items
```

### Found Item Workflow

```text
Student or staff logs in
  -> Opens Report Found Item page
  -> Enters item details
  -> Submits found item report
  -> Backend stores found item
  -> Matching service searches lost items
  -> Possible owners are suggested
  -> Reporter or admin can help resolve the item
```

### Claim Workflow

```text
Student sees a possible match
  -> Opens item details
  -> Clicks Claim Item
  -> Provides ownership proof
  -> Finder/admin reviews claim
  -> Claim is approved or rejected
  -> Item is marked as resolved after handover
```

### Admin Workflow

```text
Admin logs in
  -> Views dashboard
  -> Reviews unresolved reports
  -> Checks reported content
  -> Manages disputed claims
  -> Marks cases as resolved when verified
```

## Data Model

### Main Entities

#### User

| Field | Description |
|---|---|
| id | Unique user ID |
| name | Student or admin name |
| email | Login email |
| passwordHash | Encrypted password |
| role | STUDENT or ADMIN |
| collegeId | Associated college |
| phone | Optional contact number |
| createdAt | Account creation time |
| isActive | Account status |

#### College

| Field | Description |
|---|---|
| id | Unique college ID |
| name | College name |
| address | College address |
| createdAt | Created timestamp |

#### CampusLocation

| Field | Description |
|---|---|
| id | Unique location ID |
| collegeId | Related college |
| name | Location name, such as Library or Canteen |
| description | Optional location details |

#### Category

| Field | Description |
|---|---|
| id | Unique category ID |
| name | Wallet, ID Card, Laptop, Book, Keys, etc. |

#### ItemReport

| Field | Description |
|---|---|
| id | Unique item report ID |
| reportType | LOST or FOUND |
| title | Short item title |
| categoryId | Item category |
| description | Detailed description |
| color | Primary color |
| brand | Optional brand |
| locationId | Campus location |
| customLocation | Free text location |
| eventDateTime | Lost/found date and time |
| imageUrl | Optional item image |
| status | OPEN, CLAIMED, RESOLVED, REJECTED |
| reportedBy | User who created report |
| collegeId | College scope |
| createdAt | Report creation timestamp |
| updatedAt | Last update timestamp |

#### MatchSuggestion

| Field | Description |
|---|---|
| id | Unique match ID |
| lostItemId | Lost item report |
| foundItemId | Found item report |
| score | Match confidence score |
| reason | Explanation of why it matched |
| status | SUGGESTED, ACCEPTED, REJECTED |
| createdAt | Match creation timestamp |

#### Claim

| Field | Description |
|---|---|
| id | Unique claim ID |
| itemReportId | Found item being claimed |
| claimantId | User claiming the item |
| proofText | Ownership proof |
| status | PENDING, APPROVED, REJECTED |
| reviewedBy | Admin or finder |
| createdAt | Claim creation time |

#### Notification

| Field | Description |
|---|---|
| id | Unique notification ID |
| userId | Recipient |
| title | Notification title |
| message | Notification message |
| isRead | Read status |
| relatedEntityId | Item, match, or claim reference |
| createdAt | Created timestamp |

## Entity Relationships

```text
College 1 -> many Users
College 1 -> many CampusLocations
College 1 -> many ItemReports

User 1 -> many ItemReports
User 1 -> many Claims
User 1 -> many Notifications

Category 1 -> many ItemReports
CampusLocation 1 -> many ItemReports

ItemReport LOST 1 -> many MatchSuggestions
ItemReport FOUND 1 -> many MatchSuggestions

ItemReport 1 -> many Claims
```

## API Design

Base URL:

```text
http://localhost:8080/api
```

### Authentication APIs

#### Register User

```http
POST /auth/register
```

Request:

```json
{
  "name": "Rahul Kumar",
  "email": "rahul@example.com",
  "password": "password123",
  "collegeId": 1
}
```

Response:

```json
{
  "id": 10,
  "name": "Rahul Kumar",
  "email": "rahul@example.com",
  "role": "STUDENT"
}
```

Validation:

- Name is required.
- Email must be valid and unique.
- Password must be at least 8 characters.
- College ID must exist.

#### Login

```http
POST /auth/login
```

Request:

```json
{
  "email": "rahul@example.com",
  "password": "password123"
}
```

Response:

```json
{
  "accessToken": "jwt-token",
  "user": {
    "id": 10,
    "name": "Rahul Kumar",
    "role": "STUDENT"
  }
}
```

## Item APIs

### Create Lost Item

```http
POST /items/lost
```

Request:

```json
{
  "title": "Black Wallet",
  "categoryId": 2,
  "description": "Black leather wallet with college ID card inside",
  "color": "Black",
  "brand": "Wildhorn",
  "locationId": 3,
  "customLocation": "Near library entrance",
  "eventDateTime": "2026-06-10T14:30:00"
}
```

Response:

```json
{
  "id": 101,
  "reportType": "LOST",
  "title": "Black Wallet",
  "status": "OPEN",
  "possibleMatches": [
    {
      "foundItemId": 204,
      "score": 86,
      "reason": "Same category, similar color, nearby location, close date"
    }
  ]
}
```

Validation:

- Title is required.
- Category is required.
- Description is required.
- Date/time is required.
- Date cannot be in the far future.

### Create Found Item

```http
POST /items/found
```

Request:

```json
{
  "title": "Found Black Wallet",
  "categoryId": 2,
  "description": "A black wallet found near library entrance",
  "color": "Black",
  "locationId": 3,
  "eventDateTime": "2026-06-10T15:00:00"
}
```

Response:

```json
{
  "id": 204,
  "reportType": "FOUND",
  "title": "Found Black Wallet",
  "status": "OPEN",
  "possibleMatches": [
    {
      "lostItemId": 101,
      "score": 86,
      "reason": "Same category, similar color, nearby location, close date"
    }
  ]
}
```

### Search Items

```http
GET /items?type=LOST&categoryId=2&locationId=3&keyword=wallet&status=OPEN
```

Response:

```json
{
  "items": [
    {
      "id": 101,
      "reportType": "LOST",
      "title": "Black Wallet",
      "category": "Wallet",
      "location": "Library",
      "status": "OPEN"
    }
  ],
  "page": 0,
  "size": 10,
  "total": 1
}
```

### View Item Details

```http
GET /items/{id}
```

Response:

```json
{
  "id": 101,
  "reportType": "LOST",
  "title": "Black Wallet",
  "description": "Black leather wallet with college ID card inside",
  "category": "Wallet",
  "location": "Library",
  "status": "OPEN",
  "reportedBy": "Rahul Kumar",
  "createdAt": "2026-06-10T15:10:00"
}
```

### Get Possible Matches

```http
GET /items/{id}/matches
```

Response:

```json
{
  "itemId": 101,
  "matches": [
    {
      "matchedItemId": 204,
      "score": 86,
      "reason": "Same category, similar color, nearby location, close date",
      "status": "SUGGESTED"
    }
  ]
}
```

### Update Item Status

```http
PATCH /items/{id}/status
```

Request:

```json
{
  "status": "RESOLVED"
}
```

Response:

```json
{
  "id": 101,
  "status": "RESOLVED"
}
```

## Claim APIs

### Create Claim

```http
POST /claims
```

Request:

```json
{
  "itemReportId": 204,
  "proofText": "My college ID and ATM card are inside the wallet."
}
```

Response:

```json
{
  "id": 301,
  "status": "PENDING",
  "message": "Claim submitted for review"
}
```

### Review Claim

```http
PATCH /claims/{id}/review
```

Request:

```json
{
  "status": "APPROVED"
}
```

Response:

```json
{
  "id": 301,
  "status": "APPROVED"
}
```

## Matching Logic

The matching engine compares lost reports with found reports. It calculates a score from 0 to 100.

### Matching Factors

| Factor | Weight |
|---|---:|
| Same category | 30 |
| Similar title/description keywords | 25 |
| Same or nearby location | 20 |
| Close date/time | 15 |
| Same color/brand | 10 |

### Example Score Calculation

Lost item:

```text
Black wallet near library on June 10
```

Found item:

```text
Black wallet found at library entrance on June 10
```

Score:

```text
Category match: 30
Keyword match: 23
Location match: 20
Date match: 15
Color match: 10
Total: 98
```

### Matching Algorithm

```text
When a lost item is created:
  1. Fetch open found items from the same college.
  2. Filter by same or similar category.
  3. Compare title and description keywords.
  4. Compare color and brand if available.
  5. Compare campus location.
  6. Compare lost/found date.
  7. Calculate confidence score.
  8. Store matches above threshold.
  9. Notify users for strong matches.
```

Suggested thresholds:

```text
Score >= 80: Strong match
Score 60-79: Possible match
Score < 60: Ignore or low priority
```

## Architecture

```text
React Frontend
  -> Student Dashboard
  -> Admin Dashboard
  -> Lost/Found Forms
  -> Search and Match Screens

Spring Boot Backend
  -> Auth Controller
  -> Item Controller
  -> Match Controller
  -> Claim Controller
  -> Admin Controller

Service Layer
  -> Auth Service
  -> Item Service
  -> Matching Service
  -> Claim Service
  -> Notification Service

Database Layer
  -> JPA Repositories
  -> SQL Database

MySQL Database
  -> Users
  -> Items
  -> Matches
  -> Claims
  -> Notifications
```

## Backend Package Structure

```text
src/main/java/com/campustrace/
  config/
  controller/
  dto/
  entity/
  exception/
  repository/
  security/
  service/
  CampusTraceApplication.java
```

## Frontend Structure

```text
src/
  components/
  pages/
  services/
  hooks/
  context/
  utils/
  App.jsx
  main.jsx
```

## Database Tables

Recommended SQL tables:

- `colleges`
- `users`
- `campus_locations`
- `categories`
- `item_reports`
- `match_suggestions`
- `claims`
- `notifications`
- `audit_logs`

## Scalability Considerations

If the system is adopted by 50 colleges and 10,000 students, the following improvements should be introduced.

### Multi-College Support

Every major table should include `college_id`.

This ensures:

- Data separation between colleges
- Faster college-specific search
- Easier admin management

### Search Optimization

Potential bottleneck:

- Searching item descriptions and matching against thousands of records.

Improvements:

- Add indexes on `college_id`, `category_id`, `location_id`, `status`, and `event_date_time`.
- Use full-text search for title and description.
- Introduce Elasticsearch/OpenSearch for advanced search if traffic grows.

### Matching Optimization

Potential bottleneck:

- Running match logic against too many records.

Improvements:

- Match only unresolved opposite-type items.
- Match only items from the same college.
- Filter by category first.
- Filter by date range.
- Run matching asynchronously through a background job.
- Cache recent match results.

### File Storage

Potential bottleneck:

- Storing item images on the backend server.

Improvements:

- Store images in cloud object storage such as AWS S3.
- Store only image URLs in the database.
- Add image compression.

### Notifications

Potential bottleneck:

- Sending many notifications immediately during peak usage.

Improvements:

- Use message queues such as RabbitMQ or Kafka.
- Process notifications asynchronously.
- Add email batching.

### Database Scaling

Improvements:

- Add proper indexes.
- Use read replicas for analytics.
- Archive old resolved items.
- Add pagination for all list APIs.

## Security Considerations

- Passwords are stored using BCrypt.
- JWT is used for authentication.
- Role-based access control protects admin APIs.
- Users can only edit their own reports.
- Admin can moderate abusive or fake reports.
- Claim proof should not be publicly visible.
- Contact details should be hidden until a claim is accepted.

## How to Run the Project

### Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend URL:

```text
http://localhost:8080/api
```

### Frontend

```powershell
cd frontend
npm install
npm run dev
```

Frontend URL:

```text
http://localhost:3000
```

### Database

Create database:

```sql
CREATE DATABASE campustrace;
```

Example environment:

```text
DB_HOST=localhost
DB_PORT=3306
DB_NAME=campustrace
DB_USER=root
DB_PASS=your_password
```

## Example End-to-End Scenario

1. Rahul loses a black wallet near the library.
2. Rahul logs in and creates a lost item report.
3. Priya finds a black wallet near the library.
4. Priya logs in and creates a found item report.
5. The matching service compares both reports.
6. The system generates a match score of 86.
7. Rahul receives a possible match notification.
8. Rahul submits a claim with ownership proof.
9. Admin or finder verifies the claim.
10. The item is returned and marked as resolved.

## Project Status

CampusTrace is designed as a complete smart lost and found system with:

- Full solution design
- Role-based workflow
- REST API design
- SQL data model
- Matching logic
- Scalable architecture
- React frontend plan
- Spring Boot backend plan

The system can be implemented fully as a production-ready campus application by extending file storage, real-time notifications, and advanced search.

