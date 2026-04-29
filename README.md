# PLACIFY - Job Portal Management System

Placify is a modern, premium job portal designed to connect talented individuals with top employers. Built with Spring Boot and a glassmorphism dark-themed UI, it offers a seamless experience for Students, Employers, and Admins.

## Features

- **Premium UI:** Sleek glassmorphism dark theme with neon accents and smooth animations.
- **Multi-Role Support:** Dedicated dashboards for Students, Employers, and Admins.
- **Advanced Job Search:** Filter jobs by title, location, and category.
- **Multi-Step Application:** Professional job application flow with resume upload.
- **Job Categories:** Browse jobs across diverse sectors like IT, Marketing, Healthcare, etc.
- **Persistence:** Uses a file-based H2 database to ensure data remains permanent.

## Tech Stack

- **Backend:** Java Spring Boot 3.2.4
- **Security:** Spring Security (RBAC)
- **Database:** H2 (File-based)
- **Frontend:** Thymeleaf, HTML5, Vanilla CSS
- **Build Tool:** Maven

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/Mitzzz2005/JobPortal.git
   ```
2. Navigate to the project directory:
   ```bash
   cd JobPortal
   ```
3. Build the project:
   ```bash
   mvn clean install
   ```
4. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The application will be available at `http://localhost:8080`.

## License

This project is licensed under the MIT License.
