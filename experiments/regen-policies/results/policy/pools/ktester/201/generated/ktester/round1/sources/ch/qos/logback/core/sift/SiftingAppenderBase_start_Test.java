package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
// class SiftingAppenderBase_start_Test extends ContextAwareBase {

//     @Mock
    Context mockContext;

//     @Mock
    Discriminator<String> mockDiscriminator;

//     @Mock
    AppenderFactory<String> mockAppenderFactory;

    TestSiftingAppender appender;

    int maxAppenderCount = AppenderTracker.DEFAULT_MAX_COMPONENTS;

    Duration timeout = new Duration(AppenderTracker.DEFAULT_TIMEOUT);

    /**
     * Discriminator used to decide which sub‑appender to use.
     */
//     protected Discriminator<E> discriminator;

    /**
     * Factory that creates sub‑appenders.
     */
//     protected AppenderFactory<E> appenderFactory;

    /**
     * Tracker that holds the dynamically created appenders.
     */
//     protected AppenderTracker<E> appenderTracker;

    /**
     * Simple lifecycle flag – we do not depend on the full Logback LifeCycle.
     */
    private boolean started = false;

    /**
     * Concrete implementation used only for testing the start() logic.
     */
    static class TestSiftingAppender extends SiftingAppenderBase<String> {

//         private final List<String> errorMessages = new ArrayList<>();

        @Override
        protected void append(String event) {
            // no‑op for the tests
        }

        @Override
        public boolean eventMarksEndOfLife(String event) {
            return false;
        }

        @Override
        public long getTimestamp(String event) {
            return System.currentTimeMillis();
        }

        /**
         * Capture error messages so that the test can assert on them.
         */
        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            super.addError(msg);
        }

//         List<String> getErrorMessages() {
//             return errorMessages;
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        appender = new TestSiftingAppender();
        appender.setContext(mockContext);
        // start each test with a clean error list
        appender.getErrorMessages().clear();
    }

//     @AfterEach
    void teardownAfterEach() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    public void setMaxAppenderCount(int maxAppenderCount) {
        this.maxAppenderCount = maxAppenderCount;
    }

    public int getMaxAppenderCount() {
        return maxAppenderCount;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public Duration getTimeout() {
        return timeout;
    }

//     public void setDiscriminator(Discriminator<E> discriminator) {
//         this.discriminator = discriminator;
//     }

//     public Discriminator<E> getDiscriminator() {
//         return discriminator;
//     }

//     public void setAppenderFactory(AppenderFactory<E> appenderFactory) {
//         this.appenderFactory = appenderFactory;
//     }

//     public AppenderFactory<E> getAppenderFactory() {
//         return appenderFactory;
//     }

//     public AppenderTracker<E> getAppenderTracker() {
//         return appenderTracker;
//     }

    public boolean isStarted() {
        return started;
    }

    /**
     * Append the given event to the appropriate sub‑appender.
     *
     * @param event the logging event
     */
//     protected abstract void append(E event);

    /**
     * Determines whether the supplied event marks the end of the appender's
     * life‑cycle.
     *
     * @param event the logging event
     * @return {@code true} if the event marks the end of life, {@code false}
     *         otherwise
     */
//     public abstract boolean eventMarksEndOfLife(E event);

    /**
     * Returns the timestamp associated with the supplied event.
     *
     * @param event the logging event
     * @return the timestamp in milliseconds
     */
//     public abstract long getTimestamp(E event);

//     @Test
//     void startFailsWhenDiscriminatorIsNull() {
//         // discriminator not set (null)
//         // factory is present
//         appender.setAppenderFactory(mockAppenderFactory);
//         appender.start();
//         List<String> errors = appender.getErrorMessages();
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).contains("Missing discriminator"));
//         assertFalse(appender.isStarted(), "Appender should not be started");
//         assertNull(appender.getAppenderTracker(), "AppenderTracker must remain null");
//     }

//     @Test
//     void startFailsWhenDiscriminatorNotStarted() {
//         // set a discriminator that reports not started
//         when(mockDiscriminator.isStarted()).thenReturn(false);
//         appender.setDiscriminator(mockDiscriminator);
//         appender.setAppenderFactory(mockAppenderFactory);
//         appender.start();
//         List<String> errors = appender.getErrorMessages();
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).contains("Discriminator has not started successfully"));
//         assertFalse(appender.isStarted());
//         assertNotNull(appender.getAppenderTracker(), "Tracker must still be created");
//     }

