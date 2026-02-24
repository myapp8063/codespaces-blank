# Web Automation IDE - Development Plan

**Project Name:** SeleniumIDE Pro (or similar)  
**Date Created:** February 20, 2026  
**Objective:** Build a standalone IDE for UI and API automation testing using Selenium + Java POM pattern, bundled as an EXE installer.

---

## Current status (as of 2026-02-22)

This document and the project plan are being actively tracked. Below is the current, high-level status pulled from our tracked todo list:

- Define next-phase goals with user — COMPLETED (we defined and agreed an initial tracked todo list)
- Run project build and tests — NOT STARTED
- Add/Improve Preferences persistence and UI — NOT STARTED
- Improve project scaffolding — NOT STARTED
- Add unit/integration tests for core modules — NOT STARTED
- Update docs and development guides — NOT STARTED
- Prepare release notes and version bump — NOT STARTED

Next immediate action: run the Maven build and tests for the workspace modules (`selenium-ide` and `sample-selenium`) and report Build/Lint/Test gates. If you prefer a different next step, tell me which todo to start and I'll begin.


## 1. Executive Summary

This is a comprehensive, professional-grade test automation IDE that empowers users to:
- Create and manage automated UI tests for web applications
- Auto-generate a complete **Hybrid Framework** (POM + Data-Driven + Keyword-Driven hybrid approach)
- Get pre-configured project structure with all necessary files and folders
- Design tests using Page Object Model (POM) pattern without extensive coding
- Execute tests with integrated Selenium WebDriver
- Generate **professional PDF reports** with embedded screenshots and step-by-step pass/fail status
- Ship as a standalone desktop application (Windows EXE)

---

## 2. Technology Stack Recommendation

### Frontend/UI
- **JavaFX 21+** (modern, native look-and-feel, no external dependencies)
  - Alternative: Electron + Node.js (if you prefer web-based approach)
- **SceneBuilder** for UI design (optional visual editor)

### Backend/Core
- **Java 17+** (latest LTS)
- **Spring Boot 3.x** (optional, for modularity)
- **Maven or Gradle** (build tool)

### Automation Engine
- **Selenium 4.x** with WebDriver Manager
- **WebdriverManager** (automatic driver management)
- **JUnit 5** (testing framework)
- **TestNG** (alternative for more advanced reporting)

### Database/Storage
- **SQLite 3** (embedded, file-based, zero-config, bundled with EXE)
  - No separate installation required
  - JDBC driver (`sqlite-jdbc`) included as Maven dependency
  - Automatically bundled in final EXE via JPackage
  - Database files stored locally in project/config directory
- **Alternative**: H2 (if needed in future)

### Reporting
- **iText 7** or **Apache PDFBox** (PDF generation with embedded images)
- **Allure Reports** (professional, visually appealing, with screenshots)
- **WebMarkupContainer** (for detailed HTML reports embedded in PDF)
- **JFreeChart** or **XChart** (embedded charts in reports)
- **Thymeleaf** (template engine for report generation)

### Packaging & Distribution
- **JPackage** (Java 17+, native bundling)
- **NSIS** (open-source installer)
- **Advanced Installer** (commercial, easier)
- **Inno Setup** (free, alternative)

### Version Control & Build
- **Git** (already available)
- **Maven/Gradle** (with CI/CD ready structure)

---

## 3. Project Architecture

### IDE Application Structure:
```
SeleniumIDE/
├── core/                         # Main IDE application
│   ├── src/main/java
│   │   └── com/seleniumide
│   │       ├── ui/               # JavaFX UI components
│   │       ├── engine/           # Selenium execution engine
│   │       ├── project/          # Project management
│   │       ├── pom/              # POM generator & manager
│   │       ├── testcase/         # Test case model & editor
│   │       ├── reporting/        # Report generation with PDF
│   │       ├── framework/        # Hybrid framework generator
│   │       ├── settings/         # Configuration management
│   │       └── utils/            # Helper utilities
│   └── src/test/java
├── automation-engine/            # Separate module for test execution
├── pom-generator/                # POM pattern code generator
├── framework-templates/          # Hybrid framework templates
├── installer/                    # Packaging & installer scripts
└── documentation/                # User guides, API docs
```

