package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.AppenderTracker;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link SiftingAppenderBase}.
 * <p>
 * The tests use concrete helper classes that implement the required
 * {@link Discriminator}, {@link AppenderFactory} and {@link Appender}
 * interfaces. No external mocking framework is used and only the APIs
 * listed in the task description are referenced.
 * </p>
 */
public class SiftingAppenderBaseTest {

    /**
     * Simple {@link Discriminator} implementation that returns a constant key
     * and a discriminating value derived from the event string.
     */
    private static class SimpleDiscriminator implements Discriminator<String> {
        private boolean started = false;
        private final String key;

        SimpleDiscriminator(String key) {
            this.key = key;
        }

        @Override
        public String getDiscriminatingValue(String event) {
            // Use the whole string as the discriminating value
            return event;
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

    /**
     * Simple {@link Appender} implementation that records all events passed
     * to {@link #doAppend(Object)} and tracks its life‑cycle state.
     */
    private static class RecordingAppender implements Appender<String> {
        private final List<String> events = new ArrayList<>();
        private boolean started = false;
        private final String name;

        RecordingAppender(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            // no‑op for this test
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

        @Override
        public void doAppend(String event) {
            events.add(event);
        }

        List<String> getEvents() {
            return events;
        }
    }

    /**
     * Simple {@link AppenderFactory} that creates a {@link RecordingAppender}
     * whose name is the discriminating value.
     */
    private static class SimpleAppenderFactory implements AppenderFactory<String> {
        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            RecordingAppender appender = new RecordingAppender("appender-" + discriminatingValue);
            // The tracker will start the appender when it is first used
            return appender;
        }
    }

    /**
     * Concrete subclass of {@link SiftingAppenderBase} that works with {@link String}
     * events. The timestamp is derived from {@link System#currentTimeMillis()} and
     * the end‑of‑life marker is a special string literal.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        private static final String END_OF_LIFE_MARKER = "__END__";

        @Override
        protected long getTimestamp(String event) {
            // For deterministic tests we use a fixed timestamp
            return 1L;
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return END_OF_LIFE_MARKER.equals(event);
        }
    }

    /**
     * Helper method to create a fully configured and started {@link TestSiftingAppender}.
     */
    private TestSiftingAppender createStartedAppender() {
        TestSiftingAppender appender = new TestSiftingAppender();

        // Set a discriminator and start it
        SimpleDiscriminator discriminator = new SimpleDiscriminator("testKey");
        discriminator.start();
        appender.setDiscriminator(discriminator);

        // Set the factory
        appender.setAppenderFactory(new SimpleAppenderFactory());

        // Use the default timeout and max count (no need to change them)
        appender.start(); // this should initialise the internal AppenderTracker
        assertTrue("Appender should be started after proper configuration", appender.isStarted());

        return appender;
    }

    @Test
    public void testStartFailsWhenDiscriminatorIsMissing() {
        TestSiftingAppender appender = new TestSiftingAppender();
        // No discriminator set on purpose
        appender.setAppenderFactory(new SimpleAppenderFactory());

        appender.start();
        assertFalse("Appender must not start when discriminator is missing", appender.isStarted());
    }

    @Test
    public void testStartFailsWhenDiscriminatorNotStarted() {
        TestSiftingAppender appender = new TestSiftingAppender();

        SimpleDiscriminator discriminator = new SimpleDiscriminator("key");
        // discriminator.start() is NOT called -> not started
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(new SimpleAppenderFactory());

        appender.start();
        assertFalse("Appender must not start when discriminator has not been started", appender.isStarted());
    }

    @Test
    public void testStartFailsWhenAppenderFactoryIsMissing() {
        TestSiftingAppender appender = new TestSiftingAppender();

        SimpleDiscriminator discriminator = new SimpleDiscriminator("key");
        discriminator.start();
        appender.setDiscriminator(discriminator);
        // No factory set

        appender.start();
        assertFalse("Appender must not start when AppenderFactory is missing", appender.isStarted());
    }

    @Test
    public void testGetDiscriminatorKeyReturnsKey() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator discriminator = new SimpleDiscriminator("myKey");
        discriminator.start();
        appender.setDiscriminator(discriminator);
        assertEquals("myKey", appender.getDiscriminatorKey());
    }

    @Test
    public void testGetDiscriminatorKeyReturnsNullWhenNoDiscriminator() {
        TestSiftingAppender appender = new TestSiftingAppender();
        assertNull(appender.getDiscriminatorKey());
    }

    @Test
    public void testAppendForwardsEventToGeneratedAppender() {
        TestSiftingAppender appender = createStartedAppender();

        // Append a normal event (not the end‑of‑life marker)
        String event = "firstEvent";
        appender.doAppend(event);

        // Retrieve the internally created appender via the tracker
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertNotNull("AppenderTracker must be non‑null after start()", tracker);

        // The tracker should have exactly one component for the discriminating value "firstEvent"
        Appender<String> inner = tracker.getOrCreate(event, 1L);
        assertTrue(inner instanceof RecordingAppender);
        RecordingAppender ra = (RecordingAppender) inner;

        // Verify that the inner appender received the event
        assertEquals(1, ra.getEvents().size());
        assertEquals(event, ra.getEvents().get(0));
    }

    @Test
    public void testAppendMarksEndOfLifeAndStopsInnerAppenderOnStop() {
        TestSiftingAppender appender = createStartedAppender();

        // Append a regular event to create the inner appender
        String normalEvent = "normal";
        appender.doAppend(normalEvent);

        // Append the special end‑of‑life marker
        appender.doAppend(TestSiftingAppender.END_OF_LIFE_MARKER);

        // At this point the tracker has marked the component for removal,
        // but the component is still present until stop() is called.
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        Appender<String> inner = tracker.getOrCreate(normalEvent, 1L);
        assertTrue(inner.isStarted());

        // Stop the sifting appender – this should stop the inner appender as well
        appender.stop();
        assertFalse("Inner appender must be stopped after outer stop()", inner.isStarted());
    }

    @Test
    public void testSetAndGetTimeout() {
        TestSiftingAppender appender = new TestSiftingAppender();
        Duration d = Duration.buildBySeconds(5);
        appender.setTimeout(d);
        assertEquals(d, appender.getTimeout());
    }

    @Test
    public void testSetAndGetMaxAppenderCount() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setMaxAppenderCount(42);
        assertEquals(42, appender.getMaxAppenderCount());
    }

    @Test
    public void testSetAndGetSiftModel() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SiftModel model = new SiftModel();
        appender.setSiftModel(model);
        assertSame(model, appender.getSiftModel());
    }
}
