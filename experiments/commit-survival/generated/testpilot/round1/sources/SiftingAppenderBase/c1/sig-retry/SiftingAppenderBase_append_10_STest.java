package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class SiftingAppenderBase_append_10_STest {

    /**
     * A concrete SiftingAppenderBase that creates a simple {@link RecordingAppender}
     * for every discriminating value.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // In a real scenario the discriminatingValue could be used to configure the appender.
            // For the test we just return a fresh RecordingAppender.
            return new RecordingAppender();
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // For the purpose of this test we never consider an event as marking the end of life.
            return false;
        }
    }

    /**
     * Simple appender that records every event it receives.
     */
    private static class RecordingAppender extends AppenderBase<String> {
        final List<String> events = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
        }
    }

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a mock discriminator that always returns the same key
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Discriminator<String> discriminator = (Discriminator<String>) Mockito.mock(Discriminator.class);
        Mockito.when(discriminator.getDiscriminatingValue(Mockito.anyString()))
               .thenReturn("key1");

        // --------------------------------------------------------------------
        // Arrange – instantiate the concrete sifting appender and inject the mock
        // --------------------------------------------------------------------
        TestSiftingAppender sifting = new TestSiftingAppender();

        // The discriminator field in SiftingAppenderBase is protected; set it via reflection.
        Field discField = SiftingAppenderBase.class.getDeclaredField("discriminator");
        discField.setAccessible(true);
        discField.set(sifting, discriminator);

        // Start the appender so that it is considered "started" during the test.
        sifting.start();
        assertTrue("SiftingAppenderBase should be started", sifting.isStarted());

        // --------------------------------------------------------------------
        // Act – append the first event
        // --------------------------------------------------------------------
        sifting.doAppend("event1");

        // --------------------------------------------------------------------
        // Assert – a child appender has been created and received the event
        // --------------------------------------------------------------------
        // The internal map that holds the child appenders is private; access it via reflection.
        Field mapField = SiftingAppenderBase.class.getDeclaredField("appenderMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Appender<String>> appenderMap = (Map<String, Appender<String>>) mapField.get(sifting);

        assertNotNull("Appender map must not be null", appenderMap);
        assertEquals("Exactly one child appender should have been created", 1, appenderMap.size());

        Appender<String> child = appenderMap.get("key1");
        assertNotNull("Child appender for key 'key1' must exist", child);
        assertTrue("Child appender must be a RecordingAppender", child instanceof RecordingAppender);

        RecordingAppender recorder = (RecordingAppender) child;
        assertEquals("Recorder must contain exactly one event", 1, recorder.events.size());
        assertEquals("First recorded event must match the appended value", "event1", recorder.events.get(0));

        // --------------------------------------------------------------------
        // Act – append a second event (same discriminating value)
        // --------------------------------------------------------------------
        sifting.doAppend("event2");

        // --------------------------------------------------------------------
        // Assert – the same child appender receives the second event; no new appender created
        // --------------------------------------------------------------------
        assertEquals("Recorder must now contain two events", 2, recorder.events.size());
        assertEquals("Second recorded event must match the appended value", "event2", recorder.events.get(1));
        assertEquals("No additional child appenders should have been created", 1, appenderMap.size());
    }
}
