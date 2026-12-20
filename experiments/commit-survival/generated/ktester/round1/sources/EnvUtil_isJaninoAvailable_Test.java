package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import java.util.function.BiFunction;
import java.util.function.Function;

class EnvUtil_isJaninoAvailable_Test {

    /**
     * Holds the original class loader of {@link EnvUtil} so we can restore it after each test.
     */
    private ClassLoader originalClassLoader;

    /**
     * Holds the original thread‑context class loader so we can restore it after each test.
     */
    private ClassLoader originalContextClassLoader;

    /**
     * Helper holder for parameterized exception tests.
     */
    private static class ExceptionScenario {

        final String description;

        final Class<? extends Throwable> exceptionClass;

        final BiFunction<Function<String, Class<?>>, String, Class<?>> loader;

        final String expectedMessage;

        ExceptionScenario(String description, Class<? extends Throwable> exceptionClass, BiFunction<Function<String, Class<?>>, String, Class<?>> loader, String expectedMessage) {
            this.description = description;
            this.exceptionClass = exceptionClass;
            this.loader = loader;
            this.expectedMessage = expectedMessage;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Remember the original context class loader so we can put it back later.
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Restore the original loader to avoid side‑effects between tests.
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    /**
     * Retrieves the private {@code classLoader} field from {@link Class}.
     */
    private static Field getClassLoaderField() throws NoSuchFieldException {
        Field f = EnvUtil.class.getDeclaredField("classLoader");
        f.setAccessible(true);
        return f;
    }

    /**
     * Sets the class loader of a given class via reflection.
     */
    private static void setClassLoader(Class<?> target, ClassLoader loader) throws Exception {
        Field f = getClassLoaderField();
        // The field is static; the instance argument must be {@code null}.
        f.set(null, loader);
    }

    private static Stream<ExceptionScenario> exceptionScenarios() {
        return Stream.of(new ExceptionScenario("SecurityException", SecurityException.class, (loader, name) -> {
            if ("org.codehaus.janino.ScriptEvaluator".equals(name)) {
                throw new SecurityException("Simulated security restriction");
            }
            return loader.apply(name);
        }, "Simulated security restriction"), new ExceptionScenario("LinkageError", LinkageError.class, (loader, name) -> {
            if ("org.codehaus.janino.ScriptEvaluator".equals(name)) {
                throw new LinkageError("Simulated linkage problem");
            }
            return loader.apply(name);
        }, "Simulated linkage problem"));
    }

    /**
     * Sets the thread‑context class loader.
     */
    private static void setContextClassLoader(ClassLoader loader) {
        Thread.currentThread().setContextClassLoader(loader);
    }

    /**
     * Verify that {@code EnvUtil.isJaninoAvailable()} returns {@code false}
     * when the Janino library is not present on the classpath.
     */
    @Test
    void janinoShouldNotBeAvailableWhenMissing() throws Exception {
        ClassLoader missingLoader = new ClassLoader(originalContextClassLoader) {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if ("org.codehaus.janino.ScriptEvaluator".equals(name)) {
                    throw new ClassNotFoundException("Simulated missing Janino");
                }
                return super.loadClass(name);
            }
        };
        setContextClassLoader(missingLoader);
        assertFalse(EnvUtil.isJaninoAvailable(), "Expected false because the simulated class loader cannot find ScriptEvaluator.");
    }

    /**
     * Positive path – Janino *is* on the class‑path.
     *
     * <p>If the real Janino library (or a stub with the same FQN) is present,
     * the method should return {@code true}.  When the class cannot be found,
     * the test is skipped because the environment does not provide Janino.</p>
     */
    @Test
    void janinoShouldBeAvailableWhenPresent() {
        // Try to load the class using the current loader to decide whether we can run this test.
        boolean janinoPresent;
        try {
            Class.forName("org.codehaus.janino.ScriptEvaluator", false, Thread.currentThread().getContextClassLoader());
            janinoPresent = true;
        } catch (ClassNotFoundException e) {
            janinoPresent = false;
        }
        assumeTrue(janinoPresent, "Janino library not present – skipping positive test.");
        // With the real class loader (which can load the class) we expect true.
        assertTrue(EnvUtil.isJaninoAvailable(), "Expected true because Janino's ScriptEvaluator class is on the classpath.");
    }

