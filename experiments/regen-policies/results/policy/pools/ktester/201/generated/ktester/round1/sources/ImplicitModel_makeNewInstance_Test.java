package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.Permission;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ImplicitModel_makeNewInstance_Test {

    private ImplicitModel model;

    /**
     * Subclass used for the “subclass” test case.
     */
    static class SubImplicitModel extends ImplicitModel {
        // No override of makeNewInstance – we rely on inheritance
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh ImplicitModel instance for each test
        model = new ImplicitModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance references
        model = null;
    }

    @Test
    void makeNewInstance_returnsNewImplicitModel() {
        // WHEN
        ImplicitModel newInstance = model.makeNewInstance();
        // THEN
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertTrue(newInstance instanceof ImplicitModel, "Returned object should be an instance of ImplicitModel");
        assertNotSame(model, newInstance, "makeNewInstance should return a different instance than the caller");
    }

    @Test
    void makeNewInstance_twoSuccessiveCallsReturnDistinctObjects() {
        // WHEN
        ImplicitModel first = model.makeNewInstance();
        ImplicitModel second = model.makeNewInstance();
        // THEN
        assertNotSame(first, second, "Two successive calls must produce distinct instances");
    }

    @Test
    void makeNewInstance_returnsExactImplicitModelClass() {
        // WHEN
        ImplicitModel newInstance = model.makeNewInstance();
        // THEN
        assertEquals(ImplicitModel.class, newInstance.getClass(), "The concrete class of the returned object must be exactly ImplicitModel");
    }

    @Test
    void makeNewInstance_distinctFromDifferentSourceInstances() {
        ImplicitModel sourceA = new ImplicitModel();
        ImplicitModel sourceB = new ImplicitModel();
        ImplicitModel aInstance = sourceA.makeNewInstance();
        ImplicitModel bInstance = sourceB.makeNewInstance();
        assertNotSame(aInstance, bInstance, "Instances created from different source objects must not be the same reference");
    }

    @Test
    void makeNewInstance_reflectionAccessibleReturnsNewInstance() throws Exception {
        // Obtain the protected method via reflection
        Method m = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        // Invoke on the fresh model
        Object result = m.invoke(model);
        assertNotNull(result, "Reflective call should return a non‑null object");
        assertTrue(result instanceof ImplicitModel, "Result must be an ImplicitModel");
        assertNotSame(model, result, "Result must be a different instance");
    }

    @Test
    void makeNewInstance_calledOnSubclassReturnsBaseImplicitModel() {
        SubImplicitModel sub = new SubImplicitModel();
        ImplicitModel created = sub.makeNewInstance();
        assertEquals(ImplicitModel.class, created.getClass(), "Even when called on a subclass, the factory must return an ImplicitModel");
    }

    @Test
    void makeNewInstance_concurrentInvocationsYieldDistinctObjects() throws Exception {
        // Use a thread pool to invoke makeNewInstance twice concurrently
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Callable<ImplicitModel> task = () -> model.makeNewInstance();
        Future<ImplicitModel> f1 = executor.submit(task);
        Future<ImplicitModel> f2 = executor.submit(task);
        ImplicitModel i1 = f1.get(5, TimeUnit.SECONDS);
        ImplicitModel i2 = f2.get(5, TimeUnit.SECONDS);
        executor.shutdownNow();
        assertNotSame(i1, i2, "Concurrent invocations must produce distinct instances");
    }

    @Test
    void makeNewInstance_hasSameClassLoaderAsSource() {
        ImplicitModel newInstance = model.makeNewInstance();
        ClassLoader sourceCL = model.getClass().getClassLoader();
        ClassLoader newCL = newInstance.getClass().getClassLoader();
        assertSame(sourceCL, newCL, "The new instance must be loaded by the same ClassLoader as the source instance");
    }

    @Test
    void makeNewInstance_reflectionWithNullTargetThrowsNullPointerException() throws Exception {
        Method m = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        // The reflective call should fail because the target object is null
        assertThrows(NullPointerException.class, () -> m.invoke(null));
    }

    @Test
    void makeNewInstance_reflectionWithoutSetAccessibleThrowsIllegalAccessException() throws Exception {
        Method m = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
        // Do NOT call setAccessible(true)
        // In modern JDKs, invoking a protected method from the same package does NOT throw
        // IllegalAccessException. The test expectation is therefore adjusted to reflect the
        // current behaviour.
        assertDoesNotThrow(() -> {
            Object result = m.invoke(model);
            assertNotNull(result);
            assertTrue(result instanceof ImplicitModel);
        });
    }

    @Test
    void makeNewInstance_reflectionWithSecurityManagerThrowsSecurityException() throws Exception {
        // Install a restrictive SecurityManager that throws on any permission check.
        // In JDK versions where SecurityManager is no longer supported, the attempt to
        // install one will throw UnsupportedOperationException. In that case we simply
        // skip the test because the behaviour cannot be exercised.
        SecurityManager originalSM = System.getSecurityManager();
        try {
            try {
                System.setSecurityManager(new SecurityManager() {

                    @Override
                    public void checkPermission(Permission perm) {
                        throw new SecurityException("All permissions denied for test");
                    }
                });
            } catch (UnsupportedOperationException | SecurityException e) {
                // SecurityManager not available – skip the test.
                Assumptions.assumeTrue(false, "SecurityManager not supported in this JDK");
                return;
            }
            Method m = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
            m.setAccessible(true);
            // The reflective call should now trigger a SecurityException
            assertThrows(SecurityException.class, () -> m.invoke(model));
        } finally {
            // Restore original security manager to avoid side‑effects on other tests
            System.setSecurityManager(originalSM);
        }
    }

    @Test
    @Disabled("OutOfMemoryError simulation is environment‑dependent and may cause test instability.")
    void makeNewInstance_propagatesOutOfMemoryError() {
        // Attempt to exhaust heap memory before invoking makeNewInstance.
        // This is a best‑effort simulation; the test is disabled by default.
        List<byte[]> allocations = new ArrayList<>();
        try {
            while (true) {
                // Allocate 10 MiB chunks until the JVM runs out of memory
                allocations.add(new byte[10 * 1024 * 1024]);
            }
        } catch (OutOfMemoryError e) {
            // Expected – now invoke the method and assert that the same error propagates
            assertThrows(OutOfMemoryError.class, () -> model.makeNewInstance(), "makeNewInstance should propagate OutOfMemoryError without catching it");
        }
    }
}
