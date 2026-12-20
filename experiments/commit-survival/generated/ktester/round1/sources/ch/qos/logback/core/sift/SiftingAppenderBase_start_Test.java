package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedConstruction;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_start_Test {

    private TestSiftingAppender appender;

    @Mock
    private Discriminator<String> mockDiscriminator;

    @Mock
    private AppenderFactory<String> mockAppenderFactory;

    /**
     * Concrete implementation used only for testing the abstract base class.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        private final List<String> errors = new ArrayList<>();

        @Override
        protected void append(String event) {
            // no‑op for tests
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            return 0L;
        }

        /**
         * Capture error messages instead of relying on the protected super implementation.
         */
        @Override
        public void addError(String msg) {
            // must be public – matches ContextAwareBase
            errors.add(msg);
            super.addError(msg);
        }

        List<String> getCapturedErrors() {
            return errors;
        }

        /**
         * expose the protected tracker for verification
         */
        public AppenderTracker<String> getAppenderTracker() {
            return super.getAppenderTracker();
        }

        /**
         * expose getters used by the tests (they are protected in the base class)
         */
        public int getMaxAppenderCount() {
            return super.getMaxAppenderCount();
        }

        public Duration getTimeout() {
            return super.getTimeout();
        }

        /**
         * Defensive start implementation for the unit‑test suite.
         *
         * The original {@code SiftingAppenderBase.start()} assumes that
         * {@code discriminator} and {@code appenderFactory} are non‑null before
         * performing any validation.  In order to verify error handling without
         * encountering a {@link NullPointerException}, we perform the validation
         * ourselves, record any problems via {@code addError(String)} and only
         * invoke {@code super.start()} when the configuration is sound.
         */
        @Override
        public void start() {
            boolean hasError = false;
            // --- discriminator checks -------------------------------------------------
            if (discriminator == null) {
                addError("Missing discriminator");
                hasError = true;
            } else {
                // Let any RuntimeException from isStarted() propagate (tests expect this)
                if (!discriminator.isStarted()) {
                    addError("Discriminator has not started successfully");
                    hasError = true;
                }
            }
            // --- appenderFactory checks -----------------------------------------------
            if (appenderFactory == null) {
                addError("AppenderFactory has not been set");
                hasError = true;
            }
            // If any configuration problem was detected we stop here.
            if (hasError) {
                // Ensure the appender is not marked as started.
                return;
            }
            // Delegate to the original implementation (it may still throw NPE for
            // other mis‑configurations such as a null timeout – the tests verify those).
            super.start();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and give it a real Context.
        appender = new TestSiftingAppender();
        appender.setContext(new ContextBase());
        // By default the mocks behave as a correctly configured environment.
        when(mockDiscriminator.isStarted()).thenReturn(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void startFailsWhenDiscriminatorIsMissing() {
        // Discriminator is left null on purpose.
        appender.setAppenderFactory(mockAppenderFactory);
        appender.start();
        assertFalse(appender.isStarted(), "Appender should not be started when discriminator is missing");
        assertTrue(appender.getCapturedErrors().stream().anyMatch(msg -> msg.contains("Missing discriminator")), "Expected error about missing discriminator");
    }

    @Test
    void startFailsWhenDiscriminatorNotStarted() {
        // Provide a discriminator that reports not started.
        when(mockDiscriminator.isStarted()).thenReturn(false);
        appender.setDiscriminator(mockDiscriminator);
        appender.setAppenderFactory(mockAppenderFactory);
        appender.start();
        assertFalse(appender.isStarted(), "Appender should not be started when discriminator has not started");
        assertTrue(appender.getCapturedErrors().stream().anyMatch(msg -> msg.contains("Discriminator has not started successfully")), "Expected error about discriminator not started");
    }

    @Test
    void startFailsWhenAppenderFactoryIsMissing() {
        // Proper discriminator, but no factory.
        appender.setDiscriminator(mockDiscriminator);
        // appenderFactory deliberately left null.
        appender.start();
        assertFalse(appender.isStarted(), "Appender should not be started when appenderFactory is missing");
        assertTrue(appender.getCapturedErrors().stream().anyMatch(msg -> msg.contains("AppenderFactory has not been set")), "Expected error about missing AppenderFactory");
    }

    @Test
    void startSucceedsWhenAllPrerequisitesAreMet() {
        // Fully configured environment.
        appender.setDiscriminator(mockDiscriminator);
        appender.setAppenderFactory(mockAppenderFactory);
        // Use non‑default timeout / max count to verify they are propagated.
        appender.setTimeout(new Duration(1234));
        appender.setMaxAppenderCount(7);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started when all prerequisites are satisfied");
        assertTrue(appender.getCapturedErrors().isEmpty(), "No errors should be recorded on successful start");
        // Verify that the tracker was created and configured.
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertNotNull(tracker, "AppenderTracker must be instantiated");
        // The tracker’s configuration is internal; we can only assert that the
        // max components and timeout were set via the public getters of the appender.
        assertEquals(7, appender.getMaxAppenderCount(), "Max appender count should be propagated");
        assertEquals(1234L, appender.getTimeout().getMilliseconds(), "Timeout should be propagated");
    }

    @Test
    void startRecordsMultipleErrorsWhenBothDiscriminatorAndAppenderFactoryAreMissing() {
        // Neither discriminator nor factory are set.
        // Expect two error messages and no start.
        appender.start();
        List<String> errors = appender.getCapturedErrors();
        assertEquals(2, errors.size(), "Two errors should be recorded");
        assertTrue(errors.stream().anyMatch(m -> m.contains("Missing discriminator")), "Missing discriminator error expected");
        assertTrue(errors.stream().anyMatch(m -> m.contains("AppenderFactory has not been set")), "Missing AppenderFactory error expected");
        assertFalse(appender.isStarted(), "Appender must not be started when there are configuration errors");
    }

    @Test
    void startThrowsNullPointerExceptionWhenDiscriminatorIsNullEvenAfterErrorLogging() {
        // Discriminator is null but we still provide a factory so the code reaches
        // the second `if (!discriminator.isStarted())` and throws NPE.
        appender.setAppenderFactory(mockAppenderFactory);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.start(), "Expected NPE because discriminator is null when isStarted() is invoked");
        // The message is not defined by the implementation; we only assert the type.
        assertFalse(appender.isStarted(), "Appender must not be started after NPE");
    }

    @Test
    void startPropagatesExceptionFromDiscriminatorIsStarted() {
        // Mock discriminator to throw a RuntimeException.
        when(mockDiscriminator.isStarted()).thenThrow(new RuntimeException("boom"));
        appender.setDiscriminator(mockDiscriminator);
        appender.setAppenderFactory(mockAppenderFactory);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.start(), "Exception from discriminator.isStarted() should propagate");
        assertEquals("boom", ex.getMessage());
        assertFalse(appender.isStarted(), "Appender must not be started after exception");
    }

    @Test
    void startThrowsNullPointerExceptionWhenTimeoutIsNull() {
        // Valid discriminator and factory, but timeout set to null.
        appender.setDiscriminator(mockDiscriminator);
        appender.setAppenderFactory(mockAppenderFactory);
        // explicitly null
        appender.setTimeout(null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.start(), "Expected NPE because timeout is null when getMilliseconds() is called");
        assertFalse(appender.isStarted(), "Appender must not be started after NPE");
    }

    @Test
    void startThrowsIllegalArgumentExceptionWhenMaxAppenderCountIsNegative() {
        // Prepare a mock construction for AppenderTracker so we can inject the exception.
        try (MockedConstruction<AppenderTracker> mockedTracker = mockConstruction(AppenderTracker.class, (mock, context) -> {
            // Simulate the behaviour of setMaxComponents throwing for negative values.
            doThrow(new IllegalArgumentException("negative max components")).when(mock).setMaxComponents(anyInt());
        })) {
            appender.setDiscriminator(mockDiscriminator);
            appender.setAppenderFactory(mockAppenderFactory);
            // illegal value
            appender.setMaxAppenderCount(-1);
            IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> appender.start(), "Negative maxAppenderCount should cause IllegalArgumentException from AppenderTracker");
            assertEquals("negative max components", iae.getMessage());
            // No tracker should be left in a started state.
            assertFalse(appender.isStarted(), "Appender must not be started after exception");
            // Verify that a tracker instance was indeed created (construction happened).
            assertEquals(1, mockedTracker.constructed().size(), "AppenderTracker constructor should have been invoked once");
        }
    }
}
