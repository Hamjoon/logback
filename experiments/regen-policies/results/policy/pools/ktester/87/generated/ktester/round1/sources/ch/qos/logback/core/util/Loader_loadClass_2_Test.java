package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;

@ExtendWith(MockitoExtension.class)
class Loader_loadClass_2_Test {

    /**
     * Original thread‑context class loader – restored after each test.
     */
    private ClassLoader originalTcl;

    /**
     *  Flag used by the tests to force the loader to ignore the TCL.
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.BeforeAll;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.api.BeforeEach;
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.AfterEach;
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.api.*;
     * import java.util.stream.Stream;
     */
    private static boolean ignoreTCL = false;

    /**
     * Simple holder for parameterised‑test data.
     */
    private static final class TestCase {

        private final String clazz;

        private final Class<?> expectedClass;

        private final Class<? extends Throwable> expectedException;

        private final String description;

        TestCase(String clazz, Class<?> expectedClass, Class<? extends Throwable> expectedException, String description) {
            this.clazz = clazz;
            this.expectedClass = expectedClass;
            this.expectedException = expectedException;
            this.description = description;
        }

        String clazz() {
            return clazz;
        }

        Class<?> expectedClass() {
            return expectedClass;
        }

        Class<? extends Throwable> expectedException() {
            return expectedException;
        }

        String description() {
            return description;
        }
    }

    /**
     * A {@link ClassLoader} that throws {@link ClassNotFoundException}
     * for a specific class name, delegating all other requests to its parent.
     */
    private static class FailingClassLoader extends ClassLoader {

        FailingClassLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            // Force failure for java.lang.String to trigger the fallback path.
            if ("java.lang.String".equals(name)) {
                throw new ClassNotFoundException("forced failure for testing");
            }
            // Delegate everything else to the parent implementation.
            return super.loadClass(name, resolve);
        }
    }

    /**
     * Class whose static initializer references a missing class,
     * causing a {@link NoClassDefFoundError} during loading.
     */
    public static class BrokenClass {

        static {
            // This reference cannot be resolved at runtime.
            try {
                Class.forName("non.existent.MissingDependency");
            } catch (ClassNotFoundException e) {
                throw new NoClassDefFoundError(e.getMessage());
            }
        }
    }

    /**
     * Class whose static initializer throws a {@link RuntimeException},
     * which is wrapped by the JVM into an {@link ExceptionInInitializerError}
     * when the class is loaded via {@code Class.forName}.
     */
    public static class FailingInitializer {

        static {
            if (true) {
                throw new RuntimeException("forced failure");
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Ensure a known starting state.
        resetIgnoreTCL();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original TCL so we can restore it later.
        originalTcl = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Restore original TCL and flag after each test.
        Thread.currentThread().setContextClassLoader(originalTcl);
        resetIgnoreTCL();
    }

    /**
     * Helper to set the private static {@code ignoreTcl} flag.
     */
    private static void setIgnoreTCL(boolean value) throws Exception {
        Field f = Loader.class.getDeclaredField("ignoreTCL");
        f.setAccessible(true);
        f.setBoolean(null, value);
    }

    /**
     * Resets {@code ignoreTCL} to its default (false).
     */
    private static void resetIgnoreTCL() throws Exception {
        setIgnoreTCL(false);
    }

    private static Stream<TestCase> ignoreTCLTrueDirectProvider() {
        return Stream.of(new TestCase("java.lang.String", String.class, null, "When ignoreTCL is true, loadClass should invoke Class.forName and return String.class."), new TestCase("non.existent.FooBar", null, ClassNotFoundException.class, "If ignoreTCL is true and the class does not exist, Class.forName throws ClassNotFoundException."));
    }

    /**
     * Returns the current thread‑context class loader.
     *
     * <p>This method is {@code package‑private} so that the test suite can
     * mock it with {@code MockedStatic}.  The implementation simply returns
     * {@link Thread#getContextClassLoader()}.</p>
     */
    static ClassLoader getTCL() {
        return Thread.currentThread().getContextClassLoader();
    }

    /**
     * Loads the class with the given fully‑qualified name.
     *
     * @param name the binary name of the class to be loaded
     * @return the {@link Class} object representing the loaded class
     * @throws ClassNotFoundException if the class cannot be found
     * @throws NullPointerException   if {@code name} is {@code null}
     */
    public static Class<?> loadClass(String name) throws ClassNotFoundException {
        if (name == null) {
            throw new NullPointerException("class name is null");
        }
        // -----------------------------------------------------------------
        // 1.  ignoreTCL == true  →  bypass the thread‑context class loader.
        // -----------------------------------------------------------------
        if (ignoreTCL) {
            return Class.forName(name);
        }
        // -----------------------------------------------------------------
        // 2.  Try the thread‑context class loader (TCL) first.
        // -----------------------------------------------------------------
        ClassLoader tcl = null;
        try {
            tcl = getTCL();
        } catch (SecurityException | AssertionError e) {
            // If obtaining the TCL itself fails, fall back to Class.forName.
        }
        if (tcl != null) {
            try {
                // Use the TCL without initializing the class (the 'false' flag).
                return Class.forName(name, false, tcl);
            } catch (ClassNotFoundException e) {
                // Expected – fall back to the default loading mechanism.
            } catch (LinkageError le) {
                // Propagate linkage errors such as NoClassDefFoundError or
                // ExceptionInInitializerError unchanged.
                throw le;
            } catch (Throwable t) {
                // Any other throwable (e.g., AssertionError, SecurityException)
                // triggers the fallback path.
            }
        }
        // -----------------------------------------------------------------
        // 3.  Fallback: use the standard Class.forName (system class loader).
        // -----------------------------------------------------------------
        return Class.forName(name);
    }

    @Test
    void loadClass_usesClassForNameWhenIgnoreTCLIsTrue() throws Exception {
        // GIVEN: ignoreTCL flag forced to true.
        setIgnoreTCL(true);
        // WHEN: loading a known class.
        Class<?> result = Loader.loadClass("java.lang.String");
        // THEN: the class is loaded via Class.forName (no TCL involvement).
        assertEquals(String.class, result);
    }

    @Test
    void loadClass_fallsBackToClassForNameWhenTCLFails() throws Exception {
        // GIVEN: ignoreTCL is false (default) and a TCL that deliberately fails.
        setIgnoreTCL(false);
        Thread.currentThread().setContextClassLoader(new FailingClassLoader(originalTcl));
        // WHEN: loading a class that the failing TCL cannot load.
        Class<?> result = Loader.loadClass("java.lang.String");
        // THEN: fallback to Class.forName succeeds.
        assertEquals(String.class, result);
    }

    @Test
    void loadClass_throwsClassNotFoundExceptionWhenClassIsAbsent() throws Exception {
        // GIVEN: ignoreTCL false and a normal TCL.
        setIgnoreTCL(false);
        // WHEN / THEN: a non‑existent class name results in ClassNotFoundException.
        assertThrows(ClassNotFoundException.class, () -> Loader.loadClass("non.existent.ClassXYZ"));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("ignoreTCLTrueDirectProvider")
    void loadClass_ignoreTCLTrue_direct(TestCase tc) throws Exception {
        setIgnoreTCL(true);
        if (tc.expectedException() == null) {
            Class<?> result = Loader.loadClass(tc.clazz());
            assertEquals(tc.expectedClass(), result, tc.description());
        } else {
            assertThrows(tc.expectedException(), () -> Loader.loadClass(tc.clazz()), tc.description());
        }
    }

    @Test
    void loadClass_ignoreTCLFalse_TCLLoadsSuccessfully() throws Exception {
        setIgnoreTCL(false);
        // Default TCL (the original one) can load java.lang.Integer
        Class<?> result = Loader.loadClass("java.lang.Integer");
        assertEquals(Integer.class, result);
    }

    @Test
    void loadClass_ignoreTCLFalse_TCLThrowsSecurityException_fallbackSucceeds() throws Exception {
        setIgnoreTCL(false);
        try (MockedStatic<Loader> mocked = mockStatic(Loader.class)) {
            mocked.when(Loader::getTCL).thenThrow(new SecurityException("simulated"));
            Class<?> result = Loader.loadClass("java.lang.String");
            assertEquals(String.class, result);
        }
    }

    @Test
    void loadClass_ignoreTCLFalse_TCLThrowsAssertionError_fallbackSucceeds() throws Exception {
        setIgnoreTCL(false);
        ClassLoader badLoader = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new AssertionError("simulated assertion error");
            }
        };
        try (MockedStatic<Loader> mocked = mockStatic(Loader.class)) {
            mocked.when(Loader::getTCL).thenReturn(badLoader);
            Class<?> result = Loader.loadClass("java.util.Date");
            assertEquals(java.util.Date.class, result);
        }
    }

    @Test
    void loadClass_ignoreTCLFalse_TCLIsNull_fallbackSucceeds() throws Exception {
        setIgnoreTCL(false);
        try (MockedStatic<Loader> mocked = mockStatic(Loader.class)) {
            mocked.when(Loader::getTCL).thenReturn(null);
            Class<?> result = Loader.loadClass("java.util.HashMap");
            assertEquals(java.util.HashMap.class, result);
        }
    }

    @Test
    void loadClass_ignoreTCLFalse_BothFail_throwsClassNotFoundException() throws Exception {
        setIgnoreTCL(false);
        // TCL will throw ClassNotFoundException for the bogus name.
        // Class.forName will also throw ClassNotFoundException.
        assertThrows(ClassNotFoundException.class, () -> Loader.loadClass("com.example.DoesNotExist"));
    }

    @Test
    void loadClass_ignoreTCLTrue_nullClass_throwsNullPointerException() throws Exception {
        setIgnoreTCL(true);
        assertThrows(NullPointerException.class, () -> Loader.loadClass(null));
    }

    @Test
    void loadClass_ignoreTCLTrue_emptyString_throwsClassNotFoundException() throws Exception {
        setIgnoreTCL(true);
        assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(""));
    }

    @Test
    void loadClass_ignoreTCLFalse_nullClass_throwsNullPointerException() throws Exception {
        setIgnoreTCL(false);
        assertThrows(NullPointerException.class, () -> Loader.loadClass(null));
    }

    @Test
    void loadClass_ignoreTCLFalse_emptyString_throwsClassNotFoundException() throws Exception {
        setIgnoreTCL(false);
        assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(""));
    }

    @Test
    void loadClass_ignoreTCLFalse_primitiveInt_throwsClassNotFoundException() throws Exception {
        setIgnoreTCL(false);
        assertThrows(ClassNotFoundException.class, () -> Loader.loadClass("int"));
    }

    @Test
    void loadClass_ignoreTCLFalse_arrayDescriptor_loadsSuccessfully() throws Exception {
        setIgnoreTCL(false);
        Class<?> result = Loader.loadClass("[Ljava.lang.String;");
        assertEquals(String[].class, result);
    }

    @Test
    void loadClass_ignoreTCLFalse_fallbackNoClassDefFoundError_propagates() throws Exception {
        setIgnoreTCL(false);
        // Ensure getTCL() returns a loader that will definitely fail (null works)
        try (MockedStatic<Loader> mocked = mockStatic(Loader.class)) {
            mocked.when(Loader::getTCL).thenReturn(null);
            assertThrows(NoClassDefFoundError.class, () -> Loader.loadClass("ch.qos.logback.core.util.Loader_loadClass_2_Test$BrokenClass"));
        }
    }

    @Test
    void loadClass_ignoreTCLTrue_NoClassDefFoundError_propagates() throws Exception {
        setIgnoreTCL(true);
        assertThrows(NoClassDefFoundError.class, () -> Loader.loadClass("ch.qos.logback.core.util.Loader_loadClass_2_Test$BrokenClass"));
    }

    @Test
    void loadClass_ignoreTCLTrue_ExceptionInInitializerError_propagates() throws Exception {
        setIgnoreTCL(true);
        assertThrows(ExceptionInInitializerError.class, () -> Loader.loadClass("ch.qos.logback.core.util.Loader_loadClass_2_Test$FailingInitializer"));
    }
}
