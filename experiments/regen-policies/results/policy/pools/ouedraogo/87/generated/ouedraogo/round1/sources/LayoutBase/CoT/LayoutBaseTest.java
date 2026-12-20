package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Test suite for {@link LayoutBase}.
 *
 * The class under test is abstract, therefore a minimal concrete subclass
 * {@code DummyLayout} is defined inside the test file.  The subclass provides
 * a trivial implementation of {@code doLayout(Object)} so that the concrete
 * methods inherited from {@code LayoutBase} can be exercised.
 *
 * The tests cover:
 * <ul>
 *   <li>All public getter / setter methods.</li>
 *   <li>Life‑cycle behaviour (start / stop / isStarted).</li>
 *   <li>Handling of {@code null} values.</li>
 *   <li>Repeated invocations of start/stop.</li>
 *   <li>Verification that {@code getContentType()} always returns the constant.</li>
 *   <li>Behaviour of {@code setContext/getContext} with a real (but minimal) {@link Context}
 *       implementation.</li>
 * </ul>
 */
public class LayoutBaseTest {

    /**
     * Minimal concrete implementation of {@link LayoutBase} used only for testing.
     */
    private static class DummyLayout extends LayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // Simple deterministic behaviour – return event.toString() if not null.
            return event == null ? "null" : event.toString();
        }
    }

    /**
     * Very small stub implementation of {@link Context}.  Only the methods used
     * by the tests are implemented; the rest throw {@link UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new java.util.HashMap<>();
        private final Map<String, Object> objects = new java.util.HashMap<>();
        private String name;

        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new java.util.HashMap<>(properties); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newCachedThreadPool(); }
        @Override public void register(LifeCycle component) { /* no‑op for test */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op for test */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /*** 1.  Public method signatures extracted from LayoutBase ***/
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

    /*** 2. Basic functionality tests ***/

    @Test
    public void testLifecycleStartStop() {
        DummyLayout layout = new DummyLayout();
        assertFalse("Initially not started", layout.isStarted());

        layout.start();
        assertTrue("After start() should be started", layout.isStarted());

        layout.stop();
        assertFalse("After stop() should not be started", layout.isStarted());
    }

    @Test
    public void testRepeatedLifecycleCalls() {
        DummyLayout layout = new DummyLayout();

        // Call start multiple times – should stay true
        layout.start();
        layout.start();
        assertTrue(layout.isStarted());

        // Call stop multiple times – should stay false
        layout.stop();
        layout.stop();
        assertFalse(layout.isStarted());
    }

    @Test
    public void testHeaderAndFooterSetAndGet() {
        DummyLayout layout = new DummyLayout();

        String fileHeader = "FILE-HEADER";
        String fileFooter = "FILE-FOOTER";
        String presHeader = "PRES-HEADER";
        String presFooter = "PRES-FOOTER";

        layout.setFileHeader(fileHeader);
        layout.setFileFooter(fileFooter);
        layout.setPresentationHeader(presHeader);
        layout.setPresentationFooter(presFooter);

        assertEquals(fileHeader, layout.getFileHeader());
        assertEquals(fileFooter, layout.getFileFooter());
        assertEquals(presHeader, layout.getPresentationHeader());
        assertEquals(presFooter, layout.getPresentationFooter());
    }

    @Test
    public void testHeaderAndFooterNullValues() {
        DummyLayout layout = new DummyLayout();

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
    public void testContentTypeConstant() {
        DummyLayout layout = new DummyLayout();
        assertEquals("text/plain", layout.getContentType());
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test
    public void testSetContextWithRealContext() {
        DummyLayout layout = new DummyLayout();
        SimpleContext ctx = new SimpleContext();
        ctx.setName("testCtx");
        layout.setContext(ctx);
        assertSame("Context should be the one we set", ctx, layout.getContext());
        assertEquals("testCtx", layout.getContext().getName());
    }

    @Test
    public void testSetContextWithNull() {
        DummyLayout layout = new DummyLayout();
        layout.setContext(null);
        assertNull("getContext() should return null after setting null", layout.getContext());
    }

    @Test
    public void testDoLayoutBehaviour() {
        DummyLayout layout = new DummyLayout();

        String event = "myEvent";
        assertEquals(event, layout.doLayout(event));

        assertEquals("null", layout.doLayout(null));
    }

    /*** 4. Combined test ensuring no side‑effects between methods ***/

    @Test
    public void testCombinedStateAfterVariousCalls() {
        DummyLayout layout = new DummyLayout();

        // Set headers before lifecycle
        layout.setFileHeader("H1");
        layout.setPresentationFooter("F1");

        layout.start();
        assertTrue(layout.isStarted());

        // Change headers after start – should simply replace values
        layout.setFileHeader("H2");
        layout.setPresentationFooter("F2");

        assertEquals("H2", layout.getFileHeader());
        assertEquals("F2", layout.getPresentationFooter());

        layout.stop();
        assertFalse(layout.isStarted());

        // Ensure getters still return the last set values
        assertEquals("H2", layout.getFileHeader());
        assertEquals("F2", layout.getPresentationFooter());
    }
}
