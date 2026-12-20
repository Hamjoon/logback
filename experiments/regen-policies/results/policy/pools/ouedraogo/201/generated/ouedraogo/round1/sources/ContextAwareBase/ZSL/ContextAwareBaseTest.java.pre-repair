package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.junit.Before;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextAwareBaseTest {

    /** Simple in‑memory implementation of {@link StatusManager} used only for testing. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) {}

        @Override public void clear() { list.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Very small {@link Context} implementation that only provides a {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager sm = new SimpleStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override public StatusManager getStatusManager() { return sm; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) {}

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private ContextAwareBase subject;
    private SimpleContext context;
    private SimpleStatusManager statusManager;

    @Before
    public void setUp() {
        subject = new ContextAwareBase();
        context = new SimpleContext();
        statusManager = (SimpleStatusManager) context.getStatusManager();
    }

    @Test
    public void testSetAndGetContext() {
        // first set succeeds
        subject.setContext(context);
        assertSame("Context should be the one we set", context, subject.getContext());

        // setting the same instance again is a no‑op
        subject.setContext(context);
        assertSame("Context should remain unchanged after re‑setting same instance", context, subject.getContext());

        // setting a different instance must fail
        Context another = new SimpleContext();
        try {
            subject.setContext(another);
            fail("Expected IllegalStateException when resetting to a different context");
        } catch (IllegalStateException e) {
            assertEquals("Context has been already set", e.getMessage());
        }
    }

    @Test
    public void testGetStatusManagerWhenContextIsNull() {
        assertNull("StatusManager must be null when no context is attached", subject.getStatusManager());
    }

    @Test
    public void testGetStatusManagerWhenContextIsPresent() {
        subject.setContext(context);
        assertSame("StatusManager should be delegated to the attached context",
                statusManager, subject.getStatusManager());
    }

    @Test
    public void testAddStatusWithoutContextEmitsSingleWarning() {
        // capture System.out
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos));

        try {
            // first call – warning should be printed
            subject.addInfo("first message");
            // second call – warning must NOT be printed again
            subject.addWarn("second message");

            String output = baos.toString().trim();
            assertThat("Exactly one warning line should be printed",
                    output,
                    containsString("LOGBACK: No context given for " + subject));
            // Ensure there is only one line
            assertEquals("Only one warning line expected", 1, output.split("\\R").length);
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testAddStatusWithContextForwardsToStatusManager() {
        subject.setContext(context);

        // add a generic status (InfoStatus) directly
        InfoStatus info = new InfoStatus("direct info", subject);
        subject.addStatus(info);

        assertEquals("StatusManager should contain exactly one status", 1, statusManager.getCount());
        Status stored = statusManager.getCopyOfStatusList().get(0);
        assertSame("Stored status must be the one we added", info, stored);
    }

    @Test
    public void testAddInfoCreatesInfoStatusWithCorrectOriginAndMessage() {
        subject.setContext(context);
        String msg = "info message";

        subject.addInfo(msg);

        assertEquals("One status should have been added", 1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue("Stored status must be an InfoStatus", s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
        assertSame("Origin must be the declared origin (this)", subject, s.getOrigin());
    }

    @Test
    public void testAddInfoWithThrowable() {
        subject.setContext(context);
        String msg = "info with exception";
        RuntimeException ex = new RuntimeException("boom");

        subject.addInfo(msg, ex);

        assertEquals(1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
        assertSame(subject, s.getOrigin());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        subject.setContext(context);
        String msg = "warn message";

        subject.addWarn(msg);

        assertEquals(1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
        assertSame(subject, s.getOrigin());
    }

    @Test
    public void testAddWarnWithThrowable() {
        subject.setContext(context);
        String msg = "warn with exception";
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");

        subject.addWarn(msg, ex);

        assertEquals(1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
        assertSame(subject, s.getOrigin());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        subject.setContext(context);
        String msg = "error message";

        subject.addError(msg);

        assertEquals(1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
        assertSame(subject, s.getOrigin());
    }

    @Test
    public void testAddErrorWithThrowable() {
        subject.setContext(context);
        String msg = "error with exception";
        NullPointerException ex = new NullPointerException("null");

        subject.addError(msg, ex);

        assertEquals(1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
        assertSame(subject, s.getOrigin());
    }

    @Test
    public void testDeclaredOriginCanBeOverriddenViaConstructor() {
        // Create a dummy ContextAware to act as declared origin
        ContextAware dummyOrigin = new ContextAwareBase() {};
        ContextAwareBase custom = new ContextAwareBase(dummyOrigin);
        custom.setContext(context);

        custom.addInfo("test");

        assertEquals(1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertSame("Origin must be the object supplied to the constructor", dummyOrigin, s.getOrigin());
    }
}
