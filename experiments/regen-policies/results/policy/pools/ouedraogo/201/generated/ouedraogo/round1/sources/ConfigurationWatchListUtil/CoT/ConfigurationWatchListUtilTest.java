package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchListUtilTest {

    /* -----------------------------------------------------------
     * Simple in‑memory implementations of Context and StatusManager
     * ----------------------------------------------------------- */

    /** Minimal Context implementation needed for the tests. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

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

        // -----------------------------------------------------------------
        // The remaining Context methods are not used by the utility class.
        // They are implemented as no‑ops or simple delegations.
        // -----------------------------------------------------------------
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Minimal StatusManager that records added Status objects. */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public int getCount() { return statusList.size(); }
        @Override public boolean add(ch.qos.logback.core.status.StatusListener listener) { return false; }
        @Override public void remove(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void clear() { statusList.clear(); }
        @Override public List<ch.qos.logback.core.status.StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /* -----------------------------------------------------------
     * Helper methods for the tests
     * ----------------------------------------------------------- */

    private ConfigurationWatchList getCWLFromContext(Context ctx) {
        return (ConfigurationWatchList) ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }

    private URL url(String spec) throws MalformedURLException {
        return new URL(spec);
    }

    /* -----------------------------------------------------------
     * 1. registerConfigurationWatchList
     * ----------------------------------------------------------- */
    @Test
    public void testRegisterConfigurationWatchList() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);

        Object stored = ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("CWL must be stored under the proper key", cwl, stored);
    }

    /* -----------------------------------------------------------
     * 2. setMainWatchURL – when no CWL exists
     * ----------------------------------------------------------- */
    @Test
    public void testSetMainWatchURLCreatesCWLWhenMissing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        URL mainUrl = url("file:/tmp/main.xml");

        // No CWL present yet
        assertNull(getCWLFromContext(ctx));

        ConfigurationWatchListUtil.setMainWatchURL(ctx, mainUrl);

        ConfigurationWatchList cwl = getCWLFromContext(ctx);
        assertNotNull("CWL should be created automatically", cwl);
        assertEquals("Main URL must be set", mainUrl, cwl.getMainURL());
    }

    /* -----------------------------------------------------------
     * 3. setMainWatchURL – when a CWL already exists (should be cleared)
     * ----------------------------------------------------------- */
    @Test
    public void testSetMainWatchURLClearsExistingCWL() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        // Populate CWL with a dummy watchable URL
        URL dummy = url("file:/tmp/dummy.xml");
        cwl.addToWatchList(dummy);
        assertFalse("CWL should not be empty before setMainWatchURL", cwl.emptyWatchLists());

        URL newMain = url("file:/tmp/newMain.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, newMain);

        // Same instance must be retained
        assertSame("CWL instance must stay the same", cwl, getCWLFromContext(ctx));
        // List must have been cleared
        assertTrue("CWL must be empty after clear()", cwl.emptyWatchLists());
        // Main URL must be updated
        assertEquals(newMain, cwl.getMainURL());
    }

    /* -----------------------------------------------------------
     * 4. watchPredicateFulfilled
     * ----------------------------------------------------------- */
    @Test
    public void testWatchPredicateFulfilledWhenNoCWL() {
        SimpleContext ctx = new SimpleContext();
        assertFalse(ConfigurationWatchListUtil.watchPredicateFulfilled(ctx));
    }

    @Test
    public void testWatchPredicateFulfilledDelegatesToCWL() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        // With a fresh CWL the predicate is expected to be false (no watchable files)
        boolean result = ConfigurationWatchListUtil.watchPredicateFulfilled(ctx);
        assertEquals(cwl.watchPredicateFulfilled(), result);
    }

    /* -----------------------------------------------------------
     * 5. getMainWatchURL
     * ----------------------------------------------------------- */
    @Test
    public void testGetMainWatchURLWhenMissing() {
        SimpleContext ctx = new SimpleContext();
        assertNull(ConfigurationWatchListUtil.getMainWatchURL(ctx));
    }

    @Test
    public void testGetMainWatchURLReturnsStoredValue() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL main = url("file:/tmp/main.xml");
        cwl.setMainURL(main);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        assertEquals(main, ConfigurationWatchListUtil.getMainWatchURL(ctx));
    }

    /* -----------------------------------------------------------
     * 6. addToWatchList – overload (delegates to three‑arg version)
     * ----------------------------------------------------------- */
    @Test
    public void testAddToWatchListDelegatesToThreeArgMethod() throws Exception {
        SimpleContext ctx = new SimpleContext();
        URL url = url("file:/tmp/a.xml");

        // Spy on the three‑arg method via reflection is overkill; instead we verify the observable side‑effects.
        ConfigurationWatchListUtil.addToWatchList(ctx, url); // createCWL = false

        // No CWL -> warning status should be added, and no CWL created.
        assertNull(getCWLFromContext(ctx));
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, hasItem(is(instanceOf(WarnStatus.class))));
        assertThat(statuses.get(0).getMessage(), containsString("Null ConfigurationWatchList"));
    }

    /* -----------------------------------------------------------
     * 7. addToWatchList – createCWL = true, watchable protocol
     * ----------------------------------------------------------- */
    @Test
    public void testAddToWatchListCreatesCWLAndAddsWatchableURL() throws Exception {
        SimpleContext ctx = new SimpleContext();
        URL url = url("file:/tmp/watchable.xml");

        ConfigurationWatchListUtil.addToWatchList(ctx, url, true);

        ConfigurationWatchList cwl = getCWLFromContext(ctx);
        assertNotNull("CWL should have been created", cwl);
        assertThat(cwl.getCopyOfFileWatchList(), hasSize(1));
        assertEquals(url, cwl.getCopyOfFileWatchList().get(0).toURI().toURL());

        // An InfoStatus must have been recorded.
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, hasItem(is(instanceOf(InfoStatus.class))));
        assertThat(statuses.get(0).getMessage(), containsString("Will add"));
    }

    /* -----------------------------------------------------------
     * 8. addToWatchList – createCWL = false, no existing CWL
     * ----------------------------------------------------------- */
    @Test
    public void testAddToWatchListNoCWLAndCreateFlagFalseAddsWarnStatus() throws Exception {
        SimpleContext ctx = new SimpleContext();
        URL url = url("file:/tmp/any.xml");

        ConfigurationWatchListUtil.addToWatchList(ctx, url, false);

        assertNull("CWL must stay null", getCWLFromContext(ctx));
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, hasItem(is(instanceOf(WarnStatus.class))));
        assertThat(statuses.get(0).getMessage(), containsString("Null ConfigurationWatchList"));
    }

    /* -----------------------------------------------------------
     * 9. addToWatchList – existing CWL, watchable protocol
     * ----------------------------------------------------------- */
    @Test
    public void testAddToWatchListExistingCWLWatchableProtocol() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL url = url("http://example.com/config.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, url, false);

        // URL should be added (protocol http is watchable)
        assertThat(cwl.getCopyOfFileWatchList(), hasSize(1));
        // Verify status messages
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, hasItem(is(instanceOf(InfoStatus.class))));
        assertThat(statuses.get(0).getMessage(), containsString("Will add"));
    }

    /* -----------------------------------------------------------
     * 10. addToWatchList – existing CWL, non‑watchable protocol
     * ----------------------------------------------------------- */
    @Test
    public void testAddToWatchListExistingCWLNonWatchableProtocol() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL url = url("ftp://example.com/config.xml"); // ftp is not watchable
        ConfigurationWatchListUtil.addToWatchList(ctx, url, false);

        // No file should be added
        assertTrue("CWL file list must stay empty for non‑watchable protocol", cwl.getCopyOfFileWatchList().isEmpty());

        // Two InfoStatus messages are expected (one for “Will not add …”, another for the protocol list)
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        long infoCount = statuses.stream().filter(s -> s instanceof InfoStatus).count();
        assertEquals("Two info messages should be logged", 2, infoCount);
    }

    /* -----------------------------------------------------------
     * 11. Edge case – null URL leads to NPE
     * ----------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testAddToWatchListNullURLThrowsException() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchListUtil.addToWatchList(ctx, null, true);
    }

    /* -----------------------------------------------------------
     * 12. Edge case – addStatus handles null Context gracefully
     * ----------------------------------------------------------- */
    @Test
    public void testAddStatusWithNullContextDoesNotThrow() {
        // Directly invoke the private helper through reflection (package‑private static)
        ConfigurationWatchListUtil.addStatus(null, new InfoStatus("msg", ConfigurationWatchListUtil.ORIGIN));
        // No exception means success – nothing to assert.
    }

}
