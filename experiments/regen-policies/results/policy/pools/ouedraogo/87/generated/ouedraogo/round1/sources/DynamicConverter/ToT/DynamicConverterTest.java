package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Comprehensive JUnit‑4 test suite for {@link DynamicConverter}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Life‑cycle handling (start / stop / isStarted)</li>
 *   <li>Option list handling (null, empty, single, multiple)</li>
 *   <li>Context delegation (setContext / getContext)</li>
 *   <li>Status‑related methods (addStatus, addInfo, addWarn, addError)</li>
 * </ul>
 * No external mocking frameworks are used; concrete stub implementations of
 * {@link Context}, {@link StatusManager} and {@link Status} are provided
 * inside the test class.
 */
public class DynamicConverterTest {

    /* -------------------------------------------------------------
     *  Stub implementations – these are minimal concrete classes that
     *  satisfy the Logback interfaces required by DynamicConverter.
     *  ------------------------------------------------------------- */

    /** Simple {@link Status} implementation used for verification. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;
        private final long timestamp = System.currentTimeMillis();

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel()               { return level; }
        @Override public int getEffectiveLevel()      { return level; }
        @Override public Object getOrigin()           { return null; }
        @Override public String getMessage()          { return message; }
        @Override public Throwable getThrowable()     { return throwable; }
        @Override public long getTimestamp()          { return timestamp; }
        @Override public boolean hasChildren()        { return false; }
        @Override public void add(Status child)       {}
        @Override public boolean remove(Status child){ return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /** Simple {@link StatusManager} that records added {@link Status} objects. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }

        // The remaining methods are not needed for the tests but must be present.
        @Override public int getCount() { return statuses.size(); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public List<Status> getCopyOfStatusList(int level) {
            List<Status> filtered = new ArrayList<>();
            for (Status s : statuses) {
                if (s.getLevel() >= level) {
                    filtered.add(s);
                }
            }
            return filtered;
        }
        @Override public void add(Status status, int level) { add(status); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(0, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(0, msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(1, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(1, msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(2, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(2, msg, ex)); }
    }

    /** Very small {@link Context} implementation used only for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "simple-context";

        @Override public StatusManager getStatusManager()                         { return statusManager; }
        @Override public Object getObject(String key)                             { return objectMap.get(key); }
        @Override public void putObject(String key, Object value)                 { objectMap.put(key, value); }
        @Override public String getProperty(String key)                            { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value)               { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap()                { return new HashMap<>(propertyMap); }
        @Override public String getName()                                          { return name; }
        @Override public void setName(String name)                                 { this.name = name; }
        @Override public long getBirthTime()                                       { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock()                      { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService()   { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService()                      { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component)                       {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator()     { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator seq) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        // Default methods from the interface (removeConfigurationEventListener) are left untouched.
    }

    /** Concrete subclass of {@link DynamicConverter} used for testing. */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override public String convert(Object event) { return "converted:" + event; }
    }

    /* -------------------------------------------------------------
     *  Test cases
     * ------------------------------------------------------------- */

    @Test
    public void testLifecycleStartStop() {
        TestDynamicConverter conv = new TestDynamicConverter();
        assertFalse("Converter should not be started initially", conv.isStarted());

        conv.start();
        assertTrue("Converter should be started after start()", conv.isStarted());

        conv.stop();
        assertFalse("Converter should not be started after stop()", conv.isStarted());
    }

    @Test
    public void testGetFirstOptionVariousScenarios() {
        TestDynamicConverter conv = new TestDynamicConverter();

        // null option list
        assertNull("First option must be null when option list is null", conv.getFirstOption());

        // empty list
        conv.setOptionList(Collections.emptyList());
        assertNull("First option must be null when option list is empty", conv.getFirstOption());

        // single element
        conv.setOptionList(Arrays.asList("only"));
        assertEquals("only", conv.getFirstOption());

        // multiple elements
        conv.setOptionList(Arrays.asList("first", "second", "third"));
        assertEquals("first", conv.getFirstOption());
    }

    @Test
    public void testOptionListReferencePreserved() {
        List<String> list = new ArrayList<>(Arrays.asList("alpha", "beta"));
        TestDynamicConverter conv = new TestDynamicConverter();

        conv.setOptionList(list);
        assertSame("Returned option list should be the same instance that was set",
                list, conv.getOptionList());
    }

    @Test
    public void testContextDelegation() {
        SimpleContext ctx = new SimpleContext();
        TestDynamicConverter conv = new TestDynamicConverter();

        conv.setContext(ctx);
        assertSame("getContext() must return the context that was set", ctx, conv.getContext());
    }

    @Test
    public void testAddStatusDirectly() {
        SimpleContext ctx = new SimpleContext();
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.setContext(ctx);

        SimpleStatus status = new SimpleStatus(0, "direct-status", null);
        conv.addStatus(status);

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertTrue("Status manager must contain the status added via addStatus()", sm.getCopyOfStatusList().contains(status));
    }

    @Test
    public void testAddInfoWarnErrorMethodsRecordStatuses() {
        SimpleContext ctx = new SimpleContext();
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.setContext(ctx);

        // invoke the various convenience methods
        conv.addInfo("info‑msg");
        conv.addInfo("info‑msg‑ex", new RuntimeException("info‑ex"));
        conv.addWarn("warn‑msg");
        conv.addWarn("warn‑msg‑ex", new IllegalStateException("warn‑ex"));
        conv.addError("error‑msg");
        conv.addError("error‑msg‑ex", new Exception("error‑ex"));

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();

        // we added six statuses in total
        assertEquals("Exactly six statuses should have been recorded", 6, sm.getCount());

        // Verify that each message is present (order is not important)
        List<String> messages = new ArrayList<>();
        for (Status s : sm.getCopyOfStatusList()) {
            messages.add(s.getMessage());
        }

        assertThat(messages, hasItems(
                "info‑msg",
                "info‑msg‑ex",
                "warn‑msg",
                "warn‑msg‑ex",
                "error‑msg",
                "error‑msg‑ex"
        ));

        // Verify that levels correspond (INFO=0, WARN=1, ERROR=2)
        Map<String, Integer> expectedLevels = new HashMap<>();
        expectedLevels.put("info‑msg", 0);
        expectedLevels.put("info‑msg‑ex", 0);
        expectedLevels.put("warn‑msg", 1);
        expectedLevels.put("warn‑msg‑ex", 1);
        expectedLevels.put("error‑msg", 2);
        expectedLevels.put("error‑msg‑ex", 2);

        for (Status s : sm.getCopyOfStatusList()) {
            Integer expected = expectedLevels.get(s.getMessage());
            assertNotNull("Unexpected message recorded: " + s.getMessage(), expected);
            assertEquals("Level mismatch for message: " + s.getMessage(),
                    (int) expected, s.getLevel());
        }
    }
}
