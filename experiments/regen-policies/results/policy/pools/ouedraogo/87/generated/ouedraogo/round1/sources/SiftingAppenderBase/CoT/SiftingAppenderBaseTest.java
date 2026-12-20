package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Unit tests for {@link SiftingAppenderBase}.
 * The tests use concrete helper classes that implement the required abstract
 * methods and interfaces from the Logback core library.
 */
public class SiftingAppenderBaseTest {

    /* -------------------------------------------------------------
     * Helper concrete implementations
     * ------------------------------------------------------------- */

    /** Simple {@link Discriminator} that always returns a fixed key/value. */
    static class SimpleDiscriminator implements Discriminator<String> {
        private boolean started = false;
        private final String discriminatingValue;
        private final String key;

        SimpleDiscriminator(String discriminatingValue, String key) {
            this.discriminatingValue = discriminatingValue;
            this.key = key;
        }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
        @Override public String getDiscriminatingValue(String e) { return discriminatingValue; }
        @Override public String getKey() { return key; }
    }

    /** Simple {@link Appender} that records all events it receives. */
    static class RecordingAppender extends AppenderBase<String> {
        private final List<String> events = new ArrayList<>();

        @Override protected void append(String event) {
            events.add(event);
        }

        List<String> getEvents() {
            return Collections.unmodifiableList(events);
        }
    }

    /** {@link AppenderFactory} that creates a new {@link RecordingAppender}
     *  for each discriminating value and counts how many times it has been
     *  invoked. */
    static class CountingAppenderFactory implements AppenderFactory<String> {
        private final AtomicInteger buildCount = new AtomicInteger(0);
        private final Map<String, RecordingAppender> created = new HashMap<>();

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            buildCount.incrementAndGet();
            RecordingAppender appender = new RecordingAppender();
            appender.setContext(context);
            appender.setName("appender-" + discriminatingValue);
            appender.start();
            created.put(discriminatingValue, appender);
            return appender;
        }

        int getBuildCount() {
            return buildCount.get();
        }