### Hybrid Framework Template (Auto-Generated for Each Project):
```
TestProject_XYZ/
├── src/
│   ├── main/java/com/company/automation/
│   │   ├── config/
│   │   │   ├── ConfigManager.java          # Configuration handler
│   │   │   ├── DriverFactory.java          # WebDriver initialization
│   │   │   └── config.properties           # Environment configs
│   │   ├── pages/                          # Page Object Model classes
│   │   │   ├── BasePage.java               # Base page class
│   │   │   ├── LoginPage.java              # Generated page objects
│   │   │   └── DashboardPage.java
│   │   ├── keywords/                       # Custom keywords/methods
│   │   │   └── CommonKeywords.java
│   │   ├── listeners/
│   │   │   ├── TestListener.java           # Screenshot on failure
│   │   │   └── RetryListener.java          # Retry mechanism
│   │   ├── models/
│   │   │   └── TestData.java               # POJO classes
│   │   ├── utils/
│   │   │   ├── Log4jUtil.java              # Logging utility
│   │   │   ├── ExcelUtil.java              # Excel data reading
│   │   │   ├── ScreenshotUtil.java         # Screenshot capture
│   │   │   └── ReportUtil.java             # Report generation
│   │   └── AppConstants.java               # Constants
│   ├── test/java/com/company/automation/
│   │   ├── testcases/
│   │   │   └── LoginTest.java              # Test files
│   │   └── BaseTest.java                   # Base test class with setup/teardown
│   └── test/resources/
│       ├── testdata/
│       │   ├── LoginTestData.xlsx          # Test data files
│       │   └── Users.csv
│       └── config/
│           └── config.properties
├── reports/                        # Output reports directory
│   └── Screenshots/                # Screenshot folder
├── pom.xml                         # Maven configuration (pre-configured)
├── log4j.properties                # Logging configuration
└── README.md
```


---

## 4. Core Components & Features

### 4.1 Project Management & Framework Generation
- [x] Create new test projects
- [x] **Auto-generate complete hybrid framework** (upon project creation)
- [x] Pre-configured folder structure with all necessary files
- [x] Pre-built Maven pom.xml with all dependencies
- [x] Auto-generated base classes (BasePage, BaseTest)
- [x] Configuration files (config.properties, log4j.properties)
- [x] Manage multiple projects
- [x] Project settings (browser, timeouts, drivers)
- [x] Import/Export projects
- [x] Version control integration (Git)

### 4.2 Test Case Designer
- [x] Visual test case builder (drag-and-drop actions)
- [x] Action library (Click, Type, Assert, Wait, etc.)
- [x] Parameterization & data-driven testing
- [x] Test data management (CSV, Excel support)
- [x] Scenario/Suite management
- [x] Automatic Java test file generation (TestNG/JUnit compatible)

### 4.3 Page Object Model (POM)
- [x] POM Generator from live web inspection
- [x] Element locator identification
- [x] Auto-generate Page classes (Java code)
- [x] POM editor with code preview
- [x] Reusable element repository

### 4.4 Automation Engine
- [x] Multi-browser support (Chrome, Firefox, Edge, Safari)
- [x] Headless execution mode
- [x] Parallel test execution
- [x] Screenshot capture on failure
- [x] Retry mechanism for flaky tests
- [x] Video recording (optional)

### 4.5 Reporting & Analytics
- [x] **PDF Report Generation** with embedded screenshots
- [x] **Step-by-step pass/fail status** in reports
- [x] Screenshot capture on each action and failure
- [x] Real-time test execution dashboard
- [x] HTML/PDF test reports (Allure-style + custom PDF)
- [x] Test execution history
- [x] Pass/Fail graphs and statistics
- [x] Failure root cause analysis
- [x] Export reports in multiple formats
- [x] Email report delivery (optional)
- [x] Detailed logs embedded in reports

**PDF Report Contents:**
- Test Summary (Total/Pass/Fail/Skip)
- Execution Timeline
- Each test case with steps
- Step status (PASS/FAIL/SKIP) with timestamp
- Screenshot for each action
- Error messages and stack traces (if any)
- Browser and environment details
- Execution time metrics
- Pass rate trends graph

### 4.6 Settings & Configuration
- [x] Global browser configurations
- [x] Timeout settings
- [x] Log levels and debug modes
- [x] Screenshot/Video capture settings
- [x] Proxy configuration
- [x] User preferences (theme, language)

### 4.7 API Testing (Future Expansion)
- [x] REST API testing
- [x] GraphQL support
- [x] Request builder
- [x] Response validation
- [x] Chaining API calls with UI tests

