# Windows Non-ASCII Path Workaround

Gradle 8.10 launches test workers with a Java argument file. On Windows, the
JDK reads that file using the native code-page encoding. If the project path
contains Chinese characters that cannot be represented by that code page, test
classes can exist but fail to load with `ClassNotFoundException`.

The build detects a non-ASCII project path and then:

1. packages main and test classes into temporary JARs;
2. places those JARs under `java.io.tmpdir`;
3. gives the test worker those ASCII-safe JAR paths and the normal runtime
   dependencies.

The workaround is active only in that environment. An ASCII project path,
including a typical CI runner, uses Gradle's standard test classpath.

This is an environment compatibility measure, not a test suppression.
