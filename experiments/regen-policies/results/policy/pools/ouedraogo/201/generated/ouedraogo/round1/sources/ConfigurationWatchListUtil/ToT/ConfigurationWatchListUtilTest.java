package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Before;
import org.junit.Test;

import java.net.URL;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtilTest {

    /** Simple in‑memory implementation of {@link Context}. Only the methods required by the tests are implemented. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        // ---------- Context methods needed for the tests ----------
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

        // ---------- Stub / no‑op implementations for the remaining methods ----------
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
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

    /** Simple in‑memory implementation of {@link StatusManager}. */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public int getCount() { return statusList.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statusList.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
    }

    // -----------------------------------------------------------------------
    // registerConfigurationWatchList
    // -----------------------------------------------------------------------
    @Test
    public void registerConfigurationWatchList_putsCwlIntoContext() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ConfigurationWatchListUtil.registerConfigurationWatchList(context, cwl);
        Object stored = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The stored object must be the same ConfigurationWatchList instance", cwl, stored);
    }

    // -----------------------------------------------------------------------
    // setMainWatchURL – creation path
    // -----------------------------------------------------------------------
    @Test
    public void setMainWatchURL_createsNewCwlWhenMissing_andSetsMainUrl() throws Exception {
        assertNull("No CWL should exist before the call", ConfigurationWatchListUtil.getConfigurationWatchList(context));
        URL mainUrl = new URL("file:/tmp/main.xml");
        ConfigurationWatchListUtil.setMainWatchURL(context, mainUrl);
        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertNotNull("CWL must have been created", cwl);
        assertEquals("Main URL must be stored", mainUrl, cwl.getMainURL());
    }

    // -----------------------------------------------------------------------
    // setMainWatchURL – replacement path (existing CWL)
    // -----------------------------------------------------------------------
    @Test
    public void setMainWatchURL_clearsExistingCwlBeforeSetting() throws Exception {
        // Prepare a CWL with a dummy entry
        ConfigurationWatchList existing = new ConfigurationWatchList();
        existing.setContext(context);
        existing.addToWatchList(new URL("file:/tmp/old.xml"));
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, existing);
        assertFalse("Pre‑condition: watch list must not be empty", existing.emptyWatchLists());

        URL newMain = new URL("file:/tmp/newMain.xml");
        ConfigurationWatchListUtil.setMainWatchURL(context, newMain);

        ConfigurationWatchList after = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertSame("The same CWL instance should be reused", existing, after);
        assertTrue("CWL must be cleared, i.e. watch list empty", after.emptyWatchLists());
        assertEquals("Main URL must be the new one", newMain, after.getMainURL());
    }

    // -----------------------------------------------------------------------
    // watchPredicateFulfilled – no CWL
    // -----------------------------------------------------------------------
    @Test
    public void watchPredicateFulfilled_returnsFalseWhenNoCwl() {
        assertFalse(ConfigurationWatchListUtil.watchPredicateFulfilled(context));
    }

    // -----------------------------------------------------------------------
    // watchPredicateFulfilled – with CWL
    // -----------------------------------------------------------------------
    @Test
    public void watchPredicateFulfilled_delegatesToCwl() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(context);
        // No watchable files -> predicate should be false
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);
        assertFalse(ConfigurationWatchListUtil.watchPredicateFulfilled(context));

        // Add a watchable file – predicate becomes true (implementation dependent,
        // but the public method should reflect the underlying state)
        cwl.addToWatchList(new URL("file:/tmp/any.xml"));
        assertTrue(ConfigurationWatchListUtil.watchPredicateFulfilled(context));
    }

    // -----------------------------------------------------------------------
    // getMainWatchURL – missing CWL
    // -----------------------------------------------------------------------
    @Test
    public void getMainWatchURL_returnsNullWhenNoCwl() {
        assertNull(ConfigurationWatchListUtil.getMainWatchURL(context));
    }

    // -----------------------------------------------------------------------
    // getMainWatchURL – present CWL
    // -----------------------------------------------------------------------
    @Test
    public void getMainWatchURL_returnsStoredUrl() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL url = new URL("file:/tmp/main2.xml");
        cwl.setMainURL(url);
        cwl.setContext(context);
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);
        assertEquals(url, ConfigurationWatchListUtil.getMainWatchURL(context));
    }

    // -----------------------------------------------------------------------
    // addToWatchList – createCWL = false, CWL missing → warning status
    // -----------------------------------------------------------------------
    @Test
    public void addToWatchList_withoutCreateCwlAndMissingCwl_addsWarnStatus() throws Exception {
        URL url = new URL("file:/tmp/config.xml");
        ConfigurationWatchListUtil.addToWatchList(context, url, false);
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, statuses.size());
        Status s = statuses.get(0);
        assertTrue("Status must be a WarnStatus", s instanceof WarnStatus);
        assertTrue("Message must mention the URL", s.getMessage().contains(url.toString()));
    }

    // -----------------------------------------------------------------------
    // addToWatchList – createCWL = true, watchable protocol → CWL created & URL added
    // -----------------------------------------------------------------------
    @Test
    public void addToWatchList_withCreateCwlAndWatchableProtocol_createsCwlAndAddsUrl() throws Exception {
        URL url = new URL("file:/tmp/watchable.xml");
        ConfigurationWatchListUtil.addToWatchList(context, url, true);
        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertNotNull("CWL should have been created", cwl);
        assertFalse("Watch list must contain the URL (i.e. not empty)", cwl.emptyWatchLists());
        // Verify that an INFO status was emitted about the addition
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof InfoStatus);
        assertTrue(statuses.get(0).getMessage().contains(url.toString()));
    }

    // -----------------------------------------------------------------------
    // addToWatchList – non‑watchable protocol → only INFO messages, no addition
    // -----------------------------------------------------------------------
    @Test
    public void addToWatchList_nonWatchableProtocol_logsInfoAndDoesNotAdd() throws Exception {
        // First create a CWL so that we are not in the “null CWL” path
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(context);
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL url = new URL("ftp://example.com/config.xml"); // ftp is not watchable
        ConfigurationWatchListUtil.addToWatchList(context, url, false);

        // CWL must stay empty
        assertTrue("Watch list must remain empty for non‑watchable protocol", cwl.emptyWatchLists());

        // Two INFO messages are expected (one about not adding, one about supported protocols)
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals(2, statuses.size());
        assertTrue(statuses.get(0) instanceof InfoStatus);
        assertTrue(statuses.get(0).getMessage().contains("Will not add"));
        assertTrue(statuses.get(1).getMessage().contains("Only the protocols"));
    }

    // -----------------------------------------------------------------------
    // addInfo and addWarn – direct invocation
    // -----------------------------------------------------------------------
    @Test
    public void addInfo_andAddWarn_addCorrespondingStatusTypes() {
        ConfigurationWatchListUtil.addInfo(context, "info message");
        ConfigurationWatchListUtil.addWarn(context, "warn message");

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals(2, statuses.size());

        Status info = statuses.get(0);
        Status warn = statuses.get(1);

        assertTrue(info instanceof InfoStatus);
        assertEquals("info message", info.getMessage());

        assertTrue(warn instanceof WarnStatus);
        assertEquals("warn message", warn.getMessage());
    }

    // -----------------------------------------------------------------------
    // addStatus – null context should not throw and should print to stdout
    // -----------------------------------------------------------------------
    @Test
    public void addStatus_withNullContext_doesNotThrowAndWritesToStdout() {
        // Capture System.out
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(out));

        try {
            ConfigurationWatchListUtil.addStatus(null, new InfoStatus("msg", this));
        } finally {
            System.setOut(originalOut);
        }

        String printed = out.toString().trim();
        assertTrue("Expected a message about null context", printed.contains("Null context"));
    }

    // -----------------------------------------------------------------------
    // getConfigurationWatchList – simple retrieval test
    // -----------------------------------------------------------------------
    @Test
    public void getConfigurationWatchList_returnsStoredInstance() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);
        assertSame(cwl, ConfigurationWatchListUtil.getConfigurationWatchList(context));
    }

    // -----------------------------------------------------------------------
    // registerNewConfigurationWatchListWithContext – indirect test via addToWatchList
    // -----------------------------------------------------------------------
    @Test
    public void addToWatchList_createsCwlViaPrivateHelperWhenRequested() throws Exception {
        URL url = new URL("file:/tmp/autoCreate.xml");
        // No CWL present yet, but we ask the util to create one
        ConfigurationWatchListUtil.addToWatchList(context, url, true);
        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertNotNull("CWL must have been created by the private helper", cwl);
        assertFalse("The newly created CWL must contain the URL", cwl.emptyWatchLists());
    }
}
