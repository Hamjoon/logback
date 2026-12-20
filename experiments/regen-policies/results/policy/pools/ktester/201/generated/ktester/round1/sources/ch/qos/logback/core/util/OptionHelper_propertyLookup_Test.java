package ch.qos.logback.core.util;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.spi.PropertyContainer;

@ExtendWith(MockitoExtension.class)
class OptionHelper_propertyLookup_Test {

    @Mock
    PropertyContainer pc1;

    @Mock
    PropertyContainer pc2;

    @AfterEach
    void teardownAfterEach() {
        // Ensure that any system property set during a test does not leak to the next one.
        System.clearProperty("test.system.property");
        System.clearProperty("java.home");
        System.clearProperty("config.path");
        System.clearProperty("service.url");
    }

    @Test
    void propertyLookup_returnsValueFromFirstContainer() {
        // given
        String key = "myKey";
        when(pc1.getProperty(key)).thenReturn("valueFromPc1");
        // when
        String result = OptionHelper.propertyLookup(key, pc1, pc2);
        // then
        assertEquals("valueFromPc1", result);
        verify(pc1).getProperty(key);
        verifyNoMoreInteractions(pc1, pc2);
    }

    @Test
    void propertyLookup_returnsValueFromSecondContainerWhenFirstIsNull() {
        // given
        String key = "myKey";
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn("valueFromPc2");
        // when
        String result = OptionHelper.propertyLookup(key, pc1, pc2);
        // then
        assertEquals("valueFromPc2", result);
        verify(pc1).getProperty(key);
        verify(pc2).getProperty(key);
        verifyNoMoreInteractions(pc1, pc2);
    }

    @Test
    void propertyLookup_returnsSystemPropertyWhenContainersDoNotContainKey() {
        // given
        String key = "test.system.property";
        String sysValue = "systemValue";
        System.setProperty(key, sysValue);
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(null);
        // when
        String result = OptionHelper.propertyLookup(key, pc1, pc2);
        // then
        assertEquals(sysValue, result);
        verify(pc1).getProperty(key);
        verify(pc2).getProperty(key);
        verifyNoMoreInteractions(pc1, pc2);
    }

    @Test
    void propertyLookup_returnsEnvVariableWhenContainersAndSystemPropertyAreNull() {
        // given
        // Choose an environment variable that is highly likely to exist on any OS.
        // "PATH" is a good candidate. If it does not exist, the test will be skipped.
        String envKey = "PATH";
        String envValue = OptionHelper.getEnv(envKey);
        Assumptions.assumeTrue(envValue != null && !envValue.isEmpty(), "Environment variable PATH is not defined; skipping test.");
        when(pc1.getProperty(envKey)).thenReturn(null);
        when(pc2.getProperty(envKey)).thenReturn(null);
        // ensure system property does not interfere
        System.clearProperty(envKey);
        // when
        String result = OptionHelper.propertyLookup(envKey, pc1, pc2);
        // then
        assertEquals(envValue, result);
        verify(pc1).getProperty(envKey);
        verify(pc2).getProperty(envKey);
        verifyNoMoreInteractions(pc1, pc2);
    }

    @Test
    void propertyLookup_returnsNullWhenNothingIsFound() {
        // given
        String key = "non.existent.key";
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(null);
        System.clearProperty(key);
        // Ensure that the environment does not contain the key (most likely true)
        Assumptions.assumeTrue(OptionHelper.getEnv(key) == null, "Environment unexpectedly contains key '" + key + "'. Test assumes it does not.");
        // when
        String result = OptionHelper.propertyLookup(key, pc1, pc2);
        // then
        assertNull(result);
        verify(pc1).getProperty(key);
        verify(pc2).getProperty(key);
        verifyNoMoreInteractions(pc1, pc2);
    }

    @Test
    void propertyLookup_prefersFirstContainerEvenIfSecondHasValue() {
        // given
        String key = "log.level";
        when(pc1.getProperty(key)).thenReturn("DEBUG");
        when(pc2.getProperty(key)).thenReturn("INFO");
        // when
        String result = OptionHelper.propertyLookup(key, pc1, pc2);
        // then
        assertEquals("DEBUG", result);
        verify(pc1).getProperty(key);
        verifyNoMoreInteractions(pc1, pc2);
    }

