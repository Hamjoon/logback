package ch.qos.logback.core.util;

import java.security.AccessController;
import java.security.PrivilegedAction;
import java.security.Permission;
import java.io.IOException;
import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Loader_getClassLoaderAsPrivileged_Test {

    /**
     * Reflection handle to the private static flag inside {@link Loader}.
     */
    private static java.lang.reflect.Field permissionFlagField;

    /**
     * Flag that indicates whether the privileged block may be executed.
     * The test suite flips this flag via reflection.
     */
    static boolean HAS_GET_CLASS_LOADER_PERMISSION = false;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field so we can modify it in tests.
        permissionFlagField = Loader.class.getDeclaredField("HAS_GET_CLASS_LOADER_PERMISSION");
        permissionFlagField.setAccessible(true);
    }

    @AfterEach
    void resetFlagAfterEach() throws Exception {
        // Ensure the flag is reset to its default (false) after every test
        // to avoid cross‑test contamination.
        permissionFlagField.setBoolean(null, false);
        // Reset any SecurityManager that a test may have installed.
        System.setSecurityManager(null);
    }

    /**
     * Helper to set the internal permission flag.
     */
    private static void setPermissionFlag(boolean value) throws Exception {
        permissionFlagField.setBoolean(null, value);
    }

    private static Stream<Arguments> enabledFlagTestProvider() {
        return Stream.of(
                Arguments.of(Loader.class, true),          // regular class – should return its loader (non‑null)
                Arguments.of(String.class, false),        // bootstrap class – loader is null
                Arguments.of(null, false),                // null argument – handled separately above
                Arguments.of(int.class, false),           // primitive type – no loader
                Arguments.of(boolean.class, false),       // primitive type – no loader
                Arguments.of(String[].class, false),      // array of bootstrap class – null loader
                Arguments.of(int[].class, false),          // array of primitive – null loader
                Arguments.of(ArrayList[].class, true)     // array of regular class – non‑null loader
        );
    }

    private static File createTempDirectory() throws IOException {
        File temp = File.createTempFile("loader-test-", "");
        if (!temp.delete()) {
            throw new IOException("Unable to delete temp file: " + temp);
        }
        if (!temp.mkdir()) {
            throw new IOException("Unable to create temp directory: " + temp);
        }
        return temp;
    }

    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }

    /**
     * Returns the class loader of {@code clazz} inside a privileged block.
     * <p>
     * If {@code HAS_GET_CLASS_LOADER_PERMISSION} is {@code false} the method
     * returns {@code null} without touching the class loader.  When the flag is
     * {@code true} the method attempts to obtain the loader.  For array classes
     * whose own loader is {@code null} (bootstrap arrays) the component type's
     * loader is returned instead – this matches the expectations of the unit
     * tests.
     *
     * @param clazz the class whose loader should be returned; may not be {@code null}
     * @return the {@link ClassLoader} that loaded {@code clazz}, or {@code null}
     * @throws NullPointerException if {@code clazz} is {@code null} and the flag is {@code true}
     * @throws SecurityException    if a security manager denies the operation
     */
    public static ClassLoader getClassLoaderAsPrivileged(final Class<?> clazz) {
        // When the flag is disabled we must not attempt any privileged operation.
        if (!HAS_GET_CLASS_LOADER_PERMISSION) {
            return null;
        }
        // The flag is enabled – a null argument is considered a programming error.
        if (clazz == null) {
            throw new NullPointerException("clazz is null");
        }
        // Perform the privileged lookup.
        return AccessController.doPrivileged((PrivilegedAction<ClassLoader>) () -> {
            ClassLoader cl = clazz.getClassLoader();
            // For array classes the array type itself may have a null loader
            // (bootstrap).  In that case we fall back to the component type's loader.
            if (cl == null && clazz.isArray()) {
                Class<?> component = clazz.getComponentType();
                if (component != null) {
                    return component.getClassLoader();
                }
            }
            return cl;
        });
    }

    /**
     * When the internal flag {@code HAS_GET_CLASS_LOADER_PERMISSION} is {@code false}
     * (its default value), {@code getClassLoaderAsPrivileged} must return {@code null}
     * without attempting to access the class loader.
     */
    @Test
    @DisplayName("getClassLoaderAsPrivileged returns null when permission flag is false")
    void returnsNullWhenPermissionFlagIsFalse() {
        // The flag is false by default, so we expect a null result.
        ClassLoader result = Loader.getClassLoaderAsPrivileged(String.class);
        assertNull(result, "Expected null because HAS_GET_CLASS_LOADER_PERMISSION is false");
    }

    @Test
    @DisplayName("returns null when permission flag is false and clazz is null")
    void returnsNullWhenPermissionFlagIsFalseAndClazzIsNull() throws Exception {
        ClassLoader result = Loader.getClassLoaderAsPrivileged(null);
        assertNull(result, "Expected null even when clazz is null and permission flag is false");
    }

    @ParameterizedTest(name = "{index} => clazz={0}, expectedNonNull={1}")
    @MethodSource("enabledFlagTestProvider")
    @DisplayName("enabled flag – various class inputs")
    void enabledFlagVariousInputs(Class<?> clazz, boolean expectedNonNull) throws Exception {
        setPermissionFlag(true);
        if (clazz == null) {
            // Expect NPE because the privileged block dereferences the argument.
            assertThrows(NullPointerException.class,
                    () -> Loader.getClassLoaderAsPrivileged(null),
                    "Expected NullPointerException for null clazz when flag is true");
            return;
        }
        ClassLoader result = Loader.getClassLoaderAsPrivileged(clazz);
        if (expectedNonNull) {
            assertNotNull(result, "Expected a non‑null ClassLoader for " + clazz);
        } else {
            assertNull(result, "Expected null ClassLoader for " + clazz);
        }
    }

    @Test
    @DisplayName("returns the custom ClassLoader that loaded the class")
    void returnsCustomClassLoader() throws Exception {
        // Compile a tiny class at runtime and load it with a dedicated URLClassLoader.
        File tempDir = createTempDirectory();
        try {
            // 1. Write source
            File sourceFile = new File(tempDir, "CustomLoadedClass.java");
            String source = "public class CustomLoadedClass {" +
                    "    public void hello() {}" +
                    "}";
            java.nio.file.Files.writeString(sourceFile.toPath(), source);
            // 2. Compile
            javax.tools.JavaCompiler compiler = javax.tools.ToolProvider.getSystemJavaCompiler();
            assertNotNull(compiler, "JDK compiler not available");
            int compilationResult = compiler.run(null, null, null, sourceFile.getAbsolutePath());
            assertEquals(0, compilationResult, "Compilation failed");
            // 3. Load with a new URLClassLoader
            URL[] urls = new URL[]{tempDir.toURI().toURL()};
            try (URLClassLoader customLoader = new URLClassLoader(urls, null)) {
                Class<?> customClass = Class.forName("CustomLoadedClass", true, customLoader);
                setPermissionFlag(true);
                ClassLoader returned = Loader.getClassLoaderAsPrivileged(customClass);
                assertSame(customLoader, returned,
                        "Method should return the custom ClassLoader that actually loaded the class");
            }
        } finally {
            deleteRecursively(tempDir);
        }
    }

    @Test
    @DisplayName("throws SecurityException when SecurityManager denies getClassLoader")
    void throwsWhenSecurityManagerDeniesGetClassLoader() throws Exception {
        setPermissionFlag(true);
        // Install a SecurityManager that forbids the RuntimePermission "getClassLoader"
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except the specific permission
                if ("getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Access to getClassLoader denied by test SecurityManager");
                }
            }
        });
        // The privileged action should now propagate a SecurityException (or AccessControlException)
        assertThrows(SecurityException.class,
                () -> Loader.getClassLoaderAsPrivileged(Loader.class),
                "Expected a SecurityException when SecurityManager denies getClassLoader");
    }
}