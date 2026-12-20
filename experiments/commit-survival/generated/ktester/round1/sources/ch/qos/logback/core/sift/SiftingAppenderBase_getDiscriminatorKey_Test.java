package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getDiscriminatorKey_Test {

    private TestSiftingAppender appender;

    @Mock
    private Discriminator<Object> mockDiscriminator;

    /**
     * Minimal concrete implementation of the abstract {@link SiftingAppenderBase}
     * used only for testing the non‑abstract behaviour.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected void append(Object event) {
            // no‑op for tests
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        @Override
        protected long getTimestamp(Object event) {
            return 0L;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSiftingAppender();
        // The appender does **not** need to be started for the methods we are testing.
        // Starting it would trigger a NPE because the discriminator is null by default.
        // Therefore we deliberately skip appender.start().
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender only if it was started during a test.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Supplies the exception types used by {@link #getDiscriminatorKey_propagatesException(Class)}.
     *
     * @return a stream of arguments containing exception classes
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of(NullPointerException.class), Arguments.of(IllegalStateException.class));
    }

    @Test
    void getDiscriminatorKey_returnsKeyWhenDiscriminatorIsSet() {
        // GIVEN
        when(mockDiscriminator.getKey()).thenReturn("my-discriminator-key");
        appender.setDiscriminator(mockDiscriminator);
        // WHEN
        String key = appender.getDiscriminatorKey();
        // THEN
        assertEquals("my-discriminator-key", key, "The discriminator key should be returned unchanged");
        verify(mockDiscriminator, times(1)).getKey();
    }

    @Test
    void getDiscriminatorKey_returnsNullWhenDiscriminatorIsNotSet() {
        // GIVEN
        // No discriminator is set – the default field value is null.
        // WHEN
        String key = appender.getDiscriminatorKey();
        // THEN
        assertNull(key, "When no discriminator is configured the method should return null");
    }

    @Test
    void getDiscriminatorKey_returnsSpecificKey_userId() {
        // GIVEN a discriminator that returns the string "userId"
        when(mockDiscriminator.getKey()).thenReturn("userId");
        appender.setDiscriminator(mockDiscriminator);
        // WHEN
        String key = appender.getDiscriminatorKey();
        // THEN
        assertEquals("userId", key, "The method must return the exact key provided by the discriminator");
        verify(mockDiscriminator, times(1)).getKey();
    }

    /**
     * Parameterized test that verifies exception propagation from the discriminator's
     * {@code getKey()} method.
     *
     * @param exceptionClass the type of exception that the mock should throw
     */
    @ParameterizedTest(name = "propagates {0}")
    @MethodSource("exceptionProvider")
    void getDiscriminatorKey_propagatesException(Class<? extends Throwable> exceptionClass) {
        // GIVEN – configure the mock to throw the specified exception when getKey() is called
        when(mockDiscriminator.getKey()).thenThrow(exceptionClass);
        appender.setDiscriminator(mockDiscriminator);
        // WHEN / THEN – the same exception must be thrown by getDiscriminatorKey()
        assertThrows(exceptionClass, () -> appender.getDiscriminatorKey(), "The exception thrown by the discriminator should be propagated");
        verify(mockDiscriminator, times(1)).getKey();
    }
}
