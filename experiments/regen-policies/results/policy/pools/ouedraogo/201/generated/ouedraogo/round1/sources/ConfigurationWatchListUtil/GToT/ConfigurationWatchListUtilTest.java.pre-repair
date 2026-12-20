package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.URL;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Test suite for {@link ConfigurationWatchListUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic functional behaviour of each public method</li>
 *   <li>edge‑cases such as missing ConfigurationWatchList, non‑watchable protocols,
 *       null contexts and the creation flag for watch lists</li>
 *   <li>verification that informational and warning statuses are correctly recorded</li>
 * </ul>
 */
public class ConfigurationWatchListUtilTest {

    /** Simple in‑memory {@link Context} implementation used by the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        // -----------------------------------------------------------------
        // The remaining methods of the Context interface are not needed for
        // the current test suite.  They are implemented as no‑ops or simple
        // stubs to satisfy the contract.
        // -----------------------------------------------------------------
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that only records added statuses. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public int getCount() { return statusList.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statusList.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    // -----------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------
    private ConfigurationWatchList getCWLFromContext(Context ctx) {
        return (ConfigurationWatchList) ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    private List<Status> getStatuses(Context ctx) {
        return ctx.getStatusManager().getCopyOfStatusList();
    }

    // -----------------------------------------------------------------
    // Tests for public API
    // -----------------------------------------------------------------

    @Test
    public void testRegisterConfigurationWatchList() {
        Context ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);

        Object stored = ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The watch list should be stored under the correct key", cwl, stored);
    }

    @Test
    public void testSetMainWatchURLCreatesWatchListWhenMissing() throws Exception {
        Context ctx = new SimpleContext();
        URL url = new URL("file:/tmp/main.xml");

        // No watch list present yet
        assertNull(getCWLFromContext(ctx));

        ConfigurationWatchListUtil.setMainWatchURL(ctx, url);

        ConfigurationWatchList cwl = getCWLFromContext(ctx);
        assertNotNull("A ConfigurationWatchList should be created automatically", cwl);
        assertEquals("Main URL must be set on the watch list", url, cwl.getMainURL());
    }

    @Test
    public void testSetMainWatchURLClearsExistingWatchList() throws Exception {
        Context ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        cwl.addToWatchList(new URL("file:/tmp/old.xml"));
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);

        URL newUrl = new URL("file:/tmp/new.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, newUrl);

        // The same instance should be kept (no new instance created)
        assertSame(cwl, getCWLFromContext(ctx));
        // The list must be cleared
        assertTrue("Watch list should be cleared before setting new main URL", cwl.getCopyOfFileWatchList().isEmpty());
        // And the new main URL must be stored
        assertEquals(newUrl, cwl.getMainURL());
    }

    @Test
    public void testWatchPredicateFulfilledWhenNoWatchList() {
        Context ctx = new SimpleContext();
        assertFalse("Predicate should be false when no watch list is present",
                ConfigurationWatchListUtil.watchPredicateFulfilled(ctx));
    }

    @Test
    public void testGetMainWatchURLWhenAbsentReturnsNull() {
        Context ctx = new SimpleContext();
        assertNull("Should return null when there is no watch list",
                ConfigurationWatchListUtil.getMainWatchURL(ctx));
    }

    @Test
    public void testAddToWatchListWithExistingWatchListAndWatchableProtocol() throws Exception {
        Context ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);

        URL fileUrl = new URL("file:/tmp/config.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, fileUrl);

        List<java.io.File> files = cwl.getCopyOfFileWatchList();
        assertEquals(1, files.size());
        assertEquals("config.xml", files.get(0).getName());
    }

    @Test
    public void testAddToWatchListCreatesWatchListWhenFlagTrueAndProtocolWatchable() throws Exception {
        Context ctx = new SimpleContext();
        assertNull(getCWLFromContext(ctx));

        URL fileUrl = new URL("file:/tmp/created.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, fileUrl, true);

        ConfigurationWatchList cwl = getCWLFromContext(ctx);
        assertNotNull("Watch list should be created because flag is true and protocol is watchable", cwl);
        assertEquals(1, cwl.getCopyOfFileWatchList().size());
    }

    @Test
    public void testAddToWatchListDoesNotCreateWhenFlagFalseAddsWarnStatus() throws Exception {
        Context ctx = new SimpleContext();
        URL fileUrl = new URL("file:/tmp/nowatch.xml");

        ConfigurationWatchListUtil.addToWatchList(ctx, fileUrl, false);

        // No watch list should be created
        assertNull(getCWLFromContext(ctx));

        // A WarnStatus must have been recorded
        List<Status> statuses = getStatuses(ctx);
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue("Status should be a WarnStatus", s instanceof WarnStatus);
        assertThat(s.getMessage(), Matchers.containsString("Null ConfigurationWatchList"));
    }

    @Test
    public void testAddToWatchListWithNonWatchableProtocolAddsInfoButNotToList() throws Exception {
        Context ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);

        URL ftpUrl = new URL("ftp://example.com/config.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, ftpUrl);

        // The file watch list must stay empty
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty());

        // Two informational messages are expected (see implementation)
        List<Status> statuses = getStatuses(ctx);
        assertEquals(2, statuses.size());
        assertTrue(statuses.get(0) instanceof InfoStatus);
        assertThat(statuses.get(0).getMessage(), Matchers.containsString("Will not add"));
        assertTrue(statuses.get(1) instanceof InfoStatus);
        assertThat(statuses.get(1).getMessage(), Matchers.containsString("Only the protocols"));
    }

    @Test
    public void testAddInfoAndAddWarnProduceCorrectStatusTypes() {
        Context ctx = new SimpleContext();

        ConfigurationWatchListUtil.addInfo(ctx, "information test");
        ConfigurationWatchListUtil.addWarn(ctx, "warning test");

        List<Status> statuses = getStatuses(ctx);
        assertEquals(2, statuses.size());

        Status info = statuses.get(0);
        Status warn = statuses.get(1);

        assertTrue(info instanceof InfoStatus);
        assertEquals("information test", info.getMessage());

        assertTrue(warn instanceof WarnStatus);
        assertEquals("warning test", warn.getMessage());
    }

    @Test
    public void testAddInfoWithNullContextDoesNotThrow() {
        // This is a defensive test – the method should simply return.
        ConfigurationWatchListUtil.addInfo(null, "msg");
        // No exception means success.
    }

    @Test
    public void testAddWarnWithNullContextDoesNotThrow() {
        ConfigurationWatchListUtil.addWarn(null, "msg");
        // No exception – pass.
    }

    // -----------------------------------------------------------------
    // Additional sanity checks for the private helper (indirectly)
    // -----------------------------------------------------------------

    @Test
    public void testGetConfigurationWatchListReturnsStoredInstance() {
        Context ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);

        ConfigurationWatchList retrieved = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertSame(cwl, retrieved);
    }
}
