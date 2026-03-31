# Jeff's Car Rental — Cost Summary Module

A Java SE 21 module that calculates rental costs per vehicle and produces
a human-readable daily receipt summary.

## Requirements

- Java 21+
- Docker (for Docker option)

---

## Option 1 — Gradle (requires Java 21 installed)

**Run tests:**
```bash
./gradlew test
```

**Run application:**
```bash
./gradlew run
```

**Test report:**
```
build/reports/tests/test/index.html
```

---

## Option 2 — Docker (requires Docker installed, no Java needed)

**Build image:**
```bash
docker build -t jeffs-car-rental .
```

**Run tests:**
```bash
docker run --rm -v "$(pwd)/build:/app/build" jeffs-car-rental
```

**Run application:**
```bash
docker run --rm -v "$(pwd)/build:/app/build" jeffs-car-rental ./gradlew run --no-daemon
```

**Test report:**
```
build/reports/tests/test/index.html
```

---