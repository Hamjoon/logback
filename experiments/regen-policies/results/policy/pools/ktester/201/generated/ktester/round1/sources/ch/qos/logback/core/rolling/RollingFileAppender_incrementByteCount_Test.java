package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
// import ch.qos.logback.core.rolling.helper.LengthCounter;
// <-- needed for the providers
import static org.junit.jupiter.params.provider.Arguments.arguments;
// <-- make LengthCounter visible to the test
// import ch.qos.logback.core.rolling.helper.LengthCounter;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_incrementByteCount_Test {

    private RollingFileAppender<Object> appender;

    // Mock of the internal LengthCounter – the concrete class is package‑private
    @Mock
    private LengthCounter lengthCounterMock;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        appender = new RollingFileAppender<>();
        // By default inject a mock LengthCounter so that the method under test has a target.
        injectLengthCounter(lengthCounterMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock between tests to avoid cross‑test interference.
        reset(lengthCounterMock);
    }

    /**
     * Helper that injects a mock {@code LengthCounter} into the appender
     * via reflection. The actual field name in Logback is {@code lengthCounter},
     * but we guard against a possible change by searching for a field of type
     * {@code LengthCounter}.
     */
    private void injectLengthCounter(LengthCounter counter) throws Exception {
        Class<?> clazz = RollingFileAppender.class;
        Field targetField = null;
        // 1️⃣ Look for a field named "lengthCounter" (the name used by Logback)
        while (clazz != null && targetField == null) {
            for (Field f : clazz.getDeclaredFields()) {
                if ("lengthCounter".equals(f.getName())) {
                    targetField = f;
                    break;
                }
            }
            clazz = clazz.getSuperclass();
        }
        // 2️⃣ If not found, fall back to a field whose type matches LengthCounter
        if (targetField == null) {
            clazz = RollingFileAppender.class;
            while (clazz != null && targetField == null) {
                for (Field f : clazz.getDeclaredFields()) {
                    if (LengthCounter.class.isAssignableFrom(f.getType())) {
                        targetField = f;
                        break;
                    }
                }
                clazz = clazz.getSuperclass();
            }
        }
        if (targetField == null) {
            throw new IllegalStateException("LengthCounter field not found in RollingFileAppender hierarchy");
        }
        targetField.setAccessible(true);
        targetField.set(appender, counter);
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> positiveIncrementProvider() {
        return Stream.of(arguments(1L), arguments(1024L), arguments(Long.MAX_VALUE));
    }

    private static Stream<Arguments> negativeIncrementProvider() {
        return Stream.of(arguments(-1L), arguments(-5000L));
    }

    private static Stream<Arguments> exceptionThrowingProvider() {
        return Stream.of(arguments(5L, RuntimeException.class), arguments(123456789L, IllegalArgumentException.class));
    }

    @Test
    @DisplayName("incrementByteCount adds positive increment to LengthCounter")
    void whenIncrementIsPositive_thenLengthCounterAddIsInvoked() {
        // GIVEN
        long increment = 123L;
        // WHEN
        appender.incrementByteCount(increment);
        // THEN
        verify(lengthCounterMock, times(1)).add(increment);
        verifyNoMoreInteractions(lengthCounterMock);
    }

    @Test
    @DisplayName("incrementByteCount does nothing for zero or negative increment")
    void whenIncrementIsZeroOrNegative_thenLengthCounterIsNotTouched() throws Exception {
        // WHEN: zero increment
        appender.incrementByteCount(0L);
        // AND: negative increment
        appender.incrementByteCount(-10L);
        // THEN
        verifyNoInteractions(lengthCounterMock);
    }

    @Test
    @DisplayName("incrementByteCount gracefully handles null LengthCounter")
    void whenLengthCounterIsNull_thenMethodReturnsSilently() throws Exception {
        // GIVEN
        injectLengthCounter(null);
        // WHEN (should not throw)
        appender.incrementByteCount(50L);
        // THEN
        verifyNoInteractions(lengthCounterMock);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("incrementByteCount returns silently when LengthCounter is null")
    void whenLengthCounterIsNull_thenMethodReturnsWithoutException() throws Exception {
        // GIVEN: remove the LengthCounter
        injectLengthCounter(null);
        // WHEN: any positive increment is supplied
        assertDoesNotThrow(() -> appender.incrementByteCount(123L));
        // THEN: the mock (still present but not injected) must not be interacted with
        verifyNoInteractions(lengthCounterMock);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("incrementByteCount ignores zero increment")
    void whenIncrementIsZero_thenLengthCounterIsNotTouched() {
        // WHEN
        appender.incrementByteCount(0L);
        // THEN
        verifyNoInteractions(lengthCounterMock);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "increment = {0}")
    @MethodSource("negativeIncrementProvider")
    @DisplayName("incrementByteCount ignores negative increments")
    void whenIncrementIsNegative_thenLengthCounterIsNotTouched(long increment) {
        // WHEN
        appender.incrementByteCount(increment);
        // THEN
        verifyNoInteractions(lengthCounterMock);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("incrementByteCount correctly forwards each positive call")
    void whenCalledMultipleTimes_thenEachPositiveIncrementIsForwarded() {
        // WHEN: first call
        appender.incrementByteCount(10L);
        // AND: second call
        appender.incrementByteCount(20L);
        // THEN: verify two separate invocations with the correct arguments
        verify(lengthCounterMock).add(10L);
        verify(lengthCounterMock).add(20L);
        verifyNoMoreInteractions(lengthCounterMock);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "increment = {0}, exception = {1}")
    @MethodSource("exceptionThrowingProvider")
    @DisplayName("incrementByteCount propagates exceptions thrown by LengthCounter.add")
    void whenLengthCounterAddThrowsException_thenExceptionPropagates(long increment, Class<? extends RuntimeException> exceptionClass) {
        // GIVEN: configure the mock to throw the supplied exception
        RuntimeException toThrow = exceptionClass == IllegalArgumentException.class ? new IllegalArgumentException("illegal") : new RuntimeException("runtime");
        doThrow(toThrow).when(lengthCounterMock).add(increment);
        // WHEN / THEN: the same exception must be propagated
        RuntimeException caught = assertThrows(exceptionClass, () -> appender.incrementByteCount(increment));
        assertSame(toThrow, caught, "The thrown exception should be the one from LengthCounter.add");
    }
}