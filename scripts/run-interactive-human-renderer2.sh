#!/usr/bin/env bash
# =============================================================================
# Bootstrap & Run Script (Bash / Linux) for:
#   one.empty3.games.InteractiveHumanRenderer2
#
# Runs from nothing:
#   1. Checks/installs git & curl/tar
#   2. Ensures JDK 25+ is available (auto-downloads portable Temurin JDK 25 if missing)
#   3. Clones https://github.com/manuelddahmen/empty3-desktop-ux.git if not in repo
#   4. Builds and runs one.empty3.games.InteractiveHumanRenderer2 via Gradle
#
# Usage:
#   ./run-interactive-human-renderer2.sh [--gui] [--zbuffer | --jogl] [--cli] [--batch]
# =============================================================================
set -euo pipefail

MAIN_CLASS="one.empty3.games.InteractiveHumanRenderer2"
REPO_URL="${EMPTY3_REPO_URL:-https://github.com/manuelddahmen/empty3-desktop-ux.git}"
TARGET_DIR="${EMPTY3_DIR:-$PWD/empty3-desktop-ux}"
REQUIRED_JAVA_MAJOR=25
JDK_INSTALL_DIR="${HOME}/.empty3/jdk-${REQUIRED_JAVA_MAJOR}"

APP_ARGS="${*:-"--gui --jogl"}"

echo "=================================================================="
echo " Empty3 Bootstrap — ${MAIN_CLASS}"
echo "=================================================================="

# 1. Check basic tools (git, curl, tar)
ensure_tool() {
    local cmd="$1"
    if ! command -v "$cmd" >/dev/null 2>&1; then
        echo "[INFO] '$cmd' not found. Attempting to install via package manager..."
        if command -v apt-get >/dev/null 2>&1; then
            sudo apt-get update && sudo apt-get install -y "$cmd"
        elif command -v dnf >/dev/null 2>&1; then
            sudo dnf install -y "$cmd"
        elif command -v pacman >/dev/null 2>&1; then
            sudo pacman -Sy --noconfirm "$cmd"
        elif command -v zypper >/dev/null 2>&1; then
            sudo zypper install -y "$cmd"
        else
            echo "[ERROR] Please install '$cmd' manually and re-run." >&2
            exit 1
        fi
    fi
}

ensure_tool git
ensure_tool curl
ensure_tool tar

# 2. Check Java version (requires JDK 25+)
get_java_major() {
    if command -v java >/dev/null 2>&1; then
        java -version 2>&1 | head -n 1 | sed -E 's/.*"([0-9]+).*/\1/' || echo "0"
    else
        echo "0"
    fi
}

install_portable_jdk() {
    echo "[INFO] Downloading portable OpenJDK ${REQUIRED_JAVA_MAJOR} into ${JDK_INSTALL_DIR}..."
    mkdir -p "${JDK_INSTALL_DIR}"

    local arch
    arch="$(uname -m)"
    case "$arch" in
        x86_64|amd64) arch="x64" ;;
        aarch64|arm64) arch="aarch64" ;;
        *) echo "[ERROR] Unsupported architecture: $arch" >&2; exit 1 ;;
    esac

    local os="linux"
    if [[ "$(uname -s)" == "Darwin" ]]; then
        os="mac"
    fi

    local archive="${JDK_INSTALL_DIR}/openjdk.tar.gz"
    local url_ga="https://api.adoptium.net/v3/binary/latest/${REQUIRED_JAVA_MAJOR}/ga/${os}/${arch}/jdk/hotspot/normal/eclipse"
    local url_ea="https://api.adoptium.net/v3/binary/latest/${REQUIRED_JAVA_MAJOR}/ea/${os}/${arch}/jdk/hotspot/normal/eclipse"

    if ! curl -fSL "${url_ga}" -o "${archive}" 2>/dev/null; then
        echo "[INFO] GA build not yet available on mirror, fetching EA build..."
        curl -fSL "${url_ea}" -o "${archive}"
    fi

    tar -xzf "${archive}" -C "${JDK_INSTALL_DIR}" --strip-components=1
    rm -f "${archive}"

    if [[ -d "${JDK_INSTALL_DIR}/Contents/Home" ]]; then
        export JAVA_HOME="${JDK_INSTALL_DIR}/Contents/Home"
    else
        export JAVA_HOME="${JDK_INSTALL_DIR}"
    fi
    export PATH="${JAVA_HOME}/bin:${PATH}"
}

JAVA_MAJOR="$(get_java_major)"
if [[ ! "${JAVA_MAJOR}" =~ ^[0-9]+$ ]] || (( JAVA_MAJOR < REQUIRED_JAVA_MAJOR )); then
    if [[ -x "${JDK_INSTALL_DIR}/bin/java" ]]; then
        export JAVA_HOME="${JDK_INSTALL_DIR}"
        export PATH="${JAVA_HOME}/bin:${PATH}"
    elif [[ -x "${JDK_INSTALL_DIR}/Contents/Home/bin/java" ]]; then
        export JAVA_HOME="${JDK_INSTALL_DIR}/Contents/Home"
        export PATH="${JAVA_HOME}/bin:${PATH}"
    else
        install_portable_jdk
    fi
fi

echo "[OK] Using Java: $(java -version 2>&1 | head -n 1)"

# 3. Locate or clone empty3-desktop-ux repository
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]:-$0}")" && pwd)"
if [[ -f "./gradlew" && -f "./build.gradle" ]]; then
    PROJECT_DIR="$PWD"
elif [[ -f "${SCRIPT_DIR}/../gradlew" && -f "${SCRIPT_DIR}/../build.gradle" ]]; then
    PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
else
    if [[ -d "${TARGET_DIR}/.git" ]]; then
        echo "[INFO] Updating existing repository in ${TARGET_DIR}..."
        git -C "${TARGET_DIR}" pull --ff-only || true
    else
        echo "[INFO] Cloning ${REPO_URL} into ${TARGET_DIR}..."
        git clone "${REPO_URL}" "${TARGET_DIR}"
    fi
    PROJECT_DIR="${TARGET_DIR}"
fi

cd "${PROJECT_DIR}"
chmod +x ./gradlew

# 4. Run InteractiveHumanRenderer2
echo "[INFO] Launching ${MAIN_CLASS} with args: ${APP_ARGS}"
exec ./gradlew runClass \
    "-PclassName=${MAIN_CLASS}" \
    "-Pargs=${APP_ARGS}" \
    -Dorg.gradle.java.installations.auto-download=true
