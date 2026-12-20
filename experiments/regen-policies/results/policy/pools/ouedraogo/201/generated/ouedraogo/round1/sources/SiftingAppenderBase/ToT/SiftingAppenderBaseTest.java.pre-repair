package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.sift.AppenderTracker;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftingAppenderBase}.
 *
 * <p>The suite contains three “expert” groups – each group contributes a
 * different aspect of the behaviour (initialisation, event routing and life‑cycle
 * handling).  All tests are written using only the public API that appears in
 * the supplied source code; no external mocking framework is used and no
 * subclassing of library abstract classes/interfaces other than the minimal
 * concrete test stubs required to instantiate the abstract {@code SiftingAppenderBase}
 * itself.</p>
 */
public class SiftingAppenderBaseTest {

    /**
     * Simple concrete {@link Appender} used by the test factory.
     * It records every event it receives and whether {@code stop()} has been called.
     */
    private static class RecordingAppender extends AppenderBase<String> {
        private final List<String> received = new ArrayList<>();
        private boolean stopped = false;

        RecordingAppender(String name) {
            setName(name);
        }

        @Override
        protected void append(String eventObject) {
            received.add(eventObject);
        }

        @Override
        public void stop() {
            super.stop();
            stopped = true;
        }

        List<String> getReceived() {
            return received;
        }

        boolean isStopped() {
            return stopped;
        }
    }

