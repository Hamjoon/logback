package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link LayoutBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Life‑cycle handling (start/stop/isStarted)</li>
 *   <li>Header/footer getters and setters</li>
 *   <li>Content type</li>
 *   <li>Context handling (set/get)</li>
 *   <li>Concrete implementation of {@link LayoutBase#doLayout(Object)}</li>
 * </ul>
 */
public class LayoutBaseTest {

    /**
     * Minimal concrete subclass of {@link LayoutBase} used for testing.
     * It simply returns the upper‑cased string representation of the event.
     */
    private static class SimpleStringLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return event == null ? null : event.toUpperCase();
        }
    }

    /**
     * Very small {@link Context} implementation – only the methods required
     * for the test are given meaningful behaviour; everything else returns
     * harmless defaults.
     */
    private static class DummyContext implements Context {
        private String name;

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { /* no‑op */ }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { /* no‑op */ }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return 0L; }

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

    @Test
    public void testInitialState() {
        SimpleStringLayout layout = new SimpleStringLayout();

        // By default the layout is not started
        assertFalse("Layout should not be started initially", layout.isStarted());

        // All header/footer fields should be null before any setter is called
        assertNull(layout.getFileHeader());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());
        assertNull(layout.getFileFooter());
    }

    @Test
    public void testLifecycleMethods() {
        SimpleStringLayout layout = new SimpleStringLayout();

        // start()
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // stop()
        layout.stop();
        assertFalse("Layout should not be started after stop()", layout.isStarted());

        // Re‑starting should set the flag again
        layout.start();
        assertTrue(layout.isStarted());
    }

    @Test
    public void testHeaderAndFooterSettersAndGetters() {
        SimpleStringLayout layout = new SimpleStringLayout();

        String fileHeader = "FILE-HEADER";
        String fileFooter = "FILE-FOOTER";
        String presHeader = "PRES-HDR";
        String presFooter = "PRES-FTR";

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
    public void testGetContentType() {
        SimpleStringLayout layout = new SimpleStringLayout();
        assertEquals("text/plain", layout.getContentType());
    }

    @Test
    public void testDoLayoutBehavior() {
        SimpleStringLayout layout = new SimpleStringLayout();

        String input = "testMessage";
        String expected = "TESTMESSAGE";

        assertEquals(expected, layout.doLayout(input));

        // null handling – the implementation should simply return null
        assertNull(layout.doLayout(null));
    }

    @Test
    public void testContextPropagation() {
        SimpleStringLayout layout = new SimpleStringLayout();
        DummyContext dummy = new DummyContext();
        dummy.setName("dummyCtx");

        // setContext should store the reference; getContext should return the same instance
        layout.setContext(dummy);
        assertSame("The context returned by getContext must be the same instance that was set",
                dummy, layout.getContext());

        // Changing something on the context should be observable through the layout
        dummy.setName("newName");
        assertEquals("newName", layout.getContext().getName());
    }

    @Test
    public void testImplementsInterfaces() {
        SimpleStringLayout layout = new SimpleStringLayout();

        // The concrete class must be assignable to Layout and LifeCycle
        assertTrue(layout instanceof Layout);
        assertTrue(layout instanceof LifeCycle);
        // And also to ContextAware (through ContextAwareBase)
        assertTrue(layout instanceof ContextAware);
    }
}
