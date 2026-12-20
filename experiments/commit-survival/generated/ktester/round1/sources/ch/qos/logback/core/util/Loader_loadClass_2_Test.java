package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.security.AccessControlException;
import java.util.ArrayList;
import java.util.List;
// <-- added import
import org.junit.jupiter.api.function.Executable;

class Loader_loadClass_2_Test {

    private ClassLoader originalTCCL;

    private SecurityManager originalSecurityManager;

    /* --------------------------------------------------------------------- */
    public static class BrokenClass {

        static {
            if (true) {
                throw new RuntimeException("static initializer failure");
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        originalTCCL = Thread.currentThread().getContextClassLoader();
        originalSecurityManager = System.getSecurityManager();
        // Ensure the static flag is reset to its default (false) before every test.
        setIgnoreTCL(false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original thread‑context class loader to avoid side‑effects on other tests
        Thread.currentThread().setContextClassLoader(originalTCCL);
        // Restore the original security manager (if any). On newer JDKs this call may be a no‑op.
        try {
            System.setSecurityManager(originalSecurityManager);
        } catch (UnsupportedOperationException ignored) {
            // SecurityManager not supported – nothing to restore.
        }
    }

    /* --------------------------------------------------------------------- */
    private static void setIgnoreTCL(boolean value) {
        try {
            Field f = Loader.class.getDeclaredField("ignoreTCL");
            f.setAccessible(true);
            f.setBoolean(null, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper that mimics {@code assertThrows} but accepts any of the supplied
     * exception types.
     */
    private static void assertThrowsAnyOf(Class<?>[] expected, Executable executable) {
        try {
            executable.execute();
            fail("Expected one of " + java.util.Arrays.toString(expected) + " to be thrown, but nothing was thrown.");
        } catch (Throwable actual) {
            for (Class<?> exp : expected) {
                if (exp.isInstance(actual)) {
                    // success
                    return;
                }
            }
            fail("Unexpected exception type thrown: " + actual.getClass().getName(), actual);
        }
    }

    @Test
    void testLoadClassSuccess_DefaultTCL() throws Exception {
        // GIVEN a fully qualified existing class name
        String className = "java.lang.String";
        // WHEN Loader.loadClass is invoked
        Class<?> result = Loader.loadClass(className);
        // THEN the returned Class object corresponds to the requested class
        assertEquals(String.class, result);
    }

    @Test
    void testLoadClassClassNotFound() {
        // GIVEN a non‑existent class name
        String bogusClass = "com.example.DoesNotExist";
        // WHEN Loader.loadClass is invoked
        // THEN a ClassNotFoundException is thrown
        assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(bogusClass));
    }

    @Test
    void testLoadClassFallbackWhenTCLFails() throws Exception {
        // GIVEN a custom TCCL that throws an exception for any loadClass request
        ClassLoader failingTCCL = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new RuntimeException("Simulated TCL failure");
            }
        };
        Thread.currentThread().setContextClassLoader(failingTCCL);
        // AND a valid class name that can be loaded via Class.forName
        String className = "java.lang.Integer";
        // WHEN Loader.loadClass is invoked
        Class<?> result = Loader.loadClass(className);
        // THEN the method falls back to Class.forName and returns the correct Class object
        assertEquals(Integer.class, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLTrue_DirectClassForName() throws Exception {
        // GIVEN ignoreTCL set to true
        setIgnoreTCL(true);
        // AND a known class name
        String className = "java.lang.String";
        // WHEN loadClass is invoked
        Class<?> result = Loader.loadClass(className);
        // THEN Class.forName is used directly and the correct class is returned
        assertEquals(String.class, result);
    }

    @Test
    void testIgnoreTCLTrue_ClassNotFound() {
        setIgnoreTCL(true);
        String bogus = "non.existent.FooBar";
        assertThrows(ClassNotFoundException.class, () -> Loader.loadClass(bogus));
    }

    @Test
    void testIgnoreTCLTrue_NullClassName() {
        setIgnoreTCL(true);
        assertThrows(NullPointerException.class, () -> Loader.loadClass(null));
    }

    @Test
    void testIgnoreTCLTrue_ClassInitializationError() {
        setIgnoreTCL(true);
        // triggers static init error
        String brokenClassName = BrokenClass.class.getName();
        assertThrows(ExceptionInInitializerError.class, () -> Loader.loadClass(brokenClassName));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_TCLLoadsSuccessfully() throws Exception {
        // custom TCL that delegates to the system loader (default behaviour)
        ClassLoader delegatingTCL = new ClassLoader(Thread.currentThread().getContextClassLoader()) {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                return super.loadClass(name);
            }
        };
        Thread.currentThread().setContextClassLoader(delegatingTCL);
        Class<?> result = Loader.loadClass("java.lang.Integer");
        assertEquals(Integer.class, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_TCLThrowsClassNotFound_FallbackSucceeds() throws Exception {
        ClassLoader failingTCL = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new ClassNotFoundException("simulated");
            }
        };
        Thread.currentThread().setContextClassLoader(failingTCL);
        Class<?> result = Loader.loadClass("java.lang.String");
        assertEquals(String.class, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_TCLIsNull_FallbackSucceeds() throws Exception {
        Thread.currentThread().setContextClassLoader(null);
        Class<?> result = Loader.loadClass("java.lang.String");
        assertEquals(String.class, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_TCLThrowsSecurityException_FallbackSucceeds() throws Exception {
        ClassLoader secFailTCL = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) {
                throw new SecurityException("simulated security failure");
            }
        };
        Thread.currentThread().setContextClassLoader(secFailTCL);
        Class<?> result = Loader.loadClass("java.lang.String");
        assertEquals(String.class, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_BothFail_ClassNotFound() {
        ClassLoader failingTCL = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new ClassNotFoundException("TCL failure");
            }
        };
        Thread.currentThread().setContextClassLoader(failingTCL);
        assertThrows(ClassNotFoundException.class, () -> Loader.loadClass("non.existent.FooBar"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_TCLThrowsLinkageError_FallbackSucceeds() throws Exception {
        ClassLoader linkageErrorTCL = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) {
                throw new NoClassDefFoundError("simulated linkage error");
            }
        };
        Thread.currentThread().setContextClassLoader(linkageErrorTCL);
        Class<?> result = Loader.loadClass("java.lang.String");
        assertEquals(String.class, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_TCLThrowsRuntimeException_FallbackSucceeds() throws Exception {
        ClassLoader runtimeFailTCL = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) {
                throw new IllegalStateException("simulated runtime failure");
            }
        };
        Thread.currentThread().setContextClassLoader(runtimeFailTCL);
        Class<?> result = Loader.loadClass("java.lang.Integer");
        assertEquals(Integer.class, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_TCLThrowsOutOfMemoryError_FallbackSucceeds() throws Exception {
        ClassLoader oomTCL = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) {
                throw new OutOfMemoryError("simulated OOM");
            }
        };
        Thread.currentThread().setContextClassLoader(oomTCL);
        Class<?> result = Loader.loadClass("java.lang.String");
        assertEquals(String.class, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_NullClassName() {
        assertThrows(NullPointerException.class, () -> Loader.loadClass(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_PrimitiveTypeName() {
        assertThrows(ClassNotFoundException.class, () -> Loader.loadClass("int"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_ArrayClassDescriptor() throws Exception {
        String arrayDesc = "[Ljava.lang.String;";
        Class<?> result = Loader.loadClass(arrayDesc);
        assertTrue(result.isArray());
        assertEquals(String.class, result.getComponentType());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_GetTCLThrowsAccessControlException_FallbackSucceeds() throws Exception {
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                if ("getClassLoader".equals(perm.getName())) {
                    throw new AccessControlException("denied getClassLoader");
                }
                // allow everything else
            }
        });
        Class<?> result = Loader.loadClass("java.lang.Integer");
        assertEquals(Integer.class, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_FallbackThrowsSecurityException() {
        ClassLoader failingTCL = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new ClassNotFoundException("TCL fail");
            }
        };
        Thread.currentThread().setContextClassLoader(failingTCL);
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                throw new SecurityException("forced security failure");
            }
        });
        assertThrows(SecurityException.class, () -> Loader.loadClass("java.lang.String"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIgnoreTCLFalse_TCLFails_FallbackClassInitializationError() {
        ClassLoader failingTCL = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new ClassNotFoundException("TCL fail");
            }
        };
        Thread.currentThread().setContextClassLoader(failingTCL);
        String brokenClassName = BrokenClass.class.getName();
        // On modern JDKs the failure manifests as NoClassDefFoundError rather than
        // ExceptionInInitializerError, so we accept either.
        assertThrowsAnyOf(new Class<?>[] { ExceptionInInitializerError.class, NoClassDefFoundError.class }, () -> Loader.loadClass(brokenClassName));
    }
}
