package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_STest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} for testing.
     * It also exposes the protected {@code getAppenderTracker()} method via a public
     * wrapper so the test can interact with the tracker without needing direct
     * access to the (package‑private) {@code AppenderTracker} type.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected String discriminate(String event) {
            // deterministic discriminator – the same key for every event
            return "testKey";
        }

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // a no‑op appender – sufficient for the test
            return new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // no operation
                }
            };
        }

        /**
         * New abstract method introduced in recent Logback versions.
         * For the purpose of this test we simply return {@code false}
         * (the event does not mark the end of its life‑cycle).
         */
        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }

        /** Expose the protected tracker so the test can obtain it. */
        public Object getTracker() {
            return super.getAppenderTracker();
        }
    }

    @Test
    public void testGetAppenderTracker() throws Exception {
        // instantiate the concrete test appender
        TestSiftingAppender appender = new TestSiftingAppender();

        // first call – tracker must be created and not null
        Object tracker1 = appender.getTracker();
        assertNotNull("AppenderTracker should be non‑null after first call", tracker1);

        // second call – should return the same instance (no new tracker created)
        Object tracker2 = appender.getTracker();
        assertSame("Subsequent calls must return the same AppenderTracker instance", tracker1, tracker2);

        // use reflection to call tracker methods (the tracker type is not public)
        Method getAppenderMethod = tracker1.getClass().getMethod("getAppender", String.class);
        Method getOrCreateMethod = tracker1.getClass().getMethod("getOrCreate", String.class, SiftingAppenderBase.class);

        // tracker should initially have no appender for a given key
        assertNull("No appender should exist for the key before creation",
                getAppenderMethod.invoke(tracker1, "testKey"));

        // create an appender via the tracker
        @SuppressWarnings("unchecked")
        Appender<String> createdAppender = (Appender<String>) getOrCreateMethod.invoke(tracker1, "testKey", appender);
        assertNotNull("Appender created by getOrCreate must be non‑null", createdAppender);
        assertTrue("Created appender should be an instance of AppenderBase",
                createdAppender instanceof AppenderBase);

        // after creation, the same appender must be retrievable
        Appender<String> retrievedAppender = (Appender<String>) getAppenderMethod.invoke(tracker1, "testKey");
        assertSame("Retrieved appender must be the same instance that was created",
                createdAppender, retrievedAppender);
    }
}
