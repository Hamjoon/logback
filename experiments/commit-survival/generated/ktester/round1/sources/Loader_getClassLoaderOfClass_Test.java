package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.util.Comparator;

class Loader_getClassLoaderOfClass_Test {

    /**
     * Helper that deletes a directory tree.
     */
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path).sorted(Comparator.reverseOrder()).forEach(p -> {
            try {
                Files.deleteIfExists(p);
            } catch (IOException e) {
                // Swallow – this is test cleanup; failures are not critical.
            }
        });
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideClassLoaderScenarios() {
        // Scenario 1 – regular application class
        Class<?> loaderClass = Loader.class;
        ClassLoader appLoader = loaderClass.getClassLoader();
        // Scenario 2 – bootstrap class (String)
        Class<?> bootstrapClass = String.class;
        ClassLoader systemLoader = ClassLoader.getSystemClassLoader();
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("Application class loader should be returned unchanged", loaderClass, appLoader), org.junit.jupiter.params.provider.Arguments.of("Bootstrap class should fall back to system class loader", bootstrapClass, systemLoader));
    }

    /**
     * Verify that for a class whose {@code getClassLoader()} returns a non‑null
     * value, {@code Loader.getClassLoaderOfClass} returns exactly that loader.
     */
    @Test
    void getClassLoaderOfClass_returnsClassLoaderWhenNotNull() {
        // given: a class that is loaded by the application / system class loader
        Class<?> clazz = Loader.class;
        // when
        ClassLoader result = Loader.getClassLoaderOfClass(clazz);
        // then
        assertNotNull(result, "ClassLoader should not be null for Loader.class");
        assertSame(clazz.getClassLoader(), result, "The returned ClassLoader must be the same as clazz.getClassLoader()");
    }

    /**
     * Verify that for a bootstrap class (e.g. {@code java.lang.Object}) whose
     * {@code getClassLoader()} returns {@code null}, the method falls back to
     * the system classloader via {@code systemClassloaderIfNull}.
     */
    @Test
    void getClassLoaderOfClass_returnsSystemClassLoaderWhenNull() {
        // given: a bootstrap class – its class loader is {@code null}
        Class<?> bootstrapClass = String.class;
        // when
        ClassLoader result = Loader.getClassLoaderOfClass(bootstrapClass);
        // then
        assertNotNull(result, "Resulting ClassLoader should never be null");
        assertSame(ClassLoader.getSystemClassLoader(), result, "When clazz.getClassLoader() is null the system ClassLoader must be returned");
    }

    /**
     * Verify that passing {@code null} as the argument results in a
     * {@link NullPointerException}. The method does not guard against null,
     * so the NPE originates from {@code clazz.getClassLoader()}.
     */
    @Test
    void getClassLoaderOfClass_throwsNPEWhenArgumentIsNull() {
        // given
        Class<?> nullClass = null;
        // when / then
        assertThrows(NullPointerException.class, () -> Loader.getClassLoaderOfClass(nullClass), "Calling getClassLoaderOfClass with a null argument should throw NPE");
    }

    /**
     * Verify that a class loaded by a user‑defined (custom) ClassLoader is returned
     * unchanged. The test dynamically compiles a simple class, loads it with a
     * dedicated {@link URLClassLoader}, and asserts that the same loader is
     * reported by {@code Loader.getClassLoaderOfClass}.
     *
     * @throws Exception if compilation or class loading fails
     */
    @Test
    void getClassLoaderOfClass_returnsCustomClassLoader() throws Exception {
        // --------------------------------------------------------------------
        // 1️⃣  Dynamically create a simple class source in a temporary folder.
        // --------------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("loader-test-");
        try {
            // Package and class name used in the test
            String packageName = "com.example";
            String className = "DynamicClass";
            Path packageDir = tempDir.resolve(packageName.replace('.', '/'));
            Files.createDirectories(packageDir);
            // Write a trivial Java source file
            Path sourceFile = packageDir.resolve(className + ".java");
            String sourceCode = "" + "package " + packageName + ";\n" + "public class " + className + " {}\n";
            Files.writeString(sourceFile, sourceCode);
            // ---------------------------------------------------------------
            // 2️⃣  Compile the source file using the system Java compiler.
            // ---------------------------------------------------------------
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) {
                fail("JavaCompiler not available – tests must run on a JDK, not a JRE");
            }
            int compilationResult = compiler.run(null, null, null, sourceFile.toString());
            assertEquals(0, compilationResult, "Compilation of DynamicClass failed");
            // ---------------------------------------------------------------
            // 3️⃣  Load the compiled class with a dedicated URLClassLoader.
            // ---------------------------------------------------------------
            URLClassLoader customLoader = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, // parent = null to avoid delegation to the system loader
            null);
            Class<?> dynamicClass = Class.forName(packageName + "." + className, true, customLoader);
            // ----------------------------------------------------------------
            // 4️⃣  Exercise the method under test.
            // ----------------------------------------------------------------
            ClassLoader result = Loader.getClassLoaderOfClass(dynamicClass);
            // ----------------------------------------------------------------
            // 5️⃣  Verify that the returned loader is exactly the custom one.
            // ----------------------------------------------------------------
            assertSame(customLoader, result, "The loader returned for a class loaded by a custom ClassLoader must be that custom loader");
        } finally {
            // Clean up the temporary directory recursively.
            deleteRecursively(tempDir);
        }
    }

    // ------------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideClassLoaderScenarios")
    void getClassLoaderOfClass_parameterized(String description, Class<?> clazz, ClassLoader expectedLoader) {
        // when
        ClassLoader actual = Loader.getClassLoaderOfClass(clazz);
        // then
        assertSame(expectedLoader, actual, description);
    }
}