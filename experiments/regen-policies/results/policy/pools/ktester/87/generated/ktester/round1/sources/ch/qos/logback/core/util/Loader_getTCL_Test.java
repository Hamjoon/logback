package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.security.Permission;
import java.util.concurrent.atomic.AtomicReference;

class Loader_getTCL_Test {

    private ClassLoader originalClassLoader;

    /**
     * Simple custom class loader used for testing purposes.
     */
    private static class CustomClassLoader extends ClassLoader {
        // No additional behaviour required for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the thread's original context class loader so we can restore it later.
        originalClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original context class loader to avoid side‑effects on other tests.
        Thread.currentThread().setContextClassLoader(originalClassLoader);
    }

    /**
     * Verify that Loader.getTCL() simply returns the current thread's context class loader.
     */
    @Test
    void getTCL_returnsThreadContextClassLoader() {
        // GIVEN – the thread's context class loader is the default one (as set by the JVM)
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        // WHEN
        ClassLoader actual = Loader.getTCL();
        // THEN
        assertSame(expected, actual, "Loader.getTCL() should return the thread's current context class loader");
    }

    /**
     * Verify that if we replace the thread's context class loader with a custom instance,
     * Loader.getTCL() reflects that change.
     */
    @Test
    void getTCL_reflectsCustomContextClassLoader() {
        // GIVEN – a custom class loader
        ClassLoader customLoader = new CustomClassLoader();
        Thread.currentThread().setContextClassLoader(customLoader);
        // WHEN
        ClassLoader actual = Loader.getTCL();
        // THEN
        assertSame(customLoader, actual, "Loader.getTCL() should return the custom context class loader that was set");
    }

    /**
     * Verify that when the thread's context class loader is explicitly set to {@code null},
     * Loader.getTCL() returns {@code null} (the method does not guard against this).
     */
    @Test
    void getTCL_returnsNullWhenContextClassLoaderIsNull() {
        // GIVEN – explicitly set the context class loader to null
        Thread.currentThread().setContextClassLoader(null);
        // WHEN
        ClassLoader actual = Loader.getTCL();
        // THEN
        assertNull(actual, "Loader.getTCL() should return null when the thread's context class loader is null");
    }

    /**
     * Verify that successive calls within the same thread return the identical
     * {@link ClassLoader} instance.
     */
    @Test
    void getTCL_multipleCalls_returnSameInstance() {
        // GIVEN – default context class loader (no modification)
        ClassLoader first = Loader.getTCL();
        // WHEN – call a second time
        ClassLoader second = Loader.getTCL();
        // THEN – both references must be the same object
        assertSame(first, second, "Multiple calls to getTCL() should return the same ClassLoader instance");
    }

    /**
     * Verify that a newly created thread sees the ClassLoader that we set on it.
     */
    @Test
    void getTCL_inNewThread_returnsCustomLoader() throws Exception {
        // GIVEN – a custom loader that will be set on the new thread
        ClassLoader customLoader = new CustomClassLoader();
        // Use an AtomicReference to capture the result from the child thread
        AtomicReference<ClassLoader> result = new AtomicReference<>();
        Thread t = new Thread(() -> {
            Thread.currentThread().setContextClassLoader(customLoader);
            result.set(Loader.getTCL());
        });
        t.start();
        t.join();
        // THEN – the loader observed inside the thread must be the custom one
        assertSame(customLoader, result.get(), "Loader.getTCL() inside a new thread should return the loader set on that thread");
    }

