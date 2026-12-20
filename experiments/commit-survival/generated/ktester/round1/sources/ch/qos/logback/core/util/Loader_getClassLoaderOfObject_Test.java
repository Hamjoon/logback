package ch.qos.logback.core.util;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Permission;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Stream;
import java.lang.reflect.Proxy;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;

/**
 * Tests for {@link Loader#getClassLoaderOfObject(Object)}.
 */
@ExtendWith(MockitoExtension.class)
class Loader_getClassLoaderOfObject_Test {

    /**
     * Minimal {@link Context} implementation – only needed to have a concrete type.
     */
    private static class DummyContext extends ContextBase {
        // No additional behaviour required for the tests.
    }

    /**
     * A very small custom class loader used only to obtain a distinct
     * {@link ClassLoader} instance. The actual class definition is supplied
     * via a dynamic proxy, so we do not need to generate real bytecode.
     */
    private static class CustomClassLoader extends ClassLoader {
        // No special behaviour – we only need a distinct loader instance.
    }

    /**
     * Class loader that defines a single class from a supplied byte array.
     */
    private static class InMemoryClassLoader extends ClassLoader {

        private final byte[] classBytes;

        InMemoryClassLoader(byte[] classBytes) {
            // no parent to keep the loader isolated
            super(null);
            this.classBytes = classBytes;
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            return defineClass(name, classBytes, 0, classBytes.length);
        }
    }