---

## 5. Development Phases

### **Phase 1: Foundation & Project Setup (Weeks 1-2)**
**Objective:** Establish project structure, technology setup, and basic IDE skeleton

**Tasks:**
- [ ] Initialize Maven/Gradle project structure
- [ ] Set up GitHub repository with .gitignore
- [ ] Create CI/CD pipeline (GitHub Actions)
- [ ] Set up logging framework (SLF4J + Logback)
- [ ] Create basic JavaFX application shell
- [ ] Add sqlite-jdbc dependency to pom.xml (embedded, zero-config)
- [ ] Design database schema (SQLite)
- [ ] Initialize project configuration management

**Deliverables:**
- Working IDE launcher with empty main window
- Database schema created
- Build pipeline operational
- Development environment documented
- **Note:** SQLite will be automatically bundled in the final EXE (no user installation needed)

---

### **Phase 2: Core IDE UI Framework (Weeks 3-5)**
**Objective:** Build the main IDE interface with all major panels

**Tasks:**
- [ ] Design IDE layout (menu bar, toolbar, panels)
- [ ] Implement Project Explorer panel
- [ ] Create Test Case Editor panel
- [ ] Build Test Execution panel
- [ ] Design Report Viewer panel
- [ ] Implement Settings/Preferences dialog
- [ ] Create status bar and logging console
- [ ] Implement dark/light theme support

**UI Components to Build:**
- Menu bar (File, Edit, View, Run, Tools, Help)
- Project tree view
- Properties panel
- Action palette
- Code editor with syntax highlighting
- Console output panel
- Test execution progress bar

**Deliverables:**
- Functional IDE interface
- All major panels working
- Theme switching operational
- Help documentation started

---

### **Phase 3: Hybrid Framework Generator (Weeks 6-8)**
**Objective:** Build framework template generation system that scaffolds a complete project structure

**Tasks:**
- [ ] Design framework template engine
- [ ] Create folder structure generator
- [ ] Generate Maven pom.xml with dependencies
- [ ] Generate base Java classes (BasePage, BaseTest, ConfigManager)
- [ ] Create configuration file templates (config.properties, log4j.properties)
- [ ] Generate utility classes (ScreenshotUtil, ExcelUtil, Log4j, ReportUtil)
- [ ] Create sample test class template
- [ ] Generate test data templates (Excel, CSV)
- [ ] Create .gitignore and README for projects
- [ ] Implement one-click project generation

**Generated Framework Includes:**
- POM pattern foundation
- Data-driven approach ready
- Keyword-driven capability
- Listener setup (for screenshots, retries)
- Logging infrastructure
- Report generation hooks
- Configuration management
- Utility helper methods

**Deliverables:**
- Complete project scaffolding functional
- Users can generate new project with one click
- All necessary files created automatically
- Project is immediately ready for test development
- Maven can compile and run generated projects

---

### **Phase 4: Project & Test Management System (Weeks 9-10)**
**Objective:** Implement test case management and data persistence

**Tasks:**
- [ ] Build Test Suite/Test Case model and manager
- [ ] Create scenario/step management system
- [ ] Implement file-based project serialization (JSON)
- [ ] Build recent projects management
- [ ] Implement test data management (CSV parsing)
- [ ] Add import/export functionality
- [ ] Create test templates for quick test creation
- [ ] Implement test case versioning

**Deliverables:**
- Test cases can be created and organized
- Project data persists properly
- Import/Export working for test cases
- Test templates available

---

### **Phase 5: Page Object Model (POM) Framework (Weeks 11-13)**
**Objective:** Build intelligent POM generator and manager

**Tasks:**
- [ ] Design element locator identification engine
- [ ] Create web element inspector/recorder
- [ ] Build POM code generator (Java source generation)
- [ ] Implement POM editor with live preview
- [ ] Create element locator repository
- [ ] Build xpath/CSS selector optimizer
- [ ] Add support for dynamic element handling
- [ ] Generate base page class templates
- [ ] Generate into framework's pages/ folder automatically

**Key Features:**
- Live web page inspection
- Automatic element locator suggestions
- One-click POM class generation
- Element naming conventions
- Reusable component library
- Direct integration with generated framework

**Deliverables:**
- Functional POM generator
- Generated Java code compilable
- Element repository operational
- Code output preview working
- Files saved to correct framework location

---

