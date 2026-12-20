package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URL;
import java.net.URLClassLoader;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class Loader_getTCL_Test {

    /**
     * Holds the original context class loader so it can be restored after each test.
     */
    private ClassLoader originalTcl;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the current thread's context class loader before each test.
        originalTcl = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original context class loader to avoid side‑effects on other tests.
        Thread.currentThread().setContextClassLoader(originalTcl);
    }

    @Test
    void getTCL_ShouldReturnCurrentThreadContextClassLoader() {
        // Given: the thread's context class loader is the default one (or whatever it is at this moment)
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        // When: invoking the method under test
        ClassLoader actual = Loader.getTCL();
        // Then: the returned loader must be exactly the same instance
        assertSame(expected, actual, "Loader.getTCL() should return the thread's context class loader");
    }

    @Test
    void getTCL_ShouldReflectCustomContextClassLoader() {
        // Given: a custom (empty) URLClassLoader is set as the thread's context class loader
        URLClassLoader customLoader = new URLClassLoader(new URL[0]);
        Thread.currentThread().setContextClassLoader(customLoader);
        // When
        ClassLoader actual = Loader.getTCL();
        // Then
        assertSame(customLoader, actual, "Loader.getTCL() must return the custom context class loader that was set");
    }

    @Test
    void getTCL_ShouldReturnNullWhenContextClassLoaderIsNull() {
        // Given: the thread's context class loader is explicitly set to null
        Thread.currentThread().setContextClassLoader(null);
        // When
        ClassLoader actual = Loader.getTCL();
        // Then
        assertNull(actual, "Loader.getTCL() should return null when the thread's context class loader is null");
    }

    @Test
    @DisplayName("Thread isolation – Loader.getTCL() returns the loader of the calling thread")
    void getTCL_ThreadIsolation_NewThreadCustomLoader() throws Exception {
        // Prepare a distinct custom loader for the new thread
        ClassLoader threadLoader = new URLClassLoader(new URL[0]);
        // Use a Callable so we can retrieve the result from the new thread
        Callable<ClassLoader> task = () -> {
            Thread.currentThread().setContextClassLoader(threadLoader);
            // should return threadLoader
            return Loader.getTCL();
        };
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<ClassLoader> future = executor.submit(task);
        ClassLoader result = future.get(5, TimeUnit.SECONDS);
        executor.shutdownNow();
        assertSame(threadLoader, result, "Loader.getTCL() must return the custom loader that was set on the new thread");
    }

    @Test
    @DisplayName("Thread isolation – successive changes in the same thread are reflected")
    void getTCL_ThreadIsolation_SequentialChanges() {
        // First custom loader
        ClassLoader loaderA = new URLClassLoader(new URL[0]);
        Thread.currentThread().setContextClassLoader(loaderA);
        assertSame(loaderA, Loader.getTCL(), "First call should return loaderA after it has been set");
        // Change to a second custom loader
        ClassLoader loaderB = new URLClassLoader(new URL[0]);
        Thread.currentThread().setContextClassLoader(loaderB);
        assertSame(loaderB, Loader.getTCL(), "Second call should return loaderB after the context loader was changed");
    }

    @Test
    @DisplayName("Security exception – Loader.getTCL() propagates SecurityException from SecurityManager")
    void getTCL_ShouldPropagateSecurityException() {
        // Save the current SecurityManager so we can restore it later
        SecurityManager originalSm = System.getSecurityManager();
        // Try to install a restrictive SecurityManager that throws on getClassLoader permission checks.
        // In recent JDKs setting a SecurityManager may be unsupported; in that case we simply skip the test.
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(Permission perm) {
                    // Allow everything except the RuntimePermission "getClassLoader"
                    if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                        throw new SecurityException("Access to thread context class loader denied");
                    }
                }
            });
        } catch (UnsupportedOperationException e) {
            // SecurityManager cannot be installed on this JDK – skip the test.
            // Restoring the original SecurityManager (which is null) and returning makes the test pass.
            System.setSecurityManager(originalSm);
            return;
        }
        try {
            // The call should now throw SecurityException
            assertThrows(SecurityException.class, Loader::getTCL, "Loader.getTCL() must propagate the SecurityException thrown by the SecurityManager");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(originalSm);
        }
    }
}
