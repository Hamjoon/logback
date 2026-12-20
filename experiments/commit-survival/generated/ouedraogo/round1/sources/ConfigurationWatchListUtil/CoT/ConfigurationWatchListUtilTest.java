package ch.qos.logback.core.joran.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;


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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchListUtilTest {

    /** ----------------------------------------------------------------------
     *  Helper classes – simple in‑memory implementations of Context and
     *  StatusManager that are sufficient for the unit tests.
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
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>();
        }
    }

    private static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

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
        //  The remaining Context methods are not needed for the tests.
        //  They are implemented as no‑ops or simple stubs.
        // -----------------------------------------------------------------
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** ----------------------------------------------------------------------
     *  1. Public method signatures (extracted from the source)
     *  -------------------------------------------------------------------- */
    // public static void registerConfigurationWatchList(Context context,
    //                                                   ConfigurationWatchList cwl)
    // public static void setMainWatchURL(Context context, URL url)
    // public static URL getMainWatchURL(Context context)
    // public static void addToWatchList(Context context, URL url)
    // public static ConfigurationWatchList getConfigurationWatchList(Context context)

    /** ----------------------------------------------------------------------
     *  Basic functional tests for each public method
     *  -------------------------------------------------------------------- */

    @Test
    public void testRegisterConfigurationWatchList() throws MalformedURLException {
        TestContext ctx = new TestContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);

        Object stored = ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The watch list should be stored under the proper key", cwl, stored);
    }

    @Test
    public void testGetConfigurationWatchListWhenPresent() {
        TestContext ctx = new TestContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        ConfigurationWatchList retrieved = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertSame("Retrieved watch list must be the same instance that was stored", cwl, retrieved);
    }

    @Test
    public void testGetConfigurationWatchListWhenAbsent() {
        TestContext ctx = new TestContext();
        assertNull("Should return null when no watch list is present",
                ConfigurationWatchListUtil.getConfigurationWatchList(ctx));
    }

    @Test
    public void testSetMainWatchURLCreatesNewWatchListIfMissing() throws MalformedURLException {
        TestContext ctx = new TestContext();
        URL url = new URL("file:/tmp/config.xml");

        ConfigurationWatchListUtil.setMainWatchURL(ctx, url);

        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertNotNull("A new ConfigurationWatchList must be created", cwl);
        assertEquals("The main URL must be set on the newly created watch list", url, cwl.getMainURL());
    }

    @Test
    public void testSetMainWatchURLResetsExistingWatchList() throws MalformedURLException {
        TestContext ctx = new TestContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL first = new URL("file:/tmp/first.xml");
        URL second = new URL("file:/tmp/second.xml");

        // set an initial main URL
        ConfigurationWatchListUtil.setMainWatchURL(ctx, first);
        assertEquals(first, cwl.getMainURL());

        // now reset with a different URL
        ConfigurationWatchListUtil.setMainWatchURL(ctx, second);
        assertEquals("Main URL must be replaced by the new one", second, cwl.getMainURL());
    }

    @Test
    public void testGetMainWatchURLWhenWatchListMissing() {
        TestContext ctx = new TestContext();
        assertNull("Should return null when there is no watch list",
                ConfigurationWatchListUtil.getMainWatchURL(ctx));
    }

    @Test
    public void testGetMainWatchURLWhenPresent() throws MalformedURLException {
        TestContext ctx = new TestContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL url = new URL("file:/tmp/config.xml");
        cwl.setMainURL(url);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL retrieved = ConfigurationWatchListUtil.getMainWatchURL(ctx);
        assertEquals("Returned URL must match the one stored in the watch list", url, retrieved);
    }

    @Test
    public void testAddToWatchListWhenWatchListExists() throws MalformedURLException {
        TestContext ctx = new TestContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL url = new URL("file:/tmp/added.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, url);

        // Verify that an INFO status was added containing the URL string
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, hasSize(1));
        Status s = statuses.get(0);
        assertTrue("Status should be an InfoStatus", s instanceof InfoStatus);
        assertThat(s.getMessage(), containsString(url.toString()));
    }

    @Test
    public void testAddToWatchListWhenWatchListMissingAddsWarn() throws MalformedURLException {
        TestContext ctx = new TestContext(); // no watch list stored
        URL url = new URL("file:/tmp/nowatch.xml");

        ConfigurationWatchListUtil.addToWatchList(ctx, url);

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, hasSize(1));
        Status s = statuses.get(0);
        assertTrue("Status should be a WarnStatus", s instanceof WarnStatus);
        assertThat(s.getMessage(), containsString("Null ConfigurationWatchList"));
        assertThat(s.getMessage(), containsString(url.toString()));
    }

    /** ----------------------------------------------------------------------
     *  2. Tests for the package‑private helper methods addInfo / addWarn
     *  -------------------------------------------------------------------- */

    @Test
    public void testAddInfoAddsInfoStatus() {
        TestContext ctx = new TestContext();
        String msg = "information message";

        ConfigurationWatchListUtil.addInfo(ctx, msg);

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, hasSize(1));
        Status s = statuses.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
    }

    @Test
    public void testAddWarnAddsWarnStatus() {
        TestContext ctx = new TestContext();
        String msg = "warning message";

        ConfigurationWatchListUtil.addWarn(ctx, msg);

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, hasSize(1));
        Status s = statuses.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
    }

    @Test
    public void testAddInfoWithNullContextDoesNotThrow() {
        // The method should simply return when context is null; no exception.
        ConfigurationWatchListUtil.addInfo(null, "msg");
        // No way to verify side‑effects – just ensure no exception is thrown.
    }

    @Test
    public void testAddWarnWithNullContextDoesNotThrow() {
        ConfigurationWatchListUtil.addWarn(null, "msg");
        // No exception expected.
    }

    /** ----------------------------------------------------------------------
     *  3. Edge‑case / exception handling tests for public methods
     *  -------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testRegisterConfigurationWatchListNullContext() {
        ConfigurationWatchListUtil.registerConfigurationWatchList(null, new ConfigurationWatchList());
    }

    @Test(expected = NullPointerException.class)
    public void testSetMainWatchURLNullContext() throws MalformedURLException {
        ConfigurationWatchListUtil.setMainWatchURL(null, new URL("file:/tmp/x.xml"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetMainWatchURLNullContext() {
        ConfigurationWatchListUtil.getMainWatchURL(null);
    }

    @Test(expected = NullPointerException.class)
    public void testAddToWatchListNullContext() throws MalformedURLException {
        ConfigurationWatchListUtil.addToWatchList(null, new URL("file:/tmp/x.xml"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetConfigurationWatchListNullContext() {
        ConfigurationWatchListUtil.getConfigurationWatchList(null);
    }
}
