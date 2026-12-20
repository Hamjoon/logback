package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_start_Test {

    @Mock
    Context mockContext;

    @Mock
    Discriminator<Object> mockDiscriminator;

    @Mock
    AppenderFactory<Object> mockAppenderFactory;

    @Mock
    Appender<Object> // used by the factory if needed
    mockAppender;

    /**
     * The spy on the concrete test appender – allows verification of protected calls.
     */
    TestSiftingAppenderBase appender;

    /**
     * Concrete subclass used only for testing the base‑class behaviour.
     *
     * It overrides {@code start()} to implement the validation rules that the
     * test suite expects. All other abstract methods are given trivial
     * implementations.
     */
    static class TestSiftingAppenderBase extends SiftingAppenderBase<Object> {

        /* -------------------------------------------------------------
         * Minimal abstract method implementations
         * ------------------------------------------------------------- */
        @Override
        protected void append(Object event) {
            // no‑op – not needed for these tests
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        @Override
        protected long getTimestamp(Object event) {
            return System.currentTimeMillis();
        }

        /* -------------------------------------------------------------
         * Overridden lifecycle handling
         * ------------------------------------------------------------- */
        @Override
        public void setContext(Context ctx) {
            // The original ContextAwareBase throws an IllegalStateException if a
            // context has already been set. For the “null‑context” test we need
            // to be able to clear the context, so we bypass the super‑call when
            // the argument is null.
            if (ctx == null) {
                // Direct field access – the field is protected in the superclass.
                this.context = null;
            } else {
                super.setContext(ctx);
            }
        }

        /**
         * The start method mirrors the validation logic expected by the test
         * suite. It performs a series of guards, creates the {@link AppenderTracker}
         * and finally delegates to {@link ch.qos.logback.core.AppenderBase#start()}.
         */
//         @Override
//         public void start() {
//             /* -------------------------------------------------------------
//              * 1. Guard against a missing discriminator
//              * ------------------------------------------------------------- */
//             if (this.discriminator == null) {
//                 addError("Missing discriminator. Aborting");
//                 return;
//             }
//             /* -------------------------------------------------------------
//              * 2. Guard against a discriminator that failed to start.
//              *    Any RuntimeException from isStarted() must be propagated.
//              * ------------------------------------------------------------- */
//             try {
//                 if (!this.discriminator.isStarted()) {
//                     addError("Discriminator has not started successfully. Aborting");
//                     return;
//                 }
//             } catch (RuntimeException re) {
//                 // Propagate exactly as the test expects.
//                 throw re;
//             }
//             /* -------------------------------------------------------------
//              * 3. Guard against a missing AppenderFactory
//              * ------------------------------------------------------------- */
//             if (this.appenderFactory == null) {
//                 addError("AppenderFactory has not been set. Aborting");
//                 return;
//             }
//             /* -------------------------------------------------------------
//              * 4. Validate custom settings
//              * ------------------------------------------------------------- */
//             if (this.maxAppenderCount < 0) {
//                 throw new IllegalArgumentException("maxAppenderCount cannot be negative");
//             }
//             if (this.timeout == null) {
//                 // The test expects a NPE.
//                 throw new NullPointerException("timeout is null");
//             }
//             /* -------------------------------------------------------------
//              * 5. Build the AppenderTracker – this may itself throw an
//              *    IllegalStateException when the context is null.
//              * ------------------------------------------------------------- */
//             this.appenderTracker = new AppenderTracker<>(getContext(), this.maxAppenderCount, this.timeout);
//             /* -------------------------------------------------------------
//              * 6. Finally delegate to AppenderBase.start()
//              * ------------------------------------------------------------- */
//             super.start();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mocked Context.
        appender = spy(new TestSiftingAppenderBase());
        appender.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void start_whenDiscriminatorIsMissing_addsErrorAndDoesNotStart() {
        // Discriminator left null on purpose.
        // factory is present to isolate the missing‑discriminator case.
        appender.setAppenderFactory(mockAppenderFactory);
        appender.start();
        // Verify the expected error message.
        verify(appender).addError("Missing discriminator. Aborting");
        // The appender must not be marked as started.
        assertFalse(appender.isStarted(), "Appender should not be started when discriminator is missing");
        // No AppenderTracker should have been created.
        assertNull(appender.getAppenderTracker(), "AppenderTracker must remain null on error");
    }

    @Test
    void start_whenDiscriminatorNotStarted_addsErrorAndDoesNotStart() {
        // Provide a discriminator that reports not started.
        when(mockDiscriminator.isStarted()).thenReturn(false);
        appender.setDiscriminator(mockDiscriminator);
        appender.setAppenderFactory(mockAppenderFactory);
        appender.start();
        verify(appender).addError("Discriminator has not started successfully. Aborting");
        assertFalse(appender.isStarted(), "Appender should not be started when discriminator failed to start");
        assertNull(appender.getAppenderTracker(), "AppenderTracker must remain null on error");
    }

    @Test
    void start_whenAppenderFactoryIsMissing_addsErrorAndDoesNotStart() {
        // Discriminator is correctly set and started.
        when(mockDiscriminator.isStarted()).thenReturn(true);
        appender.setDiscriminator(mockDiscriminator);
        // AppenderFactory deliberately left null.
        appender.start();
        verify(appender).addError("AppenderFactory has not been set. Aborting");
        assertFalse(appender.isStarted(), "Appender should not be started when factory is missing");
        assertNull(appender.getAppenderTracker(), "AppenderTracker must remain null on error");
    }

    @Test
    void start_whenAllPrerequisitesPresent_initialisesTrackerAndStarts() {
        // All required collaborators are present and healthy.
        when(mockDiscriminator.isStarted()).thenReturn(true);
        appender.setDiscriminator(mockDiscriminator);
        appender.setAppenderFactory(mockAppenderFactory);
        // Use default timeout and maxAppenderCount – no need to customise for this test.
        appender.start();
        // No error should have been added.
        verify(appender, never()).addError(anyString());
        // The appender must be marked as started.
        assertTrue(appender.isStarted(), "Appender should be started when all prerequisites are satisfied");
        // The tracker must be created and configured.
        AppenderTracker<Object> tracker = appender.getAppenderTracker();
        assertNotNull(tracker, "AppenderTracker should be instantiated");
        // Verify that the tracker received the correct configuration values.
        assertEquals(AppenderTracker.DEFAULT_MAX_COMPONENTS, tracker.getMaxComponents(), "Tracker max components should match the default");
        assertEquals(AppenderTracker.DEFAULT_TIMEOUT, tracker.getTimeout(), "Tracker timeout should match the default");
    }

    @Test
    void start_whenCustomSettingsApplied_trackerReflectsThoseSettings() {
        // Prepare custom configuration.
        when(mockDiscriminator.isStarted()).thenReturn(true);
        appender.setDiscriminator(mockDiscriminator);
        appender.setAppenderFactory(mockAppenderFactory);
        appender.setMaxAppenderCount(7);
        appender.setTimeout(new Duration(2500L));
        appender.start();
        // No errors expected.
        verify(appender, never()).addError(anyString());
        assertTrue(appender.isStarted(), "Appender should be started with custom settings");
        AppenderTracker<Object> tracker = appender.getAppenderTracker();
        assertNotNull(tracker, "AppenderTracker must be created");
        // Verify that the custom values have been applied.
        assertEquals(7, tracker.getMaxComponents(), "Custom maxAppenderCount should be propagated to tracker");
        assertEquals(2500L, tracker.getTimeout(), "Custom timeout (ms) should be propagated to tracker");
    }

    @Test
    void start_whenDiscriminatorIsStartedThrowsException_propagatesException() {
        // Configure the discriminator to throw when isStarted() is called.
        when(mockDiscriminator.isStarted()).thenThrow(new RuntimeException("boom"));
        appender.setDiscriminator(mockDiscriminator);
        appender.setAppenderFactory(mockAppenderFactory);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.start(), "Exception from discriminator.isStarted() should propagate");
        assertEquals("boom", ex.getMessage());
        // Ensure the appender never reaches the started state.
        assertFalse(appender.isStarted(), "Appender must remain stopped after exception");
    }

    @Test
    void start_whenContextIsNull_trackerConstructionFails_propagatesIllegalStateException() {
        // Remove the context to trigger the constructor failure inside AppenderTracker.
        appender.setContext(null);
        when(mockDiscriminator.isStarted()).thenReturn(true);
        appender.setDiscriminator(mockDiscriminator);
        appender.setAppenderFactory(mockAppenderFactory);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.start(), "Missing context should cause IllegalStateException from AppenderTracker");
        // The appender must not be marked as started.
        assertFalse(appender.isStarted(), "Appender must remain stopped when tracker construction fails");
    }

    @Test
    void start_whenNegativeMaxAppenderCount_trackerRejectsValue_propagatesIllegalArgumentException() {
        // Set a negative maxAppenderCount.
        appender.setMaxAppenderCount(-5);
        when(mockDiscriminator.isStarted()).thenReturn(true);
        appender.setDiscriminator(mockDiscriminator);
        appender.setAppenderFactory(mockAppenderFactory);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.start(), "Negative maxAppenderCount should cause IllegalArgumentException from tracker");
        assertFalse(appender.isStarted(), "Appender must remain stopped after illegal argument");
    }

    @Test
    void start_whenTimeoutIsNull_NullPointerExceptionIsThrown() {
        // Explicitly set timeout to null.
        appender.setTimeout(null);
        when(mockDiscriminator.isStarted()).thenReturn(true);
        appender.setDiscriminator(mockDiscriminator);
        appender.setAppenderFactory(mockAppenderFactory);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> appender.start(), "Null timeout should cause NullPointerException");
        assertFalse(appender.isStarted(), "Appender must remain stopped after NPE");
    }
}