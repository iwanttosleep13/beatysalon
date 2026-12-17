#!/usr/bin/env bash
set -euo pipefail
mkdir -p test-results/lib test-results/classes
base=https://repo.maven.apache.org/maven2
curl -fsSL "$base/junit/junit/4.13.2/junit-4.13.2.jar" -o test-results/lib/junit.jar
curl -fsSL "$base/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar" -o test-results/lib/hamcrest.jar
curl -fsSL "$base/org/jacoco/org.jacoco.agent/0.8.14/org.jacoco.agent-0.8.14-runtime.jar" -o test-results/lib/jacoco-agent.jar
curl -fsSL "$base/org/jacoco/org.jacoco.cli/0.8.14/org.jacoco.cli-0.8.14-nodeps.jar" -o test-results/lib/jacoco-cli.jar
javac --release 11 -cp 'test-results/lib/*' -d test-results/classes app/src/main/java/com/example/beatysalon/BookingsUtils.java app/src/test/java/com/example/beatysalon/{ExampleUnitTest,BookingsUtilsBoundaryTest}.java
java -javaagent:test-results/lib/jacoco-agent.jar=destfile=test-results/jacoco.exec -cp 'test-results/classes:test-results/lib/*' org.junit.runner.JUnitCore com.example.beatysalon.ExampleUnitTest com.example.beatysalon.BookingsUtilsBoundaryTest | tee test-results/unit-coverage.log || status=$?
java -jar test-results/lib/jacoco-cli.jar report test-results/jacoco.exec --classfiles test-results/classes/com/example/beatysalon/BookingsUtils.class --sourcefiles app/src/main/java --html test-results/coverage --xml test-results/coverage.xml
python3 - <<'PY'
import xml.etree.ElementTree as ET
root=ET.parse('test-results/coverage.xml').getroot()
for c in root.findall('./counter'):
 m=int(c.get('missed')); v=int(c.get('covered')); print(f"BOOKINGSUTILS {c.get('type')} coverage: {v}/{m+v} = {100*v/(m+v):.1f}%")
PY
exit "${status:-0}"