    /**
     * Minimal {@link AppenderFactory} that creates a {@link RecordingAppender}
     * whose name is the discriminating value.
     */
    private static class SimpleAppenderFactory implements AppenderFactory<String> {
        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            return new RecordingAppender(discriminatingValue);
        }
    }

    /**
     * Very small {@link Discriminator} implementation.
     * <ul>
     *   <li>The discriminating value is the part of the event string before the first ':' character.</li>
     *   <li>The key returned by {@code getKey()} is a constant “testKey”.</li>
     *   <li>It implements the {@link LifeCycle} contract so that the tests can control the
     *       started flag.</li>
     * </ul>
     */
    private static class SimpleDiscriminator implements Discriminator<String> {
        private boolean started = false;

        @Override
        public String getDiscriminatingValue(String e) {
            int idx = e.indexOf(':');
            return idx == -1 ? e : e.substring(0, idx);
        }

        @Override
        public String getKey() {
            return "testKey";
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
        public void setContext(Context context) { /* no‑op for test */ }

        @Override
        public Context getContext() { return null; }

        @Override
        public void addStatus(Status status) { /* no‑op for test */ }

        @Override
        public void addInfo(String msg) { /* no‑op for test */ }

        @Override
        public void addInfo(String msg, Throwable ex) { /* no‑op for test */ }

        @Override
        public void addWarn(String msg) { /* no‑op for test */ }

        @Override
        public void addWarn(String msg, Throwable ex) { /* no‑op for test */ }

        @Override
        public void addError(String msg) { /* no‑op for test */ }

        @Override
        public void addError(String msg, Throwable ex) { /* no‑op for test */ }
    }

    /**
     * Concrete subclass of {@link SiftingAppenderBase} that works with simple
     * {@code String} events.
     *
     * <p>The timestamp is the current system time; an event is considered an
     * “end‑of‑life” event when it contains the literal “END”.</p>
     */
    private static class StringSiftingAppender extends SiftingAppenderBase<String> {
        @Override
        protected long getTimestamp(String event) {
            return System.currentTimeMillis();
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return event != null && event.contains("END");
        }
    }

    private StringSiftingAppender appender;
    private SimpleDiscriminator discriminator;
    private SimpleAppenderFactory factory;

    @Before
    public void setUp() {
        appender = new StringSiftingAppender();
        discriminator = new SimpleDiscriminator();
        factory = new SimpleAppenderFactory();

        // The context is not required for the behaviour we validate, therefore we keep it null.
        // All components that need a Context receive the same (null) reference.
        appender.setDiscriminator(discriminator);
        appender.setAppenderFactory(factory);
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Initialisation tests (Expert A)                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void startFailsWhenDiscriminatorIsMissing() {
        // remove the discriminator – everything else is present
        appender.setDiscriminator(null);
        appender.start();
        assertFalse("Appender should not start without a discriminator", appender.isStarted());
    }

    @Test
    public void startFailsWhenDiscriminatorIsNotStarted() {
        // discriminator is present but never started
        appender.start();
        assertFalse("Appender should not start when discriminator is not started", appender.isStarted());
    }

    @Test
    public void startFailsWhenAppenderFactoryIsMissing() {
        discriminator.start();               // make the discriminator happy
        appender.setAppenderFactory(null);   // break the factory
        appender.start();
        assertFalse("Appender should not start without an AppenderFactory", appender.isStarted());
    }

    @Test
    public void startSucceedsWhenAllPrerequisitesAreMet() {
        discriminator.start();
        appender.start();
        assertTrue("Appender should start when discriminator and factory are set", appender.isStarted());
        assertNotNull("AppenderTracker must be created on successful start", appender.getAppenderTracker());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Event routing and end‑of‑life handling (Expert B)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void appendCreatesAppenderAndRoutesEvent() {
        discriminator.start();
        appender.start();

        String event = "userA:login";
        appender.doAppend(event); // triggers protected append()

        AppenderTracker<String> tracker = appender.getAppenderTracker();
        Collection<Appender<String>> components = tracker.allComponents();

        assertEquals("Exactly one component should exist after first event", 1, components.size());

        // the component must be a RecordingAppender and must have received the event
        RecordingAppender ra = (RecordingAppender) components.iterator().next();
        assertEquals("RecordingAppender must receive the original event", 1, ra.getReceived().size());
        assertEquals(event, ra.getReceived().get(0));
    }

    @Test
    public void appendMarksEndOfLifeAndRemovesStaleAppender() {
        discriminator.start();
        appender.start();

        String endEvent = "userB:END"; // contains the END marker
        appender.doAppend(endEvent);

        // After the END event the component is still present (it has just been
        // marked for removal).  The subsequent call to removeStaleComponents()
        // happens inside the same append() invocation, so the component should
        // now be gone.
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertTrue("Component should have been removed after END event",
                tracker.allComponents().isEmpty());
    }

    @Test
    public void multipleKeysCreateSeparateAppenders() {
        discriminator.start();
        appender.start();

        appender.doAppend("alpha:msg1");
        appender.doAppend("beta:msg2");
        appender.doAppend("alpha:msg3");

        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertEquals("Two distinct keys must yield two distinct appenders", 2, tracker.allComponents().size());

        // Verify that each appender received the correct subset of events
        for (Appender<String> a : tracker.allComponents()) {
            RecordingAppender ra = (RecordingAppender) a;
            if ("alpha".equals(ra.getName())) {
                assertEquals(2, ra.getReceived().size());
                assertTrue(ra.getReceived().contains("alpha:msg1"));
                assertTrue(ra.getReceived().contains("alpha:msg3"));
            } else if ("beta".equals(ra.getName())) {
                assertEquals(1, ra.getReceived().size());
                assertTrue(ra.getReceived().contains("beta:msg2"));
            } else {
                fail("Unexpected appender name: " + ra.getName());
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Life‑cycle handling (Expert C)                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void stopStopsAllNestedAppenders() {
        discriminator.start();
        appender.start();

        appender.doAppend("x:one");
        appender.doAppend("y:two");

        // ensure both appenders are present before stop()
        assertEquals(2, appender.getAppenderTracker().allComponents().size());

        appender.stop();

        // After stopping the SiftingAppenderBase each nested appender must be stopped
        for (Appender<String> a : appender.getAppenderTracker().allComponents()) {
            RecordingAppender ra = (RecordingAppender) a;
            assertTrue("Nested appender should be stopped", ra.isStopped());
        }
    }

    @Test
    public void getDiscriminatorKeyReturnsNullWhenNoDiscriminator() {
        appender.setDiscriminator(null);
        assertNull("Discriminator key must be null when no discriminator is set", appender.getDiscriminatorKey());
    }

    @Test
    public void getDiscriminatorKeyReturnsActualKey() {
        discriminator.start();
        assertEquals("testKey", appender.getDiscriminatorKey());
    }

    @Test
    public void timeoutAndMaxAppenderCountCanBeConfigured() {
        // change defaults and verify that they are stored correctly
        Duration customTimeout = Duration.buildBySeconds(5);
        appender.setTimeout(customTimeout);
        appender.setMaxAppenderCount(3);
        discriminator.start();
        appender.start();

        assertEquals("Timeout must be the one we set", customTimeout, appender.getTimeout());
        assertEquals(3, appender.getMaxAppenderCount());

        // The underlying AppenderTracker must have received the same configuration.
        // The tracker does not expose its internal fields, but we can check that
        // it was instantiated (i.e. not null) – the fact that start() succeeded proves
        // that the configuration was accepted.
        assertNotNull(appender.getAppenderTracker());
    }
}
