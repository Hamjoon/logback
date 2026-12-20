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

import java.io.File;
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;

public class ConfigurationWatchListUtilTest {

    /** ------------------------------------------------------------
     *  Minimal in‑memory implementation of {@link Context} used by the
     *  tests.  It stores objects in a map and records statuses through a
     *  simple {@link StatusManager} implementation.
     *  ------------------------------------------------------------ */
    private static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        // ---------- Context API ----------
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

        // ---------- PropertyContainer API ----------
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

        // ---------- Unused Context methods (return defaults) ----------
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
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

    /** ------------------------------------------------------------
     *  Very small {@link StatusManager} that only records added statuses.
     *  ------------------------------------------------------------ */
    private static class TestStatusManager implements StatusManager {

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
    //  Test registerConfigurationWatchList
    // -----------------------------------------------------------------
    @Test
    public void testRegisterConfigurationWatchList() {
        TestContext ctx = new TestContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);

        Object stored = ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The watch list stored in the context must be the one we passed",
                cwl, stored);
    }

    // -----------------------------------------------------------------
    //  Test setMainWatchURL and getMainWatchURL – creation path
    // -----------------------------------------------------------------
    @Test
    public void testSetAndGetMainWatchURL_createsWatchListWhenMissing() throws Exception {
        TestContext ctx = new TestContext();

        URL url = new URL("file:/tmp/main.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, url);

        // Verify that a ConfigurationWatchList was created and stored
        ConfigurationWatchList cwl = (ConfigurationWatchList) ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("ConfigurationWatchList should have been created", cwl);
        assertEquals("Main URL must be the one we set", url, cwl.getMainURL());

        // getMainWatchURL should now return the same URL
        assertEquals(url, ConfigurationWatchListUtil.getMainWatchURL(ctx));
    }

    // -----------------------------------------------------------------
    //  Test setMainWatchURL – replacement path (clears existing list)
    // -----------------------------------------------------------------
    @Test
    public void testSetMainWatchURL_clearsExistingWatchList() throws Exception {
        TestContext ctx = new TestContext();

        // Pre‑populate a watch list with a dummy URL
        ConfigurationWatchList preExisting = new ConfigurationWatchList();
        preExisting.setContext(ctx);
        URL dummy = new URL("file:/tmp/dummy.xml");
        preExisting.addToWatchList(dummy);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, preExisting);

        // Ensure the dummy URL is present
        assertFalse(preExisting.getCopyOfFileWatchList().isEmpty());

        // Now call setMainWatchURL – it must clear the list first
        URL newMain = new URL("file:/tmp/newMain.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, newMain);

        ConfigurationWatchList after = (ConfigurationWatchList) ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull(after);
        assertEquals(newMain, after.getMainURL());
        assertTrue("The watch list should have been cleared", after.getCopyOfFileWatchList().isEmpty());
    }

    // -----------------------------------------------------------------
    //  Test addToWatchList – happy path
    // -----------------------------------------------------------------
    @Test
    public void testAddToWatchList_successfulAdd() throws Exception {
        TestContext ctx = new TestContext();

        // Prepare a watch list and register it
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL newUrl = new URL("file:/tmp/extra.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, newUrl);

        // Verify that the URL was added to the watch list
        List<File> files = cwl.getCopyOfFileWatchList();
        assertEquals(1, files.size());
        assertEquals(new File(newUrl.getFile()), files.get(0));

        // Verify that an InfoStatus was emitted
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status status = statuses.get(0);
        assertTrue(status instanceof InfoStatus);
        assertThat(status.getMessage(), Matchers.containsString("Adding [" + newUrl + "]"));
    }

    // -----------------------------------------------------------------
    //  Test addToWatchList – null watch list case (warn status)
    // -----------------------------------------------------------------
    @Test
    public void testAddToWatchList_nullWatchListProducesWarn() throws Exception {
        TestContext ctx = new TestContext();

        URL anyUrl = new URL("file:/tmp/any.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, anyUrl);

        // No watch list should be stored
        assertNull(ConfigurationWatchListUtil.getConfigurationWatchList(ctx));

        // A WarnStatus must have been added
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status status = statuses.get(0);
        assertTrue(status instanceof WarnStatus);
        assertThat(status.getMessage(), Matchers.containsString("Null ConfigurationWatchList"));
        assertThat(status.getMessage(), Matchers.containsString(String.valueOf(anyUrl)));
    }

    // -----------------------------------------------------------------
    //  Direct tests for the package‑private addInfo / addWarn helpers
    // -----------------------------------------------------------------
    @Test
    public void testAddInfoAddsInfoStatus() {
        TestContext ctx = new TestContext();
        String msg = "informational message";

        // call package‑private method (same package)
        ConfigurationWatchListUtil.addInfo(ctx, msg);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ConfigurationWatchListUtil.origin, s.getOrigin());
    }

    @Test
    public void testAddWarnAddsWarnStatus() {
        TestContext ctx = new TestContext();
        String msg = "warning message";

        ConfigurationWatchListUtil.addWarn(ctx, msg);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ConfigurationWatchListUtil.origin, s.getOrigin());
    }

    // -----------------------------------------------------------------
    //  Test addStatus with a null context – should not throw and should print
    // -----------------------------------------------------------------
    @Test
    public void testAddStatusWithNullContextDoesNotThrow() {
        // Capture System.out
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        java.io.PrintStream original = System.out;
        System.setOut(new java.io.PrintStream(out));

        try {
            ConfigurationWatchListUtil.addStatus(null, new InfoStatus("msg", this));
        } finally {
            System.setOut(original);
        }

        String printed = out.toString().trim();
        assertThat(printed, Matchers.containsString("Null context"));
    }

    // -----------------------------------------------------------------
    //  Test getConfigurationWatchList returns stored instance
    // -----------------------------------------------------------------
    @Test
    public void testGetConfigurationWatchList() {
        TestContext ctx = new TestContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        ConfigurationWatchList retrieved = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertSame(cwl, retrieved);
    }
}
