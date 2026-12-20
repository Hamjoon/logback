package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Before;
import org.junit.Test;

import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class SiftingAppenderBaseTest {

    /** -----------------------------------------------------------------------
     *  Minimal implementations of the Logback interfaces required for the tests.
     *  -----------------------------------------------------------------------
     */

    /** Minimal Context implementation – all methods are no‑ops. */
    static class MinimalContext implements Context {
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void reset() {}
    }

    /** Simple event that carries a timestamp, a message and a flag indicating end‑of‑life. */
    static class MyEvent {
        final long timestamp;
        final String message;
        final boolean endOfLife;

        MyEvent(long timestamp, String message, boolean endOfLife) {
            this.timestamp = timestamp;
            this.message = message;
            this.endOfLife = endOfLife;
        }
    }

    /** Concrete Discriminator implementation used in the tests. */
    static class TestDiscriminator implements Discriminator<MyEvent>, LifeCycle {
        private boolean started = false;
        private final String key;

        TestDiscriminator(String key) {
            this.key = key;
        }

        @Override public String getDiscriminatingValue(MyEvent e) {
            // Use the message as the discriminating value
            return e.message;
        }

        @Override public String getKey() {
            return key;
        }

        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }
    }

    /** Concrete Appender implementation that records appended events and stop invocations. */
    static class TestAppender extends AppenderBase<MyEvent> {
        boolean stopped = false;
        MyEvent lastAppended = null;

        @Override protected void append(MyEvent event) {
            lastAppended = event;
        }

        @Override public void stop() {
            super.stop();
            stopped = true;
        }
    }

    /** AppenderFactory that creates a new TestAppender for each key. */
    static class TestAppenderFactory implements AppenderFactory<MyEvent> {
        int buildCount = 0;

        @Override
        public Appender<MyEvent> buildAppender(Context context, String discriminatingValue) throws JoranException {
            buildCount++;
            TestAppender app = new TestAppender();
            app.setName("appender-" + discriminatingValue);
            app.start();   // AppenderBase.start() marks it as started
            return app;
        }
    }

    /** Concrete subclass of SiftingAppenderBase used for testing. */
    static class TestSiftingAppender extends SiftingAppenderBase<MyEvent> {

        @Override
        protected long getTimestamp(MyEvent event) {
            return event.timestamp;
        }

        @Override
        protected boolean eventMarksEndOfLife(MyEvent event) {
            return event.endOfLife;
        }
    }

    private TestSiftingAppender appender;
    private MinimalContext context;
    private TestDiscriminator discriminator;
    private TestAppenderFactory factory;

    @Before
    public void setUp() {
        context = new MinimalContext();
        appender = new TestSiftingAppender();
        appender.setContext(context);

        discriminator = new TestDiscriminator("testKey");
        discriminator.start();   // make it started

        factory = new TestAppenderFactory();
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
    }

    /** --------------------------- simple getter / setter tests --------------------------- */

    @Test
    public void timeoutGetterSetter() {
        Duration d = new Duration(1234L);
        appender.setTimeout(d);
        assertSame(d, appender.getTimeout());
    }

    @Test
    public void siftModelGetterSetter() {
        SiftModel model = new SiftModel();
        appender.setSiftModel(model);
        assertSame(model, appender.getSiftModel());
    }

    @Test
    public void maxAppenderCountGetterSetter() {
        appender.setMaxAppenderCount(42);
        assertEquals(42, appender.getMaxAppenderCount());
    }

    /** --------------------------- start() validation tests --------------------------- */

    @Test
    public void startFailsWhenDiscriminatorMissing() {
        TestSiftingAppender a = new TestSiftingAppender();
        a.setContext(context);
        a.setAppenderFactory(factory); // factory present, discriminator missing
        a.start();
        assertFalse("Appender should not start without discriminator", a.isStarted());
    }

    @Test
    public void startFailsWhenDiscriminatorNotStarted() {
        TestDiscriminator notStarted = new TestDiscriminator("k");
        // deliberately NOT calling notStarted.start()
        appender.setDiscriminator(notStarted);
        appender.start();
        assertFalse("Appender should not start when discriminator is not started", appender.isStarted());
    }

    @Test
    public void startFailsWhenFactoryMissing() {
        TestSiftingAppender a = new TestSiftingAppender();
        a.setContext(context);
        a.setDiscriminator(discriminator);
        // factory is NOT set
        a.start();
        assertFalse("Appender should not start without factory", a.isStarted());
    }

    @Test
    public void successfulStartInitialisesAppenderTracker() {
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());
        assertNotNull("AppenderTracker must be created", appender.getAppenderTracker());
    }

    /** --------------------------- append() behavior tests --------------------------- */

    @Test
    public void appendDoesNothingWhenNotStarted() {
        // appender not started
        MyEvent ev = new MyEvent(1000L, "msg", false);
        appender.append(ev);
        // factory must not have been invoked
        assertEquals("Factory must not be called when appender is not started", 0, factory.buildCount);
    }

    @Test
    public void appendCreatesAppenderAndForwardsEvent() {
        appender.start();

        MyEvent ev = new MyEvent(1000L, "groupA", false);
        appender.append(ev);

        // factory should have been called once
        assertEquals(1, factory.buildCount);

        // retrieve the created appender via the tracker
        Collection<Appender<MyEvent>> components = appender.getAppenderTracker().allComponents();
        assertEquals(1, components.size());

        TestAppender created = (TestAppender) components.iterator().next();
        assertSame(ev, created.lastAppended);
        assertFalse("Appender should not be stopped yet", created.stopped);
    }

    @Test
    public void appendMarksEndOfLifeRemovesAppender() {
        appender.start();

        // first event – creates the appender
        MyEvent ev1 = new MyEvent(1000L, "groupB", false);
        appender.append(ev1);
        assertEquals(1, appender.getAppenderTracker().allComponents().size());

        // second event – marks end of life for the same discriminating value
        MyEvent ev2 = new MyEvent(2000L, "groupB", true);
        appender.append(ev2);

        // after end‑of‑life the tracker must be empty
        assertEquals("Appender should have been removed after end‑of‑life", 0,
                appender.getAppenderTracker().allComponents().size());
    }

    @Test
    public void stopStopsAllNestedAppenders() {
        appender.start();

        MyEvent ev = new MyEvent(1000L, "groupC", false);
        appender.append(ev);

        // ensure the nested appender is present and not stopped
        TestAppender nested = (TestAppender) appender.getAppenderTracker().allComponents().iterator().next();
        assertFalse(nested.stopped);

        // stop the sifting appender
        appender.stop();

        // nested appender must now be stopped
        assertTrue("Nested appender should be stopped after parent stop", nested.stopped);
    }

    /** --------------------------- auxiliary getters --------------------------- */

    @Test
    public void getDiscriminatorKeyReturnsKey() {
        assertEquals("testKey", appender.getDiscriminatorKey());
        appender.setDiscriminator(null);
        assertNull(appender.getDiscriminatorKey());
    }

    @Test
    public void getAppenderTrackerReturnsTrackerAfterStart() {
        assertNull(appender.getAppenderTracker());
        appender.start();
        assertNotNull(appender.getAppenderTracker());
    }
}
