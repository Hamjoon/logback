package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.StatusPrinter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBaseTest {

    /** Concrete implementation of the abstract class used only for testing */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    /** Very small Status implementation – only the fields required for the tests are stored */
    private static class SimpleStatus implements Status {
        private final long timestamp;
        private final String message;

        SimpleStatus(String message, long timestamp) {
            this.message = message;
            this.timestamp = timestamp;
        }

        @Override public int getLevel() { return 0; }
        @Override public int getEffectiveLevel() { return 0; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }

        // constants required by the interface
        @Override public int INFO = 0;
        @Override public int WARN = 1;
        @Override public int ERROR = 2;
    }

    private ByteArrayOutputStream baos;
    private PrintStream ps;
    private TestListener listener;

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        ps = new PrintStream(baos, true);
        listener = new TestListener(ps);
    }

    @After
    public void tearDown() {
        ps.close();
    }

    /* -------------------------------------------------
       1.  addStatusEvent – not started → no output
       ------------------------------------------------- */
    @Test
    public void addStatusEvent_whenNotStarted_doesNotPrint() {
        listener.addStatusEvent(new SimpleStatus("msg", System.currentTimeMillis()));
        assertEquals(0, baos.size());
    }

    /* -------------------------------------------------
       2.  addStatusEvent – started, no prefix
       ------------------------------------------------- */
    @Test
    public void addStatusEvent_whenStarted_printsMessageWithoutPrefix() {
        listener.start(); // sets isStarted = true
        listener.addStatusEvent(new SimpleStatus("hello", System.currentTimeMillis()));
        String out = baos.toString();
        assertTrue(out.contains("hello"));
    }

    /* -------------------------------------------------
       3.  addStatusEvent – started, with prefix
       ------------------------------------------------- */
    @Test
    public void addStatusEvent_whenStartedAndPrefix_printsPrefixedMessage() {
        listener.setPrefix("[PREFIX] ");
        listener.start();
        listener.addStatusEvent(new SimpleStatus("world", System.currentTimeMillis()));
        String out = baos.toString();
        assertTrue(out.startsWith("[PREFIX] "));
        assertTrue(out.contains("world"));
    }

    /* -------------------------------------------------
       4.  isElapsedTimeLongerThanThreshold – true / false
       ------------------------------------------------- */
    @Test
    public void isElapsedTimeLongerThanThreshold_behaviour() throws Exception {
        // Use reflection to access the private method
        java.lang.reflect.Method m = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        m.setAccessible(true);

        // elapsed = 50, threshold = 100 → true
        boolean resultTrue = (boolean) m.invoke(listener, 150L, 100L);
        assertTrue(resultTrue);

        // elapsed = 150, threshold = 100 → false
        boolean resultFalse = (boolean) m.invoke(listener, 250L, 100L);
        assertFalse(resultFalse);
    }

    /* -------------------------------------------------
       5.  start – retrospectivePrint with context null
       ------------------------------------------------- */
    @Test
    public void start_withNullContext_doesNotThrow() {
        // No context is set → context == null inside retrospectivePrint()
        listener.start(); // should simply return without NPE
        assertTrue(listener.isStarted());
        // No output expected because there is no context/status manager
        assertEquals(0, baos.size());
    }

    /* -------------------------------------------------
       6.  start – retrospectivePrint prints only recent statuses
       ------------------------------------------------- */
    @Test
    public void start_retrospectivePrint_printsOnlyRecentStatuses() {
        // Prepare a mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockSM = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockSM);

        long now = System.currentTimeMillis();
        SimpleStatus recent = new SimpleStatus("RECENT", now - 10);          // inside default 300ms
        SimpleStatus old    = new SimpleStatus("OLD",    now - 1000);        // outside default 300ms

        List<Status> list = java.util.Arrays.asList(recent, old);
        Mockito.when(mockSM.getCopyOfStatusList()).thenReturn(list);

        listener.setContext(mockContext);
        listener.start(); // triggers retrospectivePrint()

        String out = baos.toString();
        assertTrue("Recent status must be printed", out.contains("RECENT"));
        assertFalse("Old status must NOT be printed", out.contains("OLD"));
    }

    /* -------------------------------------------------
       7.  start – retrospective threshold set to 0 (no retrospective)
       ------------------------------------------------- */
    @Test
    public void start_withZeroRetrospective_doesNotPrintAnyRetrospectiveStatus() {
        // Mock context and status manager with a status that would otherwise be printed
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockSM = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockSM);

        SimpleStatus status = new SimpleStatus("SHOULD_NOT_PRINT", System.currentTimeMillis() - 1);
        Mockito.when(mockSM.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));

        listener.setContext(mockContext);
        listener.setRetrospective(0L); // disables retrospective printing
        listener.start();

        assertEquals(0, baos.size());
    }

    /* -------------------------------------------------
       8.  get/setRetrospective
       ------------------------------------------------- */
    @Test
    public void setAndGetRetrospective_preservesValue() {
        listener.setRetrospective(12345L);
        assertEquals(12345L, listener.getRetrospective());
    }

    /* -------------------------------------------------
       9.  get/setPrefix
       ------------------------------------------------- */
    @Test
    public void setAndGetPrefix_preservesValueIncludingNull() {
        listener.setPrefix("abc");
        assertEquals("abc", listener.getPrefix());

        listener.setPrefix(null);
        assertNull(listener.getPrefix());
    }

    /* -------------------------------------------------
      10.  stop / isStarted
      ------------------------------------------------- */
    @Test
    public void stop_resetsStartedFlag() {
        listener.start();
        assertTrue(listener.isStarted());
        listener.stop();
        assertFalse(listener.isStarted());
    }

    /* -------------------------------------------------
      11.  resetResistant flag
      ------------------------------------------------- */
    @Test
    public void resetResistantFlag_behaviour() {
        assertFalse(listener.isResetResistant()); // default
        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant());
        listener.setResetResistant(false);
        assertFalse(listener.isResetResistant());
    }
}
