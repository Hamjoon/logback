package ch.qos.logback.core.spi;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ContextAwareImplTest {

    /* --------------------------------------------------------------------- */
    /* Helper implementations                                                 */
    /* --------------------------------------------------------------------- */

    /** Very small in‑memory {@link StatusManager} used only for the tests. */
    static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        @Override
        public int getCount() {
            return statusList.size();
        }

        @Override
        public boolean add(StatusListener listener) {
            // not needed for the tests
            return true;
        }

        @Override
        public void remove(StatusListener listener) {
            // not needed for the tests
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    /** Minimal {@link Context} implementation – only the parts needed for the tests. */
    static class SimpleContext implements Context {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "SimpleContext";
        private SequenceNumberGenerator seqGen;
        private final Object configurationLock = new Object();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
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
        public Object getConfigurationLock() {
            return configurationLock;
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
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op for test
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op for test
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return seqGen;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.seqGen = sequenceNumberGenerator;
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op for test
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op for test
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test fixtures                                                          */
    /* --------------------------------------------------------------------- */

    private ByteArrayOutputStream sysOutCapture;
    private PrintStream originalSysOut;

    @Before
    public void setUpSystemOutCapture() {
        originalSysOut = System.out;
        sysOutCapture = new ByteArrayOutputStream();
        System.setOut(new PrintStream(sysOutCapture));
    }

    @After
    public void restoreSystemOut() {
        System.setOut(originalSysOut);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for context handling                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetContextWhenInitiallyNull() {
        ContextAwareImpl ca = new ContextAwareImpl(null, "origin");
        SimpleContext ctx = new SimpleContext();

        // first set – should succeed
        ca.setContext(ctx);
        assertSame("Context should be stored after first setContext()", ctx, ca.getContext());

        // setting the same instance again must be a no‑op and must not throw
        ca.setContext(ctx);
        assertSame("Context should stay the same after re‑setting with identical instance", ctx, ca.getContext());
    }

    @Test
    public void testSetContextWithDifferentInstanceThrows() {
        SimpleContext first = new SimpleContext();
        SimpleContext second = new SimpleContext();

        ContextAwareImpl ca = new ContextAwareImpl(first, "origin");

        try {
            ca.setContext(second);
            fail("Expected IllegalStateException when setting a different Context instance");
        } catch (IllegalStateException e) {
            // expected
            assertThat(e.getMessage(), containsString("Context has been already set"));
        }
    }

    @Test
    public void testGetStatusManagerReturnsNullWhenNoContext() {
        ContextAwareImpl ca = new ContextAwareImpl(null, "origin");
        assertNull("getStatusManager() must return null when context is null", ca.getStatusManager());
    }

    @Test
    public void testGetStatusManagerReturnsContextManagerWhenContextPresent() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin");
        assertSame("getStatusManager() must delegate to the underlying Context", ctx.getStatusManager(), ca.getStatusManager());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for addStatus / no‑context warning                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddStatusWithNullContextPrintsWarningOnlyOnce() {
        ContextAwareImpl ca = new ContextAwareImpl(null, "origin");

        // first call – warning should be printed
        ca.addInfo("first message");
        String outFirst = sysOutCapture.toString().trim();
        assertThat(outFirst, containsString("LOGBACK: No context given for"));

        // reset capture and call again – no further warning expected
        sysOutCapture.reset();
        ca.addInfo("second message");
        String outSecond = sysOutCapture.toString().trim();
        assertTrue("No warning should be printed after the first call", outSecond.isEmpty());
    }

    @Test
    public void testAddStatusWithValidContextAddsToStatusManager() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin");

        // add a generic Status (using InfoStatus as a concrete subclass)
        InfoStatus info = new InfoStatus("generic info", "origin");
        ca.addStatus(info);

        List<Status> stored = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been stored", 1, stored.size());
        assertSame("Stored status must be the same instance that was added", info, stored.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for the convenience methods (addInfo / addWarn / addError)      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddInfoCreatesInfoStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "myOrigin");

        ca.addInfo("info message");

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());

        Status s = list.get(0);
        assertTrue("Status must be an InfoStatus", s instanceof InfoStatus);
        assertEquals("Message must be preserved", "info message", s.getMessage());
        assertEquals("Origin must be the one supplied to ContextAwareImpl", "myOrigin", s.getOrigin());
        assertNull("Throwable must be null when not supplied", s.getThrowable());
    }

    @Test
    public void testAddInfoWithThrowableCreatesInfoStatusWithThrowable() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, this);

        RuntimeException ex = new RuntimeException("boom");
        ca.addInfo("info with ex", ex);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());

        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("info with ex", s.getMessage());
        assertSame(this, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, 12345);

        ca.addWarn("warning");

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());

        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warning", s.getMessage());
        assertEquals(12345, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddWarnWithThrowableCreatesWarnStatusWithThrowable() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, new Object());

        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        ca.addWarn("warn with ex", ex);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());

        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn with ex", s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "errorOrigin");

        ca.addError("error occurred");

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());

        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error occurred", s.getMessage());
        assertEquals("errorOrigin", s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddErrorWithThrowableCreatesErrorStatusWithThrowable() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, this);

        NullPointerException npe = new NullPointerException("null");
        ca.addError("error with ex", npe);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());

        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error with ex", s.getMessage());
        assertSame(this, s.getOrigin());
        assertSame(npe, s.getThrowable());
    }

    /* --------------------------------------------------------------------- */
    /* Additional sanity checks                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMultipleStatusesAccumulateInManager() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin");

        ca.addInfo("first");
        ca.addWarn("second");
        ca.addError("third");

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(3, list.size());
        assertThat(list, contains(
                instanceOf(InfoStatus.class),
                instanceOf(WarnStatus.class),
                instanceOf(ErrorStatus.class)
        ));
    }
}
