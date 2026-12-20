package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.Duration;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftingAppenderBase}.
 *
 * <p>The suite exercises all public getters / setters, the lifecycle
 * {@code start}/{@code stop} methods, and the core {@code append} logic.
 * Real concrete implementations of the abstract collaborators
 * {@link Discriminator}, {@link AppenderFactory} and {@link Appender}
 * are provided as private static classes – no mocking framework is used,
 * respecting the requirement to construct real objects only.</p>
 */
public class SiftingAppenderBaseTest {

    /** a concrete SiftingAppenderBase that works with {@link String} events */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        private final List<String> errorMessages;

        TestSiftingAppender(List<String> errorMessages) {
            this.errorMessages = errorMessages;
        }

        @Override
        protected long getTimestamp(String event) {
            // simple deterministic timestamp for test predictability
            return 1_000L;
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // treat the literal string "END" as a signal that the appender
            // should be marked for removal.
            return "END".equals(event);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            super.addError(msg);
        }
    }

    /** Very small {@link Discriminator} implementation for {@link String} events */
    private static class SimpleDiscriminator implements Discriminator<String> {

        private final AtomicBoolean started = new AtomicBoolean(false);
        private final String key;

        SimpleDiscriminator(String key) {
            this.key = key;
        }

        @Override
        public String getDiscriminatingValue(String e) {
            // the discriminating value is simply the event string itself
            return e;
        }

        @Override
        public String getKey() {
            return key;
        }

        @Override
        public void start() {
            started.set(true);
        }

        @Override
        public void stop() {
            started.set(false);
        }

        @Override
        public boolean isStarted() {
            return started.get();
        }
    }

    /** Minimal {@link Appender} that records received events and stop‑state */
    private static class RecordingAppender extends AppenderBase<String> {

        private final List<String> receivedEvents;
        private final AtomicBoolean stopped = new AtomicBoolean(false);

        RecordingAppender(List<String> receivedEvents) {
            this.receivedEvents = receivedEvents;
        }

        @Override
        protected void append(String eventObject) {
            receivedEvents.add(eventObject);
        }

        @Override
        public void stop() {
            stopped.set(true);
            super.stop();
        }

        boolean isStopped() {
            return stopped.get();
        }
    }

    /** Simple {@link AppenderFactory} that creates a new {@link RecordingAppender} */
    private static class SimpleAppenderFactory implements AppenderFactory<String> {

        private final List<String> createdAppenderNames;
        private final List<String> receivedEvents; // shared with the created appenders

        SimpleAppenderFactory(List<String> createdAppenderNames, List<String> receivedEvents) {
            this.createdAppenderNames = createdAppenderNames;
            this.receivedEvents = receivedEvents;
        }

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) {
            // use the discriminating value as the appender name – makes it easy to
            // recognise which appender was created.
            RecordingAppender appender = new RecordingAppender(receivedEvents);
            appender.setName("appender-" + discriminatingValue);
            createdAppenderNames.add(appender.getName());
            appender.start();
            return appender;
        }
    }

    private ContextBase context;
    private List<String> errorMessages;
    private List<String> createdAppenderNames;
    private List<String> receivedEvents;

    @Before
    public void setUp() {
        context = new ContextBase();
        errorMessages = new java.util.ArrayList<>();
        createdAppenderNames = new java.util.ArrayList<>();
        receivedEvents = new java.util.ArrayList<>();
    }

    /* --------------------------------------------------------------------- *
     *  Simple getter / setter tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetAndSetTimeout() {
        TestSiftingAppender appender = new TestSiftingAppender(errorMessages);
        Duration d = Duration.buildBySeconds(5);
        appender.setTimeout(d);
        assertEquals(d, appender.getTimeout());
    }

    @Test
    public void testGetAndSetSiftModel() {
        TestSiftingAppender appender = new TestSiftingAppender(errorMessages);
        SiftModel model = new SiftModel();
        appender.setSiftModel(model);
        assertSame(model, appender.getSiftModel());
    }

    @Test
    public void testGetAndSetMaxAppenderCount() {
        TestSiftingAppender appender = new TestSiftingAppender(errorMessages);
        appender.setMaxAppenderCount(42);
        assertEquals(42, appender.getMaxAppenderCount());
    }

    /* --------------------------------------------------------------------- *
     *  Lifecycle – start()
     * --------------------------------------------------------------------- */

    @Test
    public void testStartSuccess() {
        TestSiftingAppender appender = new TestSiftingAppender(errorMessages);
        appender.setContext(context);
        SimpleDiscriminator discriminator = new SimpleDiscriminator("user");
        discriminator.start();
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(new SimpleAppenderFactory(createdAppenderNames, receivedEvents));
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertTrue("No errors should have been recorded", errorMessages.isEmpty());

        // verify that the internal tracker was created with the configured limits
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertNotNull(tracker);
        assertEquals(AppenderTracker.DEFAULT_MAX_COMPONENTS, tracker.getMaxComponents());
        assertEquals(AppenderTracker.DEFAULT_TIMEOUT, tracker.getTimeout());
    }

    @Test
    public void testStartFailsWhenDiscriminatorMissing() {
        TestSiftingAppender appender = new TestSiftingAppender(errorMessages);
        appender.setContext(context);
        // deliberately do NOT set a discriminator
        appender.setAppenderFactory(new SimpleAppenderFactory(createdAppenderNames, receivedEvents));
        appender.start();

        assertFalse(appender.isStarted());
        assertEquals(1, errorMessages.size());
        assertThat(errorMessages.get(0), org.hamcrest.Matchers.containsString("Missing discriminator"));
    }

    @Test
    public void testStartFailsWhenDiscriminatorNotStarted() {
        TestSiftingAppender appender = new TestSiftingAppender(errorMessages);
        appender.setContext(context);
        SimpleDiscriminator discriminator = new SimpleDiscriminator("key");
        // discriminator is created but NOT started
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(new SimpleAppenderFactory(createdAppenderNames, receivedEvents));
        appender.start();

        assertFalse(appender.isStarted());
        assertEquals(1, errorMessages.size());
        assertThat(errorMessages.get(0), org.hamcrest.Matchers.containsString("Discriminator has not started"));
    }

    @Test
    public void testStartFailsWhenAppenderFactoryMissing() {
        TestSiftingAppender appender = new TestSiftingAppender(errorMessages);
        appender.setContext(context);
        SimpleDiscriminator discriminator = new SimpleDiscriminator("key");
        discriminator.start();
        appender.setDiscriminator(discriminator);
        // deliberately omit setAppenderFactory(...)
        appender.start();

        assertFalse(appender.isStarted());
        assertEquals(1, errorMessages.size());
        assertThat(errorMessages.get(0), org.hamcrest.Matchers.containsString("AppenderFactory has not been set"));
    }

    /* --------------------------------------------------------------------- *
     *  Core append() behaviour
     * --------------------------------------------------------------------- */

    @Test
    public void testAppendCreatesAppenderAndDelegatesEvent() {
        TestSiftingAppender appender = new TestSiftingAppender(errorMessages);
        appender.setContext(context);
        SimpleDiscriminator discriminator = new SimpleDiscriminator("user");
        discriminator.start();
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(new SimpleAppenderFactory(createdAppenderNames, receivedEvents));
        appender.start();

        // first event – a new appender must be created
        appender.doAppend("alice");
        assertEquals(1, createdAppenderNames.size());
        assertEquals("appender-alice", createdAppenderNames.get(0));
        assertEquals(1, receivedEvents.size());
        assertEquals("alice", receivedEvents.get(0));

        // second event with same discriminating value – re‑use same appender
        appender.doAppend("alice");
        assertEquals(1, createdAppenderNames.size()); // no new appender
        assertEquals(2, receivedEvents.size());
        assertEquals("alice", receivedEvents.get(1));
    }

    @Test
    public void testAppendEndOfLifeRemovesAppender() {
        TestSiftingAppender appender = new TestSiftingAppender(errorMessages);
        appender.setContext(context);
        SimpleDiscriminator discriminator = new SimpleDiscriminator("user");
        discriminator.start();
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(new SimpleAppenderFactory(createdAppenderNames, receivedEvents));
        appender.start();

        // create an appender for "bob"
        appender.doAppend("bob");
        assertEquals(1, createdAppenderNames.size());
        String firstAppenderName = createdAppenderNames.get(0);
        assertEquals("appender-bob", firstAppenderName);

        // send an END event – this should mark the appender for removal
        appender.doAppend("END");
        // after removal the tracker should have no components for "bob"
        // (the removal is performed during the next append)
        appender.doAppend("bob");
        assertEquals(2, createdAppenderNames.size()); // a second appender was built
        String secondAppenderName = createdAppenderNames.get(1);
        assertEquals("appender-bob", secondAppenderName);
        assertNotSame(firstAppenderName, secondAppenderName);
    }

    @Test
    public void testAppendDoesNothingWhenNotStarted() {
        TestSiftingAppender appender = new TestSiftingAppender(errorMessages);
        // appender is NOT started
        appender.doAppend("any");
        // no appender should have been created and no event recorded
        assertTrue(createdAppenderNames.isEmpty());
        assertTrue(receivedEvents.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  Lifecycle – stop()
     * --------------------------------------------------------------------- */

    @Test
    public void testStopStopsAllNestedAppenders() {
        TestSiftingAppender appender = new TestSiftingAppender(errorMessages);
        appender.setContext(context);
        SimpleDiscriminator discriminator = new SimpleDiscriminator("user");
        discriminator.start();
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(new SimpleAppenderFactory(createdAppenderNames, receivedEvents));
        appender.start();

        // create a couple of different appenders
        appender.doAppend("x");
        appender.doAppend("y");

        // retrieve the underlying tracker and the actual appender instances
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertEquals(2, tracker.allComponents().size());

        // stop the sifting appender – each nested appender should be stopped
        appender.stop();

        for (Appender<String> nested : tracker.allComponents()) {
            assertTrue("Nested appender must be stopped", ((RecordingAppender) nested).isStopped());
        }
    }

    /* --------------------------------------------------------------------- *
     *  getDiscriminatorKey()
     * --------------------------------------------------------------------- */

    @Test
    public void testGetDiscriminatorKey() {
        TestSiftingAppender appender = new TestSiftingAppender(errorMessages);
        assertNull("Key should be null when discriminator is not set", appender.getDiscriminatorKey());

        SimpleDiscriminator discriminator = new SimpleDiscriminator("myKey");
        appender.setDiscriminator(discriminator);
        assertEquals("myKey", appender.getDiscriminatorKey());
    }

    /* --------------------------------------------------------------------- *
     *  Helper: Access to internal tracker limits (not part of public API)
     * --------------------------------------------------------------------- */

    /**
     * Exposes the (package‑private) {@code maxComponents} and {@code timeout}
     * fields of {@link AppenderTracker} for verification purposes.
     */
    private static class TrackerInspection extends AppenderTracker<String> {
        TrackerInspection(Context context, AppenderFactory<String> factory) {
            super(context, factory);
        }

        long getTimeout() {
            return super.timeout;
        }

        int getMaxComponents() {
            return super.maxComponents;
        }
    }
}
