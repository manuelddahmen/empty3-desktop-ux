#!/usr/bin/env bash
# =============================================================================
# Bootstrap & Run Script (macOS — Finder .command & Terminal zsh/bash) for:
#   one.empty3.games.InteractiveHumanRenderer2
#
# Runs from nothing on macOS (Apple Silicon M1/M2/M3/M4 & Intel x86_64):
#   1. Ensures Xcode Command Line Tools / git are available
#   2. Detects or auto-downloads macOS OpenJDK 25 (Temurin universal/arm64/x64)
#   3. Clears Gatekeeper quarantine on the portable JDK if needed
#   4. Clones https://github.com/manuelddahmen/empty3-desktop-ux.git if not in repo
#   5. Launches one.empty3.games.InteractiveHumanRenderer2 via Gradle Wrapper
# =============================================================================
set -euo pipefail

MAIN_CLASS="one.empty3.games.InteractiveHumanRenderer2"
REPO_URL="${EMPTY3_REPO_URL:-https://github.com/manuelddahmen/empty3-desktop-ux.git}"
DEFAULT_CLONE_DIR="${HOME}/empty3-desktop-ux"
TARGET_DIR="${EMPTY3_DIR:-$DEFAULT_CLONE_DIR}"
REQUIRED_JAVA_MAJOR=25
JDK_INSTALL_DIR="${HOME}/.empty3/jdk-${REQUIRED_JAVA_MAJOR}-mac"

APP_ARGS="${*:-"--gui --jogl"}"

echo "=================================================================="
echo " Empty3 Bootstrap (macOS) — ${MAIN_CLASS}"
echo "=================================================================="

# 1. Ensure git is available on macOS
if ! command -v git >/dev/null 2>&1; then
    echo "[INFO] git not found. Triggering Xcode Command Line Tools installer..."
    xcode-select --install || true
    echo "[ERROR] Please complete the Xcode Command Line Tools installation and re-run this script."
    exit 1
fi

# 2. Check / configure macOS JDK 25+
if /usr/libexec/java_home -v "${REQUIRED_JAVA_MAJOR}+" >/dev/null 2>&1; then
    export JAVA_HOME="$(/usr/libexec/java_home -v "${REQUIRED_JAVA_MAJOR}+")"
    export PATH="${JAVA_HOME}/bin:${PATH}"
fi

get_java_major() {
    if command -v java >/dev/null 2>&1; then
        java -version 2>&1 | head -n 1 | sed -E 's/.*"([0-9]+).*/\1/' || echo "0"
    else
        echo "0"
    fi
}

install_mac_jdk() {
    if command -v brew >/dev/null 2>&1; then
        echo "[INFO] Attempting to install Temurin ${REQUIRED_JAVA_MAJOR} via Homebrew..."
        if brew install --cask "temurin@${REQUIRED_JAVA_MAJOR}" 2>/dev/null || brew install --cask temurin 2>/dev/null; then
            if /usr/libexec/java_home -v "${REQUIRED_JAVA_MAJOR}+" >/dev/null 2>&1; then
                export JAVA_HOME="$(/usr/libexec/java_home -v "${REQUIRED_JAVA_MAJOR}+")"
                export PATH="${JAVA_HOME}/bin:${PATH}"
                return 0
            fi
        fi
    fi

    echo "[INFO] Downloading portable macOS OpenJDK ${REQUIRED_JAVA_MAJOR} into ${JDK_INSTALL_DIR}..."
    mkdir -p "${JDK_INSTALL_DIR}"

    local arch
    arch="$(uname -m)"
    case "$arch" in
        arm64|aarch64) arch="aarch64" ;;
        x86_64|amd64)  arch="x64" ;;
        *) echo "[ERROR] Unsupported macOS architecture: $arch" >&2; exit 1 ;;
    esac

    local archive="${JDK_INSTALL_DIR}/openjdk-mac.tar.gz"
    local url_ga="https://api.adoptium.net/v3/binary/latest/${REQUIRED_JAVA_MAJOR}/ga/mac/${arch}/jdk/hotspot/normal/eclipse"
    local url_ea="https://api.adoptium.net/v3/binary/latest/${REQUIRED_JAVA_MAJOR}/ea/mac/${arch}/jdk/hotspot/normal/eclipse"

    if ! curl -fSL "${url_ga}" -o "${archive}" 2>/dev/null; then
        echo "[INFO] GA build not found on mirror, downloading EA build..."
        curl -fSL "${url_ea}" -o "${archive}"
    fi

    tar -xzf "${archive}" -C "${JDK_INSTALL_DIR}" --strip-components=1
    rm -f "${archive}"

    # Remove macOS Gatekeeper quarantine attribute on downloaded portable JDK
    xattr -cr "${JDK_INSTALL_DIR}" 2>/dev/null || true

    if [[ -d "${JDK_INSTALL_DIR}/Contents/Home" ]]; then
        export JAVA_HOME="${JDK_INSTALL_DIR}/Contents/Home"
    else
        export JAVA_HOME="${JDK_INSTALL_DIR}"
    fi
    export PATH="${JAVA_HOME}/bin:${PATH}"
}

JAVA_MAJOR="$(get_java_major)"
if [[ ! "${JAVA_MAJOR}" =~ ^[0-9]+$ ]] || (( JAVA_MAJOR < REQUIRED_JAVA_MAJOR )); then
    if [[ -x "${JDK_INSTALL_DIR}/Contents/Home/bin/java" ]]; then
        export JAVA_HOME="${JDK_INSTALL_DIR}/Contents/Home"
        export PATH="${JAVA_HOME}/bin:${PATH}"
    elif [[ -x "${JDK_INSTALL_DIR}/bin/java" ]]; then
        export JAVA_HOME="${JDK_INSTALL_DIR}"
        export PATH="${JAVA_HOME}/bin:${PATH}"
    else
        install_mac_jdk
    fi
fi

echo "[OK] Using Java: $(java -version 2>&1 | head -n 1)"

# 3. Locate or clone empty3-desktop-ux repository
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]:-$0}")" && pwd)"
if [[ -f "${SCRIPT_DIR}/../gradlew" && -f "${SCRIPT_DIR}/../build.gradle" ]]; then
    PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
elif [[ -f "./gradlew" && -f "./build.gradle" ]]; then
    PROJECT_DIR="$PWD"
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
./gradlew runClass \
    "-PclassName=${MAIN_CLASS}" \
    "-Pargs=${APP_ARGS}" \
    -Dorg.gradle.java.installations.auto-download=true
