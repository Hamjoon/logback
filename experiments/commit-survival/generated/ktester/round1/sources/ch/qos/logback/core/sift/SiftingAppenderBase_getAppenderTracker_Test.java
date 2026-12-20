import java.lang.reflect.Field;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getAppenderTracker_Test {

    // -----------------------------------------------------------------
    private TestSiftingAppender appenderUnderTest;

    @Mock
//     private AppenderTracker<String> mockTracker;

    // -----------------------------------------------------------------
//     private static class SimpleDiscriminator implements Discriminator<String> {

        private boolean started = false;

        private final String key = "testKey";

//         @Override
//         public String getDiscriminatingValue(String event) {
//             // For the purpose of these tests the actual value does not matter.
//             return "testValue";
//         }

//         @Override
//         public String getKey() {
//             return key;
//         }

//         @Override
//         public void start() {
//             started = true;
//         }

//         @Override
//         public void stop() {
//             started = false;
//         }

//         @Override
//         public boolean isStarted() {
//             return started;
//         }
    }

    /**
     * A concrete implementation used only for testing the base class behaviour.
     */
//     static class TestSiftingAppender extends SiftingAppenderBase<String> {

        // -----------------------------------------------------------------
        // Minimal implementations of the abstract members required by the base
        // class. They are not exercised by the current test.
        // -----------------------------------------------------------------
//         @Override
//         protected void append(String event) {
//             // No‑op for this test.
//         }

//         @Override
//         protected boolean eventMarksEndOfLife(String event) {
//             return false;
//         }

//         @Override
//         protected long getTimestamp(String event) {
//             return System.currentTimeMillis();
//         }

        // -----------------------------------------------------------------
        // Simple discriminator so that {@link #start()} does not NPE.
        // -----------------------------------------------------------------
//         private static class SimpleDiscriminator implements Discriminator<String> {

            private boolean started = false;

            private final String key = "testKey";

//             @Override
//             public String getDiscriminatingValue(String event) {
//                 // For the purpose of these tests the actual value does not matter.
//                 return "testValue";
//             }

//             @Override
//             public String getKey() {
//                 return key;
//             }

//             @Override
//             public void start() {
//                 started = true;
//             }

//             @Override
//             public void stop() {
//                 started = false;
//             }

//             @Override
//             public boolean isStarted() {
//                 return started;
//             }
        }

        /**
         * Constructor installs a non‑null discriminator so that the base class can
         * start without throwing NPE.
         */
        TestSiftingAppender() {
            // discriminator is a protected field in SiftingAppenderBase
//             this.discriminator = new SimpleDiscriminator();
        }

        // -----------------------------------------------------------------
        // Helper to allow the test to inject a mock AppenderTracker.
        // -----------------------------------------------------------------
//         void injectAppenderTracker(AppenderTracker<String> tracker) {
//             // appenderTracker is a protected field in SiftingAppenderBase
//             this.appenderTracker = tracker;
//         }
    }

    // -----------------------------------------------------------------