    @Test
    void propertyLookup_returnsSystemPropertyEvenIfEnvHasSameKey() {
        // given
        String key = "config.path";
        String sysValue = "/etc/config";
        System.setProperty(key, sysValue);
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(null);
        // when
        String result = OptionHelper.propertyLookup(key, pc1, pc2);
        // then
        assertEquals(sysValue, result);
        verify(pc1).getProperty(key);
        verify(pc2).getProperty(key);
        verifyNoMoreInteractions(pc1, pc2);
    }

    @Test
    void propertyLookup_returnsEnvVariableEvenIfSystemPropertyIsAbsent() {
        // given
        // typical env variable
        String envKey = "HOME";
        String envValue = OptionHelper.getEnv(envKey);
        Assumptions.assumeTrue(envValue != null && !envValue.isEmpty(), "Environment variable HOME is not defined; skipping test.");
        when(pc1.getProperty(envKey)).thenReturn(null);
        when(pc2.getProperty(envKey)).thenReturn(null);
        System.clearProperty(envKey);
        // when
        String result = OptionHelper.propertyLookup(envKey, pc1, pc2);
        // then
        assertEquals(envValue, result);
        verify(pc1).getProperty(envKey);
        verify(pc2).getProperty(envKey);
        verifyNoMoreInteractions(pc1, pc2);
    }

    @Test
    void propertyLookup_returnsValueFromSecondContainerEvenIfSystemPropertyExists() {
        // given
        String key = "service.url";
        String pc2Value = "http://localhost:8080";
        String sysValue = "http://system:8080";
        System.setProperty(key, sysValue);
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenReturn(pc2Value);
        // when
        String result = OptionHelper.propertyLookup(key, pc1, pc2);
        // then
        assertEquals(pc2Value, result);
        verify(pc1).getProperty(key);
        verify(pc2).getProperty(key);
        verifyNoMoreInteractions(pc1, pc2);
    }

    @Test
    void propertyLookup_returnsValueForEmptyKey() {
        // given
        String key = "";
        when(pc1.getProperty(key)).thenReturn("emptyKeyValue");
        // when
        String result = OptionHelper.propertyLookup(key, pc1, pc2);
        // then
        assertEquals("emptyKeyValue", result);
        verify(pc1).getProperty(key);
        verifyNoMoreInteractions(pc1, pc2);
    }

    @Test
    void propertyLookup_throwsNullPointerExceptionWhenFirstContainerIsNull() {
        // given
        String key = "missing.key";
        // pc1 is null, pc2 can be null or a mock – it does not matter because
        // the method will try to invoke pc1.getProperty first.
        // when / then
        assertThrows(NullPointerException.class, () -> OptionHelper.propertyLookup(key, null, pc2));
    }

    @Test
    void propertyLookup_throwsNullPointerExceptionWhenKeyIsNull() {
        // given
        String key = null;
        // this line will itself throw NPE, but we set it for completeness
        when(pc1.getProperty(key)).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> OptionHelper.propertyLookup(key, pc1, pc2));
    }

    @Test
    void propertyLookup_propagatesRuntimeExceptionFromFirstContainer() {
        // given
        String key = "some.key";
        when(pc1.getProperty(key)).thenThrow(new RuntimeException("pc1 failure"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> OptionHelper.propertyLookup(key, pc1, pc2));
        assertEquals("pc1 failure", ex.getMessage());
        verify(pc1).getProperty(key);
        verifyNoMoreInteractions(pc1, pc2);
    }

    @Test
    void propertyLookup_propagatesExceptionFromSecondContainerAfterFirstReturnsNull() {
        // given
        String key = "fallback.key";
        when(pc1.getProperty(key)).thenReturn(null);
        when(pc2.getProperty(key)).thenThrow(new IllegalStateException("pc2 failure"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> OptionHelper.propertyLookup(key, pc1, pc2));
        assertEquals("pc2 failure", ex.getMessage());
        verify(pc1).getProperty(key);
        verify(pc2).getProperty(key);
        verifyNoMoreInteractions(pc1, pc2);
    }
}