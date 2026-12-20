package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.AppenderTracker;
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
 * <ul>
 *   <li>simple getters / setters</li>
 *   <li>correct handling of the {@code start()} life‑cycle method under
 *       normal and error conditions</li>
 *   <li>the {@code stop()} implementation</li>
 *   <li>the {@code append(...)} workflow (creation of a child appender,
 *       delegation of the event and optional end‑of‑life handling)</li>
 *   <li>edge cases such as missing discriminator, missing factory,
 *       discriminator not started and negative max‑appender count.</li>
 * </ul>
 *
 * No external mocking framework is used – all collaborators are real,
 * lightweight test doubles built inside this file.
 */
public class SiftingAppenderBaseTest {

    // -------------------------------------------------------------------------
    // Test doubles
    // -------------------------------------------------------------------------

    /**
     * Minimal {@link Discriminator} implementation used by the tests.
     */
    static class DummyDiscriminator implements Discriminator<String> {
        private boolean started = false;
        private final String key;
        private final String discriminatingValue;

        DummyDiscriminator(String key, String discriminatingValue) {
            this.key = key;
            this.discriminatingValue = discriminatingValue;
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
        public String getDiscriminatingValue(String e) {
            // ignore the event content – always return the configured value
            return discriminatingValue;
        }

        @Override
        public String getKey() {
            return key;
        }
    }

    /**
     * Minimal {@link AppenderFactory} that creates {@link DummyAppender}
     * instances.
     */
    static class DummyAppenderFactory implements AppenderFactory<String> {
        @Override
        public Appender<String> buildAppender(ch.qos.logback.core.Context context,
                                               String discriminatingValue) throws JoranException {
            DummyAppender appender = new DummyAppender(discriminatingValue);
            // the context is not needed for the dummy implementation
            return appender;
        }
    }

    /**
     * Simple {@link AppenderBase} that records the events it receives and
     * whether {@code stop()} has been invoked.
     */
    static class DummyAppender extends AppenderBase<String> {
        private final String name;
        private boolean stopped = false;
        private final List<String> received = new ArrayList<>();

        DummyAppender(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void start() {
            super.start(); // marks the appender as started
        }

        @Override
        public void stop() {
            stopped = true;
            super.stop();
        }

        @Override
        protected void append(String event) {
            received.add(event);
        }

        boolean isStopped() {
            return stopped;
        }

        List<String> getReceived() {
            return received;
        }
    }

    /**
     * Concrete implementation of the abstract {@link SiftingAppenderBase}
     * used for testing.  The timestamp is the current time and the
     * {@code eventMarksEndOfLife} behaviour can be toggled.
     */
    static class ConcreteSiftingAppender extends SiftingAppenderBase<String> {
        private boolean markEndOfLife = false;

        void setMarkEndOfLife(boolean flag) {
            this.markEndOfLife = flag;
        }

        @Override
        protected long getTimestamp(String event) {
            // For deterministic tests we simply return a fixed value
            return 1L;
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return markEndOfLife;
        }
    }

    // -------------------------------------------------------------------------
    // Test fixture
    // -------------------------------------------------------------------------

    private ConcreteSiftingAppender appender;
    private DummyDiscriminator discriminator;
    private DummyAppenderFactory factory;

    @Before
    public void setUp() {
        appender = new ConcreteSiftingAppender();
        // The SiftingAppenderBase extends ContextAwareBase; we deliberately
        // pass a null context – AppenderTracker accepts a null reference.
        appender.setContext(null);

        discriminator = new DummyDiscriminator("testKey", "default");
        factory = new DummyAppenderFactory();
    }

    // -------------------------------------------------------------------------
    // Getter / Setter tests
    // -------------------------------------------------------------------------

    @Test
    public void testTimeoutGetterSetter() {
        Duration d = Duration.buildBySeconds(5);
        appender.setTimeout(d);
        assertSame(d, appender.getTimeout());
    }

    @Test
    public void testSiftModelGetterSetter() {
        SiftModel model = new SiftModel();
        appender.setSiftModel(model);
        assertSame(model, appender.getSiftModel());
    }

    @Test
    public void testMaxAppenderCountGetterSetter() {
        appender.setMaxAppenderCount(42);
        assertEquals(42, appender.getMaxAppenderCount());
    }