        RecordingAppender getAppender(String key) {
            return created.get(key);
        }
    }

    /** Concrete subclass of {@link SiftingAppenderBase} for testing. */
    static class TestSiftingAppender extends SiftingAppenderBase<String> {
        private final Set<String> endOfLifeEvents;

        TestSiftingAppender(Set<String> endOfLifeEvents) {
            this.endOfLifeEvents = endOfLifeEvents != null ? endOfLifeEvents : Collections.emptySet();
        }

        @Override
        protected long getTimestamp(String event) {
            // use the current time; deterministic enough for tests
            return System.currentTimeMillis();
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return endOfLifeEvents.contains(event);
        }
    }

    /* -------------------------------------------------------------
     * 1. Public getter / setter tests
     * ------------------------------------------------------------- */

    @Test
    public void testTimeoutGetterSetter() {
        TestSiftingAppender appender = new TestSiftingAppender(null);
        Duration d = Duration.buildBySeconds(30);
        appender.setTimeout(d);
        assertEquals(d, appender.getTimeout());
    }

    @Test
    public void testSiftModelGetterSetter() {
        TestSiftingAppender appender = new TestSiftingAppender(null);
        SiftModel model = new SiftModel();
        appender.setSiftModel(model);
        assertSame(model, appender.getSiftModel());
    }

    @Test
    public void testMaxAppenderCountGetterSetter() {
        TestSiftingAppender appender = new TestSiftingAppender(null);
        appender.setMaxAppenderCount(42);
        assertEquals(42, appender.getMaxAppenderCount());
    }

    @Test
    public void testDiscriminatorKeyWhenSet() {
        TestSiftingAppender appender = new TestSiftingAppender(null);
        SimpleDiscriminator disc = new SimpleDiscriminator("val", "myKey");
        appender.setDiscriminator(disc);
        assertEquals("myKey", appender.getDiscriminatorKey());
    }

    @Test
    public void testDiscriminatorKeyWhenNull() {
        TestSiftingAppender appender = new TestSiftingAppender(null);
        appender.setDiscriminator(null);
        assertNull(appender.getDiscriminatorKey());
    }

    /* -------------------------------------------------------------
     * 2. start() edge‑case tests
     * ------------------------------------------------------------- */

    @Test
    public void testStartFailsWhenDiscriminatorMissing() {
        TestSiftingAppender appender = new TestSiftingAppender(null);
        // only provide a factory; discriminator is null
        appender.setAppenderFactory(new CountingAppenderFactory());
        appender.start();
        assertFalse("Appender should not be started when discriminator is missing", appender.isStarted());
        assertNull("AppenderTracker must remain null on start failure", getAppenderTrackerField(appender));
    }

    @Test
    public void testStartFailsWhenDiscriminatorNotStarted() {
        TestSiftingAppender appender = new TestSiftingAppender(null);
        SimpleDiscriminator disc = new SimpleDiscriminator("val", "key");
        // deliberately NOT calling disc.start()
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new CountingAppenderFactory());
        appender.start();
        assertFalse(appender.isStarted());
        assertNull(getAppenderTrackerField(appender));
    }

    @Test
    public void testStartFailsWhenAppenderFactoryMissing() {
        TestSiftingAppender appender = new TestSiftingAppender(null);
        SimpleDiscriminator disc = new SimpleDiscriminator("val", "key");
        disc.start();
        appender.setDiscriminator(disc);
        // appenderFactory left null
        appender.start();
        assertFalse(appender.isStarted());
        assertNull(getAppenderTrackerField(appender));
    }

    @Test
    public void testStartSucceedsWhenAllPrerequisitesPresent() {
        TestSiftingAppender appender = new TestSiftingAppender(null);
        SimpleDiscriminator disc = new SimpleDiscriminator("val", "key");
        disc.start();
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new CountingAppenderFactory());
        appender.start();
        assertTrue("Appender should be started when all prerequisites are satisfied", appender.isStarted());
        assertNotNull("AppenderTracker must be created on successful start", getAppenderTrackerField(appender));
    }

    /* -------------------------------------------------------------
     * 3. append() behaviour tests
     * ------------------------------------------------------------- */

    @Test
    public void testAppendDelegatesToInnerAppender() throws Exception {
        CountingAppenderFactory factory = new CountingAppenderFactory();
        SimpleDiscriminator disc = new SimpleDiscriminator("groupA", "key");
        disc.start();

        TestSiftingAppender appender = new TestSiftingAppender(null);
        appender.setContext(new ContextBase());
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(factory);
        appender.start();

        String event = "first-event";
        appender.doAppend(event);

        // Verify that a RecordingAppender was created and received the event
        RecordingAppender inner = factory.getAppender("groupA");
        assertNotNull("Inner appender must have been created", inner);
        assertEquals(1, inner.getEvents().size());
        assertEquals(event, inner.getEvents().get(0));
        assertEquals(1, factory.getBuildCount());
    }

    @Test
    public void testAppendEndOfLifeTriggersRemovalAndRecreation() throws Exception {
        CountingAppenderFactory factory = new CountingAppenderFactory();
        SimpleDiscriminator disc = new SimpleDiscriminator("groupB", "key");
        disc.start();

        // Mark the literal string "END" as an end‑of‑life event
        Set<String> endEvents = new HashSet<>(Arrays.asList("END"));
        TestSiftingAppender appender = new TestSiftingAppender(endEvents);
        appender.setContext(new ContextBase());
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(factory);
        appender.start();

        // First event ends the life of the appender
        appender.doAppend("END");
        assertEquals(1, factory.getBuildCount());

        // Second event with the same discriminating value should cause a new appender
        appender.doAppend("NORMAL");
        assertEquals(2, factory.getBuildCount());

        // Verify that the second inner appender received the second event
        RecordingAppender secondAppender = factory.getAppender("groupB");
        assertNotNull(secondAppender);
        assertEquals(1, secondAppender.getEvents().size());
        assertEquals("NORMAL", secondAppender.getEvents().get(0));
    }

    /* -------------------------------------------------------------
     * 4. stop() tests
     * ------------------------------------------------------------- */

    @Test
    public void testStopStopsAllNestedAppenders() throws Exception {
        CountingAppenderFactory factory = new CountingAppenderFactory();
        SimpleDiscriminator disc = new SimpleDiscriminator("groupC", "key");
        disc.start();

        TestSiftingAppender appender = new TestSiftingAppender(null);
        appender.setContext(new ContextBase());
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(factory);
        appender.start();

        // Create two events so that two inner appenders exist (one per distinct key)
        appender.doAppend("event1"); // key = groupC
        // Simulate a second distinct key by changing discriminating value via a new discriminator
        SimpleDiscriminator disc2 = new SimpleDiscriminator("groupD", "key");
        disc2.start();
        appender.setDiscriminator(disc2);
        appender.doAppend("event2"); // key = groupD

        // Ensure both inner appenders are started
        RecordingAppender a1 = factory.getAppender("groupC");
        RecordingAppender a2 = factory.getAppender("groupD");
        assertTrue(a1.isStarted());
        assertTrue(a2.isStarted());

        // Stop the sifting appender
        appender.stop();

        // Both inner appenders must be stopped
        assertFalse(a1.isStarted());
        assertFalse(a2.isStarted());
    }

    /* -------------------------------------------------------------
     * 5. Utility to access private appenderTracker field
     * ------------------------------------------------------------- */

    private AppenderTracker<String> getAppenderTrackerField(SiftingAppenderBase<String> appender) {
        try {
            java.lang.reflect.Field f = SiftingAppenderBase.class.getDeclaredField("appenderTracker");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            AppenderTracker<String> tracker = (AppenderTracker<String>) f.get(appender);
            return tracker;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* -------------------------------------------------------------
     * Minimal Context implementation required for tests
     * ------------------------------------------------------------- */

    /** Very small {@link Context} implementation sufficient for the tests. */
    static class ContextBase implements Context {
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void reset() {}
    }

    /** Very small {@link StatusManager} implementation – just a container. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public void onReset(StatusManager statusManager) {}
        @Override public void onReset(StatusListener listener) {}
    }
}
