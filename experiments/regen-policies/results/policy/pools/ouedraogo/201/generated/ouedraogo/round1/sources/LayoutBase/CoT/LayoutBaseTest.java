package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class LayoutBaseTest {

    /** --------------------------------------------------------------------
     *  A minimal concrete subclass of LayoutBase used only for testing.
     *  ----------------------------------------------------------------- */
    private static class TestLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            // Simple implementation: just return the event string.
            return event;
        }
    }

    /** --------------------------------------------------------------------
     *  Very small stub implementation of the Context interface.  Only the
     *  methods required by LayoutBase are implemented; the rest return
     *  harmless defaults.
     *  ----------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new ConcurrentHashMap<>();
        private final Map<String, String> propertyMap = new ConcurrentHashMap<>();
        private String name = "simple-context";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** --------------------------------------------------------------------
     *  1.  List of public methods (signatures) declared in LayoutBase<E>
     *  ----------------------------------------------------------------- */
    // public void setContext(Context context)
    // public Context getContext()
    // public void start()
    // public void stop()
    // public boolean isStarted()
    // public String getFileHeader()
    // public String getPresentationHeader()
    // public String getPresentationFooter()
    // public String getFileFooter()
    // public String getContentType()
    // public void setFileHeader(String header)
    // public void setFileFooter(String footer)
    // public void setPresentationHeader(String header)
    // public void setPresentationFooter(String footer)

    /** --------------------------------------------------------------------
     *  Basic functionality tests
     *  ----------------------------------------------------------------- */

    @Test
    public void testInitialState() {
        TestLayout layout = new TestLayout();

        // Life‑cycle state
        assertFalse("Layout should not be started initially", layout.isStarted());

        // Header / footer values are null before any setter is called
        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());

        // Content type is fixed
        assertEquals("text/plain", layout.getContentType());

        // Context is null until setContext is invoked
        assertNull(layout.getContext());
    }

    @Test
    public void testStartStopLifecycle() {
        TestLayout layout = new TestLayout();

        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // Starting again must keep the state true and must not throw
        layout.start();
        assertTrue(layout.isStarted());

        layout.stop();
        assertFalse("Layout should be stopped after stop()", layout.isStarted());

        // Stopping again must keep the state false and must not throw
        layout.stop();
        assertFalse(layout.isStarted());
    }

    @Test
    public void testSetAndGetFileHeader() {
        TestLayout layout = new TestLayout();
        String header = "FILE HEADER";

        layout.setFileHeader(header);
        assertEquals(header, layout.getFileHeader());
    }

    @Test
    public void testSetAndGetFileFooter() {
        TestLayout layout = new TestLayout();
        String footer = "FILE FOOTER";

        layout.setFileFooter(footer);
        assertEquals(footer, layout.getFileFooter());
    }

    @Test
    public void testSetAndGetPresentationHeader() {
        TestLayout layout = new TestLayout();
        String header = "PRESENTATION HEADER";

        layout.setPresentationHeader(header);
        assertEquals(header, layout.getPresentationHeader());
    }

    @Test
    public void testSetAndGetPresentationFooter() {
        TestLayout layout = new TestLayout();
        String footer = "PRESENTATION FOOTER";

        layout.setPresentationFooter(footer);
        assertEquals(footer, layout.getPresentationFooter());
    }

    @Test
    public void testSetHeadersToNull() {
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

    @Test
    public void testSetHeadersToEmptyString() {
        TestLayout layout = new TestLayout();

        layout.setFileHeader("");
        layout.setFileFooter("");
        layout.setPresentationHeader("");
        layout.setPresentationFooter("");

        assertEquals("", layout.getFileHeader());
        assertEquals("", layout.getFileFooter());
        assertEquals("", layout.getPresentationHeader());
        assertEquals("", layout.getPresentationFooter());
    }

    @Test
    public void testContextAssignment() {
        TestLayout layout = new TestLayout();
        SimpleContext ctx = new SimpleContext();

        layout.setContext(ctx);
        assertSame("getContext should return the same instance that was set", ctx, layout.getContext());

        // Setting a null context must be allowed and result in a null return value
        layout.setContext(null);
        assertNull(layout.getContext());
    }

    /** --------------------------------------------------------------------
     *  Edge‑case / exception tests
     *
     *  LayoutBase does not throw checked exceptions for its public API,
     *  but we verify that calling methods with atypical arguments does not
     *  cause unexpected failures.
     *  ----------------------------------------------------------------- */

    @Test
    public void testRepeatedStartStopDoesNotThrow() {
        TestLayout layout = new TestLayout();

        // Repeated calls – the implementation should be idempotent
        for (int i = 0; i < 5; i++) {
            layout.start();
            assertTrue(layout.isStarted());
            layout.stop();
            assertFalse(layout.isStarted());
        }
    }

    @Test
    public void testDoLayoutSimpleEvent() {
        TestLayout layout = new TestLayout();
        String event = "sample event";

        // The concrete subclass returns the event unchanged
        assertEquals(event, layout.doLayout(event));
    }

    @Test
    public void testDoLayoutWithNullEvent() {
        TestLayout layout = new TestLayout();

        // The implementation should handle null gracefully (return null)
        assertNull(layout.doLayout(null));
    }
}
