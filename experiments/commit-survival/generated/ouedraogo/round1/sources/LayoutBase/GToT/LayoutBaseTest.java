package ch.qos.logback.core;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Unit tests for {@link LayoutBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods declared in LayoutBase.</li>
 *   <li>Typical usage (start/stop lifecycle, header/footer getters‑setters).</li>
 *   <li>Edge cases such as passing {@code null} values.</li>
 *   <li>Idempotence of start/stop.</li>
 * </ul>
 */
public class LayoutBaseTest {

    /**
     * Minimal concrete implementation of {@link LayoutBase} so that we can
     * instantiate it.  The {@code doLayout} method simply returns the supplied
     * event string – this behaviour is irrelevant for the tests that focus on
     * the base class functionality.
     */
    private static class SimpleStringLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return event;
        }
    }

    /**
     * Very small stub implementation of {@link Context}.  Only the methods
     * required for the tests are given meaningful behaviour; the rest throw
     * {@link UnsupportedOperationException}.
     */
    private static class StubContext implements Context {

        private final PropertyContainer propertyContainer = new PropertyContainer() {
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        };

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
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

    /*** 1. Lifecycle methods ***/

    @Test
    public void testStartStopLifecycle() {
        SimpleStringLayout layout = new SimpleStringLayout();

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

    /*** 2. Context handling ***/

    @Test
    public void testSetAndGetContext() {
        SimpleStringLayout layout = new SimpleStringLayout();
        StubContext ctx = new StubContext();

        // initially null
        assertNull(layout.getContext());

        // set a context and retrieve it
        layout.setContext(ctx);
        assertSame(ctx, layout.getContext());

        // setting null clears the reference
        layout.setContext(null);
        assertNull(layout.getContext());
    }

    /*** 3. Header / Footer getters and setters – normal values ***/

    @Test
    public void testHeaderFooterSettersAndGetters() {
        SimpleStringLayout layout = new SimpleStringLayout();

        layout.setFileHeader("FILE_HDR");
        layout.setFileFooter("FILE_FTR");
        layout.setPresentationHeader("PRES_HDR");
        layout.setPresentationFooter("PRES_FTR");

        assertEquals("FILE_HDR", layout.getFileHeader());
        assertEquals("FILE_FTR", layout.getFileFooter());
        assertEquals("PRES_HDR", layout.getPresentationHeader());
        assertEquals("PRES_FTR", layout.getPresentationFooter());
    }

    /*** 4. Edge cases – setting null values ***/

    @Test
    public void testHeaderFooterSettersWithNull() {
        SimpleStringLayout layout = new SimpleStringLayout();

        // set null explicitly
        layout.setFileHeader(null);
        layout.setFileFooter(null);
        layout.setPresentationHeader(null);
        layout.setPresentationFooter(null);

        // getters should return null (the default state)
        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());
    }

    /*** 5. Content type – constant value ***/

    @Test
    public void testGetContentType() {
        SimpleStringLayout layout = new SimpleStringLayout();

        // The contract specifies "text/plain"
        assertEquals("text/plain", layout.getContentType());

        // Changing other fields must not affect content type
        layout.setFileHeader("X");
        layout.start();
        assertEquals("text/plain", layout.getContentType());
    }

    /*** 6. Combined typical usage scenario ***/

    @Test
    public void testTypicalUsageSequence() {
        SimpleStringLayout layout = new SimpleStringLayout();
        StubContext ctx = new StubContext();

        // configure
        layout.setContext(ctx);
        layout.setFileHeader("Header");
        layout.setFileFooter("Footer");
        layout.setPresentationHeader("PresHeader");
        layout.setPresentationFooter("PresFooter");

        // start lifecycle
        layout.start();
        assertTrue(layout.isStarted());

        // verify getters after start
        assertThat(layout.getFileHeader(), is("Header"));
        assertThat(layout.getFileFooter(), is("Footer"));
        assertThat(layout.getPresentationHeader(), is("PresHeader"));
        assertThat(layout.getPresentationFooter(), is("PresFooter"));
        assertThat(layout.getContentType(), is("text/plain"));

        // stop lifecycle
        layout.stop();
        assertFalse(layout.isStarted());
    }
}
