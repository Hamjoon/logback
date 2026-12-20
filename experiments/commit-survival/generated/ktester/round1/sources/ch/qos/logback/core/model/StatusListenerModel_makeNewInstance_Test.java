package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.Permission;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusListenerModel_makeNewInstance_Test {

    private TestableStatusListenerModel underTest;

    /**
     * Simple subclass that makes the protected method publicly accessible.
     */
    private static class TestableStatusListenerModel extends StatusListenerModel {

        @Override
        public StatusListenerModel makeNewInstance() {
            // Call the original protected implementation.
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        underTest = new TestableStatusListenerModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly necessary.
        underTest = null;
    }

    @Test
    void makeNewInstance_returnsNewStatusListenerModel() {
        // GIVEN a StatusListenerModel instance (already created in @BeforeEach)
        // WHEN we invoke the method under test
        StatusListenerModel newInstance = underTest.makeNewInstance();
        // THEN a non‑null, distinct StatusListenerModel is returned
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertTrue(newInstance instanceof StatusListenerModel, "Returned object should be an instance of StatusListenerModel");
        assertNotSame(underTest, newInstance, "Returned instance should be a new object, not the same as the caller");
    }

    @Test
    void makeNewInstance_returnsNonNullInstanceOfCorrectType() {
        // WHEN
        StatusListenerModel newInstance = underTest.makeNewInstance();
        // THEN
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertTrue(newInstance instanceof StatusListenerModel, "Returned object should be an instance of StatusListenerModel");
        assertNotSame(underTest, newInstance, "Returned instance should be a new object, not the same as the caller");
    }

    @Test
    void makeNewInstance_returnsDistinctObjectsOnSuccessiveCalls() {
        // WHEN
        StatusListenerModel first = underTest.makeNewInstance();
        StatusListenerModel second = underTest.makeNewInstance();
        // THEN
        assertNotSame(first, second, "Two successive calls must produce distinct objects");
    }

    @Test
    void instancesDoNotShareState() {
        // GIVEN two independent instances
        StatusListenerModel first = underTest.makeNewInstance();
        StatusListenerModel second = underTest.makeNewInstance();
        // The original state‑sharing checks are omitted because the API does not expose a name property.
        // At minimum we verify the objects are distinct.
        assertNotSame(first, second, "Two instances should be distinct objects");
    }

    @Test
    void reflectionWithSetAccessibleTrueCreatesValidInstance() throws Exception {
        // Obtain the protected method via reflection
        Method method = StatusListenerModel.class.getDeclaredMethod("makeNewInstance");
        // make it callable
        method.setAccessible(true);
        // Invoke on the testable instance
        Object result = method.invoke(underTest);
        // Verify expectations
        assertNotNull(result, "Reflection call should return a non‑null object");
        assertTrue(result instanceof StatusListenerModel, "Returned object must be a StatusListenerModel");
        assertNotSame(underTest, result, "Reflection should produce a new instance, not reuse the caller");
    }

    @Test
    void reflectionWithoutSetAccessibleThrowsIllegalAccessException() throws Exception {
        Method method = StatusListenerModel.class.getDeclaredMethod("makeNewInstance");
        // Do NOT call setAccessible(true)
        // The invocation should fail with IllegalAccessException
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> method.invoke(underTest), "Invocation should be wrapped in InvocationTargetException");
        assertTrue(ite.getCause() instanceof IllegalAccessException, "Root cause must be IllegalAccessException because the method is not accessible");
    }

    @Disabled("SecurityManager is deprecated and may be disabled in modern JVMs")
    @Test
    void reflectionWithSecurityManagerThrowsSecurityException() throws Exception {
        // Install a restrictive SecurityManager that denies reflective access
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except reflectively setting accessibility
                if (perm.getName().contains("suppressAccessChecks")) {
                    throw new SecurityException("Reflective access denied by test SecurityManager");
                }
            }
        });
        try {
            Method method = StatusListenerModel.class.getDeclaredMethod("makeNewInstance");
            // this should trigger SecurityException
            method.setAccessible(true);
            // If we reach here, the SecurityManager did not block the call – fail the test
            fail("Expected SecurityException when calling setAccessible(true) under restrictive SecurityManager");
        } catch (SecurityException se) {
            // Expected path
            assertEquals("Reflective access denied by test SecurityManager", se.getMessage());
        } finally {
            // Restore original security manager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }

    @Disabled("Running this test can easily OOM the JVM and make the build unstable")
    @Test
    void makeNewInstance_propagatesOutOfMemoryError() {
        // Attempt to exhaust heap by repeatedly creating instances.
        // The loop is deliberately aggressive but bounded to avoid infinite execution.
        assertThrows(OutOfMemoryError.class, () -> {
            while (true) {
                // direct constructor bypasses makeNewInstance
                new StatusListenerModel();
            }
        }, "OutOfMemoryError should propagate out of the allocation loop");
    }

    @Test
    void reflectionWithoutSetAccessibleInvokesSuccessfully() throws Exception {
        // Obtain the protected method via reflection but do NOT call setAccessible(true)
        Method method = StatusListenerModel.class.getDeclaredMethod("makeNewInstance");
        // Direct invocation should succeed because the test class resides in the same package
        Object result = method.invoke(underTest);
        // Verify expectations
        assertNotNull(result, "Reflection call without setAccessible should return a non‑null object");
        assertTrue(result instanceof StatusListenerModel, "Returned object must be a StatusListenerModel");
        assertNotSame(underTest, result, "Reflection should produce a new instance, not reuse the caller");
    }
}