    /**
     * Verify that a secondary thread's custom loader does not affect the main test thread.
     */
    @Test
    void getTCL_threadIsolation_mainThreadUnchanged() throws Exception {
        // GIVEN – capture the original loader of the main thread
        ClassLoader mainOriginal = Thread.currentThread().getContextClassLoader();
        // Prepare a holder for the loader observed inside the secondary thread
        AtomicReference<ClassLoader> secondaryResult = new AtomicReference<>();
        Thread secondary = new Thread(() -> {
            ClassLoader secondaryLoader = new CustomClassLoader();
            Thread.currentThread().setContextClassLoader(secondaryLoader);
            secondaryResult.set(Loader.getTCL());
        });
        secondary.start();
        secondary.join();
        // THEN – secondary thread sees its own loader
        assertNotSame(mainOriginal, secondaryResult.get(), "Secondary thread should see a different loader than the main thread");
        // AND – after the secondary thread finishes, the main thread still sees its original loader
        ClassLoader mainAfter = Loader.getTCL();
        assertSame(mainOriginal, mainAfter, "Main thread's context class loader must remain unchanged after secondary thread execution");
    }

    /**
     * Verify that after restoring the original loader, Loader.getTCL() returns it again.
     */
    @Test
    void getTCL_afterReset_returnsOriginalLoader() {
        // GIVEN – save the original loader and install a custom one
        ClassLoader savedOriginal = Thread.currentThread().getContextClassLoader();
        ClassLoader customLoader = new CustomClassLoader();
        Thread.currentThread().setContextClassLoader(customLoader);
        assertSame(customLoader, Loader.getTCL(), "Custom loader should be observed after installation");
        // WHEN – restore the original loader
        Thread.currentThread().setContextClassLoader(savedOriginal);
        // THEN – getTCL() must return the original loader again
        assertSame(savedOriginal, Loader.getTCL(), "After resetting, Loader.getTCL() should return the original loader");
    }

    /**
     * Verify that a temporary null context loader can be restored to a non‑null loader.
     */
    @Test
    void getTCL_nullRestoration_behavesCorrectly() {
        // GIVEN – set context loader to null
        Thread.currentThread().setContextClassLoader(null);
        assertNull(Loader.getTCL(), "Loader.getTCL() should return null after setting loader to null");
        // WHEN – set a non‑null loader again
        ClassLoader nonNull = new CustomClassLoader();
        Thread.currentThread().setContextClassLoader(nonNull);
        // THEN – getTCL() returns the newly set loader
        assertSame(nonNull, Loader.getTCL(), "Loader.getTCL() should return the non‑null loader after restoration");
    }

    /**
     * Verify that a {@link SecurityManager} denying {@code RuntimePermission("getClassLoader")}
     * causes {@link Loader#getTCL()} to throw a {@link SecurityException}.
     */
    @Test
    void getTCL_securityException_thrownWhenPermissionDenied() {
        // Detect whether the current JDK still supports installing a SecurityManager.
        try {
            // Attempt to clear any existing security manager; this will throw
            // UnsupportedOperationException on JDKs where the API is disabled.
            System.setSecurityManager(null);
        } catch (UnsupportedOperationException uoe) {
            Assumptions.assumeTrue(false, "SecurityManager API is not supported on this JDK version; skipping test.");
            return;
        }
        // Preserve any existing security manager so we can restore it later.
        SecurityManager originalSM = System.getSecurityManager();
        // Install a restrictive security manager that throws for getClassLoader permission.
        SecurityManager restrictiveSM = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Deny the specific permission; allow everything else.
                if ("getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Denied getClassLoader permission");
                }
            }
        };
        try {
            // The installation itself may be unsupported on newer runtimes.
            try {
                System.setSecurityManager(restrictiveSM);
            } catch (UnsupportedOperationException uoe) {
                Assumptions.assumeTrue(false, "SecurityManager API is not supported on this JDK version; skipping test.");
                return;
            }
            // WHEN / THEN – expect a SecurityException from getTCL()
            assertThrows(SecurityException.class, Loader::getTCL, "Loader.getTCL() should propagate SecurityException when permission is denied");
        } finally {
            // Restore the original security manager, handling the possibility that this
            // operation is also unsupported on newer runtimes.
            try {
                System.setSecurityManager(originalSM);
            } catch (UnsupportedOperationException ignored) {
                // No further action required; the test is already finished.
            }
        }
    }
}
