package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_STest {

    // Minimal concrete implementation of SiftingAppenderBase for testing purposes
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        @Override
        protected String discriminate(String event) {
            // simple deterministic discriminator
            return "testKey";
        }

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // return a no‑op appender
            return new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // no operation
                }
            };
        }
    }

    @Test
    public void testGetAppenderTracker() {
        // instantiate the concrete test appender
        TestSiftingAppender appender = new TestSiftingAppender();

        // first call – tracker must be created and not null
        SiftingAppenderBase.AppenderTracker<String> tracker1 = appender.getAppenderTracker();
        assertNotNull("AppenderTracker should be non‑null after first call", tracker1);

        // second call – should return the same instance (no new tracker created)
        SiftingAppenderBase.AppenderTracker<String> tracker2 = appender.getAppenderTracker();
        assertSame("Subsequent calls must return the same AppenderTracker instance", tracker1, tracker2);

        // tracker should initially have no appender for a given key
        assertNull("No appender should exist for the key before creation", tracker1.getAppender("testKey"));

        // create an appender via the tracker
        Appender<String> createdAppender = tracker1.getOrCreate("testKey", appender);
        assertNotNull("Appender created by getOrCreate must be non‑null", createdAppender);
        assertTrue("Created appender should be an instance of AppenderBase", createdAppender instanceof AppenderBase);

        // after creation, the same appender must be retrievable
        Appender<String> retrievedAppender = tracker1.getAppender("testKey");
        assertSame("Retrieved appender must be the same instance that was created", createdAppender, retrievedAppender);
    }
}
