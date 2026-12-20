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
 * Minimal concrete implementation of {@link LayoutBase} used only for testing the
 * behaviour defined in the abstract class. The {@code doLayout} method simply
 * returns the {@code toString()} representation of the supplied event.
 */
class TestLayout extends LayoutBase<String> {
    @Override
    public String doLayout(String event) {
        return event == null ? null : event.toString();
    }
}

/**
 * Very small stub implementation of the {@link Context} interface.
 * Only the methods required for the tests are given meaningful behaviour;
 * the rest return {@code null} or sensible defaults.
 */
class DummyContext implements Context {

    private String name;
    private final java.util.HashMap<String, Object> objectMap = new java.util.HashMap<>();
    private final java.util.HashMap<String, String> propertyMap = new java.util.HashMap<>();

    @Override public StatusManager getStatusManager() { return null; }
    @Override public Object getObject(String key) { return objectMap.get(key); }
    @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
    @Override public String getProperty(String key) { return propertyMap.get(key); }
    @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
    @Override public Map<String, String> getCopyOfPropertyMap() { return new java.util.HashMap<>(propertyMap); }
    @Override public String getName() { return name; }
    @Override public void setName(String name) { this.name = name; }
    @Override public long getBirthTime() { return System.currentTimeMillis(); }
    @Override public Object getConfigurationLock() { return new Object(); }
    @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
    @Override public ExecutorService getExecutorService() { return null; }
    @Override public ExecutorService getAlternateExecutorService() { return null; }
    @Override public void register(LifeCycle component) {}
    @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
    @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
    @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
    @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
    @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
}

/**
 * JUnit‑4 test suite that exercises every public method of {@link LayoutBase}.
 */
public class LayoutBaseTest {

    @Test
    public void testLifecycleStartStop() {
        TestLayout layout = new TestLayout();

        // By default a newly created layout is not started.
        assertFalse("Layout should be stopped initially", layout.isStarted());

        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        layout.stop();
        assertFalse("Layout should be stopped after stop()", layout.isStarted());
    }

    @Test
    public void testHeaderAndFooterAccessors() {
        TestLayout layout = new TestLayout();

        // Verify default values are null.
        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());

        // Set each property and verify the getter returns the exact same reference.
        String fileHeader = "FILE-HEADER";
        String fileFooter = "FILE-FOOTER";
        String presentationHeader = "PRES-HEADER";
        String presentationFooter = "PRES-FOOTER";

        layout.setFileHeader(fileHeader);
        layout.setFileFooter(fileFooter);
        layout.setPresentationHeader(presentationHeader);
        layout.setPresentationFooter(presentationFooter);

        assertEquals(fileHeader, layout.getFileHeader());
        assertEquals(fileFooter, layout.getFileFooter());
        assertEquals(presentationHeader, layout.getPresentationHeader());
        assertEquals(presentationFooter, layout.getPresentationFooter());

        // Overwrite with null and ensure getters reflect the change.
        layout.setFileHeader(null);
        layout.setPresentationFooter(null);
        assertNull(layout.getFileHeader());
        assertNull(layout.getPresentationFooter());
    }

    @Test
    public void testContentTypeConstant() {
        TestLayout layout = new TestLayout();
        assertEquals("text/plain", layout.getContentType());
    }

    @Test
    public void testContextPropagation() {
        TestLayout layout = new TestLayout();
        DummyContext ctx = new DummyContext();
        ctx.setName("TestContext");

        // Initially the layout has no context.
        assertNull(layout.getContext());

        // Set a context and verify that the same instance is returned.
        layout.setContext(ctx);
        assertSame("The context returned by getContext() must be the same object set via setContext()", ctx, layout.getContext());

        // Verify that the context name is preserved.
        assertEquals("TestContext", layout.getContext().getName());
    }

    @Test
    public void testDoLayoutImplementation() {
        TestLayout layout = new TestLayout();

        // Normal string event.
        String event = "sample event";
        assertEquals(event, layout.doLayout(event));

        // Null event must be handled gracefully (our implementation returns null).
        assertNull(layout.doLayout(null));
    }

    @Test
    public void testLifecycleAndHeadersCombined() {
        TestLayout layout = new TestLayout();

        // Set headers before starting.
        layout.setFileHeader("pre-start-header");
        layout.setPresentationHeader("pre-start-pres");

        layout.start();
        assertTrue(layout.isStarted());

        // Change headers after start – the class does not forbid it.
        layout.setFileHeader("post-start-header");
        layout.setPresentationFooter("post-start-pres-footer");

        assertEquals("post-start-header", layout.getFileHeader());
        assertEquals("post-start-pres-footer", layout.getPresentationFooter());

        layout.stop();
        assertFalse(layout.isStarted());
    }
}