    /**
     * SecurityManager that throws {@link SecurityException} when a
     * {@code RuntimePermission("getClassLoader")} check is performed.
     */
    private static class DenyGetClassLoaderSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            // Allow everything except the specific permission we want to deny.
            if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                throw new SecurityException("Access to getClassLoader denied by test SecurityManager");
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any custom SecurityManager is removed after each test.
        if (System.getSecurityManager() instanceof DenyGetClassLoaderSecurityManager) {
            System.setSecurityManager(null);
        }
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> standardObjectsProvider() {
        return Stream.of(
                Arguments.of(new Loader(), Loader.class.getClassLoader(),
                        "Loader instance should be loaded by the same loader as Loader.class"),
                Arguments.of(new ArrayList<>(), ArrayList.class.getClassLoader(),
                        "ArrayList instance should be loaded by the same loader as ArrayList.class"));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> bootstrapObjectsProvider() {
        return Stream.of(
                Arguments.of("test string", "String instance should have null class loader"),
                Arguments.of(new int[0], "int[] instance should have null class loader"),
                Arguments.of(Integer.valueOf(42), "Integer wrapper should have null class loader"));
    }

    /**
     * Recursively delete a directory tree.
     */
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException e) {
                        // Swallow – test cleanup, not critical.
                    }
                });
    }

    /**
     * {@link Loader#getClassLoaderOfObject(Object)} must reject a {@code null} argument.
     */
    @Test
    void shouldThrowNPEWhenArgumentIsNull() {
        assertThrows(NullPointerException.class,
                () -> Loader.getClassLoaderOfObject(null),
                "Expected NPE when argument is null");
    }

    /**
     * For a regular object the method must return the object's class loader.
     */
    @Test
    void shouldReturnClassLoaderOfObjectClass() {
        // Arrange
        String sample = "sample string";
        // Act
        ClassLoader result = Loader.getClassLoaderOfObject(sample);
        // Assert
        assertNotNull(result, "The returned ClassLoader must not be null");
        assertEquals(sample.getClass().getClassLoader(), result,
                "The ClassLoader returned by Loader.getClassLoaderOfObject must be the same as the object's class loader");
    }

    /**
     * When the object is an implementation of {@link Context}, the same rule applies.
     */
    @Test
    void shouldReturnClassLoaderWhenObjectIsContextImplementation() {
        // Arrange
        Context dummyContext = new DummyContext();
        // Act
        ClassLoader result = Loader.getClassLoaderOfObject(dummyContext);
        // Assert
        assertNotNull(result, "The returned ClassLoader must not be null");
        assertEquals(dummyContext.getClass().getClassLoader(), result,
                "The ClassLoader for a Context implementation must match the class's loader");
    }

    /**
     * Verify that a custom class loader is correctly propagated.
     */
    @Test
    void shouldReturnCustomClassLoaderWhenObjectWasLoadedByIt() throws Exception {
        // Arrange: create a distinct class loader and obtain an instance whose
        // class was defined by that loader (using a dynamic proxy).
        ClassLoader customLoader = new CustomClassLoader();
        Runnable proxyInstance = (Runnable) Proxy.newProxyInstance(customLoader,
                new Class[]{Runnable.class},
                (proxy, method, args) -> null);
        // Act
        ClassLoader result = Loader.getClassLoaderOfObject(proxyInstance);
        // Assert
        assertSame(customLoader, result,
                "The ClassLoader returned must be the custom loader that defined the object's class");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("standardObjectsProvider")
    void shouldReturnCorrectClassLoaderForStandardObjects(Object obj, ClassLoader expected, String description) {
        ClassLoader result = Loader.getClassLoaderOfObject(obj);
        assertEquals(expected, result,
                "Expected class loader does not match for object: " + description);
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("bootstrapObjectsProvider")
    void shouldPropagateNullClassLoaderForBootstrapClasses(Object obj, String description) {
        ClassLoader result = Loader.getClassLoaderOfObject(obj);
        assertNull(result,
                "Bootstrap-loaded object should result in null ClassLoader: " + description);
    }

    // -----------------------------------------------------------------
    @Test
    void shouldReturnUrlClassLoaderWhenObjectLoadedFromTempDirectory() throws Exception {
        // 1. Create a temporary directory
        Path tempDir = Files.createTempDirectory("loader-test");
        try {
            // 2. Write a simple Java source file
            String className = "com.example.CustomLoaded";
            Path sourceFile = tempDir.resolve("CustomLoaded.java");
            Files.createDirectories(sourceFile.getParent());
            String source = "package com.example;\n" +
                    "public class CustomLoaded { public CustomLoaded() {} }";
            Files.write(sourceFile, source.getBytes());

            // 3. Compile the source file using the system Java compiler
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            assertNotNull(compiler, "JavaCompiler not available (requires JDK)");
            int compilationResult = compiler.run(null, null, null,
                    sourceFile.toAbsolutePath().toString(),
                    "-d", tempDir.toAbsolutePath().toString());
            assertEquals(0, compilationResult, "Compilation of temporary class failed");

            // 4. Load the compiled class via a URLClassLoader pointing to the temp directory
            URLClassLoader urlClassLoader = new URLClassLoader(
                    new URL[]{tempDir.toUri().toURL()}, null);
            Class<?> loadedClass = Class.forName(className, true, urlClassLoader);
            Object instance = loadedClass.getDeclaredConstructor().newInstance();

            // 5. Verify that Loader returns the same URLClassLoader
            ClassLoader result = Loader.getClassLoaderOfObject(instance);
            assertSame(urlClassLoader, result,
                    "Loader should return the URLClassLoader that defined the object's class");
        } finally {
            // Cleanup temporary files
            deleteRecursively(tempDir);
        }
    }

    // -----------------------------------------------------------------
    @Test
    void shouldReturnInMemoryClassLoaderWhenObjectDefinedInMemory() throws Exception {
        // Define a simple class bytecode using a pre‑compiled .class file from resources.
        // For the purpose of this test we generate the bytecode with the Java compiler
        // and then read the resulting .class file into a byte array.
        Path tempDir = Files.createTempDirectory("loader-test-inmemory");
        try {
            String className = "com.example.InMemoryClass";
            Path sourceFile = tempDir.resolve("InMemoryClass.java");
            Files.createDirectories(sourceFile.getParent());
            String source = "package com.example;\n" +
                    "public class InMemoryClass { public InMemoryClass() {} }";
            Files.write(sourceFile, source.getBytes());

            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            assertNotNull(compiler, "JavaCompiler not available (requires JDK)");
            int compilationResult = compiler.run(null, null, null,
                    sourceFile.toAbsolutePath().toString(),
                    "-d", tempDir.toAbsolutePath().toString());
            assertEquals(0, compilationResult, "Compilation of in‑memory class failed");

            // Read the generated .class file into a byte array
            Path classFile = tempDir.resolve("com/example/InMemoryClass.class");
            byte[] classBytes = Files.readAllBytes(classFile);

            // Custom loader that defines the class from the byte array
            InMemoryClassLoader inMemoryLoader = new InMemoryClassLoader(classBytes);
            Class<?> clazz = inMemoryLoader.loadClass(className);
            Object instance = clazz.getDeclaredConstructor().newInstance();

            // Verify that Loader returns the InMemoryClassLoader
            ClassLoader result = Loader.getClassLoaderOfObject(instance);
            assertSame(inMemoryLoader, result,
                    "Loader should return the InMemoryClassLoader that defined the object's class");
        } finally {
            deleteRecursively(tempDir);
        }
    }

    // -----------------------------------------------------------------
    @Test
    void shouldPropagateSecurityExceptionWhenSecurityManagerDeniesGetClassLoader() {
        // Install a SecurityManager that denies RuntimePermission "getClassLoader"
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
        try {
            Object obj = new Object();
            // The call should trigger a SecurityException
            assertThrows(SecurityException.class,
                    () -> Loader.getClassLoaderOfObject(obj),
                    "Expected SecurityException when SecurityManager denies getClassLoader");
        } finally {
            // Restore original security manager
            System.setSecurityManager(original);
        }
    }
}