### **Phase 6: Action Library & Visual Test Builder (Weeks 14-16)**
**Objective:** Create the visual test case builder and action execution framework

**Tasks:**
- [ ] Design action abstraction layer (Click, Type, Assert, Wait, etc.)
- [ ] Build visual action palette/toolbox
- [ ] Implement drag-and-drop test case builder
- [ ] Create action parameter editor
- [ ] Build action recorder from live interaction
- [ ] Implement conditional actions (If/Else)
- [ ] Add loop support (For/While)
- [ ] Create action execution validation layer
- [ ] Generate TestNG/JUnit test code automatically
- [ ] Integrate with framework structure

**Standard Actions:**
- Click, Double-click, Right-click
- Type, Clear
- Select (dropdown, checkbox)
- Wait (Explicit, Implicit)
- Assert (Text, Element visible, etc.)
- Screenshot
- API call integration
- Database query execution

**Deliverables:**
- Visual test case designer working
- Action library complete
- Action recorder functional
- Test logic (conditions/loops) working
- Generated Java test files compilable

---

### **Phase 7: Selenium Integration & Execution Engine (Weeks 17-19)**
**Objective:** Integrate Selenium WebDriver and build test execution engine

**Tasks:**
- [ ] Create Selenium WebDriver wrapper layer
- [ ] Implement WebDriver manager (automatic driver download)
- [ ] Build execution engine with action interpretation
- [ ] Implement multi-browser execution
- [ ] Add headless mode support
- [ ] Create screenshot capture on each action
- [ ] Build screenshot capture on failure
- [ ] Create screenshot file naming and management
- [ ] Implement retry mechanism for flaky tests
- [ ] Implement parallel test execution
- [ ] Add logging and debugging support
- [ ] Create test execution status tracking
- [ ] Implement step-level status tracking (PASS/FAIL/SKIP)
- [ ] Store step status for report generation

**Supported Browsers:**
- Chrome/Chromium
- Firefox
- Edge
- Safari (macOS)

**Features:**
- Real-time execution status
- Variable store/context management
- Dynamic element waits
- Exception handling
- Test data injection
- Detailed step logging

**Deliverables:**
- Tests execute successfully on live web applications
- Multi-browser execution working
- Failure screenshots captured
- Step-level status tracked
- Logs properly generated

---

### **Phase 8: PDF Reporting with Screenshots & Step Status (Weeks 20-21)**
**Objective:** Create professional PDF reports with embedded screenshots and step-by-step pass/fail status

**Tasks:**
- [ ] Integrate iText 7 or PDFBox for PDF generation
- [ ] Build PDF report template with styling
- [ ] Implement screenshot embedding in PDF
- [ ] Create step-by-step report structure
- [ ] Add pass/fail status indicators for each step
- [ ] Include timestamps for each step
- [ ] Add error messages and logs to reports
- [ ] Implement screenshot compression for file size
- [ ] Create HTML dashboard report (alternate format)
- [ ] Build report customization options
- [ ] Implement report delivery (auto-save location)

**PDF Report Structure:**
- Cover page with test summary
- Executive summary (Total/Pass/Fail/Skip counts)
- Test execution timeline
- For each test case:
  - Test name and description
  - For each step:
    - Step name
    - Action performed
    - Status (PASS/FAIL/SKIP)
    - Timestamp
    - Screenshot (embedded)
    - Execution time
    - Error message (if failed)
  - Test summary (passed/failed steps)
- Browser and environment details
- System information
- Execution time metrics
- Overall statistics and graphs

**Features:**
- Professional PDF styling
- Embedded screenshots with compression
- Clear pass/fail indicators (green/red)
- Timestamp tracking
- Error details and stack traces
- Performance metrics
- Mobile-friendly layout
- Download/email report option

**Deliverables:**
- Professional PDF reports generated
- Step-level status visible in reports
- Screenshots embedded properly
- Reports are comprehensive and readable

---

### **Phase 9: Advanced Features & Utilities (Weeks 22-23)**
**Objective:** Add advanced automation and productivity features

**Tasks:**
- [ ] Implement API Testing module (REST client)
- [ ] Add Database query execution
- [ ] Create custom function/utility library
- [ ] Build keyboard shortcuts customization
- [ ] Implement search/replace in tests
- [ ] Add test script version control (Git integration)
- [ ] Create debugging breakpoints
- [ ] Add performance profiling
- [ ] Implement plugins/extensions framework

