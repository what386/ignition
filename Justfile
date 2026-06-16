app_id := "com.openlauncher.app"
debug_apk := "app/build/outputs/apk/debug/app-debug.apk"
release_unsigned_apk := "app/build/outputs/apk/release/app-release-unsigned.apk"
release_apk := "app/build/outputs/apk/release/app-release.apk"
dist_apk := "dist/openlauncher.apk"

default:
    just --list

lint:
    ./gradlew :app:lint

test:
    ./gradlew test

build-debug:
    ./gradlew :app:assembleDebug

build-release:
    ./gradlew :app:assembleRelease
    @if [ -f "{{release_unsigned_apk}}" ]; then \
        signer="${APKSIGNER:-apksigner}"; \
        if ! command -v "$signer" >/dev/null 2>&1; then \
            echo "apksigner not found; set APKSIGNER or add Android SDK build-tools to PATH" >&2; \
            exit 1; \
        fi; \
        "$signer" sign \
            --ks "$HOME/.android/debug.keystore" \
            --ks-key-alias androiddebugkey \
            --ks-pass pass:android \
            --key-pass pass:android \
            --out "{{release_apk}}" \
            "{{release_unsigned_apk}}"; \
    fi

uninstall:
    adb uninstall {{app_id}}

install-debug:
    adb install -r {{debug_apk}}

install-release:
    adb install -r {{release_apk}}

start-app:
    adb shell monkey -p {{app_id}} -c android.intent.category.LAUNCHER 1

run-debug:
    just build-debug
    just install-debug
    just start-app

run-release:
    just build-release
    just install-release
    just start-app

refresh-release:
    just build-release
    just install-release

gen-package:
    just build-release
    mkdir -p dist
    cp {{release_apk}} {{dist_apk}}
