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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Unit tests for {@link LayoutBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Life‑cycle methods (start/stop/isStarted)</li>
 *   <li>Header/footer getters and setters, including null and empty values</li>
 *   <li>Content‑type constant</li>
 *   <li>Context handling (setContext / getContext)</li>
 *   <li>Concrete {@code doLayout} implementation in a minimal subclass</li>
 * </ul>
 *
 * All tests use only the public API that is present in the supplied source files.
 */
public class LayoutBaseTest {

    /**
     * Minimal concrete implementation of {@link LayoutBase} for testing.
     * It simply returns the {@code toString()} representation of the event.
     */
    private static class StringLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return event == null ? "null" : event;
        }
    }

    /**
     * Very small stub implementation of {@link Context}.  Only the methods
     * required for the test are implemented; the rest throw {@link
     * UnsupportedOperationException}.
     */
    private static class DummyContext implements Context {
        private String name;

        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public Object getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    @Test
    public void testLifeCycleStartStop() {
        StringLayout layout = new StringLayout();

        // By default the layout is not started
        assertFalse("Layout should be stopped initially", layout.isStarted());

        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        layout.stop();
        assertFalse("Layout should be stopped after stop()", layout.isStarted());
    }

    @Test
    public void testContentTypeConstant() {
        StringLayout layout = new StringLayout();
        assertEquals("Content type must be 'text/plain'", "text/plain", layout.getContentType());
    }

    @Test
    public void testHeaderAndFooterSettersAndGetters() {
        StringLayout layout = new StringLayout();

        // Normal (non‑null) values
        layout.setFileHeader("FILE_HDR");
        layout.setFileFooter("FILE_FTR");
        layout.setPresentationHeader("PRES_HDR");
        layout.setPresentationFooter("PRES_FTR");

        assertEquals("FILE_HDR", layout.getFileHeader());
        assertEquals("FILE_FTR", layout.getFileFooter());
        assertEquals("PRES_HDR", layout.getPresentationHeader());
        assertEquals("PRES_FTR", layout.getPresentationFooter());

        // Empty strings
        layout.setFileHeader("");
        layout.setFileFooter("");
        layout.setPresentationHeader("");
        layout.setPresentationFooter("");

        assertEquals("", layout.getFileHeader());
        assertEquals("", layout.getFileFooter());
        assertEquals("", layout.getPresentationHeader());
        assertEquals("", layout.getPresentationFooter());

        // Null values – the class does not guard against null, so getters should return null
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
    public void testContextHandling() {
        StringLayout layout = new StringLayout();
        DummyContext ctx = new DummyContext();
        ctx.setName("TestContext");

        // Initially no context is set
        assertNull("Context should be null before being set", layout.getContext());

        // Set and retrieve context
        layout.setContext(ctx);
        assertSame("Retrieved context must be the same instance that was set", ctx, layout.getContext());

        // Changing the name on the original context must be reflected when retrieved
        ctx.setName("ModifiedName");
        assertEquals("ModifiedName", layout.getContext().getName());
    }

    @Test
    public void testDoLayoutImplementation() {
        StringLayout layout = new StringLayout();

        // Normal string
        assertEquals("hello", layout.doLayout("hello"));

        // Null event – our implementation returns the literal "null"
        assertEquals("null", layout.doLayout(null));

        // Empty string
        assertEquals("", layout.doLayout(""));
    }

    @Test
    public void testLifecycleDoesNotAffectHeaderValues() {
        StringLayout layout = new StringLayout();

        layout.setFileHeader("HDR");
        layout.start();
        assertTrue(layout.isStarted());
        assertEquals("HDR", layout.getFileHeader());

        layout.stop();
        assertFalse(layout.isStarted());
        // Header should remain unchanged after stop
        assertEquals("HDR", layout.getFileHeader());
    }
}
