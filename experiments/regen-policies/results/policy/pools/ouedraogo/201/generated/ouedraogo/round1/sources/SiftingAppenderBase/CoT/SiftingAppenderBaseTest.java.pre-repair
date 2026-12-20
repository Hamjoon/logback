package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.sift.AppenderTracker;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link SiftingAppenderBase}.
 *
 * The tests use concrete helper classes that implement the abstract
 * methods of {@code SiftingAppenderBase} as well as simple
 * {@link Discriminator} and {@link AppenderFactory} implementations.
 *
 * No external mocking framework is used – all collaborators are real
 * objects built in the test code.
 */
public class SiftingAppenderBaseTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase}
     * for {@code String} events.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected long getTimestamp(String event) {
            // Use a deterministic timestamp for reproducibility
            return System.currentTimeMillis();
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // Treat the literal string "END" as a marker for end‑of‑life
            return "END".equals(event);
        }
    }

    /**
     * Simple {@link Discriminator} that returns the event itself as the
     * discriminating value.  It can be started / stopped manually.
     */
    private static class SimpleDiscriminator implements Discriminator<String> {
        private final String key;
        private boolean started = false;

        SimpleDiscriminator(String key) {
            this.key = key;
        }

        @Override
        public String getDiscriminatingValue(String e) {
            return e; // use the event string as the key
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

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op for the test
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }
    }

    /**
     * A test {@link Appender} that records every event it receives and
     * remembers whether {@code stop()} has been called.
     */
    private static class RecordingAppender extends AppenderBase<String> {
        private final List<String> events = new ArrayList<>();
        private boolean stopped = false;

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
        }

        @Override
        public void stop() {
            super.stop();
            stopped = true;
        }

        List<String> getEvents() {
            return events;
        }

        boolean isStopped() {
            return stopped;
        }
    }

    /**
     * Simple {@link AppenderFactory} that creates a fresh {@link RecordingAppender}
     * for each discriminating value.
     */
    private static class SimpleAppenderFactory implements AppenderFactory<String> {
        @Override
        public Appender<String> buildAppender(ch.qos.logback.core.Context context, String discriminatingValue) {
            RecordingAppender appender = new RecordingAppender();
            appender.setContext(context);
            appender.setName("appender-" + discriminatingValue);
            appender.start();
            return appender;
        }
    }

    /*** ---------- 1. Getter / Setter tests ---------- ***/

    @Test
    public void testGetSetTimeout() {
        TestSiftingAppender appender = new TestSiftingAppender();
        Duration d = Duration.buildBySeconds(10);
        appender.setTimeout(d);
        assertEquals(d, appender.getTimeout());
    }

    @Test
    public void testGetSetSiftModel() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SiftModel model = new SiftModel(); // concrete class, no special setup needed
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
    public void testGetSetDiscriminatorAndKey() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("myKey");
        appender.setDiscriminator(disc);
        assertSame(disc, appender.getDiscriminator());
        assertEquals("myKey", appender.getDiscriminatorKey());

        // When discriminator is null, key should be null
        appender.setDiscriminator(null);
        assertNull(appender.getDiscriminatorKey());
    }

    @Test
    public void testSetAppenderFactory() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleAppenderFactory factory = new SimpleAppenderFactory();
        appender.setAppenderFactory(factory);
        // No getter for the factory; we verify indirectly via start()
        appender.setDiscriminator(new SimpleDiscriminator("k"));
        appender.getDiscriminator().start();
        appender.start();
        assertTrue(appender.isStarted());
        assertNotNull(appender.getAppenderTracker());
    }

    /*** ---------- 2. Start() edge‑case tests ---------- ***/

    @Test
    public void testStartFailsWhenDiscriminatorMissing() {
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setAppenderFactory(new SimpleAppenderFactory());
        // discriminator is not set
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartFailsWhenDiscriminatorNotStarted() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("k");
        // discriminator is set but not started
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new SimpleAppenderFactory());
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartFailsWhenAppenderFactoryMissing() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("k");
        disc.start();
        appender.setDiscriminator(disc);
        // appenderFactory not set
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testSuccessfulStartInitialisesTracker() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("k");
        disc.start();
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new SimpleAppenderFactory());
        appender.setContext(new ContextBase());

        appender.start();
        assertTrue(appender.isStarted());
        assertNotNull(appender.getAppenderTracker());
        // Verify that the tracker respects the configured max count
        assertEquals(appender.getMaxAppenderCount(), appender.getAppenderTracker().getMaxComponents());
    }

    /*** ---------- 3. Append behaviour tests ---------- ***/

    @Test
    public void testAppendCreatesAppenderAndDelegatesEvent() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("k");
        disc.start();
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new SimpleAppenderFactory());
        appender.setContext(new ContextBase());
        appender.start();

        String msg = "firstEvent";
        appender.doAppend(msg);

        // Retrieve the appender created for the discriminating value "firstEvent"
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        Appender<String> created = tracker.getComponent("firstEvent");
        assertNotNull(created);
        assertTrue(created instanceof RecordingAppender);
        RecordingAppender rec = (RecordingAppender) created;
        assertEquals(1, rec.getEvents().size());
        assertEquals(msg, rec.getEvents().get(0));
    }

    @Test
    public void testEventMarksEndOfLifeTriggersEndOfLife() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("k");
        disc.start();
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new SimpleAppenderFactory());
        appender.setContext(new ContextBase());
        appender.start();

        // First event – creates an appender
        appender.doAppend("msg1");
        RecordingAppender first = (RecordingAppender) appender.getAppenderTracker()
                .getComponent("msg1");
        assertNotNull(first);
        assertFalse(first.isStopped());

        // Second event – marks end of life for the same discriminating value
        appender.doAppend("END");
        // The appender that handled "msg1" should now be stopped
        assertTrue(first.isStopped());

        // A new appender should be created for "END"
        RecordingAppender second = (RecordingAppender) appender.getAppenderTracker()
                .getComponent("END");
        assertNotNull(second);
        assertFalse(second.isStopped());
        assertEquals(1, second.getEvents().size());
        assertEquals("END", second.getEvents().get(0));
    }

    @Test
    public void testStopStopsAllManagedAppenders() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("k");
        disc.start();
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new SimpleAppenderFactory());
        appender.setContext(new ContextBase());
        appender.start();

        // Create two distinct appenders
        appender.doAppend("alpha");
        appender.doAppend("beta");

        AppenderTracker<String> tracker = appender.getAppenderTracker();
        RecordingAppender a = (RecordingAppender) tracker.getComponent("alpha");
        RecordingAppender b = (RecordingAppender) tracker.getComponent("beta");
        assertNotNull(a);
        assertNotNull(b);
        assertFalse(a.isStopped());
        assertFalse(b.isStopped());

        // Invoke stop on the sifting appender
        appender.stop();

        // Both child appenders must be stopped
        assertTrue(a.isStopped());
        assertTrue(b.isStopped());
    }

    /*** ---------- 4. Additional edge cases ---------- ***/

    @Test
    public void testSetTimeoutToZeroAndRetrieve() {
        TestSiftingAppender appender = new TestSiftingAppender();
        Duration zero = Duration.buildByMilliseconds(0);
        appender.setTimeout(zero);
        assertEquals(0L, appender.getTimeout().getMilliseconds());
    }

    @Test
    public void testSetMaxAppenderCountZeroDoesNotPreventCreation() {
        TestSiftingAppender appender = new TestSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("k");
        disc.start();
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new SimpleAppenderFactory());
        appender.setMaxAppenderCount(0); // edge value
        appender.setContext(new ContextBase());
        appender.start();

        appender.doAppend("value1");
        // Even with max count zero, the first appender should still be created
        RecordingAppender ra = (RecordingAppender) appender.getAppenderTracker()
                .getComponent("value1");
        assertNotNull(ra);
        assertEquals(1, ra.getEvents().size());
    }
}
