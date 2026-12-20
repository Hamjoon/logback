package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.AppenderTracker;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.util.Duration;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SiftingAppenderBaseTest {

    /** Simple concrete implementation of {@link SiftingAppenderBase} for testing. */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        private final boolean markEndOfLife;

        TestSiftingAppender() {
            this(false);
        }

        TestSiftingAppender(boolean markEndOfLife) {
            this.markEndOfLife = markEndOfLife;
        }

        @Override
        protected long getTimestamp(String event) {
            // Use a deterministic timestamp for test predictability
            return 123456789L;
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return markEndOfLife;
        }
    }

    /** Very small {@link Discriminator} implementation that can be started / stopped. */
    private static class SimpleDiscriminator implements Discriminator<String> {
        private final String key;
        private boolean started = false;

        SimpleDiscriminator(String key) {
            this.key = key;
        }

        @Override
        public String getDiscriminatingValue(String event) {
            // Use the event string itself as the discriminating value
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

    /** Simple {@link Appender} that records received events. */
    private static class RecordingAppender extends AppenderBase<String> {
        private final List<String> events = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
        }

        List<String> getEvents() {
            return events;
        }
    }

    /** Factory that builds {@link RecordingAppender} instances. */
    private static class SimpleAppenderFactory implements AppenderFactory<String> {
        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            RecordingAppender appender = new RecordingAppender();
            appender.setContext(context);
            appender.setName("rec-" + discriminatingValue);
            appender.start();
            return appender;
        }
    }

    private Context context;
    private SimpleDiscriminator discriminator;
    private SimpleAppenderFactory appenderFactory;

    @Before
    public void setUp() {
        context = new ContextBase();
        discriminator = new SimpleDiscriminator("testKey");
        discriminator.start();
        appenderFactory = new SimpleAppenderFactory();
    }

    @Test
    public void testGetSetTimeout() {
        TestSiftingAppender appender = new TestSiftingAppender();
        Duration d = Duration.buildBySeconds(5);
        appender.setTimeout(d);
        assertEquals(d, appender.getTimeout());
    }

    @Test
    public void testGetSetSiftModel() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SiftModel model = new SiftModel();
        appender.setSiftModel(model);
        assertSame(model, appender.getSiftModel());
    }

    @Test
    public void testGetSetMaxAppenderCount() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setMaxAppenderCount(42);
        assertEquals(42, appender.getMaxAppenderCount());
    }

    @Test
    public void testGetSetDiscriminator() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setDiscriminator(discriminator);
        assertSame(discriminator, appender.getDiscriminator());
    }

    @Test
    public void testGetDiscriminatorKeyWhenNull() {
        TestSiftingAppender appender = new TestSiftingAppender();
        assertNull(appender.getDiscriminatorKey());
    }

    @Test
    public void testGetDiscriminatorKeyWhenSet() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setDiscriminator(discriminator);
        assertEquals("testKey", appender.getDiscriminatorKey());
    }

    @Test
    public void testSetAppenderFactory() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setAppenderFactory(appenderFactory);
        // No getter for appenderFactory – we verify indirectly via start()
        appender.setDiscriminator(discriminator);
        appender.setContext(context);
        appender.start();
        assertTrue(appender.isStarted());
        assertNotNull(appender.getAppenderTracker());
    }

    @Test
    public void testStartWithAllDependencies() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setContext(context);
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(appenderFactory);
        appender.start();

        assertTrue("Appender should be started when all dependencies are present", appender.isStarted());
        assertNotNull("AppenderTracker should be created", appender.getAppenderTracker());
    }

    @Test
    public void testStartMissingDiscriminator() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setContext(context);
        appender.setAppenderFactory(appenderFactory);
        appender.start();

        assertFalse("Appender must not start when discriminator is missing", appender.isStarted());
        assertNull("AppenderTracker must remain null when start fails", appender.getAppenderTracker());
    }

    @Test
    public void testStartMissingAppenderFactory() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setContext(context);
        appender.setDiscriminator(discriminator);
        appender.start();

        assertFalse("Appender must not start when appenderFactory is missing", appender.isStarted());
        assertNull("AppenderTracker must remain null when start fails", appender.getAppenderTracker());
    }

    @Test(expected = NullPointerException.class)
    public void testStartWithNullTimeout() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setContext(context);
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(appenderFactory);
        appender.setTimeout(null); // deliberately break the contract
        appender.start(); // should throw NPE when accessing timeout.getMilliseconds()
    }

    @Test
    public void testAppendWhenNotStartedDoesNothing() {
        TestSiftingAppender appender = new TestSiftingAppender();
        // No start() – appender is not started
        try {
            appender.append("someEvent");
        } catch (Exception e) {
            fail("append should silently ignore when appender is not started, but threw: " + e);
        }
        // No exception means success
    }

    @Test
    public void testAppendRoutesEventToCreatedAppender() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setContext(context);
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(appenderFactory);
        appender.start();

        // Append a test event
        String testEvent = "myEvent";
        appender.append(testEvent);

        // Retrieve the underlying RecordingAppender via the tracker
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertNotNull(tracker);

        // The tracker should contain exactly one component for the discriminating value "myEvent"
        Appender<String> underlying = tracker.getOrCreate("myEvent", 123456789L);
        assertTrue(underlying instanceof RecordingAppender);
        RecordingAppender rec = (RecordingAppender) underlying;
        assertEquals(1, rec.getEvents().size());
        assertEquals(testEvent, rec.getEvents().get(0));
    }

    @Test
    public void testAppendMarksEndOfLife() {
        // This appender marks every event as end‑of‑life
        TestSiftingAppender appender = new TestSiftingAppender(true);
        appender.setContext(context);
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(appenderFactory);
        appender.start();

        // Append an event – it should cause the tracker to remove the component after the call
        String event = "eventToRemove";
        appender.append(event);

        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertNotNull(tracker);

        // After endOfLife the component should still be present until removeStaleComponents is called.
        // The subsequent call to removeStaleComponents uses the same timestamp, so the component is considered stale
        // and will be removed. Therefore the tracker should now be empty.
        // We verify by asking for the component again – a new instance must be created.
        Appender<String> first = tracker.getOrCreate(event, 123456789L);
        assertTrue(first instanceof RecordingAppender);
        RecordingAppender firstRec = (RecordingAppender) first;
        assertEquals(1, firstRec.getEvents().size());

        // Force another append which will trigger removal of stale components
        appender.append(event);
        Appender<String> second = tracker.getOrCreate(event, 123456789L);
        assertNotSame(first, second); // a new appender should have been created
    }

    @Test
    public void testStopStopsAllNestedAppenders() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setContext(context);
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(appenderFactory);
        appender.start();

        // Create a couple of events to generate two distinct underlying appenders
        appender.append("first");
        appender.append("second");

        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertNotNull(tracker);
        assertEquals(2, tracker.allComponents().size());

        // Stop the sifting appender – it should stop each nested appender
        appender.stop();

        for (Appender<String> nested : tracker.allComponents()) {
            assertFalse("Nested appender must be stopped", nested.isStarted());
        }
    }
}
