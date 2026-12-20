package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getDiscriminatorKey_Test {

    /**
     * Instance under test.
     */
    private TestSiftingAppender appender;

    /**
     * Mocked discriminator that will be injected into the appender.
     */
    @Mock
    private Discriminator<Object> mockDiscriminator;

    /**
     * Concrete test implementation of the abstract {@link SiftingAppenderBase}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected void append(Object event) {
            // No‑op – not needed for the tests.
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        @Override
        protected long getTimestamp(Object event) {
            return System.currentTimeMillis();
        }

        @Override
        public void start() {
            // No‑op – not needed for the tests.
        }

        @Override
        public void stop() {
            // No‑op – not needed for the tests.
        }
    }

    /**
     * Simple custom unchecked exception used in one of the test cases.
     */
    private static class CustomRuntimeException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        CustomRuntimeException(String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid state leakage.
        appender = new TestSiftingAppender();
        // The appender does not need to be started for the getter to work,
        // but calling start() mirrors typical usage and avoids potential NPEs
        // in future modifications.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any internal resources (e.g., thread pools)
        // that a concrete subclass might allocate.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void getDiscriminatorKey_returnsKeyWhenDiscriminatorIsSet() {
        // GIVEN
        when(mockDiscriminator.getKey()).thenReturn("orderId");
        appender.setDiscriminator(mockDiscriminator);
        // WHEN
        String result = appender.getDiscriminatorKey();
        // THEN
        assertEquals("orderId", result, "The discriminator key should be returned unchanged");
        verify(mockDiscriminator, times(1)).getKey();
    }

    @Test
    void getDiscriminatorKey_returnsNullWhenDiscriminatorIsNotSet() {
        // GIVEN
        // No discriminator is set on the appender (default is null).
        // WHEN
        String result = appender.getDiscriminatorKey();
        // THEN
        assertNull(result, "When no discriminator is configured the method should return null");
    }

    @Test
    void getDiscriminatorKey_propagatesNullKeyFromDiscriminator() {
        // GIVEN
        when(mockDiscriminator.getKey()).thenReturn(null);
        appender.setDiscriminator(mockDiscriminator);
        // WHEN
        String result = appender.getDiscriminatorKey();
        // THEN
        assertNull(result, "A null key returned by the discriminator must be propagated");
        verify(mockDiscriminator, times(1)).getKey();
    }

    @Test
    void getDiscriminatorKey_returnsEmptyStringWhenDiscriminatorReturnsEmpty() {
        // GIVEN
        when(mockDiscriminator.getKey()).thenReturn("");
        appender.setDiscriminator(mockDiscriminator);
        // WHEN
        String result = appender.getDiscriminatorKey();
        // THEN
        assertEquals("", result, "An empty string key must be returned unchanged");
        verify(mockDiscriminator, times(1)).getKey();
    }

    @Test
    void getDiscriminatorKey_propagatesNullPointerException() {
        // GIVEN
        when(mockDiscriminator.getKey()).thenThrow(new NullPointerException("NPE from discriminator"));
        appender.setDiscriminator(mockDiscriminator);
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> appender.getDiscriminatorKey(), "The NullPointerException from the discriminator should propagate");
        assertEquals("NPE from discriminator", ex.getMessage());
        verify(mockDiscriminator, times(1)).getKey();
    }

    @Test
    void getDiscriminatorKey_propagatesIllegalStateException() {
        // GIVEN
        when(mockDiscriminator.getKey()).thenThrow(new IllegalStateException("illegal state"));
        appender.setDiscriminator(mockDiscriminator);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.getDiscriminatorKey(), "The IllegalStateException from the discriminator should propagate");
        assertEquals("illegal state", ex.getMessage());
        verify(mockDiscriminator, times(1)).getKey();
    }

    @Test
    void getDiscriminatorKey_propagatesCustomRuntimeException() {
        // GIVEN
        when(mockDiscriminator.getKey()).thenThrow(new CustomRuntimeException("custom error"));
        appender.setDiscriminator(mockDiscriminator);
        // WHEN / THEN
        CustomRuntimeException ex = assertThrows(CustomRuntimeException.class, () -> appender.getDiscriminatorKey(), "The custom unchecked exception must be propagated unchanged");
        assertEquals("custom error", ex.getMessage());
        verify(mockDiscriminator, times(1)).getKey();
    }
}
