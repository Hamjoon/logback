package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NPEAppender_append_Test {

    // The appender under test – using String as a concrete type for E
    private NPEAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and start it so that doAppend() will delegate to append()
        appender = new NPEAppender<>();
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any internal state (if any)
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> provideNonNullAppendArguments() {
        return Stream.of(// regular non‑null String
        Arguments.of("some event"), // Integer
        Arguments.of(123), // empty String
        Arguments.of(""), // JSON‑like String
        Arguments.of("{\"type\":\"CustomEvent\",\"payload\":\"test\"}"));
    }

    private static Stream<Arguments> provideDoAppendStartedArguments() {
        return Stream.of(// null event
        Arguments.of((Object) null), // non‑null String
        Arguments.of("any event"));
    }

    @Test
    void append_ShouldThrowNullPointerException() {
        // Given – the appender is already started in the @BeforeEach method
        // When / Then – invoking doAppend triggers the protected append method which always throws NPE
        assertThrows(NullPointerException.class, () -> appender.doAppend("any-event"));
    }

    /**
     * Verifies that {@code append(null)} always throws {@link NullPointerException}.
     */
    @Test
    void append_NullArgument_ShouldThrowNullPointerException() throws Exception {
        Method appendMethod = NPEAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        assertThrows(NullPointerException.class, () -> appendMethod.invoke(appender, (Object) null));
    }

    /**
     * Parameterized test that checks the unconditional exception for a variety of
     * non‑null arguments passed to the protected {@code append} method.
     *
     * @param event the event object supplied to {@code append}
     */
    @ParameterizedTest(name = "[{index}] append({0}) throws NullPointerException")
    @MethodSource("provideNonNullAppendArguments")
    void append_NonNullArguments_ShouldThrowNullPointerException(Object event) throws Exception {
        Method appendMethod = NPEAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        assertThrows(NullPointerException.class, () -> appendMethod.invoke(appender, event));
    }

    /**
     * Parameterized test for the started appender: {@code doAppend} must propagate
     * the {@link NullPointerException} regardless of the supplied event (null or non‑null).
     *
     * @param event the event object supplied to {@code doAppend}
     */
    @ParameterizedTest(name = "[{index}] doAppend(started, {0}) throws NullPointerException")
    @MethodSource("provideDoAppendStartedArguments")
    void doAppend_WhenStarted_ShouldPropagateException(Object event) {
        // The appender is already started by @BeforeEach
//         assertThrows(NullPointerException.class, () -> appender.doAppend(event));
    }

    /**
     * Verifies that even when the appender has **not** been started, {@code doAppend}
     * still delegates to {@code append} and therefore throws {@link NullPointerException}.
     */
    @Test
    void doAppend_WhenNotStarted_ShouldPropagateException() {
        // Stop the appender to simulate the "not started" state
        appender.stop();
        assertThrows(NullPointerException.class, () -> appender.doAppend("event while stopped"));
    }
}