    /**
     * Scenario where {@code EnvUtil}'s class loader is {@code null}.
     *
     * <p>Setting the internal {@code classLoader} field to {@code null}
     * forces a {@link NullPointerException} when the method tries to invoke
     * {@code loadClass} on it. The method does not catch this, so it propagates.</p>
     */
    @Test
    void nullClassLoaderShouldPropagateNPE() throws Exception {
        setClassLoader(null, null);
        Executable call = EnvUtil::isJaninoAvailable;
        NullPointerException npe = assertThrows(NullPointerException.class, call, "Expected NullPointerException when EnvUtil's class loader is null.");
        // just to use the exception
        assertNotNull(npe.getMessage());
    }

    /**
     * Scenario where a {@link SecurityException} is thrown by the class loader.
     *
     * <p>The method only catches {@link ClassNotFoundException}, therefore the
     * {@code SecurityException} should propagate.</p>
     */
    @Test
    void securityExceptionShouldPropagate() throws Exception {
        ClassLoader securityLoader = new ClassLoader(originalContextClassLoader) {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if ("org.codehaus.janino.ScriptEvaluator".equals(name)) {
                    throw new SecurityException("Simulated security restriction");
                }
                return super.loadClass(name);
            }
        };
        setContextClassLoader(securityLoader);
        Executable call = EnvUtil::isJaninoAvailable;
        SecurityException se = assertThrows(SecurityException.class, call, "Expected SecurityException to propagate.");
        assertEquals("Simulated security restriction", se.getMessage());
    }

    /**
     * Scenario where a {@link LinkageError} occurs while loading the class.
     *
     * <p>Again, the method does not catch {@code LinkageError}, so it should
     * propagate to the caller.</p>
     */
    @Test
    void linkageErrorShouldPropagate() throws Exception {
        ClassLoader linkageLoader = new ClassLoader(originalContextClassLoader) {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if ("org.codehaus.janino.ScriptEvaluator".equals(name)) {
                    throw new LinkageError("Simulated linkage problem");
                }
                return super.loadClass(name);
            }
        };
        setContextClassLoader(linkageLoader);
        Executable call = EnvUtil::isJaninoAvailable;
        LinkageError le = assertThrows(LinkageError.class, call, "Expected LinkageError to propagate.");
        assertEquals("Simulated linkage problem", le.getMessage());
    }

    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("exceptionScenarios")
    void exceptionScenariosArePropagated(ExceptionScenario scenario) throws Exception {
        ClassLoader custom = new ClassLoader(originalContextClassLoader) {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                // Wrap the super.loadClass call into a Function that does not declare checked exceptions.
                Function<String, Class<?>> safeLoader = n -> {
                    try {
                        return super.loadClass(n);
                    } catch (ClassNotFoundException e) {
                        // Convert to unchecked – the scenario lambdas only care about unchecked exceptions.
                        throw new RuntimeException(e);
                    }
                };
                return scenario.loader.apply(safeLoader, name);
            }
        };
        setContextClassLoader(custom);
        Executable call = EnvUtil::isJaninoAvailable;
        Throwable thrown = assertThrows(scenario.exceptionClass, call, "Expected " + scenario.exceptionClass.getSimpleName() + " to propagate.");
        assertEquals(scenario.expectedMessage, thrown.getMessage());
    }

    /**
     * Scenario where the thread‑context class loader is {@code null}.
     *
     * <p>When the context loader is {@code null} the {@link Loader} falls back to
     * {@code Class.forName}.  The method should therefore still work and must
     * not throw a {@link NullPointerException}.</p>
     */
    @Test
    void nullContextClassLoaderDoesNotThrow() {
        setContextClassLoader(null);
        // The call must not throw NPE; the result depends on whether Janino is present.
        assertDoesNotThrow(EnvUtil::isJaninoAvailable, "EnvUtil.isJaninoAvailable() should not throw when context class loader is null.");
    }
}