**Advanced Features:**
- Database assertions
- API integration tests
- Mobile web support (experimental)
- Custom Java assertions
- Macro recording
- Script templates

**Deliverables:**
- Advanced features integrated
- Extensibility framework ready
- Utilities operational

---

### **Phase 10: Interactive Inspector HUD (Weeks 24-25)**
**Objective:** Overhaul the Element Inspector to use a persistent, always-on-top HUD for a seamless and efficient element selection workflow.

**Tasks:**
- [ ] Re-architect Element Inspector to manage a persistent browser session.
- [ ] Create a new, separate Stage for the HUD, configured to be always-on-top.
- [ ] Position the HUD on the left 1/3 of the screen and the browser on the right 2/3.
- [ ] Inject JavaScript to listen for right-clicks to capture elements, replacing the old hover-and-click method.
- [ ] Implement a live data-relay mechanism from the HUD back to the main IDE's Page Object editor.
- [ ] Pre-fill the inspector's URL field from the project's `config.properties`.

**Deliverables:**
- A highly efficient, non-blocking element inspection workflow.
- A persistent browser that removes the need for repeated logins.
- An intuitive right-click-to-capture interaction model.
- Real-time synchronization between the Inspector HUD and the Page Object editor.

---

### **Phase 11: Installer & Packaging (Weeks 26-27)**
**Objective:** Create production-ready installer and distribution packages

**Tasks:**
- [ ] Use JPackage to create native executable
- [ ] Create NSIS installer script
- [ ] Add uninstaller with cleanup
- [ ] Create desktop shortcuts
- [ ] Build portable version (optional)
- [ ] Create system requirements check
- [ ] Implement auto-update mechanism (optional)
- [ ] Sign executable (optional, for enterprise)
- [ ] Create installer documentation

**Installer Features:**
- Automatic Java/JRE bundling
- SQLite JDBC driver bundled (no separate DB installation)
- Desktop icon creation
- Start menu shortcuts
- Uninstall support
- System requirements validation
- Optional dependencies

**Deliverables:**
- Standalone EXE installer
- Portable ZIP version (optional)
- Installer documentation
- Update mechanism ready

---

### **Phase 11: Testing, Documentation & Release (Weeks 26-27)**
**Objective:** QA, documentation, and production release

**Tasks:**
- [ ] Comprehensive QA testing (all features)
- [ ] Performance testing and optimization
- [ ] Security audit (if needed)
- [ ] Create user manual (PDF)
- [ ] Write API documentation (for extensibility)
- [ ] Create video tutorials
- [ ] Build FAQ section
- [ ] Create troubleshooting guide
- [ ] Deploy to production/release platforms
- [ ] Set up community support (GitHub Issues, Discussions)

**Documentation to Create:**
- Installation Guide
- Quick Start Tutorial
- Feature User Guide
- API/Extension Documentation
- Troubleshooting Guide
- FAQ
- Video Tutorials (5-10 key features)

**Deliverables:**
- Production-ready release
- Comprehensive documentation
- Community support channels
- Beta feedback incorporation

---

## 6. Development Milestones & Timeline

| Phase | Duration | Key Deliverable | Status |
|-------|----------|-----------------|--------|
| 1. Foundation | 2 weeks | Project structure, Build pipeline | Not Started |
| 2. UI Framework | 3 weeks | IDE shell with main panels | Not Started |
| 3. Framework Generator | 3 weeks | Hybrid framework scaffolding | Not Started |
| 4. Project Mgmt | 2 weeks | Project & test case management | Not Started |
| 5. POM Framework | 3 weeks | POM generator, element repository | Not Started |
| 6. Action Library | 3 weeks | Visual test builder, action library | Not Started |
| 7. Selenium Engine | 3 weeks | Test execution, multi-browser support | Not Started |
| 8. PDF Reporting | 2 weeks | PDF with screenshots & step status | Not Started |
| 9. Advanced Features | 2 weeks | API testing, advanced utilities | Not Started |
| 10. Installer | 2 weeks | EXE installer, packaging | Not Started |
| 11. QA & Release | 2 weeks | Testing, docs, production release | Not Started |

**Total Estimated Duration:** 27 weeks (~6.5 months)

---

## 7. Success Criteria

