package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OptionHelper_propertyLookup_Test {

    private static final String KEY = "test.key";

    @Mock
    PropertyContainer pc1;

    @Mock
    PropertyContainer pc2;

    private static class BasicCase {

        final String key;

        // null means pc1 returns null, empty string is a legit value
        final String pc1Value;

        // null means pc2 returns null, can also be empty string
        final String pc2Value;

        // null means no system property
        final String sysPropValue;

        // null means no env var
        final String envValue;

        // null means we expect null result
        final String expected;

        BasicCase(String key, String pc1Value, String pc2Value, String sysPropValue, String envValue, String expected) {
            this.key = key;
            this.pc1Value = pc1Value;
            this.pc2Value = pc2Value;
            this.sysPropValue = sysPropValue;
            this.envValue = envValue;
            this.expected = expected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito @Mock fields are already initialised by the extension.
        // Ensure no leftover system properties from previous tests.
        System.clearProperty(KEY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any system property that a test may have set.
        System.clearProperty(KEY);
    }

    private static Stream<BasicCase> basicCasesProvider() {
        return Stream.of(// pc1 provides a non‑null value; others ignored
        new BasicCase("my.key", "valueFromPc1", "valueFromPc2", "sysValue", "envValue", "valueFromPc1"), // pc1 null, pc2 provides value
        new BasicCase("my.key", null, "valueFromPc2", "sysValue", "envValue", "valueFromPc2"), // both containers null, system property used
        new BasicCase("sys.prop.key", null, null, "systemValue", "envValue", "systemValue"), // both containers null, system property used
        new BasicCase("sys.prop.key2", null, null, "systemValue2", "envValue2", "systemValue2"), // no system property, env var used
        new BasicCase("ENV_VAR_KEY", null, null, null, "envValue", "envValue"), // nothing found → null
        new BasicCase("non.existent.key", null, null, null, null, null));
    }

    @Test
    void whenPc1HasValue_thenReturnedDirectly() {
        // given
        when(pc1.getProperty(KEY)).thenReturn("valueFromPc1");
        // pc2 should not be consulted – no stubbing needed
        // when
        String result = OptionHelper.propertyLookup(KEY, pc1, pc2);
        // then
        assertEquals("valueFromPc1", result);
        verify(pc1, times(1)).getProperty(KEY);
        verify(pc2, never()).getProperty(anyString());
    }

    @Test
    void whenPc1NullAndPc2HasValue_thenReturnedFromPc2() {
        // given
        when(pc1.getProperty(KEY)).thenReturn(null);
        when(pc2.getProperty(KEY)).thenReturn("valueFromPc2");
        // when
        String result = OptionHelper.propertyLookup(KEY, pc1, pc2);
        // then
        assertEquals("valueFromPc2", result);
        verify(pc1, times(1)).getProperty(KEY);
        verify(pc2, times(1)).getProperty(KEY);
    }

    @Test
    void whenPc1AndPc2Null_thenSystemPropertyIsUsed() {
        // given
        when(pc1.getProperty(KEY)).thenReturn(null);
        when(pc2.getProperty(KEY)).thenReturn(null);
        System.setProperty(KEY, "valueFromSystem");
        // when
        String result = OptionHelper.propertyLookup(KEY, pc1, pc2);
        // then
        assertEquals("valueFromSystem", result);
        verify(pc1, times(1)).getProperty(KEY);
        verify(pc2, times(1)).getProperty(KEY);
    }

    @Test
    void whenAllSourcesFail_thenReturnsNull() {
        // given
        when(pc1.getProperty(KEY)).thenReturn(null);
        when(pc2.getProperty(KEY)).thenReturn(null);
        System.clearProperty(KEY);
        // when
        String result = OptionHelper.propertyLookup(KEY, pc1, pc2);
        // then
        assertNull(result);
        verify(pc1, times(1)).getProperty(KEY);
        verify(pc2, times(1)).getProperty(KEY);
    }

    @ParameterizedTest(name = "[{index}] key={0.key}")
    @MethodSource("basicCasesProvider")
    void propertyLookup_basicPrecedence(BasicCase c) {
        // ----- arrange -------------------------------------------------
        when(pc1.getProperty(c.key)).thenReturn(c.pc1Value);
        when(pc2.getProperty(c.key)).thenReturn(c.pc2Value);
        if (c.sysPropValue != null) {
            System.setProperty(c.key, c.sysPropValue);
        } else {
            System.clearProperty(c.key);
        }
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getEnv(c.key)).thenReturn(c.envValue);
            // ----- act -------------------------------------------------
            String result = OptionHelper.propertyLookup(c.key, pc1, pc2);
            // ----- assert ----------------------------------------------
            assertEquals(c.expected, result);
            verify(pc1, times(1)).getProperty(c.key);
            if (c.pc1Value == null) {
                verify(pc2, times(1)).getProperty(c.key);
            } else {
                verify(pc2, never()).getProperty(anyString());
            }
        }
    }

    @Test
    void whenKeyIsNull_thenReturnsNull() {
        // pc1 and pc2 return null for a null key
        when(pc1.getProperty(null)).thenReturn(null);
        when(pc2.getProperty(null)).thenReturn(null);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getEnv(null)).thenReturn(null);
            // System.getProperty(null) throws NPE, but OptionHelper.getSystemProperty handles it internally.
            // We let the real method run – it will return null.
            String result = OptionHelper.propertyLookup(null, pc1, pc2);
            assertNull(result);
        }
    }

    @Test
    void whenPc1IsNull_thenThrowsNullPointerException() {
        // pc1 argument itself is null – the method dereferences it immediately.
        assertThrows(NullPointerException.class, () -> OptionHelper.propertyLookup("any.key", null, pc2));
    }

    @Test
    void whenPc1ReturnsEmptyString_thenEmptyStringWins() {
        // pc1 returns empty string, pc2 and other sources have non‑empty values.
        when(pc1.getProperty("my.key")).thenReturn("");
        // pc2 is not consulted – no stub needed
        System.setProperty("my.key", "systemValue");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getEnv("my.key")).thenReturn("envValue");
            String result = OptionHelper.propertyLookup("my.key", pc1, pc2);
            assertEquals("", result);
        }
    }

    @Test
    void whenSystemPropertyIsEmptyString_thenItOverridesEnvVar() {
        // pc1 & pc2 return null, system property set to empty string, env var non‑empty.
        when(pc1.getProperty("override.key")).thenReturn(null);
        when(pc2.getProperty("override.key")).thenReturn(null);
        System.setProperty("override.key", "");
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getEnv("override.key")).thenReturn("envValue");
            String result = OptionHelper.propertyLookup("override.key", pc1, pc2);
            assertEquals("", result);
        }
    }

    @Test
    void whenPc2PresentButReturnsNull_thenEnvVarIsUsed() {
        // pc1 null, pc2 null, system property absent, env var present.
        when(pc1.getProperty("ENV_ONLY")).thenReturn(null);
        when(pc2.getProperty("ENV_ONLY")).thenReturn(null);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getEnv("ENV_ONLY")).thenReturn("envOnlyValue");
            String result = OptionHelper.propertyLookup("ENV_ONLY", pc1, pc2);
            assertEquals("envOnlyValue", result);
        }
    }

    @Test
    void whenSystemPropertyAbsentButEnvExists_thenEnvIsReturned() {
        // Simulate a “null” system property by ensuring getSystemProperty returns null.
        when(pc1.getProperty("NULL_SYS_PROP")).thenReturn(null);
        when(pc2.getProperty("NULL_SYS_PROP")).thenReturn(null);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getSystemProperty("NULL_SYS_PROP", null)).thenReturn(null);
            mocked.when(() -> OptionHelper.getEnv("NULL_SYS_PROP")).thenReturn("envValueForNullSys");
            String result = OptionHelper.propertyLookup("NULL_SYS_PROP", pc1, pc2);
            assertEquals("envValueForNullSys", result);
        }
    }

    @Test
    void whenPc1ThrowsRuntimeException_thenExceptionPropagates() {
        when(pc1.getProperty("any.key")).thenThrow(new IllegalStateException("boom"));
        assertThrows(IllegalStateException.class, () -> OptionHelper.propertyLookup("any.key", pc1, null));
    }

    @Test
    void whenSystemPropertyAccessThrowsSecurityException_thenPropagates() {
        when(pc1.getProperty("secure.key")).thenReturn(null);
        when(pc2.getProperty("secure.key")).thenReturn(null);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getSystemProperty("secure.key", null)).thenThrow(new SecurityException("no access"));
            mocked.when(() -> OptionHelper.getEnv("secure.key")).thenReturn("env");
            assertThrows(SecurityException.class, () -> OptionHelper.propertyLookup("secure.key", pc1, pc2));
        }
    }

    @Test
    void whenEnvAccessThrowsSecurityException_thenPropagates() {
        when(pc1.getProperty("ENV_SECURE")).thenReturn(null);
        when(pc2.getProperty("ENV_SECURE")).thenReturn(null);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getSystemProperty("ENV_SECURE", null)).thenReturn(null);
            mocked.when(() -> OptionHelper.getEnv("ENV_SECURE")).thenThrow(new SecurityException("env blocked"));
            assertThrows(SecurityException.class, () -> OptionHelper.propertyLookup("ENV_SECURE", pc1, pc2));
        }
    }

    @Test
    void whenPc2IsNull_thenLookupContinuesGracefully() {
        // pc1 returns null, pc2 argument is null, system property not set, env not set → null result.
        when(pc1.getProperty("some.key")).thenReturn(null);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getEnv("some.key")).thenReturn(null);
            String result = OptionHelper.propertyLookup("some.key", pc1, null);
            assertNull(result);
            verify(pc1, times(1)).getProperty("some.key");
        }
    }

    @Test
    void whenKeyIsNull_thenThrowsNullPointerException() {
        when(pc1.getProperty(null)).thenReturn(null);
        when(pc2.getProperty(null)).thenReturn(null);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> OptionHelper.getEnv(null)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> OptionHelper.propertyLookup(null, pc1, pc2));
        }
    }
}
