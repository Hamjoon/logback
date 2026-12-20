package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LayoutBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public getters / setters</li>
 *   <li>Lifecycle methods (start / stop / isStarted)</li>
 *   <li>Context handling</li>
 *   <li>Typical usage as well as edge‑case / null handling</li>
 * </ul>
 *
 * A minimal concrete subclass {@code TestLayout} is created because {@code LayoutBase}
 * is abstract. The implementation of {@code doLayout} is trivial – it merely returns
 * {@code event.toString()} – which is sufficient for exercising the base class logic.
 */
public class LayoutBaseTest {

    /** -----------------------------------------------------------------------
     *  Helper concrete class – needed because LayoutBase is abstract.
     *  --------------------------------------------------------------------- */
    private static class TestLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return event == null ? null : event.toString();
        }
    }

    /** -----------------------------------------------------------------------
     *  Very small stub implementation of {@link Context}.  Only the methods that
     *  are used by the tests are given a real implementation; the rest either
     *  return {@code null} or a simple placeholder.
     *  --------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private String name = "simple-context";

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for the tests
        }

        @Override
        public Object getObject(String key) {
            return objects.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(new HashMap<>(properties));
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op for tests
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op for tests
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op for tests
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op for tests
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op for tests
        }
    }

    /** -----------------------------------------------------------------------
     *  1. Lifecycle – start / stop / isStarted
     *  --------------------------------------------------------------------- */
    @Test
    public void testLifecycleStartStop() {
        TestLayout layout = new TestLayout();

        // initially not started
        assertFalse(layout.isStarted());

        // start once
        layout.start();
        assertTrue(layout.isStarted());

        // start again – should stay started (idempotent)
        layout.start();
        assertTrue(layout.isStarted());

        // stop once
        layout.stop();
        assertFalse(layout.isStarted());

        // stop again – should stay stopped (idempotent)
        layout.stop();
        assertFalse(layout.isStarted());
    }

    /** -----------------------------------------------------------------------
     *  2. Header / footer getters and setters – normal (non‑null) values
     *  --------------------------------------------------------------------- */
    @Test
    public void testSetAndGetFileHeader() {
        TestLayout layout = new TestLayout();
        String header = "FILE-HEADER";
        layout.setFileHeader(header);
        assertEquals(header, layout.getFileHeader());
    }

    @Test
    public void testSetAndGetFileFooter() {
        TestLayout layout = new TestLayout();
        String footer = "FILE-FOOTER";
        layout.setFileFooter(footer);
        assertEquals(footer, layout.getFileFooter());
    }

    @Test
    public void testSetAndGetPresentationHeader() {
        TestLayout layout = new TestLayout();
        String header = "PRES-HDR";
        layout.setPresentationHeader(header);
        assertEquals(header, layout.getPresentationHeader());
    }

    @Test
    public void testSetAndGetPresentationFooter() {
        TestLayout layout = new TestLayout();
        String footer = "PRES-FTR";
        layout.setPresentationFooter(footer);
        assertEquals(footer, layout.getPresentationFooter());
    }

    /** -----------------------------------------------------------------------
     *  3. Edge cases – null values for the setters
     *  --------------------------------------------------------------------- */
    @Test
    public void testNullHeadersAndFooters() {
        TestLayout layout = new TestLayout();

        layout.setFileHeader(null);
        layout.setFileFooter(null);
        layout.setPresentationHeader(null);
        layout.setPresentationFooter(null);

        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());
    }

    /** -----------------------------------------------------------------------
     *  4. Content type – constant string
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetContentType() {
        TestLayout layout = new TestLayout();
        assertEquals("text/plain", layout.getContentType());
    }

    /** -----------------------------------------------------------------------
     *  5. Context handling – setContext / getContext
     *  --------------------------------------------------------------------- */
    @Test
    public void testContextPropagation() {
        TestLayout layout = new TestLayout();
        SimpleContext ctx = new SimpleContext();

        // initially the context inside LayoutBase (inherited from ContextAwareBase)
        // is null
        assertNull(layout.getContext());

        layout.setContext(ctx);
        assertSame(ctx, layout.getContext());
    }

    /** -----------------------------------------------------------------------
     *  6. Verify that default values are null before any setter is called
     *  --------------------------------------------------------------------- */
    @Test
    public void testDefaultHeaderFooterValues() {
        TestLayout layout = new TestLayout();

        assertNull("fileHeader should be null by default", layout.getFileHeader());
        assertNull("fileFooter should be null by default", layout.getFileFooter());
        assertNull("presentationHeader should be null by default", layout.getPresentationHeader());
        assertNull("presentationFooter should be null by default", layout.getPresentationFooter());
    }

    /** -----------------------------------------------------------------------
     *  7. Verify that doLayout (provided by concrete subclass) works independently
     *  --------------------------------------------------------------------- */
    @Test
    public void testDoLayoutImplementation() {
        TestLayout layout = new TestLayout();
        String event = "sample-event";

        assertEquals(event, layout.doLayout(event));

        // null event should be handled gracefully (our implementation returns null)
        assertNull(layout.doLayout(null));
    }
}
