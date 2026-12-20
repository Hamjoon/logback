package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftingAppenderBase}.
 *
 * The suite contains a concrete test subclass {@code TestSiftingAppender}
 * that supplies minimal implementations for the abstract methods
 * {@code getTimestamp} and {@code eventMarksEndOfLife}.
 *
 * Helper classes {@code SimpleDiscriminator}, {@code SimpleAppenderFactory}
 * and {@code SimpleAppender} are used to avoid any mocking of library
 * interfaces, as required by the task description.
 */
public class SiftingAppenderBaseTest {

    /** A very small concrete implementation of {@link Discriminator}. */
    private static class SimpleDiscriminator implements Discriminator<String> {
        private final String key;
        private boolean started = false;
        private final boolean startSuccessfully;

        SimpleDiscriminator(String key, boolean startSuccessfully) {
            this.key = key;
            this.startSuccessfully = startSuccessfully;
        }

        @Override
        public String getDiscriminatingValue(String event) {
            // For test purposes the discriminating value is the event itself.
            return event;
        }

        @Override
        public String getKey() {
            return key;
        }

        @Override
        public void start() {
            started = startSuccessfully;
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

    /** Simple {@link Appender} that records all events passed to {@code doAppend}. */
    private static class SimpleAppender extends AppenderBase<String> {
        private final List<String> received = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            // Not used – we rely on the default implementation which calls
            // this method, but we also record the event here for safety.
            received.add(eventObject);
        }

        @Override
        public void doAppend(String eventObject) {
            // Directly record the event and then delegate to super to keep
            // lifecycle handling intact.
            received.add(eventObject);
            super.doAppend(eventObject);
        }

        List<String> getReceived() {
            return received;
        }
    }

    /** Factory that creates a new {@link SimpleAppender} for each discriminating value. */
    private static class SimpleAppenderFactory implements AppenderFactory<String> {
        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            SimpleAppender appender = new SimpleAppender();
            appender.setName("appender-" + discriminatingValue);
            appender.start(); // start immediately for the test
            return appender;
        }
    }

    /** Concrete subclass of {@link SiftingAppenderBase} used for testing. */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        private final boolean markEndOfLife;

        TestSiftingAppender(boolean markEndOfLife) {
            this.markEndOfLife = markEndOfLife;
        }

