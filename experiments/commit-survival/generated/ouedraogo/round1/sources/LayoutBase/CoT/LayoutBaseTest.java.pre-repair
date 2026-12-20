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

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class LayoutBaseTest {

    /** --------------------------------------------------------------------
     *  A concrete implementation of the abstract LayoutBase used only for
     *  testing.  The generic type is String and the layout simply returns the
     *  event unchanged.
     *  ------------------------------------------------------------------- */
    private static class TestLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return event;
        }
    }

    /** --------------------------------------------------------------------
     *  Very small stub implementation of the Context interface.  All methods
     *  that are not required for the tests are implemented as no‑ops or return
     *  simple defaults.  This satisfies the compiler without pulling in the
     *  full Logback implementation.
     *  ------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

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
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** --------------------------  BASIC FUNCTIONALITY -------------------------- */

    @Test
    public void testStartStopIsStarted() {
        TestLayout layout = new TestLayout();

        // initially not started
        assertFalse("Layout should not be started before start()", layout.isStarted());

        // start -> started
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // start again should keep it started
        layout.start();
        assertTrue("Layout should stay started after a second start()", layout.isStarted());

        // stop -> not started
        layout.stop();
        assertFalse("Layout should not be started after stop()", layout.isStarted());

        // stop again should stay stopped
        layout.stop();
        assertFalse("Layout should stay stopped after a second stop()", layout.isStarted());
    }

    @Test
    public void testGetContentType() {
        TestLayout layout = new TestLayout();
        assertEquals("Default content type must be 'text/plain'", "text/plain", layout.getContentType());
    }

    @Test
    public void testDoLayoutReturnsEvent() {
        TestLayout layout = new TestLayout();
        String event = "sample event";
        assertEquals("doLayout should return the supplied event unchanged", event, layout.doLayout(event));
    }

    /** --------------------------  HEADER / FOOTER SETTERS -------------------------- */

    @Test
    public void testFileHeaderSetterGetter() {
        TestLayout layout = new TestLayout();
        String header = "FILE-HEADER";
        layout.setFileHeader(header);
        assertEquals("Getter should return the value set by setFileHeader", header, layout.getFileHeader());
    }

    @Test
    public void testFileFooterSetterGetter() {
        TestLayout layout = new TestLayout();
        String footer = "FILE-FOOTER";
        layout.setFileFooter(footer);
        assertEquals("Getter should return the value set by setFileFooter", footer, layout.getFileFooter());
    }

    @Test
    public void testPresentationHeaderSetterGetter() {
        TestLayout layout = new TestLayout();
        String header = "PRES-HDR";
        layout.setPresentationHeader(header);
        assertEquals("Getter should return the value set by setPresentationHeader", header, layout.getPresentationHeader());
    }

    @Test
    public void testPresentationFooterSetterGetter() {
        TestLayout layout = new TestLayout();
        String footer = "PRES-FTR";
        layout.setPresentationFooter(footer);
        assertEquals("Getter should return the value set by setPresentationFooter", footer, layout.getPresentationFooter());
    }

    /** --------------------------  EDGE CASES (null values) -------------------------- */

    @Test
    public void testNullHeadersAndFooters() {
        TestLayout layout = new TestLayout();

        // set all to null
        layout.setFileHeader(null);
        layout.setFileFooter(null);
        layout.setPresentationHeader(null);
        layout.setPresentationFooter(null);

        // verify getters return null (no NPE should be thrown)
        assertNull("File header should be null after setting null", layout.getFileHeader());
        assertNull("File footer should be null after setting null", layout.getFileFooter());
        assertNull("Presentation header should be null after setting null", layout.getPresentationHeader());
        assertNull("Presentation footer should be null after setting null", layout.getPresentationFooter());
    }

    /** --------------------------  CONTEXT HANDLING -------------------------- */

    @Test
    public void testSetAndGetContext() {
        TestLayout layout = new TestLayout();
        SimpleContext ctx = new SimpleContext();
        ctx.setName("testContext");

        layout.setContext(ctx);
        Context retrieved = layout.getContext();

        assertNotNull("Context retrieved should not be null after setContext", retrieved);
        assertEquals("Retrieved context should be the same instance that was set", ctx, retrieved);
        assertEquals("Context name should match the one set on the SimpleContext", "testContext", retrieved.getName());
    }
}
