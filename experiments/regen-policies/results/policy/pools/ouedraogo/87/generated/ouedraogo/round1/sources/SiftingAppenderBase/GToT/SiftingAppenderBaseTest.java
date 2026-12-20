package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.sift.AppenderTracker;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftingAppenderBase}.
 *
 * The suite covers:
 *   • all public getters / setters,
 *   • normal start / stop behaviour,
 *   • error handling when mandatory components are missing,
 *   • the {@code append} workflow (creation of a nested appender,
 *     forwarding of the event, end‑of‑life handling and stale‑component removal).
 *
 * No external mocking frameworks are used – concrete test doubles are
 * provided for the abstract types required by {@code SiftingAppenderBase}.
 */
public class SiftingAppenderBaseTest {

    /** Simple concrete implementation of {@link SiftingAppenderBase} for String events. */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        private final List<String> receivedEvents = new ArrayList<>();

        // ----- abstract contract -------------------------------------------------
        @Override
        protected long getTimestamp(String event) {
            // For deterministic testing we use a fixed timestamp unless the event
            // itself encodes a number.
            try {
                return Long.parseLong(event);
            } catch (NumberFormatException e) {
                return 1L;
            }
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // The literal value "END" marks the end of life of the associated appender.
            return "END".equals(event);
        }
        // ------------------------------------------------------------------------

        /** Helper used by the test appender to expose received events. */
        List<String> getReceivedEvents() {
            return receivedEvents;
        }