- [ ] IDE launches and runs on Windows (EXE)
- [ ] Users can create test projects via GUI
- [ ] Complete hybrid framework is auto-generated for each project
- [ ] Generated framework is immediately ready for test development
- [ ] Tests can be executed against real web applications
- [ ] PDF reports generated with embedded screenshots
- [ ] Step-level pass/fail status visible in reports
- [ ] Multi-browser execution works
- [ ] POM pattern fully supported and code-generated
- [ ] Installer works on clean Windows machines
- [ ] User documentation is comprehensive
- [ ] Performance is acceptable (test execution < 2x vs direct Selenium)
- [ ] Community feedback is positive

---

## 8. Risk Assessment & Mitigation

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|-----------|
| Scope Creep | High | High | Stick to MVP features, defer nice-to-haves |
| Technical Challenges (Selenium versioning) | Medium | Medium | Regular Selenium updates, compatibility testing |
| Performance Issues | Medium | Medium | Performance profiling, optimization phase |
| User Adoption | Medium | Medium | Strong documentation, active community support |
| Installer Complexity | Low | Low | Use proven tools (JPackage + NSIS) |

---

## 9. Getting Started Checklist

- [ ] Create GitHub repository
- [ ] Set up Maven/Gradle project
- [ ] Initialize database schema
- [ ] Create basic JavaFX project
- [ ] Set up CI/CD pipeline
- [ ] Document development environment setup
- [ ] Create test strategy document
- [ ] Set up issue tracking
- [ ] Establish coding standards
- [ ] Plan first sprint (Phase 1)

---

## 10. Future Enhancements (Post-MVP)

- Mobile web and native app automation (Appium)
- Cloud execution (BrowserStack, Sauce Labs integration)
- AI-powered test suggestion and optimization
- Machine learning for flaky test detection
- Multi-language support (French, Chinese, etc.)
- Enterprise features (AD integration, SSO)
- Test case repository/marketplace
- Integrated test management integration (Jira, TestRail)
- Load testing integration
- Accessibility testing module

---

## 11. References & Resources

- [Selenium Documentation](https://www.selenium.dev/documentation/)
- [JavaFX Official Docs](https://openjfx.io/)
- [JPackage Documentation](https://docs.oracle.com/en/java/javase/17/jpackage/overview.html)
- [Allure Reports](https://docs.qameta.io/allure/)
- [Maven Guide](https://maven.apache.org/guides/)
- [Best POM Practices](https://www.saucelabs.com/resources/articles/page-object-model)

---

## 12. Technical Notes & FAQ

### SQLite Database - Deployment Strategy

**Q: Will users need to install SQLite separately?**  
**A: No.** SQLite is fully embedded and bundled with the EXE.

**How it works:**
1. **Maven Dependency**: `sqlite-jdbc` JAR is added to pom.xml (small ~6MB)
2. **Automatic Bundling**: JPackage includes all JAR files when creating the EXE
3. **File-Based**: SQLite has no server component - runs within the IDE process
4. **Zero Configuration**: Database files are created automatically in:
   - `%APPDATA%/SeleniumIDE/` (for IDE config)
   - `<ProjectFolder>/database/` (for project-specific data)
5. **Installation**: Just run the EXE installer - SQLite comes with it

**Advantages:**
- ✓ Single-file deployment (only EXE needed)
- ✓ No external dependencies
- ✓ No setup complexity
- ✓ Works offline
- ✓ Database files portable with the IDE

**Database Files Location:**
```
User's Computer
├── C:\Program Files\SeleniumIDE\           (IDE installation)
├── %APPDATA%\SeleniumIDE\                  (IDE config DB)
└── C:\Users\User\Documents\MyTestProject\  (Project DB)
```

### Packaging & Distribution

**Final EXE Size Estimate:**
- Java Runtime (JRE 17 trimmed): ~140-160MB
- IDE Application + Libraries: ~70-90MB
- SQLite JDBC: ~6-8MB
- **Total EXE Installer: ~220-250MB**
- **Post-Installation Footprint: ~500-600MB**

**Development Environment Requirements:**
- 3GB free space (Maven cache ~1GB, builds ~1GB, workspace ~1GB)
- First build downloads ~500MB of dependencies

**End User Requirements:**
- 500MB free disk space for installation
- No additional software needed (JRE bundled)

---

## 13. Contact & Questions

For questions about this development plan, please:
1. Check the FAQ section
2. Open a GitHub issue
3. Refer to the detailed phase documentation

---

**Last Updated:** February 20, 2026  
**Version:** 1.1 (Updated with SQLite deployment strategy)  
**Status:** Ready for Development
