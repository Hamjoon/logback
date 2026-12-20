package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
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

    /** -----------------------------------------------------------------------
     *  Helper concrete classes used by the tests
     *  ---------------------------------------------------------------------*/

    /** Simple discriminator that returns the event string itself as the
     *  discriminating value. */
    private static class SimpleStringDiscriminator implements Discriminator<String> {
        private boolean started = false;
        private final String key;

        SimpleStringDiscriminator(String key) {
            this.key = key;
        }

        @Override
        public String getDiscriminatingValue(String e) {
            return e;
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

    /** Simple appender that records the events it receives and whether it has
     *  been stopped. */
    private static class RecordingAppender extends AppenderBase<String> {
        final List<String> received = new ArrayList<>();
        boolean stopped = false;

        @Override
        protected void append(String eventObject) {
            received.add(eventObject);
        }

        @Override
        public void stop() {
            super.stop();
            stopped = true;
        }
    }

    /** Factory that creates a new {@link RecordingAppender} for each key. */
    private static class SimpleAppenderFactory implements AppenderFactory<String> {
        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) {
            RecordingAppender appender = new RecordingAppender();
            appender.setContext(context);
            appender.setName("appender-" + discriminatingValue);
            appender.start();          // start immediately – the tracker expects a started component
            return appender;
        }
    }

    /** Concrete subclass of the abstract SiftingAppenderBase used for testing. */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected long getTimestamp(String event) {
            // use a deterministic timestamp for easier testing
            return 123456789L;
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // any event equal to "END" signals that the current appender should be
            // considered end‑of‑life.
            return "END".equals(event);
        }
    }

    /** -----------------------------------------------------------------------
     *  Test fixtures
     *  ---------------------------------------------------------------------*/

    private TestSiftingAppender appender;
    private SimpleStringDiscriminator discriminator;
    private SimpleAppenderFactory factory;
    private Context context;

    @Before
    public void setUp() {
        context = new ContextBase();               // real Context implementation from logback
        appender = new TestSiftingAppender();
        appender.setContext(context);

        discriminator = new SimpleStringDiscriminator("testKey");
        factory = new SimpleAppenderFactory();
    }

    /** -----------------------------------------------------------------------
     *  1. Verify start() behaviour when required components are missing
     *  ---------------------------------------------------------------------*/

    @Test
    public void startFailsWhenDiscriminatorIsMissing() {
        // discriminator not set → start must not succeed
        appender.setAppenderFactory(factory);
        appender.start();
        assertFalse("Appender should not be started when discriminator is missing", appender.isStarted());
    }

    @Test
    public void startFailsWhenDiscriminatorNotStarted() {
        // discriminator present but not started
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
        appender.start();
        assertFalse("Appender should not be started when discriminator has not been started", appender.isStarted());
    }

    @Test
    public void startFailsWhenAppenderFactoryIsMissing() {
        // discriminator is correctly configured and started, but factory is null
        discriminator.start();
        appender.setDiscriminator(discriminator);
        // deliberately do NOT set the factory
        appender.start();
        assertFalse("Appender should not be started when factory is missing", appender.isStarted());
    }

    /** -----------------------------------------------------------------------
     *  2. Successful start with all required components
     *  ---------------------------------------------------------------------*/

    @Test
    public void successfulStartInitialisesTracker() {
        discriminator.start();
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
        appender.start();

        assertTrue("Appender should be started when all prerequisites are met", appender.isStarted());
        assertNotNull("AppenderTracker must be created after a successful start", appender.getAppenderTracker());

        // Verify that the tracker inherits the configured limits
        assertEquals("Default max appender count must be honoured",
                AppenderTracker.DEFAULT_MAX_COMPONENTS, appender.getMaxAppenderCount());
    }

    /** -----------------------------------------------------------------------
     *  3. Basic append flow – creation of a new appender and event delivery
     *  ---------------------------------------------------------------------*/

    @Test
    public void appendCreatesAppenderAndDeliversEvent() {
        // Prepare a fully started sifting appender
        discriminator.start();
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
        appender.start();

        // First event with discriminating value "A"
        appender.doAppend("A");

        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertNotNull(tracker);

        // The tracker should now contain exactly one component (the appender for "A")
        List<Appender<String>> components = new ArrayList<>(tracker.allComponents());
        assertEquals(1, components.size());

        RecordingAppender created = (RecordingAppender) components.get(0);
        assertEquals(1, created.received.size());
        assertEquals("A", created.received.get(0));
    }

    /** -----------------------------------------------------------------------
     *  4. End‑of‑life handling – an appender marked as end‑of‑life must be stopped
     *  ---------------------------------------------------------------------*/

    @Test
    public void appendMarksEndOfLifeAndStopsAppender() {
        discriminator.start();
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
        appender.start();

        // First event creates the appender
        appender.doAppend("X");
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        RecordingAppender firstAppender = (RecordingAppender) tracker.getOrCreate("X", 123L);

        // Second event signals end of life
        appender.doAppend("END");       // discriminating value is "END", but eventMarksEndOfLife returns true
        // The appender for key "END" is a *different* instance; however, the previous appender
        // (for key "X") must have been stopped because it was marked end‑of‑life.
        assertTrue("Appender that received an END event should be stopped", firstAppender.stopped);
    }

    /** -----------------------------------------------------------------------
     *  5. getDiscriminatorKey() returns the key when discriminator is set,
     *     otherwise null
     *  ---------------------------------------------------------------------*/

    @Test
    public void getDiscriminatorKeyWorks() {
        assertNull("When no discriminator is set, key should be null", appender.getDiscriminatorKey());

        discriminator.start();
        appender.setDiscriminator(discriminator);
        assertEquals("testKey", appender.getDiscriminatorKey());
    }

    /** -----------------------------------------------------------------------
     *  6. Timeout and maxAppenderCount getters / setters
     *  ---------------------------------------------------------------------*/

    @Test
    public void timeoutAndMaxAppenderCountConfiguration() {
        Duration fiveSeconds = Duration.buildBySeconds(5);
        appender.setTimeout(fiveSeconds);
        assertEquals(5000L, appender.getTimeout().getMilliseconds());

        appender.setMaxAppenderCount(42);
        assertEquals(42, appender.getMaxAppenderCount());
    }

    /** -----------------------------------------------------------------------
     *  7. stop() should stop all managed appenders
     *  ---------------------------------------------------------------------*/

    @Test
    public void stopStopsAllManagedAppenders() {
        discriminator.start();
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
        appender.start();

        // create two distinct keys
        appender.doAppend("K1");
        appender.doAppend("K2");

        AppenderTracker<String> tracker = appender.getAppenderTracker();
        List<Appender<String>> components = new ArrayList<>(tracker.allComponents());
        assertEquals(2, components.size());

        // Ensure none of them are stopped yet
        for (Appender<String> a : components) {
            RecordingAppender ra = (RecordingAppender) a;
            assertFalse(ra.stopped);
        }

        // Invoke stop on the sifting appender
        appender.stop();

        // All managed appenders must now be stopped
        for (Appender<String> a : components) {
            RecordingAppender ra = (RecordingAppender) a;
            assertTrue("Managed appender should be stopped after parent stop()", ra.stopped);
        }
    }
}