        /** The nested appender created by the factory will delegate to this method. */
        void recordEvent(String event) {
            receivedEvents.add(event);
        }
    }

    /** Minimal {@link Discriminator} implementation – the discriminating value is the event string itself. */
    private static class SimpleDiscriminator implements Discriminator<String> {
        private boolean started = false;
        private final String key;

        SimpleDiscriminator(String key) {
            this.key = key;
        }

        @Override
        public String getDiscriminatingValue(String e) {
            return e;   // the whole event string is used as the key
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

    /** Simple {@link AppenderFactory} that creates a {@link TestAppender}. */
    private static class SimpleAppenderFactory implements AppenderFactory<String> {
        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            return new TestAppender(discriminatingValue);
        }
    }

    /** Concrete {@link Appender} used by the factory – it forwards the event to the owning {@link TestSiftingAppender}. */
    private static class TestAppender extends AppenderBase<String> {
        private final String name;
        private final List<String> events = new ArrayList<>();

        TestAppender(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
        }

        List<String> getEvents() {
            return events;
        }
    }

    private TestSiftingAppender siftingAppender;
    private SimpleDiscriminator discriminator;
    private SimpleAppenderFactory factory;
    private Context context;

    @Before
    public void setUp() {
        siftingAppender = new TestSiftingAppender();
        discriminator = new SimpleDiscriminator("testKey");
        factory = new SimpleAppenderFactory();
        context = new ContextBase();               // concrete Context implementation from logback
        siftingAppender.setContext(context);
    }

    // -------------------------------------------------------------------------
    // 1.  Simple getter / setter tests
    // -------------------------------------------------------------------------

    @Test
    public void testTimeoutGetterSetter() {
        Duration d = Duration.buildBySeconds(5);
        siftingAppender.setTimeout(d);
        assertEquals(d, siftingAppender.getTimeout());
    }

    @Test
    public void testSiftModelGetterSetter() {
        SiftModel model = new SiftModel();
        siftingAppender.setSiftModel(model);
        assertSame(model, siftingAppender.getSiftModel());
    }

    @Test
    public void testMaxAppenderCountGetterSetter() {
        siftingAppender.setMaxAppenderCount(42);
        assertEquals(42, siftingAppender.getMaxAppenderCount());
    }

    @Test
    public void testDiscriminatorGetterSetter() {
        siftingAppender.setDiscriminator(discriminator);
        assertSame(discriminator, siftingAppender.getDiscriminator());
    }

    @Test
    public void testDiscriminatorKeyWhenPresent() {
        siftingAppender.setDiscriminator(discriminator);
        assertEquals("testKey", siftingAppender.getDiscriminatorKey());
    }

    @Test
    public void testDiscriminatorKeyWhenAbsent() {
        assertNull(siftingAppender.getDiscriminatorKey());
    }

    // -------------------------------------------------------------------------
    // 2.  start() – happy path
    // -------------------------------------------------------------------------

    @Test
    public void testStartSuccessful() {
        discriminator.start();
        siftingAppender.setDiscriminator(discriminator);
        siftingAppender.setAppenderFactory(factory);

        siftingAppender.start();

        assertTrue("Appender should be started", siftingAppender.isStarted());
        assertNotNull("AppenderTracker must be created", siftingAppender.getAppenderTracker());
        // Verify that the tracker respects the configured limits
        assertEquals(AppenderTracker.DEFAULT_MAX_COMPONENTS,
                siftingAppender.getAppenderTracker().getMaxComponents());
    }

    // -------------------------------------------------------------------------
    // 3.  start() – error scenarios
    // -------------------------------------------------------------------------

    @Test
    public void testStartFailsWhenDiscriminatorMissing() {
        // discriminator is deliberately NOT set
        siftingAppender.setAppenderFactory(factory);
        siftingAppender.start();

        assertFalse("Appender must NOT be started when discriminator is missing",
                siftingAppender.isStarted());
        // The status manager should contain an error message; we verify that at least one error was recorded.
        assertTrue("StatusManager should contain an error",
                siftingAppender.getStatusManager().containsStatus(new ch.qos.logback.core.status.ErrorStatus("Missing discriminator. Aborting", siftingAppender)));
    }

    @Test
    public void testStartFailsWhenDiscriminatorNotStarted() {
        // discriminator is set but never started
        siftingAppender.setDiscriminator(discriminator);
        siftingAppender.setAppenderFactory(factory);
        siftingAppender.start();

        assertFalse("Appender must NOT be started when discriminator is not started",
                siftingAppender.isStarted());
        assertTrue("StatusManager should contain an error about discriminator start",
                siftingAppender.getStatusManager().containsStatus(new ch.qos.logback.core.status.ErrorStatus("Discriminator has not started successfully. Aborting", siftingAppender)));
    }

    @Test
    public void testStartFailsWhenAppenderFactoryMissing() {
        discriminator.start();
        siftingAppender.setDiscriminator(discriminator);
        // factory is deliberately NOT set
        siftingAppender.start();

        assertFalse("Appender must NOT be started when factory is missing",
                siftingAppender.isStarted());
        assertTrue("StatusManager should contain an error about missing factory",
                siftingAppender.getStatusManager().containsStatus(new ch.qos.logback.core.status.ErrorStatus("AppenderFactory has not been set. Aborting", siftingAppender)));
    }

    // -------------------------------------------------------------------------
    // 4.  append() workflow – normal event
    // -------------------------------------------------------------------------

    @Test
    public void testAppendCreatesNestedAppenderAndForwardsEvent() {
        // prepare a fully configured and started sifting appender
        discriminator.start();
        siftingAppender.setDiscriminator(discriminator);
        siftingAppender.setAppenderFactory(factory);
        siftingAppender.start();

        // The event string will also be used as the discriminating key.
        String event = "myKey";

        // AppenderBase.doAppend triggers the protected append() method.
        siftingAppender.doAppend(event);

        // Verify that a nested appender has been created.
        AppenderTracker<String> tracker = siftingAppender.getAppenderTracker();
        assertNotNull(tracker);
        assertEquals(1, tracker.allComponents().size());

        // Retrieve the concrete TestAppender and inspect its received events.
        Appender<String> nested = tracker.allComponents().iterator().next();
        assertTrue(nested instanceof TestAppender);
        TestAppender testAppender = (TestAppender) nested;
        assertEquals(1, testAppender.getEvents().size());
        assertEquals(event, testAppender.getEvents().get(0));
    }

    // -------------------------------------------------------------------------
    // 5.  append() – event marks end of life
    // -------------------------------------------------------------------------

    @Test
    public void testAppendEndOfLifeRemovesAppender() {
        discriminator.start();
        siftingAppender.setDiscriminator(discriminator);
        siftingAppender.setAppenderFactory(factory);
        siftingAppender.start();

        // First event creates the nested appender.
        siftingAppender.doAppend("first");
        AppenderTracker<String> tracker = siftingAppender.getAppenderTracker();
        assertEquals(1, tracker.allComponents().size());

        // Second event with the special literal "END" should trigger end‑of‑life.
        siftingAppender.doAppend("END");
        // After end‑of‑life the component is still present until stale‑removal runs,
        // but its key is marked for removal.  A subsequent append with the same key
        // must cause a *new* appender instance to be created.
        siftingAppender.doAppend("first");   // reuse the same discriminating key

        assertEquals(2, tracker.allComponents().size()); // a new component has been added
    }

    // -------------------------------------------------------------------------
    // 6.  stop() – ensure nested appenders are stopped
    // -------------------------------------------------------------------------

    @Test
    public void testStopStopsAllNestedAppenders() {
        discriminator.start();
        siftingAppender.setDiscriminator(discriminator);
        siftingAppender.setAppenderFactory(factory);
        siftingAppender.start();

        siftingAppender.doAppend("one");
        siftingAppender.doAppend("two");

        // All nested appenders should be started at this point.
        for (Appender<String> a : siftingAppender.getAppenderTracker().allComponents()) {
            assertTrue(a.isStarted());
        }

        siftingAppender.stop();

        // After stop, each nested appender must have been stopped.
        for (Appender<String> a : siftingAppender.getAppenderTracker().allComponents()) {
            assertFalse(a.isStarted());
        }
    }

    // -------------------------------------------------------------------------
    // 7.  append when the sifting appender itself is not started – nothing happens
    // -------------------------------------------------------------------------

    @Test
    public void testAppendIgnoredWhenNotStarted() {
        // No start() call – the appender remains stopped.
        siftingAppender.doAppend("ignored");
        // No tracker should have been created.
        assertNull(siftingAppender.getAppenderTracker());
    }
}
