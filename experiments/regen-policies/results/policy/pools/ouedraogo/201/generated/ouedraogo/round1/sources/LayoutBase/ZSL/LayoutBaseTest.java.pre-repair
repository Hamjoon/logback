package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link LayoutBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Life‑cycle handling (start/stop/isStarted)</li>
 *   <li>Header/footer setters and getters</li>
 *   <li>Content‑type constant</li>
 *   <li>Context propagation (setContext / getContext)</li>
 *   <li>Basic {@code doLayout} implementation of a concrete subclass</li>
 *   <li>Default values (null) before any setter is invoked</li>
 * </ul>
 */
public class LayoutBaseTest {

    /**
     * Minimal concrete implementation of {@link LayoutBase} for testing.
     * It simply returns {@code event.toString()} for {@code doLayout}.
     */
    private static class StringLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return event == null ? "null" : event;
        }
    }

    /**
     * Very small {@link Context} implementation that satisfies the compiler.
     * Only the methods needed by the tests are given meaningful behaviour;
     * the rest return {@code null} or simple defaults.
     */
    private static class SimpleContext implements Context {

        private String name;
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private StatusManager statusManager;

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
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
            return new HashMap<>(properties);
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
            // No‑op for test purposes
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // No‑op for test purposes
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // No‑op for test purposes
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // No‑op for test purposes
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // No‑op for test purposes
        }

        // The default method from the interface is sufficient for removeConfigurationEventListener
    }

    @Test
    public void testDefaultHeaderAndFooterValuesAreNull() {
        StringLayout layout = new StringLayout();

        assertNull("fileHeader should be null before being set", layout.getFileHeader());
        assertNull("fileFooter should be null before being set", layout.getFileFooter());
        assertNull("presentationHeader should be null before being set", layout.getPresentationHeader());
        assertNull("presentationFooter should be null before being set", layout.getPresentationFooter());
    }

    @Test
    public void testSetAndGetHeadersAndFooters() {
        StringLayout layout = new StringLayout();

        layout.setFileHeader("FILE_HDR");
        layout.setFileFooter("FILE_FTR");
        layout.setPresentationHeader("PRES_HDR");
        layout.setPresentationFooter("PRES_FTR");

        assertEquals("FILE_HDR", layout.getFileHeader());
        assertEquals("FILE_FTR", layout.getFileFooter());
        assertEquals("PRES_HDR", layout.getPresentationHeader());
        assertEquals("PRES_FTR", layout.getPresentationFooter());
    }

    @Test
    public void testSetHeadersAndFootersWithNullValues() {
        StringLayout layout = new StringLayout();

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
    public void testLifecycleMethods() {
        StringLayout layout = new StringLayout();

        // initially not started
        assertFalse(layout.isStarted());

        layout.start();
        assertTrue("layout should be started after start()", layout.isStarted());

        layout.stop();
        assertFalse("layout should not be started after stop()", layout.isStarted());
    }

    @Test
    public void testGetContentType() {
        StringLayout layout = new StringLayout();
        assertEquals("text/plain", layout.getContentType());
    }

    @Test
    public void testDoLayoutReturnsStringRepresentation() {
        StringLayout layout = new StringLayout();

        String event = "sample event";
        assertEquals(event, layout.doLayout(event));

        assertEquals("null", layout.doLayout(null));
    }

    @Test
    public void testContextPropagation() {
        StringLayout layout = new StringLayout();
        SimpleContext ctx = new SimpleContext();
        ctx.setName("testContext");

        // set and retrieve context
        layout.setContext(ctx);
        Context retrieved = layout.getContext();

        assertNotNull("Context should not be null after being set", retrieved);
        assertSame("Retrieved context must be the same instance that was set", ctx, retrieved);
        assertEquals("testContext", retrieved.getName());
    }

    @Test
    public void testInheritedContextAwareMethodsWork() {
        // ContextAwareBase also provides addInfo/addWarn/addError etc.
        // We only verify that they can be called without throwing an exception.
        StringLayout layout = new StringLayout();
        layout.addInfo("info message");
        layout.addWarn("warn message");
        layout.addError("error message");

        // No assertions – the purpose is to ensure the methods exist and are callable.
        // If any of them threw, the test would fail.
    }
}
