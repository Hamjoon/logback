package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_watchPredicateFulfilled_Test {

    /**
     * Mocked static methods of {@link ConfigurationWatchListUtil}.
     */
    private static MockedStatic<ConfigurationWatchListUtil> utilStaticMock;

    /**
     * Mocked {@link Context} that will be passed to the method under test.
     */
    @Mock
    Context context;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise the static mock once for the whole test class.
        utilStaticMock = mockStatic(ConfigurationWatchListUtil.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset interactions and stubbings before each test to avoid cross‑test leakage.
        utilStaticMock.reset();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Close the static mock to restore the original class behaviour.
        utilStaticMock.close();
    }

    private static Stream<Arguments> watchPredicateExceptionProvider() {
        return Stream.of(Arguments.of(IllegalStateException.class, "illegal state"), Arguments.of(NullPointerException.class, "null inside CWL"), Arguments.of(RuntimeException.class, "generic runtime"));
    }

    @Test
    void whenConfigurationWatchListIsNull_thenReturnsFalse() {
        // given
        utilStaticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(null);
        // when
        boolean result = ConfigurationWatchListUtil.watchPredicateFulfilled(context);
        // then
        assertFalse(result, "Expected false when ConfigurationWatchList is null");
    }

    @Test
    void whenWatchPredicateFulfilledIsTrue_thenReturnsTrue() {
        // given
        ConfigurationWatchList cwl = mock(ConfigurationWatchList.class);
        when(cwl.watchPredicateFulfilled()).thenReturn(true);
        utilStaticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        // when
        boolean result = ConfigurationWatchListUtil.watchPredicateFulfilled(context);
        // then
        assertTrue(result, "Expected true when underlying watchPredicateFulfilled() returns true");
        verify(cwl).watchPredicateFulfilled();
    }

    @Test
    void whenWatchPredicateFulfilledIsFalse_thenReturnsFalse() {
        // given
        ConfigurationWatchList cwl = mock(ConfigurationWatchList.class);
        when(cwl.watchPredicateFulfilled()).thenReturn(false);
        utilStaticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        // when
        boolean result = ConfigurationWatchListUtil.watchPredicateFulfilled(context);
        // then
        assertFalse(result, "Expected false when underlying watchPredicateFulfilled() returns false");
        verify(cwl).watchPredicateFulfilled();
    }

    @Test
    void whenContextIsNull_thenThrowsNullPointerException() {
        // Simulate the static helper throwing NPE when called with a null argument.
        utilStaticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(null)).thenThrow(new NullPointerException("Context is null"));
        // The method under test should propagate the NPE.
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.watchPredicateFulfilled(null), "Expected NullPointerException when Context argument is null");
    }

    @Test
    void whenGetConfigurationWatchListThrowsIllegalArgumentException_thenPropagates() {
        utilStaticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenThrow(new IllegalArgumentException("Bad argument"));
        assertThrows(IllegalArgumentException.class, () -> ConfigurationWatchListUtil.watchPredicateFulfilled(context), "Expected IllegalArgumentException to propagate from getConfigurationWatchList");
    }

    @Test
    void whenWatchPredicateThrowsIllegalStateException_thenPropagates() {
        ConfigurationWatchList cwl = mock(ConfigurationWatchList.class);
        when(cwl.watchPredicateFulfilled()).thenThrow(new IllegalStateException("illegal state"));
        utilStaticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.watchPredicateFulfilled(context), "Expected IllegalStateException to propagate from watchPredicateFulfilled()");
    }

    @Test
    void whenWatchPredicateThrowsNullPointerException_thenPropagates() {
        ConfigurationWatchList cwl = mock(ConfigurationWatchList.class);
        when(cwl.watchPredicateFulfilled()).thenThrow(new NullPointerException("null inside CWL"));
        utilStaticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.watchPredicateFulfilled(context), "Expected NullPointerException to propagate from watchPredicateFulfilled()");
    }

    @Test
    void whenWatchPredicateThrowsRuntimeException_thenPropagates() {
        ConfigurationWatchList cwl = mock(ConfigurationWatchList.class);
        when(cwl.watchPredicateFulfilled()).thenThrow(new RuntimeException("generic runtime"));
        utilStaticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.watchPredicateFulfilled(context), "Expected RuntimeException to propagate from watchPredicateFulfilled()");
    }

    @Test
    void whenWatchPredicateReturnsTrueFirstCall_thenReturnsTrueAndCalledOnce() {
        ConfigurationWatchList cwl = mock(ConfigurationWatchList.class);
        // First call returns true; we also verify that no second call occurs.
        when(cwl.watchPredicateFulfilled()).thenReturn(true);
        utilStaticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        boolean result = ConfigurationWatchListUtil.watchPredicateFulfilled(context);
        assertTrue(result, "Expected true to be returned from the first call");
        // Verify exactly one invocation.
        verify(cwl, times(1)).watchPredicateFulfilled();
    }

    @ParameterizedTest(name = "{index}: exception={0}")
    @MethodSource("watchPredicateExceptionProvider")
    void whenWatchPredicateThrowsUncheckedException_thenPropagates(Class<? extends Throwable> exceptionClass, String message) {
        ConfigurationWatchList cwl = mock(ConfigurationWatchList.class);
        when(cwl.watchPredicateFulfilled()).thenThrow(exceptionClass);
        utilStaticMock.when(() -> ConfigurationWatchListUtil.getConfigurationWatchList(context)).thenReturn(cwl);
        Throwable thrown = assertThrows(exceptionClass, () -> ConfigurationWatchListUtil.watchPredicateFulfilled(context), "Expected " + exceptionClass.getSimpleName() + " to propagate");
        assertEquals(message, thrown.getMessage(), "Exception message should match the stubbed one");
    }
}
