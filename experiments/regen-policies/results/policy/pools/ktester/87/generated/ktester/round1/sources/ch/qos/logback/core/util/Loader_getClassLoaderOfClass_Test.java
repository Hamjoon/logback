package ch.qos.logback.core.util;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Permission;
import java.util.Comparator;
import java.util.concurrent.Callable;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class Loader_getClassLoaderOfClass_Test {

    /**
     * Helper to delete a directory tree recursively.
     */
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path).sorted(Comparator.reverseOrder()).forEach(p -> {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {
                // ignore cleanup errors
            }
        });
    }

    /**
     * Verify that a class loaded by the application class loader (i.e. not the bootstrap
     * class loader) is returned unchanged.
     */
    @Test
    void shouldReturnSameClassLoaderForApplicationClass() {
        // given – a class that is loaded by the current application class loader
        Class<?> clazz = Loader.class;
        ClassLoader expected = clazz.getClassLoader();
        // when
        ClassLoader actual = Loader.getClassLoaderOfClass(clazz);
        // then
        assertNotNull(actual, "Class loader must not be null");
        assertSame(expected, actual, "The returned class loader should be the same as the class's own loader");
    }

    /**
     * Verify that a bootstrap class (e.g. {@code java.lang.String}) which has a {@code null}
     * class loader is replaced by the system class loader via {@code systemClassloaderIfNull}.
     */
    @Test
    void shouldReturnSystemClassLoaderWhenClassLoaderIsNull() {
        // given
        Class<?> bootstrapClass = String.class;
        assertNull(bootstrapClass.getClassLoader(), "Bootstrap class should have a null class loader");
        ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();
        // when
        ClassLoader actual = Loader.getClassLoaderOfClass(bootstrapClass);
        // then
        assertNotNull(actual, "Resulting class loader must not be null");
        assertSame(systemClassLoader, actual, "When the original class loader is null, the method should return the system class loader");
    }

    /**
     * Verify that passing a {@code null} argument throws {@link NullPointerException}.
     */
    @Test
    void shouldThrowNullPointerExceptionWhenClassIsNull() {
        // given
        Class<?> nullClass = null;
        // when / then
        assertThrows(NullPointerException.class, () -> Loader.getClassLoaderOfClass(nullClass), "Calling getClassLoaderOfClass with a null argument should throw NPE");
    }

    /**
     * Verify that a class loaded by a custom {@link ClassLoader} is returned unchanged.
     *
     * <p>The test compiles a tiny class {@code test.CustomLoaded} at runtime,
     * loads it with a dedicated {@link URLClassLoader}, and then checks that
     * {@link Loader#getClassLoaderOfClass(Class)} returns that very loader.</p>
     */
    @Test
    void shouldReturnCustomClassLoaderForUserDefinedClass() throws Exception {
        // 1️⃣ Create a temporary directory that will hold the compiled class file
        Path tempDir = Files.createTempDirectory("loader-test");
        try {
            // 2️⃣ Write a simple Java source file
            String className = "test.CustomLoaded";
            Path sourceFile = tempDir.resolve("CustomLoaded.java");
            Files.writeString(sourceFile, "package test;\n" + "public class CustomLoaded { }\n");
            // 3️⃣ Compile the source file using the JavaCompiler API
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            assertNotNull(compiler, "JDK compiler not available");
            int compilationResult = compiler.run(null, null, null, sourceFile.toAbsolutePath().toString(), "-d", tempDir.toAbsolutePath().toString());
            assertEquals(0, compilationResult, "Compilation failed");
            // 4️⃣ Load the compiled class with a dedicated URLClassLoader (no parent)
            URLClassLoader customLoader = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, null);
            Class<?> customClass = Class.forName(className, true, customLoader);
            // sanity check: the class loader is indeed our custom one
            assertSame(customLoader, customClass.getClassLoader(), "The test class must be loaded by the custom class loader");
            // 5️⃣ Invoke the method under test
            ClassLoader result = Loader.getClassLoaderOfClass(customClass);
            // 6️⃣ Verify that the returned loader is exactly the custom loader
            assertSame(customLoader, result, "Loader.getClassLoaderOfClass should return the original non‑null class loader");
        } finally {
            // Clean up temporary files
            deleteRecursively(tempDir);
        }
    }

    /**
     * Verify that a {@link SecurityException} is propagated when a {@link SecurityManager}
     * denies the permission to obtain a class loader.
     *
     * <p>The custom {@code SecurityManager} throws a {@link SecurityException}
     * for any {@link RuntimePermission} named {@code "getClassLoader"}.</p>
     */
    @Test
    void shouldPropagateSecurityExceptionWhenPermissionDenied() {
        // Preserve the original security manager so we can restore it after the test
        SecurityManager originalSM = System.getSecurityManager();
        // Install a restrictive security manager
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except "getClassLoader"
                if ("getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Access to getClassLoader denied by test SecurityManager");
                }
            }
        });
        try {
            // The call should trigger a SecurityException because String.class has a null loader
            assertThrows(SecurityException.class, () -> Loader.getClassLoaderOfClass(String.class), "Expected SecurityException when SecurityManager denies getClassLoader permission");
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests
            System.setSecurityManager(originalSM);
        }
    }

    /**
     * Verify that a {@link SecurityException} is also propagated when the fallback
     * to {@link ClassLoader#getSystemClassLoader()} is denied.
     *
     * <p>We reuse the same restrictive {@link SecurityManager} as the previous test.</p>
     */
    @Test
    void shouldPropagateSecurityExceptionWhenSystemClassLoaderAccessDenied() {
        SecurityManager originalSM = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Deny both direct getClassLoader and the system class loader access
                if ("getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Access to getClassLoader denied by test SecurityManager");
                }
            }
        });
        try {
            // The bootstrap class triggers the null‑loader branch, which then calls
            // systemClassloaderIfNull → ClassLoader.getSystemClassLoader().
            // Both steps require the same permission, so a SecurityException should surface.
            assertThrows(SecurityException.class, () -> Loader.getClassLoaderOfClass(String.class), "Expected SecurityException when system class loader access is denied");
        } finally {
            System.setSecurityManager(originalSM);
        }
    }
}
