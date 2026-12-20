package ch.qos.logback.core.util;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
// added import
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@ExtendWith(MockitoExtension.class)
class OptionHelper_propertyLookup_Test {

    @Mock
    PropertyContainer pc1;

    @Mock
    PropertyContainer pc2;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean system‑property space for each test.
        System.clearProperty("test.key");
        System.clearProperty("user.home");
        System.clearProperty("override.test");
        System.clearProperty("sys.precedence");
        System.clearProperty("pc2.null.sys.present");
        System.clearProperty("both.sys.and.env");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean any system property that a test may have set.
        System.clearProperty("test.key");
        System.clearProperty("user.home");
        System.clearProperty("override.test");
        System.clearProperty("sys.precedence");
        System.clearProperty("pc2.null.sys.present");
        System.clearProperty("both.sys.and.env");
    }

    @Test
    void shouldReturnValueFromFirstPropertyContainer() {
        // GIVEN
        String key = "myKey";
        String expected = "valueFromPc1";
        when(pc1.getProperty(key)).thenReturn(expected);
        // WHEN
        String actual = OptionHelper.propertyLookup(key, pc1, pc2);
        // THEN
        assertEquals(expected, actual, "Value should be taken from the first PropertyContainer");
        verify(pc1).getProperty(key);
        verifyNoMoreInteractions(pc2);
    }

    @Test
    void shouldReturnValueFromSecondPropertyContainerWhenFirstIsNull() {
        // GIVEN
        String key = "myKey";
        String expected = "valueFromPc2";
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(expected);
        // WHEN
        String actual = OptionHelper.propertyLookup(key, pc1, pc2);
        // THEN
        assertEquals(expected, actual, "Value should be taken from the second PropertyContainer");
        verify(pc1).getProperty(key);
        verify(pc2).getProperty(key);
    }

    @Test
    void shouldReturnSystemPropertyWhenBothContainersReturnNull() {
        // GIVEN
        String key = "user.home";
        String expected = "/tmp/home";
        System.setProperty(key, expected);
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(null);
        // WHEN
        String actual = OptionHelper.propertyLookup(key, pc1, pc2);
        // THEN
        assertEquals(expected, actual, "System property should be returned when containers are null");
        verify(pc1).getProperty(key);
        verify(pc2).getProperty(key);
    }

    @Test
    void shouldReturnEnvVariableWhenContainersAndSystemPropertyReturnNull() {
        // GIVEN
        // Choose an environment variable that is almost guaranteed to exist on most OSes.
        // On Unix/macOS it's "PATH", on Windows it's also "PATH".
        String key = "PATH";
        // read directly to know expected value
        String envValue = OptionHelper.getEnv(key);
        assumeTrue(envValue != null && !envValue.isEmpty(), "Environment variable PATH must be present for this test to be meaningful.");
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(null);
        // Ensure no system property masks the env variable.
        System.clearProperty(key);
        // WHEN
        String actual = OptionHelper.propertyLookup(key, pc1, pc2);
        // THEN
        assertEquals(envValue, actual, "Value should be taken from environment variables");
        verify(pc1).getProperty(key);
        verify(pc2).getProperty(key);
    }

    @Test
    void shouldReturnNullWhenNoSourceProvidesTheKey() {
        // GIVEN
        String key = "non.existent.key";
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(null);
        // no system property
        System.clearProperty(key);
        // Mock getEnv to return null as well
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getEnv(key)).thenReturn(null);
            // WHEN
            String actual = OptionHelper.propertyLookup(key, pc1, pc2);
            // THEN
            assertNull(actual, "When nothing defines the key, null should be returned");
            verify(pc1).getProperty(key);
            verify(pc2).getProperty(key);
        }
    }

    @Test
    void shouldReturnEmptyStringWhenPc1ReturnsEmptyString() {
        // GIVEN
        String key = "empty.from.pc1";
        when(pc1.getProperty(key)).thenReturn("");
        // WHEN
        String actual = OptionHelper.propertyLookup(key, pc1, pc2);
        // THEN
        assertEquals("", actual, "Empty string is a valid (non‑null) value and must be returned as‑is");
        verify(pc1).getProperty(key);
        verifyNoInteractions(pc2);
    }

    @Test
    void pc2ShouldOverrideSystemPropertyWhenBothPresent() {
        // GIVEN
        String key = "override.test";
        String pc2Value = "pc2Value";
        String sysValue = "systemValue";
        System.setProperty(key, sysValue);
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(pc2Value);
        // WHEN
        String actual = OptionHelper.propertyLookup(key, pc1, pc2);
        // THEN
        assertEquals(pc2Value, actual, "pc2 value must win over system property");
        verify(pc1).getProperty(key);
        verify(pc2).getProperty(key);
    }

    @Test
    void systemPropertyShouldPrecedeEnvironmentVariable() {
        // GIVEN
        String key = "sys.precedence";
        String sysValue = "sysVal";
        String envValue = "envVal";
        System.setProperty(key, sysValue);
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(null);
        // Mock getEnv to return a different value
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getEnv(key)).thenReturn(envValue);
            // WHEN
            String actual = OptionHelper.propertyLookup(key, pc1, pc2);
            // THEN
            assertEquals(sysValue, actual, "System property must win over environment variable");
            verify(pc1).getProperty(key);
            verify(pc2).getProperty(key);
        }
    }

    @Test
    void shouldFallBackToSystemPropertyWhenPc2ReturnsNull() {
        // GIVEN
        String key = "pc2.null.sys.present";
        String sysValue = "presentSysValue";
        System.setProperty(key, sysValue);
        when(pc1.getProperty(key)).thenReturn(null);
        // pc2 is non‑null but returns null
        when(pc2.getProperty(key)).thenReturn(null);
        // WHEN
        String actual = OptionHelper.propertyLookup(key, pc1, pc2);
        // THEN
        assertEquals(sysValue, actual, "System property should be used when pc2 returns null");
        verify(pc1).getProperty(key);
        verify(pc2).getProperty(key);
    }

    @Test
    void systemPropertyShouldWinWhenBothSystemAndEnvExist() {
        // GIVEN
        String key = "both.sys.and.env";
        String sysValue = "systemOnlyValue";
        String envValue = "envOnlyValue";
        System.setProperty(key, sysValue);
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(null);
        // Mock getEnv to return a different value
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getEnv(key)).thenReturn(envValue);
            // WHEN
            String actual = OptionHelper.propertyLookup(key, pc1, pc2);
            // THEN
            assertEquals(sysValue, actual, "System property must be returned when both system and env are present");
            verify(pc1).getProperty(key);
            verify(pc2).getProperty(key);
        }
    }

    @Test
    void shouldThrowNullPointerExceptionWhenPc1IsNull() {
        // GIVEN
        String key = "some.key";
        PropertyContainer nullPc1 = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OptionHelper.propertyLookup(key, nullPc1, pc2), "Calling propertyLookup with a null pc1 must throw NPE");
    }

    @Test
    void shouldPropagateExceptionFromPc1GetProperty() {
        // GIVEN
        String key = "faulty.key";
        RuntimeException cause = new RuntimeException("pc1 failure");
        when(pc1.getProperty(key)).thenThrow(cause);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> OptionHelper.propertyLookup(key, pc1, pc2), "Exception from pc1.getProperty must propagate");
        assertSame(cause, thrown, "The original exception should be re‑thrown");
    }

    @Test
    void shouldPropagateExceptionFromPc2GetPropertyWhenPc1ReturnsNull() {
        // GIVEN
        String key = "fallback.key";
        IllegalStateException cause = new IllegalStateException("pc2 failure");
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenThrow(cause);
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> OptionHelper.propertyLookup(key, pc1, pc2), "Exception from pc2.getProperty must propagate");
        assertSame(cause, thrown, "The original exception should be re‑thrown");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenKeyIsNullAndSystemPropertyAccessFails() {
        // GIVEN
        String key = null;
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OptionHelper.propertyLookup(key, pc1, pc2), "Null key should eventually cause System.getProperty(null) to throw NPE");
    }

    @Test
    void shouldPropagateSecurityExceptionFromSystemPropertyAccess() {
        // GIVEN
        String key = "secure.key";
        SecurityException secEx = new SecurityException("access denied");
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(null);
        // Mock static getSystemProperty(key, null) to throw SecurityException
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getSystemProperty(eq(key), isNull())).thenThrow(secEx);
            // WHEN / THEN
            SecurityException thrown = assertThrows(SecurityException.class, () -> OptionHelper.propertyLookup(key, pc1, pc2), "SecurityException from system property lookup must propagate");
            assertSame(secEx, thrown, "The original SecurityException should be re‑thrown");
        }
    }

    @Test
    void shouldPropagateSecurityExceptionFromEnvironmentLookup() {
        // GIVEN
        String key = "env.secure";
        SecurityException secEx = new SecurityException("env access denied");
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(null);
        // Ensure system property is also null so lookup proceeds to env
        System.clearProperty(key);
        // Mock static getEnv to throw SecurityException
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getEnv(key)).thenThrow(secEx);
            // WHEN / THEN
            SecurityException thrown = assertThrows(SecurityException.class, () -> OptionHelper.propertyLookup(key, pc1, pc2), "SecurityException from environment lookup must propagate");
            assertSame(secEx, thrown, "The original SecurityException should be re‑thrown");
        }
    }
}
