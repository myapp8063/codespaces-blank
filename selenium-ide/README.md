# SeleniumIDE Pro - Phase 1 Foundation Setup

## Project Overview

SeleniumIDE Pro is a professional test automation IDE built with JavaFX, Selenium WebDriver, and SQLite. It provides users with a complete hybrid framework for UI and API automation testing.

## Phase 1: Foundation & Project Setup

This phase establishes the basic project structure, technology setup, and initial IDE skeleton.

### Project Structure

```
selenium-ide/
├── src/
│   ├── main/
│   │   ├── java/com/seleniumide/
│   │   │   ├── SeleniumIDEApplication.java    (Main entry point)
│   │   │   └── core/
│   │   │       └── database/
│   │   │           └── DatabaseManager.java   (SQLite management)
│   │   └── resources/
│   │       ├── logback.xml                   (Logging config)
│   │       ├── application.properties        (App config)
│   │       ├── styles/
│   │       │   └── application.css           (UI styles)
│   │       └── database/
│   │           └── schema.sql                (Database schema)
│   └── test/
│       ├── java/com/seleniumide/
│       └── resources/
├── .github/
│   └── workflows/                            (CI/CD pipelines)
├── docs/                                     (Documentation)
├── pom.xml                                   (Maven configuration)
└── .gitignore
```

## Technology Stack

### Core Technologies
- **Java 17+** - LTS version for long-term support
- **JavaFX 21** - Modern GUI framework for desktop application
- **Selenium WebDriver 4.15** - Web automation framework
- **SQLite 3** - Embedded database (bundled, zero-config)

### Build & Dependencies
- **Maven 3.8+** - Build and dependency management
- **SLF4J 2.0** - Logging facade
- **Logback 1.4** - Logging implementation
- **Apache Commons** - Utility libraries
- **Jackson** - JSON processing
- **iText 7** - PDF generation

### Optional Components (for extensions)
- **TestNG** - Advanced test framework
- **JUnit 5** - Unit testing
- **WebDriver Manager** - Automatic driver management

## Getting Started

### Prerequisites
- JDK 17 or higher
- Maven 3.8 or higher
- Git

### Installation & Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/selenium-ide.git
   cd selenium-ide
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn javafx:run
   ```
   
   Or using Java directly:
   ```bash
   java -jar target/selenium-ide.jar
   ```

### Development Setup

#### Using IntelliJ IDEA
1. Open the project folder
2. Maven should auto-configure
3. Right-click on `SeleniumIDEApplication.java` → Run

#### Using Eclipse
1. Import project as Maven project
2. Configure Java 17 as default runtime
3. Run as Java Application

#### Using VS Code
1. Install Java Extension Pack
2. Open the project
3. Run using Maven extension

## Configuration Files

### logback.xml
- Configures application logging
- Logs saved to `~/.seleniumide/logs/`
- Supports file rotation and error-specific logging
- Log levels: DEBUG, INFO, WARN, ERROR

### application.properties
- Application configuration
- Database settings
- Browser defaults
- UI preferences
- Report generation options

### schema.sql
- SQLite database schema
- 13 main tables for:
  - Project management
  - Test suite/case organization
  - Page Object Models
  - Web element locators
  - Test execution tracking
  - Test data management
  - User preferences

## Database

### SQLite Details
- **Embedded**: No server required
- **File-based**: Database stored as `.db` files
- **Location**: `~/.seleniumide/data/seleniumide.db`
- **Initialization**: Automatic on first run
- **Schema**: auto-created from `schema.sql`

### Database Tables

| Table | Purpose |
|-------|---------|
| projects | Stores test projects |
| test_suites | Organization of test cases |
| test_cases | Individual test cases |
| test_steps | Steps within each test |
| page_objects | Page Object Model classes |
| web_elements | Element locators |
| test_executions | Test run results |
| test_step_executions | Individual step results |
| test_data | Test data files and sets |
| user_preferences | User settings |
| configuration | Application configuration |

## Logging

### Log Files
- Main log: `~/.seleniumide/logs/selenium-ide.log`
- Error log: `~/.seleniumide/logs/selenium-ide-error.log`
- Auto-rotation: Archive after 10MB or 30 days
- Retention: 500MB total

### Log Levels
| Level | Usage |
|-------|-------|
| DEBUG | Development, detailed execution info |
| INFO | General application events |
| WARN | Warning conditions |
| ERROR | Error conditions and exceptions |

## Build Commands

```bash
# Clean build
mvn clean install

# Compile only
mvn compile

# Run tests
mvn test

# Package as JAR
mvn package

# Run the application
mvn javafx:run

# Build JAR with dependencies
mvn clean package assembly:single

# Create shadowed JAR (uber-jar)
mvn clean package shade:shade
```

## Project Dependencies

### Core Dependencies
- `org.openjfx:javafx-*` (v21) - UI Framework
- `org.seleniumhq.selenium:selenium-java` (v4.15) - Automation
- `org.xerial:sqlite-jdbc` (v3.44) - Database
- `org.slf4j:slf4j-api` (v2.0.9) - Logging
- `ch.qos.logback:logback-*` (v1.4.11) - Logging

### Optional Dependencies
- `io.github.bonigarcia:webdrivermanager` (v5.6.2) - Driver management
- `org.testng:testng` (v7.8.1) - Test framework
- `org.junit.jupiter:junit-jupiter` (v5.9.3) - Unit testing

## Next Steps (Phase 2)

After Phase 1 is complete, Phase 2 will focus on:
- Core IDE UI Framework
- Project Explorer panel
- Test Case Editor panel
- Test Execution panel
- Menu bar and toolbar implementation
- Dark/Light theme support

## Troubleshooting

### Issue: Build fails with Java version error
**Solution**: Ensure you have JDK 17+ installed
```bash
java -version
```

### Issue: SQLite driver not found
**Solution**: Run `mvn clean install` to download dependencies

### Issue: JavaFX modules not found
**Solution**: Maven javafx plugin should handle this automatically. If not:
```bash
mvn javafx:run
```

### Issue: Application won't start
**Check**:
1. Logs in `~/.seleniumide/logs/selenium-ide.log`
2. Ensure database directory exists
3. Check file permissions in `~/.seleniumide/`

## Development Guidelines

### Coding Standards
- Use Java naming conventions (camelCase for methods/variables)
- Add Javadoc for public methods
- Use SLF4j for logging
- Follow SOLID principles

### Commit Guidelines
- Use meaningful commit messages
- Commit frequently
- Reference issue numbers when applicable

### Testing
- Add unit tests for new functionality
- Run full test suite before committing
- Aim for >80% code coverage

## Resources

- [Selenium Documentation](https://www.selenium.dev/documentation/)
- [JavaFX Documentation](https://openjfx.io/javadoc/21/)
- [SQLite Documentation](https://www.sqlite.org/docs.html)
- [Maven Guide](https://maven.apache.org/guides/)
- [SLF4J Documentation](http://www.slf4j.org/)

## Contributing

See CONTRIBUTING.md for guidelines on contributing to this project.

## License

This project is licensed under the MIT License - see LICENSE file for details.

## Support

For issues, questions, and feature requests:
1. Check existing GitHub Issues
2. Create a new issue with detailed description
3. Provide logs from `~/.seleniumide/logs/`

---

**Phase 1 Status**: ✅ Foundation Setup Complete

**Next Phase**: Phase 2 - Core IDE UI Framework (Weeks 3-5)

**Last Updated**: February 20, 2026