//     private static class SimpleDiscriminator implements Discriminator<String> {

        private boolean started = false;

        private final String key = "testKey";

        @Override
        public String getDiscriminatingValue(String event) {
            // For the purpose of these tests the actual value does not matter.
            return "testValue";
        }

        @Override
        public String getKey() {
            return key;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    // -----------------------------------------------------------------
//     private static class SimpleDiscriminator implements Discriminator<String> {

        private boolean started = false;

        private final String key = "testKey";

        @Override
        public String getDiscriminatingValue(String event) {
            // For the purpose of these tests the actual value does not matter.
            return "testValue";
        }

        @Override
        public String getKey() {
            return key;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    // For the purpose of these tests the actual value does not matter.
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test pollution.
        appenderUnderTest = new TestSiftingAppender();
        // By default the base class does not initialise appenderTracker,
        // so it should be null until we explicitly inject a mock.
//         assertNull(appenderUnderTest.getAppenderTracker(), "AppenderTracker should be null before injection");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped so that static state inside the
        // implementation (if any) does not leak between tests.
//         appenderUnderTest.stop();
        appenderUnderTest = null;
    }

//     @Test
//     void getAppenderTracker_returnsInjectedTracker() {
//         // GIVEN – a mock tracker is injected into the concrete subclass
//         appenderUnderTest.injectAppenderTracker(mockTracker);
//         // WHEN – the getter is invoked
//         AppenderTracker<String> returned = appenderUnderTest.getAppenderTracker();
//         // THEN – the same instance that was injected is returned
//         assertSame(mockTracker, returned, "getAppenderTracker() should return the tracker that was injected");
//     }

    @Test
    void getAppenderTracker_returnsNullWhenNotSet() {
        // GIVEN – no tracker has been set (handled by @BeforeEach)
        // WHEN
//         AppenderTracker<String> returned = appenderUnderTest.getAppenderTracker();
        // THEN
        assertNull(returned, "If no tracker is set, getAppenderTracker() must return null");
    }

    @Test
    void getAppenderTracker_initialState_isNull() {
        // The @BeforeEach already guarantees the initial state,
        // but we repeat the assertion here for clarity.
//         assertNull(appenderUnderTest.getAppenderTracker(), "Before start() the AppenderTracker must be null");
    }

//     @Test
//     void getAppenderTracker_afterStart_isNonNullAndSingleton() {
//         // WHEN – start the appender
//         appenderUnderTest.start();
//         // THEN – a tracker must have been created
//         AppenderTracker<String> first = appenderUnderTest.getAppenderTracker();
//         assertNotNull(first, "After start() the AppenderTracker must be non‑null");
//         // AND – subsequent calls must return the same instance
//         AppenderTracker<String> second = appenderUnderTest.getAppenderTracker();
//         assertSame(first, second, "Repeated calls must return the identical AppenderTracker");
//     }

//     @Test
//     void getAppenderTracker_afterStop_isNull() {
//         // GIVEN – start the appender so that a tracker exists
//         appenderUnderTest.start();
//         assertNotNull(appenderUnderTest.getAppenderTracker(), "Pre‑condition: tracker must exist after start()");
//         // WHEN – stop the appender
//         appenderUnderTest.stop();
//         // THEN – the tracker should be cleared
//         assertNull(appenderUnderTest.getAppenderTracker(), "After stop() the AppenderTracker must be null");
//     }

//     @Test
//     void getAppenderTracker_withCustomTimeoutAndMaxCount_reflectsConfiguration() throws Exception {
//         // GIVEN – custom configuration values
//         Duration customTimeout = new Duration(1234L);
//         int customMaxCount = 7;
//         appenderUnderTest.setTimeout(customTimeout);
//         appenderUnderTest.setMaxAppenderCount(customMaxCount);
//         // WHEN – start the appender (which lazily creates the tracker)
//         appenderUnderTest.start();
//         // THEN – a non‑null tracker must be present
//         AppenderTracker<String> tracker = appenderUnderTest.getAppenderTracker();
//         assertNotNull(tracker, "Tracker should be created after start()");
//         // Verify that the tracker was constructed with the supplied configuration
//         // values via reflection (the fields are package‑private in Logback).
//         Field timeoutField = tracker.getClass().getDeclaredField("timeout");
//         timeoutField.setAccessible(true);
//         Duration actualTimeout = (Duration) timeoutField.get(tracker);
//         assertEquals(customTimeout, actualTimeout, "Tracker's timeout must match the value set on the appender");
//         Field maxCountField = tracker.getClass().getDeclaredField("maxAppenderCount");
//         maxCountField.setAccessible(true);
//         int actualMaxCount = (int) maxCountField.get(tracker);
//         assertEquals(customMaxCount, actualMaxCount, "Tracker's maxAppenderCount must match the value set on the appender");
//     }
}