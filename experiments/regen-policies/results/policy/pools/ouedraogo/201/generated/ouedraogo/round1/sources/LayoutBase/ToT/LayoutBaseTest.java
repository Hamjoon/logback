package ch.qos.logback.core;
import ch.qos.logback.core.spi.ConfigurationEvent;


import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class LayoutBaseTest {

    /**
     * Minimal stub implementation of {@link Context}. Only the methods required
     * for the tests are meaningfully implemented; the rest either return
     * {@code null} or throw {@link UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {
        private final java.util.HashMap<String, String> properties = new java.util.HashMap<>();
        private final java.util.HashMap<String, Object> objects = new java.util.HashMap<>();
        private String name;

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new java.util.HashMap<>(properties); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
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
     * Concrete implementation of {@link LayoutBase} needed for instantiation.
     * The {@code doLayout} method simply returns the string representation of the
     * supplied event – sufficient for exercising the base‑class behaviour.
     */
    private static class DummyLayout extends LayoutBase<String> {
        @Override public String doLayout(String event) {
            return event == null ? null : event.toString();
        }
    }

    @Test
    public void testDefaultState() {
        DummyLayout layout = new DummyLayout();

        // Lifecycle defaults
        assertFalse("Layout should not be started initially", layout.isStarted());

        // Header/footer defaults – all should be null before any setter call
        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());

        // Content type is fixed
        assertEquals("text/plain", layout.getContentType());
    }

    @Test
    public void testLifecycleStartStop() {
        DummyLayout layout = new DummyLayout();

        layout.start();
        assertTrue("After start() layout must be started", layout.isStarted());

        layout.stop();
        assertFalse("After stop() layout must not be started", layout.isStarted());
    }

    @Test
    public void testContextSettingAndRetrieval() {
        DummyLayout layout = new DummyLayout();
        SimpleContext ctx1 = new SimpleContext();
        SimpleContext ctx2 = new SimpleContext();

        // initial context is null
        assertNull(layout.getContext());

        layout.setContext(ctx1);
        assertSame("Context should be the one just set", ctx1, layout.getContext());

        layout.setContext(ctx2);
        assertSame("Context should be replaceable", ctx2, layout.getContext());
    }

    @Test
    public void testHeaderAndFooterSettersAndGetters() {
        DummyLayout layout = new DummyLayout();

        // Normal non‑null values
        layout.setFileHeader("FILE_HEADER");
        layout.setFileFooter("FILE_FOOTER");
        layout.setPresentationHeader("PRES_HEADER");
        layout.setPresentationFooter("PRES_FOOTER");

        assertEquals("FILE_HEADER", layout.getFileHeader());
        assertEquals("FILE_FOOTER", layout.getFileFooter());
        assertEquals("PRES_HEADER", layout.getPresentationHeader());
        assertEquals("PRES_FOOTER", layout.getPresentationFooter());

        // Edge cases: empty strings
        layout.setFileHeader("");
        layout.setFileFooter("");
        layout.setPresentationHeader("");
        layout.setPresentationFooter("");

        assertEquals("", layout.getFileHeader());
        assertEquals("", layout.getFileFooter());
        assertEquals("", layout.getPresentationHeader());
        assertEquals("", layout.getPresentationFooter());

        // Edge cases: null values – setters should accept null and getters return null
        layout.setFileHeader(null);
        layout.setFileFooter(null);
        layout.setPresentationHeader(null);
        layout.setPresentationFooter(null);

        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());

        // Edge case: very long strings
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('x');
        }
        String longString = sb.toString();
        layout.setFileHeader(longString);
        assertEquals(longString, layout.getFileHeader());
    }

    @Test
    public void testDoLayoutBehaviour() {
        DummyLayout layout = new DummyLayout();

        String input = "sample event";
        assertEquals("doLayout should return the supplied string unchanged",
                     input, layout.doLayout(input));

        // Null event – should return null (our DummyLayout implementation)
        assertNull(layout.doLayout(null));
    }

    @Test
    public void testMultipleStartStopTransitions() {
        DummyLayout layout = new DummyLayout();

        // Start‑stop sequence should be idempotent
        layout.start();
        layout.start(); // second start – still started
        assertTrue(layout.isStarted());

        layout.stop();
        layout.stop(); // second stop – still not started
        assertFalse(layout.isStarted());

        // Restart after stop
        layout.start();
        assertTrue(layout.isStarted());
    }
}
