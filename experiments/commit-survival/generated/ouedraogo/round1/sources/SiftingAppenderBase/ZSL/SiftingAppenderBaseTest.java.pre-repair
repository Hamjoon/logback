package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.AppenderTracker;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Unit tests for {@link SiftingAppenderBase}.
 *
 * The tests use concrete helper classes that implement the
 * abstract methods and the required interfaces.  No mocking framework
 * is used for any Logback‑core type as required by the task
 * description.
 */
public class SiftingAppenderBaseTest {

    /**
     * Simple {@link Discriminator} implementation for {@code String}
     * events.  The discriminating value is the part of the event before
     * the first ':' character.  The discriminator can be started and
     * stopped manually.
     */
    private static class SimpleDiscriminator implements Discriminator<String> {
        private boolean started = false;
        private final String key;

        SimpleDiscriminator(String key) {
            this.key = key;
        }

        @Override
        public String getDiscriminatingValue(String event) {
            int idx = event.indexOf(':');
            return idx >= 0 ? event.substring(0, idx) : event;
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
     * Simple {@link AppenderFactory} that creates {@link SimpleAppender}
     * instances.  It stores the created appenders in a list so that the
     * test can later inspect them.
     */
    private static class SimpleAppenderFactory implements AppenderFactory<String> {
        final List<SimpleAppender> createdAppenders = new ArrayList<>();

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            SimpleAppender appender = new SimpleAppender(discriminatingValue);
            createdAppenders.add(appender);
            return appender;
        }
    }

    /**
     * Minimal {@link AppenderBase} implementation that records every
     * event it receives in a list.  It also records its {@code stopped}
     * state.
     */
    private static class SimpleAppender extends AppenderBase<String> {
        final String name;
        final List<String> received = new ArrayList<>();
        boolean stopped = false;

        SimpleAppender(String name) {
            this.name = name;
            setName(name);
        }

        @Override
        protected void append(String event) {
            received.add(event);
        }

        @Override
        public void stop() {
            stopped = true;
            super.stop();
        }

        public List<String> getReceived() {
            return received;
        }

        public boolean isStopped() {
            return stopped;
        }
    }

