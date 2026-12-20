# Product Discovery & Intelligent Search Platform

An intelligent product discovery platform built with **Java Spring Boot** and **React**. It provides fast product search, autocomplete suggestions, typo tolerance, and relevant product filtering and sorting.

## Features

- **Intelligent Search:** Custom inverted index for efficient product searching.
- **BM25 Ranking:** Ranks search results based on relevance.
- **Autocomplete:** Provides product suggestions while typing.
- **Typo Tolerance:** Handles minor spelling mistakes in search queries.
- **Product Filtering:** Filter products by category, brand, and price range.
- **Sorting:** Sort products by price.
- **Pagination:** Browse products across multiple pages.
- **Product Display:** Shows product images, names, and prices.

## Tech Stack

### Backend
- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Redis
- Maven

### Frontend
- React
- Vite
- JavaScript
- CSS

### Search Technologies
- Inverted Index
- BM25 Ranking Algorithm
- Trie-based Autocomplete
- Levenshtein Distance for Typo Tolerance

## Project Architecture

```text
product-discovery/
│
├── src/
│   └── main/
│       └── java/
│           └── .../
│
├── frontend/
│   ├── src/
│   ├── package.json
│   └── ...
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Prerequisites

Make sure you have the following installed:

- Java 21 or later
- Node.js and npm
- PostgreSQL
- Redis

## Getting Started

### 1. Clone the Repository

```bash
git clone <your-repository-url>
cd product-discovery
```

### 2. Configure the Database

Create a PostgreSQL database named:

```sql
CREATE DATABASE product_discovery;
```

Configure your PostgreSQL and Redis connection settings in the backend application configuration.

### 3. Run the Backend

From the project root:

```bash
.\mvnw.cmd spring-boot:run
```

### 4. Run the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Open the local URL displayed by Vite, usually:

```text
http://localhost:5173
```

## Running Tests

Run the backend test suite from the project root:

```bash
.\mvnw.cmd clean test
```

## Search Implementation

The platform combines multiple search techniques:

1. The inverted index retrieves products matching search terms.
2. BM25 provides relevance-based ranking.
3. Trie-based autocomplete suggests products as users type.
4. Typo tolerance uses Levenshtein distance to handle small spelling mistakes.

## Screenshots

Screenshots of the application can be added here to demonstrate the homepage, search experience, autocomplete, and filtering features.

## Future Improvements

Additional improvements may be considered after the current core implementation is complete.

## Author

Developed as a portfolio project demonstrating full-stack development and intelligent search implementation.