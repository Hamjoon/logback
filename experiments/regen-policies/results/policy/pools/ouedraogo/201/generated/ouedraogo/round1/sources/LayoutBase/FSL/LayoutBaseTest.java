package ch.qos.logback.core;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class LayoutBaseTest {

    /**
     * Minimal {@link Context} implementation used only for the tests.
     */
    private static class SimpleContext implements Context {
        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * A concrete, tiny implementation of {@link LayoutBase} that simply returns the
     * string representation of the supplied event.  This class exists only so that we
     * can instantiate the abstract {@code LayoutBase}.
     */
    private static class DummyLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return event;
        }
    }

    @Test
    public void testLifecycleMethods() {
        DummyLayout layout = new DummyLayout();

        // By default the layout is not started
        assertFalse("Layout should be stopped initially", layout.isStarted());

        // start() toggles the flag
        layout.start();
        assertTrue("Layout should report started after start()", layout.isStarted());

        // stop() toggles the flag back
        layout.stop();
        assertFalse("Layout should report stopped after stop()", layout.isStarted());
    }

    @Test
    public void testDefaultHeadersAndFootersAreNull() {
        DummyLayout layout = new DummyLayout();

        assertNull("File header should be null before being set", layout.getFileHeader());
        assertNull("File footer should be null before being set", layout.getFileFooter());
        assertNull("Presentation header should be null before being set", layout.getPresentationHeader());
        assertNull("Presentation footer should be null before being set", layout.getPresentationFooter());
    }

    @Test
    public void testHeaderAndFooterSettersAndGetters() {
        DummyLayout layout = new DummyLayout();

        layout.setFileHeader("FILE_HEADER");
        layout.setFileFooter("FILE_FOOTER");
        layout.setPresentationHeader("PRES_HEADER");
        layout.setPresentationFooter("PRES_FOOTER");

        assertEquals("FILE_HEADER", layout.getFileHeader());
        assertEquals("FILE_FOOTER", layout.getFileFooter());
        assertEquals("PRES_HEADER", layout.getPresentationHeader());
        assertEquals("PRES_FOOTER", layout.getPresentationFooter());

        // Overwrite with null and verify getters reflect the change
        layout.setFileHeader(null);
        layout.setPresentationFooter(null);

        assertNull(layout.getFileHeader());
        assertNull(layout.getPresentationFooter());
    }

    @Test
    public void testContentTypeIsConstant() {
        DummyLayout layout = new DummyLayout();

        // The contract states that the default content type is "text/plain"
        assertEquals("text/plain", layout.getContentType());

        // Changing lifecycle state must not affect the content type
        layout.start();
        assertEquals("text/plain", layout.getContentType());
        layout.stop();
        assertEquals("text/plain", layout.getContentType());
    }

    @Test
    public void testContextPropagation() {
        DummyLayout layout = new DummyLayout();
        SimpleContext ctx = new SimpleContext();

        // Initially no context is attached
        assertNull("Context should be null before being set", layout.getContext());

        // Set a context and verify it can be retrieved
        layout.setContext(ctx);
        assertSame("The context returned by getContext() must be the same instance set earlier", ctx, layout.getContext());

        // Verify that the inherited ContextAwareBase behaviour works with a second call
        layout.setContext(null);
        assertNull(layout.getContext());
    }

    @Test
    public void testDoLayoutSimplyReturnsEvent() {
        DummyLayout layout = new DummyLayout();
        String event = "sample event";

        // Since DummyLayout returns the event unchanged, the result must equal the input
        assertEquals(event, layout.doLayout(event));

        // Verify that a null event is handled (the implementation returns null)
        assertNull(layout.doLayout(null));
    }
}
