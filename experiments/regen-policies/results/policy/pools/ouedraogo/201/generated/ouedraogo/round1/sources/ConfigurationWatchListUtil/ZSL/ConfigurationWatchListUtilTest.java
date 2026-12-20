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
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;

public class ConfigurationWatchListUtilTest {

    /** --------------------------------------------------------------------
     *  Minimal in‑memory implementation of {@link Context} that stores objects,
     *  properties and a simple {@link StatusManager}.
     *  -------------------------------------------------------------------- */
    private static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        // ---------- Context methods -------------------------------------------------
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
            return "test-context";
        }

        @Override
        public void setName(String name) {
            // no‑op for test
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return null; // not needed for these tests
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
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /** --------------------------------------------------------------------
     *  Very small {@link StatusManager} implementation that only records added
     *  {@link Status} objects.
     *  -------------------------------------------------------------------- */
    private static class TestStatusManager implements StatusManager {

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
            return false;
        }

        @Override
        public void remove(StatusListener listener) {
            // no‑op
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

    // -------------------------------------------------------------------------
    //  Helper methods for the tests
    // -------------------------------------------------------------------------

    private URL fileUrl(String path) throws Exception {
        // Ensure a proper absolute file URL (platform‑independent)
        return new URL("file", null, path);
    }

    private URL httpUrl(String host, String file) throws Exception {
        return new URL("http", host, file);
    }

    private URL ftpUrl(String host, String file) throws Exception {
        return new URL("ftp", host, file);
    }

    private List<Status> getInfoStatuses(TestContext ctx) {
        List<Status> infos = new ArrayList<>();
        for (Status s : ctx.getStatusManager().getCopyOfStatusList()) {
            if (s instanceof InfoStatus) {
                infos.add(s);
            }
        }
        return infos;
    }

    private List<Status> getWarnStatuses(TestContext ctx) {
        List<Status> warns = new ArrayList<>();
        for (Status s : ctx.getStatusManager().getCopyOfStatusList()) {
            if (s instanceof WarnStatus) {
                warns.add(s);
            }
        }
        return warns;
    }

    // -------------------------------------------------------------------------
    //  Tests
    // -------------------------------------------------------------------------

    @Test
    public void testRegisterConfigurationWatchList() throws Exception {
        TestContext ctx = new TestContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);
        Object stored = ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("CWL should be stored under the expected key", cwl, stored);
    }

    @Test
    public void testSetMainWatchURLCreatesCWLWhenMissing() throws Exception {
        TestContext ctx = new TestContext();
        URL url = fileUrl("/tmp/main.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, url);

        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertNotNull("CWL should have been created", cwl);
        assertEquals("Main URL must be the one we set", url, cwl.getMainURL());
    }

    @Test
    public void testSetMainWatchURLClearsExistingWatchList() throws Exception {
        TestContext ctx = new TestContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        // Populate watch list with a dummy URL
        URL dummy = fileUrl("/tmp/dummy.xml");
        cwl.addToWatchList(dummy);
        assertFalse("Watch list should contain the dummy entry before clear",
                cwl.getCopyOfFileWatchList().isEmpty());

        // Now set a new main URL – this should clear the watch list
        URL newMain = fileUrl("/tmp/main.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, newMain);

        assertEquals("Main URL must be updated", newMain, cwl.getMainURL());
        assertTrue("Watch list must be cleared after setMainWatchURL",
                cwl.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testWatchPredicateFulfilledWhenNoCWL() throws Exception {
        TestContext ctx = new TestContext();
        assertFalse("Predicate should be false when no CWL is present",
                ConfigurationWatchListUtil.watchPredicateFulfilled(ctx));
    }

    @Test
    public void testWatchPredicateFulfilledDelegatesToCWL() throws Exception {
        TestContext ctx = new TestContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        // No watchable files yet → predicate should be false
        assertFalse(ConfigurationWatchListUtil.watchPredicateFulfilled(ctx));

        // Add a watchable file
        URL file = fileUrl("/tmp/watchable.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, file);
        // After adding, predicate should be true (at least one watchable file)
        assertTrue(ConfigurationWatchListUtil.watchPredicateFulfilled(ctx));
    }

    @Test
    public void testGetMainWatchURLWhenNoCWL() throws Exception {
        TestContext ctx = new TestContext();
        assertNull("Should return null when CWL is missing",
                ConfigurationWatchListUtil.getMainWatchURL(ctx));
    }

    @Test
    public void testAddToWatchListWithExistingCWLAndWatchableProtocol() throws Exception {
        TestContext ctx = new TestContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL url = fileUrl("/tmp/config.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, url);

        // Verify that the URL was added to the CWL
        assertTrue("CWL should contain the added URL",
                cwl.getCopyOfFileWatchList().stream()
                        .anyMatch(f -> f.toURI().toString().equals(url.toString())));

        // Verify that an InfoStatus was emitted with the expected message fragment
        List<Status> infos = getInfoStatuses(ctx);
        assertEquals("Exactly one info status should be recorded", 1, infos.size());
        assertTrue("Info message should mention the added URL",
                infos.get(0).getMessage().contains(url.toString()));
    }

    @Test
    public void testAddToWatchListWithNonWatchableProtocol() throws Exception {
        TestContext ctx = new TestContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL ftpUrl = ftpUrl("example.com", "/path/config.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, ftpUrl);

        // The URL must NOT be added to the watch list
        assertTrue("CWL must not contain a non‑watchable URL",
                cwl.getCopyOfFileWatchList().isEmpty());

        // Two info messages are expected (one about not adding, one about allowed protocols)
        List<Status> infos = getInfoStatuses(ctx);
        assertEquals("Two info statuses should be recorded", 2, infos.size());
        assertTrue(infos.get(0).getMessage().contains("Will not add"));
        assertTrue(infos.get(1).getMessage().contains("Only the protocols"));
    }

    @Test
    public void testAddToWatchListCreatesCWLWhenRequestedAndWatchable() throws Exception {
        TestContext ctx = new TestContext();

        URL url = fileUrl("/tmp/autoCreated.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, url, true);

        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertNotNull("CWL should have been auto‑created", cwl);
        assertTrue("CWL should contain the newly added URL",
                cwl.getCopyOfFileWatchList().stream()
                        .anyMatch(f -> f.toURI().toString().equals(url.toString())));

        // Verify an info status about the addition
        List<Status> infos = getInfoStatuses(ctx);
        assertEquals(1, infos.size());
        assertTrue(infos.get(0).getMessage().contains(url.toString()));
    }

    @Test
    public void testAddToWatchListWhenCWLMissingAndCreateCWLFalseAddsWarn() throws Exception {
        TestContext ctx = new TestContext();
        URL url = fileUrl("/tmp/shouldNotCreate.xml");

        ConfigurationWatchListUtil.addToWatchList(ctx, url, false);

        // No CWL must be created
        assertNull("CWL must remain null", ConfigurationWatchListUtil.getConfigurationWatchList(ctx));

        // A warning status should have been emitted
        List<Status> warns = getWarnStatuses(ctx);
        assertEquals("Exactly one warning should be recorded", 1, warns.size());
        assertTrue(warns.get(0).getMessage().contains("Null ConfigurationWatchList"));
    }

    @Test
    public void testAddInfoAndAddWarnDirectlyThroughUtility() throws Exception {
        TestContext ctx = new TestContext();

        // Directly call the package‑private static methods via reflection
        // (they are visible inside the same package, so we can call them directly)
        ConfigurationWatchListUtil.addInfo(ctx, "info message");
        ConfigurationWatchListUtil.addWarn(ctx, "warn message");

        List<Status> infos = getInfoStatuses(ctx);
        List<Status> warns = getWarnStatuses(ctx);

        assertEquals(1, infos.size());
        assertEquals("info message", infos.get(0).getMessage());

        assertEquals(1, warns.size());
        assertEquals("warn message", warns.get(0).getMessage());
    }
}
