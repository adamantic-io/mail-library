#!/bin/bash

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

print_step() {
    echo -e "${GREEN}==>${NC} $1"
}

print_error() {
    echo -e "${RED}ERROR:${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}WARNING:${NC} $1"
}

setup_java() {
    print_step "Setting up Java environment..."

    # Check if SDKMAN is installed
    if [ -s "$HOME/.sdkman/bin/sdkman-init.sh" ]; then
        source "$HOME/.sdkman/bin/sdkman-init.sh"
        echo "  ✓ SDKMAN is installed"

        # Check current Java version
        CURRENT_JAVA=$(sdk current java 2>&1 | grep -o 'java [0-9]*\.[0-9]*\.[0-9]*' | awk '{print $2}' || echo "none")

        if [[ "$CURRENT_JAVA" == "none" ]] || [[ ! "$CURRENT_JAVA" =~ ^21\. ]]; then
            print_warning "Java 21 not set as current version"

            # Check if Java 21 is installed
            if sdk list java | grep -q "21.*-tem"; then
                print_step "Switching to Java 21..."
                sdk use java 21-tem
                echo "  ✓ Switched to Java 21"
            else
                print_step "Installing Java 21 (Temurin)..."
                sdk install java 21-tem
                sdk use java 21-tem
                echo "  ✓ Java 21 installed and activated"
            fi
        else
            echo "  ✓ Java 21 is already active (version: $CURRENT_JAVA)"
        fi
    else
        print_warning "SDKMAN not found, checking system Java..."

        if ! command -v java &> /dev/null; then
            print_error "Java is not installed"
            echo ""
            echo "Please install SDKMAN and Java 21:"
            echo "  curl -s 'https://get.sdkman.io' | bash"
            echo "  source ~/.sdkman/bin/sdkman-init.sh"
            echo "  sdk install java 21-tem"
            exit 1
        fi

        JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
        if [ "$JAVA_VERSION" -lt 21 ]; then
            print_error "Java 21 or higher is required (found: Java $JAVA_VERSION)"
            echo ""
            echo "Please install SDKMAN and Java 21:"
            echo "  curl -s 'https://get.sdkman.io' | bash"
            echo "  source ~/.sdkman/bin/sdkman-init.sh"
            echo "  sdk install java 21-tem"
            exit 1
        fi

        echo "  ✓ Java $JAVA_VERSION detected (system)"
    fi
}

echo ""
echo "🔨 Building mail-library..."
echo ""

setup_java

print_step "Building mail-library..."

# Check Maven wrapper
if [ ! -f "./mvnw" ]; then
    print_error "Maven wrapper (mvnw) not found"
    exit 1
fi

./mvnw clean install -DskipTests

echo ""
echo -e "${GREEN}✅ mail-library built and installed to ~/.m2/repository${NC}"
echo ""
echo "📦 Artifact installed:"
echo "   Group ID:    io.adamantic"
echo "   Artifact ID: mail-library"
echo "   Version:     0.1.0-SNAPSHOT"
echo ""
echo "💡 To use in your project, add this dependency:"
echo "   <dependency>"
echo "       <groupId>io.adamantic</groupId>"
echo "       <artifactId>mail-library</artifactId>"
echo "       <version>0.1.0-SNAPSHOT</version>"
echo "   </dependency>"
echo ""
echo "🔧 Configuration via environment variables:"
echo "   ===================== PROVIDER ======================"
echo "   MAIL_PROVIDER=mailgun|fake"
echo "   =================== FAKE_PROVIDER ==================="
echo "   FAKE_MAIL_FROM=noreply@example.com"
echo "   ====================== MAILGUN ======================"
echo "   MAILGUN_FROM=noreply@example.com"
echo "   MAILGUN_API_KEY=your-key"
echo "   MAILGUN_DOMAIN=mg.example.com"
echo "   MAILGUN_BASE_URL=your-mailgun-base-url"
echo "   MAILGUN_SUPPORT_URL=your-support-url"
echo "   MAILGUN_TIMEOUT=30s"
echo ""