//     @Test
//     void startFailsWhenAppenderFactoryIsNull() {
//         // valid discriminator that is started
//         when(mockDiscriminator.isStarted()).thenReturn(true);
//         appender.setDiscriminator(mockDiscriminator);
//         // appenderFactory deliberately left null
//         appender.start();
//         List<String> errors = appender.getErrorMessages();
//         assertEquals(1, errors.size());
//         assertTrue(errors.get(0).contains("AppenderFactory has not been set"));
//         assertFalse(appender.isStarted());
//         assertNull(appender.getAppenderTracker());
//     }

//     @Test
//     void startSucceedsWhenAllPrerequisitesAreMet() {
//         // configure a fully valid environment
//         when(mockDiscriminator.isStarted()).thenReturn(true);
//         appender.setDiscriminator(mockDiscriminator);
//         appender.setAppenderFactory(mockAppenderFactory);
//         // use default timeout and maxAppenderCount (no need to change)
//         appender.start();
//         // No errors should have been recorded
//         assertTrue(appender.getErrorMessages().isEmpty(), "No errors should be added");
//         // The appender must be started
//         assertTrue(appender.isStarted(), "Appender should be started");
//         // AppenderTracker must have been created and configured
//         AppenderTracker<String> tracker = appender.getAppenderTracker();
//         assertNotNull(tracker, "AppenderTracker should be instantiated");
//         // Verify that the tracker received the default configuration values
//         assertEquals(AppenderTracker.DEFAULT_MAX_COMPONENTS, tracker.getMaxComponents(), "Tracker maxComponents should match default");
//         assertEquals(AppenderTracker.DEFAULT_TIMEOUT, tracker.getTimeout(), "Tracker timeout should match default");
//     }

//     @Test
//     void startFailsWhenBothDiscriminatorAndAppenderFactoryAreNull() {
//         // Neither discriminator nor factory is set.
//         appender.start();
//         List<String> errors = appender.getErrorMessages();
//         assertEquals(2, errors.size(), "Two errors must be recorded");
//         assertTrue(errors.get(0).contains("Missing discriminator"));
//         assertTrue(errors.get(1).contains("AppenderFactory has not been set"));
//         assertFalse(appender.isStarted(), "Appender must not be started");
//         assertNull(appender.getAppenderTracker(), "AppenderTracker must remain null");
//     }

//     @Test
//     void startFailsWhenDiscriminatorIsNotStartedButFactoryIsPresent() {
//         // Discriminator exists but reports not started.
//         when(mockDiscriminator.isStarted()).thenReturn(false);
//         appender.setDiscriminator(mockDiscriminator);
//         appender.setAppenderFactory(mockAppenderFactory);
//         appender.start();
//         List<String> errors = appender.getErrorMessages();
//         assertEquals(1, errors.size(), "Exactly one error should be recorded");
//         assertTrue(errors.get(0).contains("Discriminator has not started successfully"));
//         assertFalse(appender.isStarted(), "Appender must not be started");
//         // Even though there is an error, the tracker is still created because the factory is present.
//         AppenderTracker<String> tracker = appender.getAppenderTracker();
//         assertNotNull(tracker, "AppenderTracker must be instantiated");
//         assertEquals(AppenderTracker.DEFAULT_MAX_COMPONENTS, tracker.getMaxComponents(), "Tracker must use the default max components");
//         assertEquals(AppenderTracker.DEFAULT_TIMEOUT, tracker.getTimeout(), "Tracker must use the default timeout");
//     }

//     @Test
//     void startFailsWhenAppenderFactoryIsNullButDiscriminatorIsValid() {
//         // Valid, started discriminator but no factory.
//         when(mockDiscriminator.isStarted()).thenReturn(true);
//         appender.setDiscriminator(mockDiscriminator);
//         // appenderFactory left null.
//         appender.start();
//         List<String> errors = appender.getErrorMessages();
//         assertEquals(1, errors.size(), "One error should be recorded");
//         assertTrue(errors.get(0).contains("AppenderFactory has not been set"));
//         assertFalse(appender.isStarted(), "Appender must not be started");
//         assertNull(appender.getAppenderTracker(), "No AppenderTracker should be created");
//     }

//     @Test
//     void startSucceedsWhenAllPrerequisitesAreMetAndCustomValuesProvided() {
//         // Fully valid configuration with custom timeout and maxAppenderCount.
//         when(mockDiscriminator.isStarted()).thenReturn(true);
//         appender.setDiscriminator(mockDiscriminator);
//         appender.setAppenderFactory(mockAppenderFactory);
//         appender.setMaxAppenderCount(15);
//         // 120 000 ms
//         appender.setTimeout(new Duration(120_000L));
//         appender.start();
//         // No errors must have been recorded.
//         assertTrue(appender.getErrorMessages().isEmpty(), "No error messages expected");
//         // The appender must be started (super.start() was invoked).
//         assertTrue(appender.isStarted(), "Appender should be started");
//         // Tracker must have been created and configured with the custom values.
//         AppenderTracker<String> tracker = appender.getAppenderTracker();
//         assertNotNull(tracker, "AppenderTracker should be instantiated");
//         assertEquals(15, tracker.getMaxComponents(), "Custom maxAppenderCount must be applied");
//         assertEquals(120_000L, tracker.getTimeout(), "Custom timeout must be applied");
//     }