    /**
     * Concrete subclass of {@link SiftingAppenderBase} used for the
     * tests.  The timestamp is encoded in the event string after a '|'
     * character (e.g. {@code "value|12345"}).  An event that contains the
     * word {@code END} marks the end of life of the associated appender.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected long getTimestamp(String event) {
            int idx = event.lastIndexOf('|');
            if (idx >= 0) {
                try {
                    return Long.parseLong(event.substring(idx + 1));
                } catch (NumberFormatException e) {
                    // fall back to current time
                }
            }
            return System.currentTimeMillis();
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return event.contains("END");
        }

        // expose protected append for direct calls (optional)
        public void invokeAppend(String event) {
            this.append(event);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Simple getter / setter tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTimeoutGetterSetter() {
        TestSiftingAppender appender = new TestSiftingAppender();
        Duration d = Duration.buildBySeconds(5);
        appender.setTimeout(d);
        assertEquals(d, appender.getTimeout());
    }

    @Test
    public void testSiftModelGetterSetter() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SiftModel model = new SiftModel();
        appender.setSiftModel(model);
        assertSame(model, appender.getSiftModel());
    }

    @Test
    public void testMaxAppenderCountGetterSetter() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setMaxAppenderCount(42);
        assertEquals(42, appender.getMaxAppenderCount());
    }

    @Test
    public void testDiscriminatorGetterSetterAndKey() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("myKey");
        appender.setDiscriminator(disc);
        assertSame(disc, appender.getDiscriminator());
        assertEquals("myKey", appender.getDiscriminatorKey());
    }

    @Test
    public void testGetAppenderTrackerBeforeStartIsNull() {
        TestSiftingAppender appender = new TestSiftingAppender();
        assertNull(appender.getAppenderTracker());
    }

    /* --------------------------------------------------------------------- */
    /*  start() error handling                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartFailsWhenDiscriminatorMissing() {
        TestSiftingAppender appender = new TestSiftingAppender();
        // only set factory – discriminator is null
        appender.setAppenderFactory(new SimpleAppenderFactory());
        appender.start();
        assertFalse(appender.isStarted());
        // the tracker should not have been created
        assertNull(appender.getAppenderTracker());
    }

    @Test
    public void testStartFailsWhenDiscriminatorNotStarted() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("key");
        // discriminator is set but not started
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new SimpleAppenderFactory());
        appender.start();
        assertFalse(appender.isStarted());
        assertNull(appender.getAppenderTracker());
    }

    @Test
    public void testStartFailsWhenAppenderFactoryMissing() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("key");
        disc.start();
        appender.setDiscriminator(disc);
        // appenderFactory is not set
        appender.start();
        assertFalse(appender.isStarted());
        assertNull(appender.getAppenderTracker());
    }

    @Test
    public void testStartSuccessCreatesTrackerAndStartsAppender() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("key");
        disc.start();
        appender.setDiscriminator(disc);
        SimpleAppenderFactory factory = new SimpleAppenderFactory();
        appender.setAppenderFactory(factory);
        appender.start();

        assertTrue(appender.isStarted());
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertNotNull(tracker);
        // No components yet
        assertEquals(0, tracker.allComponents().size());
    }

    /* --------------------------------------------------------------------- */
    /*  append() behaviour                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAppendDoesNothingWhenNotStarted() {
        TestSiftingAppender appender = new TestSiftingAppender();
        // not started on purpose
        appender.doAppend("foo:123|1000"); // should be ignored, no NPE
        // nothing to assert – just checking that no exception is thrown
    }

    @Test
    public void testAppendCreatesAppenderAndForwardsEvent() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("key");
        disc.start();
        appender.setDiscriminator(disc);
        SimpleAppenderFactory factory = new SimpleAppenderFactory();
        appender.setAppenderFactory(factory);
        appender.start();

        String event = "userA:payload|123456789";
        appender.doAppend(event);

        // Verify that a component was created
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        Collection<Appender<String>> components = tracker.allComponents();
        assertEquals(1, components.size());

        // The created appender should have received the event
        SimpleAppender created = factory.createdAppenders.get(0);
        assertEquals(1, created.getReceived().size());
        assertEquals(event, created.getReceived().get(0));
    }

    @Test
    public void testAppendMarksEndOfLifeAndRemovesComponent() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("key");
        disc.start();
        appender.setDiscriminator(disc);
        SimpleAppenderFactory factory = new SimpleAppenderFactory();
        appender.setAppenderFactory(factory);
        appender.start();

        // First event creates the component
        String first = "userB:data|1000";
        appender.doAppend(first);

        // Verify component exists
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertEquals(1, tracker.allComponents().size());

        // Second event contains the END marker – should trigger endOfLife
        String endEvent = "userB:END|2000";
        appender.doAppend(endEvent);

        // After endOfLife the component list should be empty
        assertEquals(0, tracker.allComponents().size());

        // The underlying appender must have been stopped
        SimpleAppender created = factory.createdAppenders.get(0);
        assertTrue(created.isStopped());

        // Both events should have been delivered before the appender was stopped
        assertEquals(2, created.getReceived().size());
        assertThat(created.getReceived(), org.hamcrest.Matchers.contains(first, endEvent));
    }

    /* --------------------------------------------------------------------- */
    /*  stop() behaviour                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStopStopsAllManagedAppenders() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("key");
        disc.start();
        appender.setDiscriminator(disc);
        SimpleAppenderFactory factory = new SimpleAppenderFactory();
        appender.setAppenderFactory(factory);
        appender.start();

        // create two distinct components
        appender.doAppend("c1:msg|1000");
        appender.doAppend("c2:msg|1000");

        // Ensure we have two components
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertEquals(2, tracker.allComponents().size());

        // Stop the sifting appender
        appender.stop();

        // All underlying appenders must be stopped
        for (SimpleAppender a : factory.createdAppenders) {
            assertTrue("Appender " + a.name + " should be stopped", a.isStopped());
        }
    }
}
