package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.security.AccessControlException;

@ExtendWith(MockitoExtension.class)
class OptionHelper_getSystemProperties_Test {

    @AfterEach
    void teardownAfterEach() {
        // Clean up any test keys that might have been added to the real system
        System.clearProperty("test.key");
    }

    @Test
    @DisplayName("OptionHelper.getSystemProperties() should return the current System properties")
    void testGetSystemPropertiesReturnsSystemProperties() {
        // Capture a snapshot of the real system properties
        Properties expected = System.getProperties();
        // Call the method under test
        Properties actual = OptionHelper.getSystemProperties();
        // The returned object should be the same instance as System.getProperties()
        // (OptionHelper simply returns the result of the call)
        assertSame(expected, actual, "The returned Properties instance should be the same as System.getProperties()");
    }

    @Test
    @DisplayName("OptionHelper.getSystemProperties() should return an empty Properties when a SecurityException is thrown")
    void testGetSystemPropertiesHandlesSecurityException() {
        // Mock the static System class to throw a SecurityException when getProperties() is invoked
        try (MockedStatic<System> systemMock = mockStatic(System.class)) {
            systemMock.when(System::getProperties).thenThrow(new SecurityException("access denied"));
            // Invoke the focal method
            Properties result = OptionHelper.getSystemProperties();
            // Verify that an empty Properties object is returned (size 0)
            assertNotNull(result, "Result should never be null");
            assertTrue(result.isEmpty(), "Resulting Properties should be empty when a SecurityException occurs");
        }
    }

    /*  Identity – ensure the same reference is returned when no security
     *  restrictions are present.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Returned object is the same instance as System.getProperties()")
    void testIdentitySameInstance() {
        Properties sysProps = System.getProperties();
        Properties result = OptionHelper.getSystemProperties();
        assertSame(sysProps, result, "OptionHelper must return the exact same Properties object that System provides");
    }

    /*  Mutability – modifications to the returned Properties affect the
     *  actual system properties.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Changes to the returned Properties affect System properties")
    void testMutabilityAffectsSystemProperties() {
        Properties props = OptionHelper.getSystemProperties();
        props.setProperty("test.key", "testValue");
        // Verify that the change is reflected in the global System properties
        assertEquals("testValue", System.getProperty("test.key"), "Modifying the returned Properties must modify the underlying system properties");
    }

    /*  Distinct fallback instances – each call while blocked must yield a new
     *  empty Properties object.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Successive calls under SecurityException return distinct empty Properties")
    void testDistinctEmptyInstancesOnSecurityException() {
        try (MockedStatic<System> systemMock = mockStatic(System.class)) {
            systemMock.when(System::getProperties).thenThrow(new SecurityException("blocked"));
            Properties first = OptionHelper.getSystemProperties();
            Properties second = OptionHelper.getSystemProperties();
            assertNotSame(first, second, "Each fallback Properties instance must be a distinct object");
            assertTrue(first.isEmpty() && second.isEmpty(), "Both fallback Properties objects must be empty");
        }
    }

    /*  Isolation – modifications to the fallback Properties must NOT affect
     *  the real system properties.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Modifications to fallback Properties do not affect System properties")
    void testFallbackIsolationFromSystemProperties() {
        try (MockedStatic<System> systemMock = mockStatic(System.class)) {
            systemMock.when(System::getProperties).thenThrow(new SecurityException("blocked"));
            Properties fallback = OptionHelper.getSystemProperties();
            fallback.setProperty("test.key", "fallbackValue");
            // The real system properties should remain untouched
            assertNull(System.getProperty("test.key"), "Adding entries to the fallback Properties must not affect System properties");
        }
    }

    /*  Null system properties safety – if System.getProperties() returns null,
     *  the helper should still return a non‑null (empty) Properties instance.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("OptionHelper never returns null even if System.getProperties() returns null")
    void testNeverReturnsNullWhenSystemPropertiesIsNull() {
        try (MockedStatic<System> systemMock = mockStatic(System.class)) {
            systemMock.when(System::getProperties).thenReturn(null);
            Properties result = OptionHelper.getSystemProperties();
            assertNotNull(result, "OptionHelper must never return null");
            assertTrue(result.isEmpty(), "When System.getProperties() is null, OptionHelper should return an empty Properties");
        }
    }

    /*  AccessControlException – a subclass of SecurityException – must be
     *  treated the same way.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("AccessControlException is handled like SecurityException")
    void testAccessControlExceptionHandling() {
        try (MockedStatic<System> systemMock = mockStatic(System.class)) {
            systemMock.when(System::getProperties).thenThrow(new AccessControlException("access denied"));
            Properties result = OptionHelper.getSystemProperties();
            assertNotNull(result, "Result should not be null even when AccessControlException occurs");
            assertTrue(result.isEmpty(), "Resulting Properties should be empty when an AccessControlException is thrown");
        }
    }

    /*  Unexpected RuntimeException – the method must NOT swallow it.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Unexpected NullPointerException propagates out of getSystemProperties()")
    void testUnexpectedRuntimeExceptionPropagation() {
        try (MockedStatic<System> systemMock = mockStatic(System.class)) {
            systemMock.when(System::getProperties).thenThrow(new NullPointerException("unexpected NPE"));
            assertThrows(NullPointerException.class, OptionHelper::getSystemProperties, "A NullPointerException thrown by System.getProperties() should propagate unchanged");
        }
    }
}