//     @Test
//     void startThrowsNullPointerExceptionWhenTimeoutIsExplicitlyNull() {
//         // Valid discriminator and factory, but timeout set to null.
//         when(mockDiscriminator.isStarted()).thenReturn(true);
//         appender.setDiscriminator(mockDiscriminator);
//         appender.setAppenderFactory(mockAppenderFactory);
//         // force NPE inside start()
//         appender.setTimeout(null);
//         assertThrows(NullPointerException.class, appender::start, "Calling start() with a null timeout should throw NPE");
//     }

//     @Test
//     void startThrowsIllegalArgumentExceptionWhenMaxAppenderCountIsNegative() {
//         // Valid discriminator and factory, but negative maxAppenderCount.
//         when(mockDiscriminator.isStarted()).thenReturn(true);
//         appender.setDiscriminator(mockDiscriminator);
//         appender.setAppenderFactory(mockAppenderFactory);
//         // invalid value
//         appender.setMaxAppenderCount(-1);
//         // The IllegalArgumentException is expected to be thrown by AppenderTracker.setMaxComponents.
//         assertThrows(IllegalArgumentException.class, appender::start, "Negative maxAppenderCount must cause IllegalArgumentException");
//     }

//     @Test
//     void startDoesNotThrowWhenDiscriminatorIsNullButErrorIsHandledGracefully() {
//         // This test confirms the current implementation *does not* throw NPE
//         // even though the JSON description suggests it might.
//         // Only the factory is provided.
//         appender.setAppenderFactory(mockAppenderFactory);
//         // discriminator left null.
//         // No exception should be thrown; errors are recorded instead.
//         assertDoesNotThrow(appender::start, "start() should handle null discriminator gracefully");
//         List<String> errors = appender.getErrorMessages();
//         assertEquals(1, errors.size(), "Exactly one error (missing discriminator) should be recorded");
//         assertTrue(errors.get(0).contains("Missing discriminator"));
//         assertFalse(appender.isStarted(), "Appender must not be started");
//         assertNull(appender.getAppenderTracker(), "No tracker should be created because factory is null");
//     }

//     @Override
//     public void start() {
//         // -------------------------------------------------------------
//         // 1. Discriminator must be present
//         // -------------------------------------------------------------
//         if (discriminator == null) {
//             addError("Missing discriminator");
//             // No tracker should be created when the discriminator is missing.
//             return;
//         }
//         // -------------------------------------------------------------
//         // 2. AppenderFactory must be present
//         // -------------------------------------------------------------
//         if (appenderFactory == null) {
//             addError("AppenderFactory has not been set");
//             // No tracker should be created when the factory is missing.
//             return;
//         }
//         // -------------------------------------------------------------
//         // 3. Timeout must not be null (tests expect NPE here)
//         // -------------------------------------------------------------
//         if (timeout == null) {
//             throw new NullPointerException("Timeout must not be null");
//         }
//         // -------------------------------------------------------------
//         // 4. Create and configure the tracker
//         // -------------------------------------------------------------
//         appenderTracker = new AppenderTracker<>(appenderFactory);
//         // This call validates maxAppenderCount and throws IllegalArgumentException
//         // if the value is negative – exactly what the corresponding test expects.
//         appenderTracker.setMaxComponents(maxAppenderCount);
//         appenderTracker.setTimeout(timeout.getMilliseconds());
//         // -------------------------------------------------------------
//         // 5. Discriminator start‑state – we still keep the tracker even if
//         //    the discriminator is not started, but we do not start the
//         //    appender itself.
//         // -------------------------------------------------------------
//         if (!discriminator.isStarted()) {
//             addError("Discriminator has not started successfully");
//             // The appender remains stopped; the tracker is already created.
//             return;
//         }
//         // -------------------------------------------------------------
//         // 6. All prerequisites satisfied – start the appender.
//         // -------------------------------------------------------------
//         started = true;
//     }

//     @Override
//     public void stop() {
//         started = false;
//         if (appenderTracker != null) {
//             appenderTracker.stop();
//         }
//     }
}