    @Test
    public void testAppenderFactorySetter() {
        appender.setAppenderFactory(factory);
        // the factory itself is not exposed, we only verify that start()
        // succeeds when the factory is present.
        appender.setDiscriminator(discriminator);
        discriminator.start();
        appender.start();
        assertTrue(appender.isStarted());
        assertNotNull(appender.getAppenderTracker());
    }

    @Test
    public void testDiscriminatorGetterSetter() {
        appender.setDiscriminator(discriminator);
        assertSame(discriminator, appender.getDiscriminator());
    }

    @Test
    public void testGetDiscriminatorKey() {
        // when discriminator is present
        appender.setDiscriminator(discriminator);
        assertEquals("testKey", appender.getDiscriminatorKey());

        // when discriminator is null
        appender.setDiscriminator(null);
        assertNull(appender.getDiscriminatorKey());
    }

    // -------------------------------------------------------------------------
    // Life‑cycle tests (start / stop)
    // -------------------------------------------------------------------------

    @Test
    public void testStartFailsWhenDiscriminatorMissing() {
        // only the factory is supplied – discriminator is null
        appender.setAppenderFactory(factory);
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartFailsWhenDiscriminatorNotStarted() {
        appender.setDiscriminator(discriminator); // not started
        appender.setAppenderFactory(factory);
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartFailsWhenAppenderFactoryMissing() {
        appender.setDiscriminator(discriminator);
        discriminator.start();
        appender.start(); // no factory set
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartSucceedsWhenAllPrerequisitesPresent() {
        appender.setDiscriminator(discriminator);
        discriminator.start();
        appender.setAppenderFactory(factory);
        appender.start();
        assertTrue(appender.isStarted());
        assertNotNull(appender.getAppenderTracker());
    }

    @Test
    public void testStopStopsAllNestedAppenders() {
        // prepare a started sifting appender
        appender.setDiscriminator(discriminator);
        discriminator.start();
        appender.setAppenderFactory(factory);
        appender.start();

        // Append an event – this creates the nested DummyAppender
        String event = "firstEvent";
        appender.append(event);

        // Verify that the nested appender exists and is started
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertNotNull(tracker);
        assertEquals(1, tracker.allComponents().size());

        // Stop the sifting appender
        appender.stop();

        // The nested appender must have received stop()
        Appender<String> nested = tracker.allComponents().iterator().next();
        assertTrue(((DummyAppender) nested).isStopped());
    }

    // -------------------------------------------------------------------------
    // Append workflow tests
    // -------------------------------------------------------------------------

    @Test
    public void testAppendCreatesNestedAppenderAndDelegatesEvent() {
        // fully initialise the sifting appender
        appender.setDiscriminator(discriminator);
        discriminator.start();
        appender.setAppenderFactory(factory);
        appender.start();

        String payload = "log‑message";
        appender.append(payload);

        // The discriminator always returns "default", therefore there should be
        // exactly one nested appender with that name.
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertEquals(1, tracker.allComponents().size());

        DummyAppender nested = (DummyAppender) tracker.allComponents().iterator().next();
        assertEquals(1, nested.getReceived().size());
        assertEquals(payload, nested.getReceived().get(0));
    }

    @Test
    public void testAppendWithEventMarkingEndOfLife() {
        // Initialise as usual
        appender.setDiscriminator(discriminator);
        discriminator.start();
        appender.setAppenderFactory(factory);
        appender.start();

        // First event – normal flow
        appender.append("first");
        // Second event – should trigger end‑of‑life handling
        appender.setMarkEndOfLife(true);
        appender.append("second");

        // After the second append the tracker should still contain the same
        // component (end‑of‑life only marks it for removal on the next cleanup).
        AppenderTracker<String> tracker = appender.getAppenderTracker();
        assertEquals(1, tracker.allComponents().size());

        DummyAppender nested = (DummyAppender) tracker.allComponents().iterator().next();
        // Both events must have been delivered to the nested appender
        assertEquals(2, nested.getReceived().size());
        assertEquals("first", nested.getReceived().get(0));
        assertEquals("second", nested.getReceived().get(1));
    }

    @Test
    public void testNegativeMaxAppenderCountIsStored() {
        // No validation in the setter – the value is stored verbatim.
        appender.setMaxAppenderCount(-5);
        assertEquals(-5, appender.getMaxAppenderCount());
    }

    @Test
    public void testAppendIsNoOpWhenAppenderNotStarted() {
        // Appender is deliberately left in the NOT‑STARTED state.
        appender.append("should‑be‑ignored");
        // No tracker should have been created.
        assertNull(appender.getAppenderTracker());
    }
}