        @Override
        protected long getTimestamp(String event) {
            // Use the event's hash code as a deterministic timestamp.
            return event.hashCode();
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return markEndOfLife;
        }
    }

    /** Helper to create a ready‑to‑use appender instance. */
    private TestSiftingAppender createStartedAppender(boolean markEndOfLife,
                                                      Discriminator<String> discriminator,
                                                      AppenderFactory<String> factory) {
        TestSiftingAppender appender = new TestSiftingAppender(markEndOfLife);
        appender.setContext(null); // Context is not needed for the tests
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
        appender.start();
        return appender;
    }

    /* --------------------------------------------------------------------- */
    /*                         Getter / Setter tests                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void timeoutGetterSetterWorks() {
        TestSiftingAppender appender = new TestSiftingAppender(false);
        Duration d = Duration.buildBySeconds(5);
        appender.setTimeout(d);
        assertEquals(d, appender.getTimeout());
    }

    @Test
    public void siftModelGetterSetterWorks() {
        TestSiftingAppender appender = new TestSiftingAppender(false);
        SiftModel model = new SiftModel();
        appender.setSiftModel(model);
        assertSame(model, appender.getSiftModel());
    }

    @Test
    public void maxAppenderCountGetterSetterWorks() {
        TestSiftingAppender appender = new TestSiftingAppender(false);
        appender.setMaxAppenderCount(42);
        assertEquals(42, appender.getMaxAppenderCount());
    }

    @Test
    public void discriminatorKeyReturnedWhenSet() {
        SimpleDiscriminator disc = new SimpleDiscriminator("myKey", true);
        TestSiftingAppender appender = new TestSiftingAppender(false);
        appender.setDiscriminator(disc);
        assertEquals("myKey", appender.getDiscriminatorKey());
    }

    @Test
    public void discriminatorKeyReturnsNullWhenNoDiscriminator() {
        TestSiftingAppender appender = new TestSiftingAppender(false);
        assertNull(appender.getDiscriminatorKey());
    }

    @Test
    public void getAppenderTrackerIsNullBeforeStart() {
        TestSiftingAppender appender = new TestSiftingAppender(false);
        assertNull(appender.getAppenderTracker());
    }

    @Test
    public void getAppenderTrackerIsNonNullAfterSuccessfulStart() {
        SimpleDiscriminator disc = new SimpleDiscriminator("key", true);
        disc.start();
        SimpleAppenderFactory factory = new SimpleAppenderFactory();

        TestSiftingAppender appender = createStartedAppender(false, disc, factory);
        assertNotNull(appender.getAppenderTracker());
    }

    /* --------------------------------------------------------------------- */
    /*                         Lifecycle / start tests                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void startFailsWhenDiscriminatorIsMissing() {
        SimpleAppenderFactory factory = new SimpleAppenderFactory();
        TestSiftingAppender appender = new TestSiftingAppender(false);
        appender.setAppenderFactory(factory);
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void startFailsWhenDiscriminatorNotStarted() {
        SimpleDiscriminator disc = new SimpleDiscriminator("key", false);
        // disc.start() will leave it not started because startSuccessfully == false
        disc.start();

        SimpleAppenderFactory factory = new SimpleAppenderFactory();
        TestSiftingAppender appender = new TestSiftingAppender(false);
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(factory);
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void startFailsWhenAppenderFactoryIsMissing() {
        SimpleDiscriminator disc = new SimpleDiscriminator("key", true);
        disc.start();

        TestSiftingAppender appender = new TestSiftingAppender(false);
        appender.setDiscriminator(disc);
        // factory not set
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void startSucceedsWhenAllPrerequisitesArePresent() {
        SimpleDiscriminator disc = new SimpleDiscriminator("key", true);
        disc.start();

        SimpleAppenderFactory factory = new SimpleAppenderFactory();

        TestSiftingAppender appender = new TestSiftingAppender(false);
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(factory);
        appender.start();

        assertTrue(appender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*                         append behavior tests                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void appendDoesNothingWhenAppenderNotStarted() {
        TestSiftingAppender appender = new TestSiftingAppender(false);
        // deliberately do NOT start
        appender.append("event1"); // protected, but we are inside same package
        // No exception and still not started
        assertFalse(appender.isStarted());
    }

    @Test
    public void appendRoutesEventToCorrectAppender() {
        SimpleDiscriminator disc = new SimpleDiscriminator("key", true);
        disc.start();

        SimpleAppenderFactory factory = new SimpleAppenderFactory();

        TestSiftingAppender appender = createStartedAppender(false, disc, factory);

        // First event – creates a new underlying appender
        String eventA = "userA";
        appender.append(eventA);

        // Retrieve the underlying appender via the tracker
        Appender<String> underlying = appender.getAppenderTracker()
                .getOrCreate(eventA, eventA.hashCode());

        assertTrue(underlying instanceof SimpleAppender);
        SimpleAppender simple = (SimpleAppender) underlying;
        assertEquals(1, simple.getReceived().size());
        assertEquals(eventA, simple.getReceived().get(0));

        // Second event with same discriminating value – should reuse same appender
        appender.append(eventA);
        assertEquals(2, simple.getReceived().size());
        assertEquals(eventA, simple.getReceived().get(1));
    }

    @Test
    public void appendMarksEndOfLifeWhenEventIndicatesIt() {
        SimpleDiscriminator disc = new SimpleDiscriminator("key", true);
        disc.start();

        SimpleAppenderFactory factory = new SimpleAppenderFactory();

        // Create an appender that treats every event as end‑of‑life
        TestSiftingAppender appender = createStartedAppender(true, disc, factory);

        String event = "session1";
        appender.append(event);

        // After processing, the tracker should have removed the component because
        // endOfLife was called and then removeStaleComponents was invoked.
        // The underlying component list should be empty.
        assertTrue(appender.getAppenderTracker().allComponents().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*                         stop behavior tests                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void stopStopsAllNestedAppenders() {
        SimpleDiscriminator disc = new SimpleDiscriminator("key", true);
        disc.start();

        SimpleAppenderFactory factory = new SimpleAppenderFactory();

        TestSiftingAppender appender = createStartedAppender(false, disc, factory);

        // Create two distinct discriminating values
        appender.append("alpha");
        appender.append("beta");

        // Verify that two components exist
        assertEquals(2, appender.getAppenderTracker().allComponents().size());

        // Stop the sifting appender
        appender.stop();

        // All nested appenders must be stopped
        for (Appender<String> nested : appender.getAppenderTracker().allComponents()) {
            assertFalse(nested.isStarted());
        }
    }

    /* --------------------------------------------------------------------- */
    /*                         Miscellaneous tests                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void setTimeoutAcceptsUnboundedDuration() {
        TestSiftingAppender appender = new TestSiftingAppender(false);
        Duration unbounded = Duration.buildUnbounded();
        appender.setTimeout(unbounded);
        assertEquals(unbounded, appender.getTimeout());
    }

    @Test
    public void maxAppenderCountAffectsTrackerConfiguration() {
        SimpleDiscriminator disc = new SimpleDiscriminator("key", true);
        disc.start();

        SimpleAppenderFactory factory = new SimpleAppenderFactory();

        TestSiftingAppender appender = new TestSiftingAppender(false);
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(factory);
        appender.setMaxAppenderCount(1); // only one component allowed
        appender.start();

        // Create two different discriminating values; the second should evict the first
        appender.append("first");
        appender.append("second");

        // Because max components is 1, only the most recent component remains
        assertEquals(1, appender.getAppenderTracker().allComponents().size());
    }
}
