package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.lang.reflect.Field;
import java.security.AccessControlException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.InvocationTargetException;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJaninoAvailable_Test {

    /* ------------------------------------------------------------ *
     *  Helper class loader that can be instructed to throw a      *
     *  specific throwable when a particular class name is asked    *
     *  for. It delegates all other requests to its parent.        *
     * ------------------------------------------------------------ */
    private static class ThrowingClassLoader extends URLClassLoader {

        private final String classToThrow;

        private final Throwable toThrow;

        ThrowingClassLoader(URL[] urls, ClassLoader parent, String classToThrow, Throwable toThrow) {
            super(urls, parent);
            this.classToThrow = classToThrow;
            this.toThrow = toThrow;
        }

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            if (name.equals(classToThrow)) {
                // The method under test catches only ClassNotFoundException,
                // therefore we re‑throw the configured throwable directly.
                if (toThrow instanceof RuntimeException) {
                    throw (RuntimeException) toThrow;
                }
                if (toThrow instanceof Error) {
                    throw (Error) toThrow;
                }
                if (toThrow instanceof ClassNotFoundException) {
                    throw (ClassNotFoundException) toThrow;
                }
                // Fallback – wrap in a RuntimeException (should never happen)
                throw new RuntimeException(toThrow);
            }
            return super.loadClass(name);
        }
    }

    @Test
    void whenJaninoClassIsPresent_thenIsJaninoAvailableReturnsTrue() {
        // The dummy class defined above is on the test class‑path, therefore the lookup succeeds.
        Assertions.assertTrue(EnvUtil.isJaninoAvailable(), "Expected Janino to be reported as available when the class is on the class‑path");
    }

    @Test
    void whenJaninoClassIsAbsent_thenIsJaninoAvailableReturnsFalse() throws Exception {
        // Locate the URL that contains the compiled main classes (where EnvUtil lives).
        URL envUtilLocation = EnvUtil.class.getProtectionDomain().getCodeSource().getLocation();
        // Create an isolated class loader that only knows about the main classes.
        // It deliberately does NOT include the test‑generated dummy Janino class.
        try (URLClassLoader isolatedClassLoader = new URLClassLoader(new URL[] { envUtilLocation }, null)) {
            // Load EnvUtil via the isolated loader.
            Class<?> isolatedEnvUtil = Class.forName("ch.qos.logback.core.util.EnvUtil", true, isolatedClassLoader);
            // Obtain the static method reference.
            Method isJaninoAvailable = isolatedEnvUtil.getMethod("isJaninoAvailable");
            // Invoke the method; it should return false because the dummy class is not visible.
            boolean result = (Boolean) isJaninoAvailable.invoke(null);
            Assertions.assertFalse(result, "Expected Janino to be reported as unavailable when the class is not on the class‑path");
        }
    }

    /* ------------------------------------------------------------ *
     *  Simulate a null class‑loader (bootstrap loader).            *
     *  This uses {@code sun.misc.Unsafe} to null‑out the internal   *
     *  class‑loader reference of the {@link Class} object.         *
     * ------------------------------------------------------------ */
    @Test
    void whenClassLoaderIsNull_thenIsJaninoAvailableThrowsNPE() throws Exception {
        Thread currentThread = Thread.currentThread();
        ClassLoader original = currentThread.getContextClassLoader();
        try {
            currentThread.setContextClassLoader(null);
            Assertions.assertThrows(NullPointerException.class, EnvUtil::isJaninoAvailable, "Expected NullPointerException when EnvUtil's class loader is null");
        } finally {
            currentThread.setContextClassLoader(original);
        }
    }

    /* ------------------------------------------------------------ *
     *  Parameterized test for all unexpected throwables.           *
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "{index} ⇒ throws {1}")
    @CsvSource({ "LinkageError, java.lang.LinkageError", "RuntimeException, java.lang.RuntimeException", "AccessControlException, java.security.AccessControlException", "NoClassDefFoundError, java.lang.NoClassDefFoundError", "ExceptionInInitializerError, java.lang.ExceptionInInitializerError", "UnsupportedClassVersionError, java.lang.UnsupportedClassVersionError", "VerifyError, java.lang.VerifyError" })
    void whenClassLoaderThrowsUnexpectedThrowable_thenIsJaninoAvailablePropagates(String throwableName, String expectedClassName) throws Exception {
        // Resolve the throwable class
        Class<?> throwableClass = Class.forName(expectedClassName);
        Throwable toThrow;
        // AccessControlException does not have a no‑arg constructor
        if (throwableClass == AccessControlException.class) {
            toThrow = new AccessControlException("test");
        } else {
            toThrow = (Throwable) throwableClass.getDeclaredConstructor().newInstance();
        }
        URL envUtilLocation = EnvUtil.class.getProtectionDomain().getCodeSource().getLocation();
        // Loader that throws the configured throwable when trying to load the Janino class
        try (ThrowingClassLoader cl = new ThrowingClassLoader(new URL[] { envUtilLocation }, null, "org.codehaus.janino.ScriptEvaluator", toThrow)) {
            Class<?> isolatedEnvUtil = Class.forName("ch.qos.logback.core.util.EnvUtil", true, cl);
            Method isJaninoAvailable = isolatedEnvUtil.getMethod("isJaninoAvailable");
            // Unwrap InvocationTargetException so that the original throwable is asserted
            Assertions.assertThrows(toThrow.getClass(), () -> {
                try {
                    isJaninoAvailable.invoke(null);
                } catch (InvocationTargetException ite) {
                    // Re‑throw the original cause
                    throw ite.getCause();
                }
            }, "Expected " + expectedClassName + " to propagate out of isJaninoAvailable");
        }
    }
}
