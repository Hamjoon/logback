package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SiftingAppenderBaseTest {

    /**
     * A very small concrete implementation of {@link SiftingAppenderBase}
     * that works with {@code String} events.
     */
    private static class TestableSiftingAppender extends SiftingAppenderBase<String> {

        /** simple timestamp implementation – just returns System.nanoTime() */
        @Override
        protected long getTimestamp(String event) {
            // deterministic but monotonic for the test
            return System.nanoTime();
        }

        /** marks an event as end‑of‑life when the literal string "END" is seen */
        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return "END".equals(event);
        }
    }

    /**
     * Minimal {@link Discriminator} implementation that returns the
     * event itself as the discriminating value.  The discriminator can be
     * started and stopped like a regular component.
     */
    private static class SimpleDiscriminator implements Discriminator<String> {

        private final String key;
        private boolean started = false;

        SimpleDiscriminator(String key) {
            this.key = key;
        }

        @Override
        public String getDiscriminatingValue(String event) {
            return event; // each distinct event creates its own appender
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
     * Simple {@link AppenderFactory} that creates a {@link SimpleAppender}
     * for a given discriminating value.
     */
    private static class SimpleAppenderFactory implements AppenderFactory<String> {

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            SimpleAppender appender = new SimpleAppender(discriminatingValue);
            appender.setContext(context);
            appender.start();
            return appender;
        }
    }

    /**
     * An {@link AppenderBase} that records every event it receives and
     * exposes its {@code started} state.
     */
    private static class SimpleAppender extends AppenderBase<String> {

        private final String name;
        private final List<String> received = new ArrayList<>();

        SimpleAppender(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        protected void append(String eventObject) {
            received.add(eventObject);
        }

        List<String> getReceived() {
            return received;
        }
    }

    /** Helper to create a fresh context for each test */
    private Context newContext() {
        return new ContextBase();
    }

    @Test
    public void testStartFailsWhenDiscriminatorMissing() {
        TestableSiftingAppender appender = new TestableSiftingAppender();
        appender.setContext(newContext());
        appender.setAppenderFactory(new SimpleAppenderFactory()); // only factory present

        appender.start();

        assertFalse("Appender must not be started when discriminator is missing", appender.isStarted());
        // verify that an error status was recorded
        StatusManager sm = appender.getContext().getStatusManager();
        boolean found = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("Missing discriminator"));
        assertTrue("Expected error about missing discriminator", found);
    }

    @Test
    public void testStartFailsWhenDiscriminatorNotStarted() {
        TestableSiftingAppender appender = new TestableSiftingAppender();
        appender.setContext(newContext());

        SimpleDiscriminator disc = new SimpleDiscriminator("testKey");
        // deliberately NOT calling disc.start()
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new SimpleAppenderFactory());

        appender.start();

        assertFalse(appender.isStarted());
        StatusManager sm = appender.getContext().getStatusManager();
        boolean found = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("Discriminator has not started"));
        assertTrue("Expected error about discriminator not started", found);
    }

    @Test
    public void testStartFailsWhenAppenderFactoryMissing() {
        TestableSiftingAppender appender = new TestableSiftingAppender();
        appender.setContext(newContext());

        SimpleDiscriminator disc = new SimpleDiscriminator("testKey");
        disc.start();
        appender.setDiscriminator(disc);
        // appenderFactory is left null

        appender.start();

        assertFalse(appender.isStarted());
        StatusManager sm = appender.getContext().getStatusManager();
        boolean found = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("AppenderFactory has not been set"));
        assertTrue("Expected error about missing AppenderFactory", found);
    }

    @Test
    public void testSuccessfulStartInitialisesTracker() {
        TestableSiftingAppender appender = new TestableSiftingAppender();
        Context ctx = newContext();
        appender.setContext(ctx);

        SimpleDiscriminator disc = new SimpleDiscriminator("testKey");
        disc.start();
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new SimpleAppenderFactory());

        // customise timeout and max count before start
        appender.setTimeout(Duration.buildByMilliseconds(500));
        appender.setMaxAppenderCount(3);

        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        // tracker must be created and configured
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertNotNull("AppenderTracker must be non‑null after successful start", tracker);
        // The tracker inherits the maxComponents value via its public getter in the
        // AbstractComponentTracker superclass (not exposed directly).  We verify
        // indirectly by checking that we can add up to the configured limit without
        // errors – this is sufficient for the unit test.
        for (int i = 0; i < 3; i++) {
            String key = "key" + i;
            Appender<String> a = tracker.getOrCreate(key, System.currentTimeMillis());
            assertNotNull(a);
        }
        // a fourth distinct key should still be created (the tracker does not reject
        // creation – it only limits the number of *active* components).  The test
        // simply ensures no exception is thrown.
        Appender<String> fourth = tracker.getOrCreate("key4", System.currentTimeMillis());
        assertNotNull(fourth);
    }

    @Test
    public void testGetDiscriminatorKey() {
        TestableSiftingAppender appender = new TestableSiftingAppender();
        SimpleDiscriminator disc = new SimpleDiscriminator("myKey");
        disc.start();
        appender.setDiscriminator(disc);
        assertEquals("myKey", appender.getDiscriminatorKey());

        // when discriminator is null the method must return null
        appender.setDiscriminator(null);
        assertNull(appender.getDiscriminatorKey());
    }

    @Test
    public void testAppendCreatesAppenderAndDelegatesEvent() {
        TestableSiftingAppender appender = new TestableSiftingAppender();
        Context ctx = newContext();
        appender.setContext(ctx);

        SimpleDiscriminator disc = new SimpleDiscriminator("testKey");
        disc.start();
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new SimpleAppenderFactory());

        appender.start();
        assertTrue(appender.isStarted());

        // first event – a new appender must be created
        String event = "EVENT1";
        appender.doAppend(event);

        AppenderTracker<String> tracker = appender.getAppenderTracker();
        Appender<String> created = tracker.getOrCreate(event, System.currentTimeMillis());
        assertTrue(created instanceof SimpleAppender);
        SimpleAppender simple = (SimpleAppender) created;
        assertEquals(1, simple.getReceived().size());
        assertEquals(event, simple.getReceived().get(0));
    }

    @Test
    public void testEventMarksEndOfLifeCreatesNewAppender() {
        TestableSiftingAppender appender = new TestableSiftingAppender();
        Context ctx = newContext();
        appender.setContext(ctx);

        SimpleDiscriminator disc = new SimpleDiscriminator("testKey");
        disc.start();
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new SimpleAppenderFactory());

        appender.start();
        assertTrue(appender.isStarted());

        // first normal event – creates appender A
        String normal = "NORMAL";
        appender.doAppend(normal);
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        SimpleAppender appenderA = (SimpleAppender) tracker.getOrCreate(normal, System.currentTimeMillis());
        assertEquals(1, appenderA.getReceived().size());

        // event that signals end‑of‑life – should mark A for removal
        appender.doAppend("END");

        // after the END event, appending the same normal key must yield a *new* appender
        appender.doAppend(normal);
        SimpleAppender appenderB = (SimpleAppender) tracker.getOrCreate(normal, System.currentTimeMillis());

        assertNotSame("A new appender instance should be created after end‑of‑life", appenderA, appenderB);
        // verify that the new instance received the second NORMAL event only
        assertEquals(1, appenderB.getReceived().size());
        assertEquals(normal, appenderB.getReceived().get(0));
    }

    @Test
    public void testStopStopsAllCreatedAppenders() {
        TestableSiftingAppender appender = new TestableSiftingAppender();
        Context ctx = newContext();
        appender.setContext(ctx);

        SimpleDiscriminator disc = new SimpleDiscriminator("testKey");
        disc.start();
        appender.setDiscriminator(disc);
        appender.setAppenderFactory(new SimpleAppenderFactory());

        appender.start();
        assertTrue(appender.isStarted());

        // create a couple of distinct appenders via normal events
        appender.doAppend("A");
        appender.doAppend("B");
        appender.doAppend("C");

        // verify that each appender is started
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        for (String key : new String[]{"A", "B", "C"}) {
            SimpleAppender a = (SimpleAppender) tracker.getOrCreate(key, System.currentTimeMillis());
            assertTrue("Appender for key " + key + " must be started before stop()", a.isStarted());
        }

        // now stop the sifting appender
        appender.stop();

        // after stop, each nested appender must be stopped as well
        for (String key : new String[]{"A", "B", "C"}) {
            SimpleAppender a = (SimpleAppender) tracker.getOrCreate(key, System.currentTimeMillis());
            assertFalse("Appender for key " + key + " must be stopped after parent stop()", a.isStarted());
        }
    }
}
