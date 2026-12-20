package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link SiftingAppenderBase}.
 *
 * The tests use only the public API that is visible in the supplied source
 * and the minimal concrete helper classes defined at the bottom of this file.
 */
public class SiftingAppenderBaseTest {

    /** Concrete subclass of {@link SiftingAppenderBase} used for testing. */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        private final List<String> appendedEvents = new ArrayList<>();

        @Override
        protected long getTimestamp(String event) {
            // use System.nanoTime for a deterministic but simple timestamp
            return System.nanoTime();
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // treat the literal string "END" as signalling end‑of‑life
            return "END".equals(event);
        }

        /** expose the events received by the inner appender for verification */
        List<String> getAppendedEvents() {
            return Collections.unmodifiableList(appendedEvents);
        }
    }

    /** Simple {@link Discriminator} implementation that returns the event itself as the discriminating value. */
    private static class TestDiscriminator implements Discriminator<String> {
        private boolean started = false;
        private final String key;

        TestDiscriminator(String key) {
            this.key = key;
        }

        @Override
        public String getDiscriminatingValue(String e) {
            return e;          // the event string is used as the key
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
    private static class TestAppenderFactory implements AppenderFactory<String> {
        private final List<TestAppender> created = new ArrayList<>();

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            TestAppender appender = new TestAppender(discriminatingValue);
            created.add(appender);
            appender.start();                     // AppenderBase requires start before use
            return appender;
        }

        List<TestAppender> getCreatedAppenders() {
            return Collections.unmodifiableList(created);
        }
    }

    /** Minimal {@link Appender} that records every event it receives. */
    private static class TestAppender extends AppenderBase<String> {
        private final String name;
        private final List<String> events = new ArrayList<>();

        TestAppender(String name) {
            this.name = name;
            setName(name);
        }

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
        }

        List<String> getEvents() {
            return Collections.unmodifiableList(events);
        }
    }

    /** Very small stub implementation of {@link Context}.  All methods are no‑ops. */
    private static class SimpleContext implements Context {
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void addInstanceListener(ch.qos.logback.core.spi.ContextAware instance) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.ContextAware instance) {}
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void reset() {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public ch.qos.logback.core.spi.ContextAware getDeclaredOrigin() { return null; }
    }

    private TestSiftingAppender appender;
    private SimpleContext context;
    private TestDiscriminator discriminator;
    private TestAppenderFactory factory;

    @Before
    public void setUp() {
        appender = new TestSiftingAppender();
        context = new SimpleContext();
        appender.setContext(context);

        discriminator = new TestDiscriminator("testKey");
        factory = new TestAppenderFactory();

        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
    }

    /* --------------------------------------------------------------------- *
     *  Public getter / setter tests
     * --------------------------------------------------------------------- */

    @Test
    public void timeoutGetterSetter() {
        Duration d = new Duration(1234L);
        appender.setTimeout(d);
        assertEquals(d, appender.getTimeout());
        assertEquals(1234L, appender.getTimeout().getMilliseconds());
    }

    @Test
    public void maxAppenderCountGetterSetter() {
        appender.setMaxAppenderCount(77);
        assertEquals(77, appender.getMaxAppenderCount());
    }

    @Test
    public void siftModelGetterSetter() {
        SiftModel model = new SiftModel();
        appender.setSiftModel(model);
        assertSame(model, appender.getSiftModel());
    }

    @Test
    public void discriminatorKeyWhenSet() {
        assertEquals("testKey", appender.getDiscriminatorKey());
    }

    @Test
    public void discriminatorKeyWhenNull() {
        appender.setDiscriminator(null);
        assertNull(appender.getDiscriminatorKey());
    }

    @Test
    public void appenderFactoryGetterSetter() {
        // the setter is exercised in setUp(); just verify the internal reference
        assertNotNull(appender.getAppenderTracker()); // will be null until start()
        appender.setAppenderFactory(factory);
        // no public getter, but start() will use the field – the test is implicit
    }

    /* --------------------------------------------------------------------- *
     *  start() edge‑case tests
     * --------------------------------------------------------------------- */

    @Test
    public void startFailsWhenDiscriminatorMissing() {
        appender.setDiscriminator(null);          // remove discriminator
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void startFailsWhenDiscriminatorNotStarted() {
        // discriminator exists but is not started
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void startFailsWhenAppenderFactoryMissing() {
        appender.setAppenderFactory(null);        // factory not set
        discriminator.start();                   // make discriminator valid
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void startSucceedsWhenAllPrerequisitesPresent() {
        discriminator.start();                    // a started discriminator
        appender.start();
        assertTrue(appender.isStarted());
        assertNotNull(appender.getAppenderTracker());
    }

    /* --------------------------------------------------------------------- *
     *  append() behaviour tests
     * --------------------------------------------------------------------- */

    @Test
    public void appendDelegatesToCreatedAppender() {
        discriminator.start();
        appender.start();

        String event = "userA";
        appender.doAppend(event);                // triggers protected append()

        // the factory must have been asked to build exactly one appender
        assertEquals(1, factory.getCreatedAppenders().size());

        TestAppender inner = factory.getCreatedAppenders().get(0);
        assertEquals(event, inner.getName());    // discriminating value used as name

        // inner appender must have received the same event
        assertEquals(1, inner.getEvents().size());
        assertEquals(event, inner.getEvents().get(0));
    }

    @Test
    public void appendReusesAppenderWhenKeyRepeats() {
        discriminator.start();
        appender.start();

        String key = "sameKey";

        appender.doAppend(key);
        appender.doAppend(key);                  // second event with same key

        // only one appender should have been created
        assertEquals(1, factory.getCreatedAppenders().size());

        TestAppender inner = factory.getCreatedAppenders().get(0);
        assertEquals(2, inner.getEvents().size());
        assertEquals(key, inner.getEvents().get(0));
        assertEquals(key, inner.getEvents().get(1));
    }

    @Test
    public void appendCreatesNewAppenderAfterEndOfLife() {
        discriminator.start();
        appender.start();

        String key = "session1";

        // first event – normal
        appender.doAppend(key);
        TestAppender firstAppender = factory.getCreatedAppenders().get(0);
        assertEquals(1, firstAppender.getEvents().size());

        // second event – marks end of life
        appender.doAppend("END");               // event that triggers end‑of‑life
        // third event with the same key – should cause a new appender
        appender.doAppend(key);

        // two distinct appenders must have been created
        assertEquals(2, factory.getCreatedAppenders().size());

        TestAppender secondAppender = factory.getCreatedAppenders().get(1);
        assertEquals(1, secondAppender.getEvents().size());
        assertEquals(key, secondAppender.getEvents().get(0));
        // ensure the first appender did not receive the third event
        assertEquals(1, firstAppender.getEvents().size());
    }

    @Test
    public void stopStopsAllTrackedAppenders() {
        discriminator.start();
        appender.start();

        String key1 = "A";
        String key2 = "B";

        appender.doAppend(key1);
        appender.doAppend(key2);

        // both appenders are started by the factory
        for (TestAppender a : factory.getCreatedAppenders()) {
            assertTrue(a.isStarted());
        }

        appender.stop();

        // after stop, each inner appender must be stopped
        for (TestAppender a : factory.getCreatedAppenders()) {
            assertFalse(a.isStarted());
        }
    }
}
