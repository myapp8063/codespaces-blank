# Development Environment Setup

This document provides detailed instructions for setting up your development environment for SeleniumIDE Pro.

## System Requirements

### Minimum Requirements
- **OS**: Windows 7+, macOS 10.13+, or Linux (Ubuntu 18.04+)
- **RAM**: 4GB (8GB recommended)
- **Disk Space**: 3GB free space (Maven dependency cache ~1GB, builds ~1GB, workspace ~1GB)
- **Java**: JDK 17 or higher (LTS)
- **Maven**: 3.8.0 or higher

### Final Application Size (After EXE Packaging)
- **Installer EXE size**: ~250MB
- **Installed application size**: ~500MB
- **Runtime dependencies**: All bundled (no separate installation needed)

### Recommended Setup
- **OS**: Windows 10/11, macOS 12+, or Ubuntu 22.04+
- **RAM**: 8GB or higher
- **Disk Space**: 5GB free space
- **Java**: JDK 21 LTS
- **Maven**: Latest version
- **IDE**: IntelliJ IDEA 2023+ or VS Code with Java extensions

## Installation Steps

### Step 1: Install Java Development Kit (JDK)

#### Windows
1. Download JDK 21 from [oracle.com](https://www.oracle.com/java/technologies/downloads/)
2. Run the installer (.msi file)
3. Follow the installation wizard
4. Add JAVA_HOME to environment variables:
   - Right-click Computer → Properties
   - Click "Environment Variables"
   - New System Variable:
     - Name: `JAVA_HOME`
     - Value: `C:\Program Files\Java\jdk-21` (adjust path as needed)
5. Add to PATH: `%JAVA_HOME%\bin`
6. Verify installation:
   ```bash
   java -version
   javac -version
   ```

#### macOS
1. Install using Homebrew (recommended):
   ```bash
   brew install openjdk@21
   ```
2. Create symlink:
   ```bash
   sudo ln -sfn /usr/local/opt/openjdk@21/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-21.jdk
   ```
3. Verify:
   ```bash
   java -version
   ```

#### Linux (Ubuntu)
```bash
sudo apt update
sudo apt install openjdk-21-jdk
java -version
```

### Step 2: Install Maven

#### Windows
1. Download Maven 3.9+ from [maven.apache.org](https://maven.apache.org/download.cgi)
2. Extract to a permanent location (e.g., `C:\Apache\maven`)
3. Add to environment variables:
   - New System Variable:
     - Name: `MAVEN_HOME`
     - Value: `C:\Apache\maven`
   - Add to PATH: `%MAVEN_HOME%\bin`
4. Verify:
   ```bash
   mvn -version
   ```

#### macOS
```bash
brew install maven
mvn -version
```

#### Linux (Ubuntu)
```bash
sudo apt update
sudo apt install maven
mvn -version
```

### Step 3: Install Git

#### Windows
1. Download from [git-scm.com](https://git-scm.com/)
2. Run installer with default settings
3. Verify:
   ```bash
   git --version
   ```

#### macOS
```bash
brew install git
git --version
```

#### Linux (Ubuntu)
```bash
sudo apt install git
git --version
```

### Step 4: Clone and Setup Project

```bash
# Clone repository
git clone https://github.com/yourusername/selenium-ide.git
cd selenium-ide

# Build project
mvn clean install

# Verify build
ls target/
```

## IDE Setup

### IntelliJ IDEA

1. **Download**: Get from [jetbrains.com](https://www.jetbrains.com/idea/download/)
2. **Open Project**:
   - File → Open → Select `selenium-ide` directory
   - Select "Trust Project" when prompted
3. **Configure JDK**:
   - File → Project Structure
   - Project → SDK → Select JDK 17+
4. **Configure Maven**:
   - Settings → Build, Execution, Deployment → Maven
   - Maven home path should be auto-detected
5. **First Run**:
   - Right-click `SeleniumIDEApplication.java`
   - Select "Run"
   - Or press Shift + F10

### VS Code

1. **Download**: Get from [code.visualstudio.com](https://code.visualstudio.com/)
2. **Install Extensions**:
   - Extension Pack for Java (Microsoft)
   - Maven for Java (Microsoft)
   - Project Manager for Java (Microsoft)
3. **Open Project**:
   - File → Open Folder → Select `selenium-ide`
4. **Configure**:
   - VS Code should auto-detect Java and Maven
   - If not, check Settings → Java Configuration
5. **Run**:
   - Terminal → New Terminal
   - Run: `mvn javafx:run`

### Eclipse

1. **Download**: Get from [eclipse.org](https://www.eclipse.org/downloads/)
2. **Import Project**:
   - File → Import → Existing Maven Projects
   - Select `selenium-ide` folder
   - Click Finish
3. **Configure JDK**:
   - Window → Preferences → Java → Installed JREs
   - Add JDK 21 if not present
   - Set as default
4. **Run**:
   - Right-click project → Run As → Maven build
   - Goals: `javafx:run`

## Maven Commands

### Common Commands
```bash
# Clean and build
mvn clean install

# Compile only
mvn compile

# Run tests
mvn test

# Package as JAR
mvn package

# Run the application
mvn javafx:run

# Build with dependencies
mvn clean package assembly:single

# Generate documentation
mvn javadoc:javadoc

# Check for dependency issues
mvn dependency:tree
mvn dependency:check
```

### Debug Mode
```bash
# Run with debug output
mvn clean install -X

# Run with specific profile (if configured)
mvn clean install -P dev
```

## Configuration

### Local Development Settings

Create `~/.seleniumide/config/local.properties`:
```properties
# Development settings
logging.level=DEBUG
browser.headless=false
db.debug=true
ui.theme=light
```

### Environment Variables

Set for development:
```bash
# Linux/macOS
export JAVA_HOME=/usr/libexec/java_home -v 21
export MAVEN_HOME=/usr/local/opt/maven
export PATH=$JAVA_HOME/bin:$MAVEN_HOME/bin:$PATH

# Windows (Command Prompt)
set JAVA_HOME=C:\Program Files\Java\jdk-21
set MAVEN_HOME=C:\Apache\maven
set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%
```

## Database Setup

### SQLite Initial Setup

Directory: `~/.seleniumide/data/`

The application will:
1. Create directory if not exists
2. Create `seleniumide.db` on first run
3. Initialize schema automatically

### Manual Database Initialization

To reset database:
```bash
rm ~/.seleniumide/data/seleniumide.db
# Application will recreate on next run
```

## Logging

### Log Location
- **Main log**: `~/.seleniumide/logs/selenium-ide.log`
- **Error log**: `~/.seleniumide/logs/selenium-ide-error.log`

### View Logs (Real-time)
```bash
# Linux/macOS
tail -f ~/.seleniumide/logs/selenium-ide.log

# Windows
Get-Content $env:USERPROFILE\.seleniumide\logs\selenium-ide.log -Wait
```

## Debugging

### Enable Debug Logging
1. Modify `src/main/resources/logback.xml`
2. Change root level to `DEBUG`:
   ```xml
   <root level="DEBUG">
   ```
3. Rebuild and run

### Debug in IDE

**IntelliJ IDEA**:
- Set breakpoint (click line number)
- Right-click `SeleniumIDEApplication.java` → Debug

**VS Code**:
- Install Debugger for Java
- Set breakpoint
- F5 to start debugging

**Eclipse**:
- Set breakpoint
- Right-click → Debug As → Java Application

## Troubleshooting

### Problem: Maven build fails

**Solution**:
```bash
mvn clean install -U
# -U forces update of dependencies
```

### Problem: JavaFX modules not resolved

**Solution**:
```bash
mvn clean javafx:run
# Maven plugin should handle JavaFX setup
```

### Problem: SQLite not found

**Solution**:
```bash
# Ensure sqlite-jdbc dependency is loaded
mvn dependency:tree | grep sqlite
```

### Problem: Port already in use

**Solution**: Change port in `application.properties` or kill existing process

### Problem: Permission denied on Linux/macOS

**Solution**:
```bash
chmod +x ~/.seleniumide/
chmod +x ~/.seleniumide/logs/
```

## Performance Tips

1. **Increase Maven memory** (if build is slow):
   ```bash
   export MAVEN_OPTS="-Xmx1024m"
   ```

2. **Use local Maven repository**:
   ```bash
   # First build will download ~500MB of dependencies
   # Subsequent builds will be faster
   ```

3. **Enable parallel test execution**:
   ```bash
   mvn test -T 1C
   # 1 thread per core
   ```

## IDE Plugins/Extensions

### IntelliJ IDEA Recommended Plugins
- SonarLint (code quality)
- Checkstyle (code standards)
- FindBugs (bug detection)
- Maven Helper
- Google Java Format

### VS Code Recommended Extensions
- Debugger for Java
- Test Explorer UI
- Gradle for Java (optional)
- Code Settings Sync (optional)

## Git Workflow

```bash
# Create feature branch
git checkout -b feature/your-feature

# Make changes and commit
git add .
git commit -m "Add your feature"

# Push to remote
git push origin feature/your-feature

# Create pull request on GitHub
```

## CI/CD Verification

The project uses GitHub Actions for CI/CD:
- Builds on: Windows, macOS, Linux
- Java versions tested: 17, 21
- Automated tests run on each commit
- View results in GitHub Actions tab

## Next Steps

After environment setup:
1. Build the project: `mvn clean install`
2. Run the application: `mvn javafx:run`
3. Check logs: `tail -f ~/.seleniumide/logs/selenium-ide.log`
4. Start coding!

## Support

For environment setup issues:
1. Check system requirements above
2. Review troubleshooting section
3. Check GitHub Issues
4. Ask on community forum

---

**Last Updated**: February 20, 2026  
**Version**: 1.0
