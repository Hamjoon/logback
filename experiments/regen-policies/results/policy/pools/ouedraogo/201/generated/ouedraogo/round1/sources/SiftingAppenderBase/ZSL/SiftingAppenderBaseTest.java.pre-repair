package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.AppenderTracker;
import org.junit.Test;
import org.junit.Before;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit4 test suite for {@link SiftingAppenderBase}.
 *
 * The tests create concrete helper classes that implement the abstract
 * methods and the required collaborators (discriminator, factory,
 * nested appender).  No external mocking frameworks are used – only
 * real objects constructed via the public APIs that appear in the
 * supplied source or dependency signatures.
 */
public class SiftingAppenderBaseTest {

    /** Simple event type used throughout the tests. */
    static class TestEvent {
        private final String discriminatingValue;
        private final long timestamp;
        private final boolean endOfLife;

        TestEvent(String discriminatingValue, long timestamp, boolean endOfLife) {
            this.discriminatingValue = discriminatingValue;
            this.timestamp = timestamp;
            this.endOfLife = endOfLife;
        }

        String getDiscriminatingValue() {
            return discriminatingValue;
        }

        long getTimestamp() {
            return timestamp;
        }

        boolean isEndOfLife() {
            return endOfLife;
        }
    }

    /** Minimal {@link Discriminator} implementation used for testing. */
    static class SimpleDiscriminator implements Discriminator<TestEvent> {
        private boolean started = false;
        private final String key;

        SimpleDiscriminator(String key) {
            this.key = key;
        }

        @Override
        public String getDiscriminatingValue(TestEvent e) {
            return e.getDiscriminatingValue();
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
        public void setContext(Context context) {
            // no‑op for this test
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
            // no‑op for this test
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

    /** Simple {@link Appender} that records received events. */
    static class RecordingAppender extends AppenderBase<TestEvent> {
        private final List<TestEvent> received = new ArrayList<>();

        @Override
        protected void append(TestEvent event) {
            received.add(event);
        }

        List<TestEvent> getReceived() {
            return received;
        }
    }

    /** Simple {@link AppenderFactory} that creates {@link RecordingAppender}s
     *  and remembers how many times it was invoked. */
    static class SimpleAppenderFactory implements AppenderFactory<TestEvent> {
        private final List<RecordingAppender> created = new ArrayList<>();

        @Override
        public Appender<TestEvent> buildAppender(Context context, String discriminatingValue) throws JoranException {
            RecordingAppender appender = new RecordingAppender();
            appender.setName("appender-" + discriminatingValue);
            created.add(appender);
            // start the appender so that it can receive events
            appender.start();
            return appender;
        }

        List<RecordingAppender> getCreatedAppenders() {
            return created;
        }
    }

    /** Concrete implementation of {@link SiftingAppenderBase} for the tests. */
    static class ConcreteSiftingAppender extends SiftingAppenderBase<TestEvent> {

        @Override
        protected long getTimestamp(TestEvent event) {
            return event.getTimestamp();
        }

        @Override
        protected boolean eventMarksEndOfLife(TestEvent event) {
            return event.isEndOfLife();
        }
    }

    private ConcreteSiftingAppender appender;
    private SimpleDiscriminator discriminator;
    private SimpleAppenderFactory factory;

    @Before
    public void setUp() {
        appender = new ConcreteSiftingAppender();
        discriminator = new SimpleDiscriminator("testKey");
        factory = new SimpleAppenderFactory();
    }

    @Test
    public void testStartFailsWhenDiscriminatorMissing() {
        // only factory is set – discriminator is null
        appender.setAppenderFactory(factory);
        appender.start();
        assertFalse("Appender should not be started when discriminator is missing", appender.isStarted());
    }

    @Test
    public void testStartFailsWhenDiscriminatorNotStarted() {
        // discriminator is present but not started
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
        appender.start();
        assertFalse("Appender should not be started when discriminator is not started", appender.isStarted());
    }

    @Test
    public void testStartSucceedsWhenAllPrerequisitesPresent() {
        discriminator.start(); // mark discriminator as started
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
        appender.start();
        assertTrue("Appender should be started when all prerequisites are satisfied", appender.isStarted());
        assertNotNull("AppenderTracker should be created after successful start", appender.getAppenderTracker());
    }

    @Test
    public void testGetDiscriminatorKey() {
        assertNull("Discriminator key should be null when discriminator is not set", appender.getDiscriminatorKey());
        appender.setDiscriminator(discriminator);
        assertEquals("testKey", appender.getDiscriminatorKey());
    }

    @Test
    public void testGetAndSetTimeout() {
        Duration original = appender.getTimeout();
        Duration newTimeout = Duration.buildBySeconds(30);
        appender.setTimeout(newTimeout);
        assertEquals(newTimeout, appender.getTimeout());
        assertNotEquals(original, appender.getTimeout());
    }

    @Test
    public void testAppendCreatesAppenderAndAppendsEvent() throws Exception {
        // prepare a fully started sifting appender
        discriminator.start();
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
        appender.start();
        assertTrue(appender.isStarted());

        // create a test event
        TestEvent event = new TestEvent("A", 123456L, false);
        appender.doAppend(event); // invoke the public entry point

        // Verify that a RecordingAppender was created and received the event
        assertEquals(1, factory.getCreatedAppenders().size());
        RecordingAppender created = factory.getCreatedAppenders().get(0);
        assertEquals(1, created.getReceived().size());
        assertSame(event, created.getReceived().get(0));
    }

    @Test
    public void testAppendEndOfLifeCausesNewAppenderOnNextEvent() throws Exception {
        discriminator.start();
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
        appender.start();

        // First event marks end of life
        TestEvent first = new TestEvent("B", 1000L, true);
        appender.doAppend(first);

        // Second event with same discriminating value should trigger a new appender
        TestEvent second = new TestEvent("B", 2000L, false);
        appender.doAppend(second);

        // Two appenders must have been created
        assertEquals(2, factory.getCreatedAppenders().size());

        // Verify that the first appender received only the first event
        RecordingAppender firstAppender = factory.getCreatedAppenders().get(0);
        assertEquals(1, firstAppender.getReceived().size());
        assertSame(first, firstAppender.getReceived().get(0));

        // Verify that the second appender received only the second event
        RecordingAppender secondAppender = factory.getCreatedAppenders().get(1);
        assertEquals(1, secondAppender.getReceived().size());
        assertSame(second, secondAppender.getReceived().get(0));
    }

    @Test
    public void testStopStopsAllNestedAppenders() throws Exception {
        discriminator.start();
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
        appender.start();

        // Append two distinct events to force creation of two appenders
        appender.doAppend(new TestEvent("C1", 10L, false));
        appender.doAppend(new TestEvent("C2", 20L, false));

        // Ensure both appenders are started
        for (RecordingAppender ra : factory.getCreatedAppenders()) {
            assertTrue("Nested appender must be started before stop()", ra.isStarted());
        }

        // Now stop the sifting appender
        appender.stop();

        // All nested appenders should now be stopped
        for (RecordingAppender ra : factory.getCreatedAppenders()) {
            assertFalse("Nested appender must be stopped after parent stop()", ra.isStarted());
        }
    }
}
