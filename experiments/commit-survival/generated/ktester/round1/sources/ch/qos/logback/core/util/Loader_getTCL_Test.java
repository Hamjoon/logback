package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.Permission;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class Loader_getTCL_Test {

    /**
     * Holds the original context class loader so it can be restored after each test.
     */
    private ClassLoader originalTCL;

    //     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original thread context class loader.
        originalTCL = Thread.currentThread().getContextClassLoader();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Restore the original thread context class loader to avoid side‑effects on other tests.
        Thread.currentThread().setContextClassLoader(originalTCL);
    }

    /**
     * Get the Thread Context Loader which is a JDK 1.2 feature. If we are running
     * under JDK 1.1 or anything else goes wrong the method returns {@code null}.
     *
     * @return the current thread's context {@link ClassLoader}, or {@code null}
     *         if the operation is not supported.
     * @throws SecurityException if the current security manager denies the
     *         {@code RuntimePermission "getClassLoader"} check.
     */
    public static ClassLoader getTCL() {
        // Let any SecurityException bubble up – callers (including the test suite)
        // expect this behaviour.
        return Thread.currentThread().getContextClassLoader();
    }

    @Test
    void getTCL_returnsCurrentThreadContextClassLoader() {
        // GIVEN a custom class loader is set as the thread context class loader
        URL[] emptyUrls = new URL[0];
        ClassLoader customLoader = new URLClassLoader(emptyUrls, null);
        Thread.currentThread().setContextClassLoader(customLoader);
        // WHEN Loader.getTCL() is invoked
        ClassLoader result = Loader.getTCL();
        // THEN the returned class loader is exactly the one we set
        assertSame(customLoader, result, "Loader.getTCL() should return the thread's current context class loader");
    }

    @Test
    void getTCL_returnsNullWhenThreadContextClassLoaderIsNull() {
        // GIVEN the thread context class loader is explicitly set to null
        Thread.currentThread().setContextClassLoader(null);
        // WHEN Loader.getTCL() is invoked
        ClassLoader result = Loader.getTCL();
        // THEN the result should be null
        assertNull(result, "Loader.getTCL() should return null when the thread's context class loader is null");
    }

    @Test
    void getTCL_returnsAnonymousCustomClassLoader() {
        // GIVEN an anonymous subclass of ClassLoader set as the context loader
        ClassLoader customLoader = new ClassLoader(null) {
        };
        Thread.currentThread().setContextClassLoader(customLoader);
        // WHEN calling the method under test
        ClassLoader result = Loader.getTCL();
        // THEN the exact instance we set is returned
        assertSame(customLoader, result, "Loader.getTCL() must return the anonymous custom ClassLoader that was set");
    }

    @Test
    void getTCL_threadIsolation_workerChangesDoNotAffectMainThread() throws Exception {
        // GIVEN the main thread has its original (non‑null) context class loader
        ClassLoader mainOriginal = Thread.currentThread().getContextClassLoader();
        ClassLoader beforeWorker = Loader.getTCL();
        // Set up synchronization primitives
        CountDownLatch workerReady = new CountDownLatch(1);
        CountDownLatch workerDone = new CountDownLatch(1);
        AtomicReference<ClassLoader> workerResult = new AtomicReference<>();
        // Worker thread that changes its own context class loader
        Thread worker = new Thread(() -> {
            try {
                ClassLoader workerLoader = new URLClassLoader(new URL[0], null);
                Thread.currentThread().setContextClassLoader(workerLoader);
                // signal that the loader is set
                workerReady.countDown();
                workerResult.set(Loader.getTCL());
            } finally {
                // signal completion
                workerDone.countDown();
            }
        });
        worker.start();
        // Wait until the worker has set its loader
        workerReady.await();
        // Ensure the main thread's loader hasn't changed
        ClassLoader afterWorkerStart = Loader.getTCL();
        assertSame(mainOriginal, afterWorkerStart, "Main thread's context class loader must stay unchanged while worker runs");
        // Wait for the worker to finish
        workerDone.await();
        // Verify the worker saw its own custom loader
        assertNotNull(workerResult.get(), "Worker should have a non‑null class loader");
        assertNotSame(mainOriginal, workerResult.get(), "Worker's class loader must be different from the main thread's loader");
        // Verify the main thread still sees the original loader after the worker finishes
        ClassLoader afterWorker = Loader.getTCL();
        assertSame(mainOriginal, afterWorker, "Main thread's context class loader must remain unchanged after worker terminates");
        assertSame(beforeWorker, afterWorker, "Value before and after worker execution should be identical");
    }

    @Test
    void getTCL_threadIsolation_workerSetsNullDoesNotAffectMainThread() throws Exception {
        // GIVEN the main thread's original loader (non‑null)
        ClassLoader mainOriginal = Thread.currentThread().getContextClassLoader();
        assertNotNull(mainOriginal, "Test assumes the default context class loader is non‑null");
        ClassLoader beforeWorker = Loader.getTCL();
        // Synchronisation helpers
        CountDownLatch workerReady = new CountDownLatch(1);
        CountDownLatch workerDone = new CountDownLatch(1);
        AtomicReference<ClassLoader> workerResult = new AtomicReference<>();
        Thread worker = new Thread(() -> {
            try {
                Thread.currentThread().setContextClassLoader(null);
                workerReady.countDown();
                workerResult.set(Loader.getTCL());
            } finally {
                workerDone.countDown();
            }
        });
        worker.start();
        // Wait until the worker has set its loader to null
        workerReady.await();
        // Main thread should still see its original loader
        assertSame(mainOriginal, Loader.getTCL(), "Main thread's loader must stay unchanged while worker sets null");
        // Wait for worker to finish
        workerDone.await();
        // Verify worker observed null
        assertNull(workerResult.get(), "Worker thread should see a null context class loader");
        // Verify main thread still sees its original loader after worker finishes
        assertSame(mainOriginal, Loader.getTCL(), "Main thread's loader must remain unchanged after worker finishes");
        assertSame(beforeWorker, Loader.getTCL(), "Value before and after worker execution should be identical for main thread");
    }

    @Test
    void getTCL_securityException_propagatesWhenPermissionDenied() {
        // The SecurityManager API is deprecated and may be unavailable on recent JDKs.
        // If we cannot install a custom SecurityManager we skip the test.
        try {
            System.setSecurityManager(null);
        } catch (UnsupportedOperationException ignored) {
            Assumptions.assumeTrue(false, "SecurityManager not supported on this JVM");
        }
        // Save the existing security manager (may be null)
        SecurityManager originalSM = System.getSecurityManager();
        // Install a restrictive SecurityManager that denies "getClassLoader"
        SecurityManager restrictiveSM = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Access to getClassLoader denied by test SecurityManager");
                }
                // Allow all other permissions
            }
        };
        try {
            System.setSecurityManager(restrictiveSM);
        } catch (UnsupportedOperationException e) {
            Assumptions.assumeTrue(false, "SecurityManager cannot be set on this JVM");
            // unreachable, but keeps the compiler happy
            return;
        }
        try {
            // The call should now throw a SecurityException
            assertThrows(SecurityException.class, Loader::getTCL, "Loader.getTCL() must propagate SecurityException when the permission is denied");
        } finally {
            // Restore the original security manager
            System.setSecurityManager(originalSM);
        }
    }
}
