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
import java.util.concurrent.locks.ReentrantLock;

/**
 * Test suite for {@link ConfigurationWatchListUtil}.
 *
 * The test class contains:
 * <ul>
 *   <li>Extraction of all public methods with signatures.</li>
 *   <li>Basic functional tests for each method.</li>
 *   <li>Edge‑case and exception handling tests.</li>
 * </ul>
 *
 * A very small in‑memory implementation of {@link Context} and {@link StatusManager}
 * is provided so that we do not need any external Logback classes or mocking frameworks.
 */
public class ConfigurationWatchListUtilTest {

    /** -----------------------------------------------------------------------
     *  1. List of public methods (extracted from the source)
     *  -----------------------------------------------------------------------
     *
     *  public static void registerConfigurationWatchList(Context context,
     *                                                    ConfigurationWatchList cwl)
     *
     *  public static void setMainWatchURL(Context context, URL url)
     *
     *  public static URL getMainWatchURL(Context context)
     *
     *  public static void addToWatchList(Context context, URL url)
     *
     *  public static ConfigurationWatchList getConfigurationWatchList(Context context)
     *
     *  ----------------------------------------------------------------------- */

    /** -----------------------------------------------------------------------
     *  Helper concrete implementations used by the tests
     *  ----------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation required for the tests. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        // --- PropertyContainer methods (not used in the tests) -----------------
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newCachedThreadPool(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}

        // --- Context methods ----------------------------------------------------
        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        // The remaining methods are irrelevant for the current test suite.
    }

    /** Very small in‑memory {@link StatusManager} implementation. */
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

    /** -----------------------------------------------------------------------
     *  2. Basic functional tests
     *  ----------------------------------------------------------------------- */

    @Test
    public void testRegisterConfigurationWatchList() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);
        Object stored = ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The watch list should be stored under the correct key", cwl, stored);
    }

    @Test
    public void testSetMainWatchURLCreatesNewCWLWhenMissing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        URL url = new URL("file:/tmp/config.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, url);

        // A new CWL must have been created and stored
        ConfigurationWatchList cwl = (ConfigurationWatchList) ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("CWL should have been created", cwl);
        assertEquals("Main URL must be the one we set", url, cwl.getMainURL());
    }

    @Test
    public void testSetMainWatchURLReplacesExistingCWL() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList existing = new ConfigurationWatchList();
        existing.setContext(ctx);
        existing.setMainURL(new URL("file:/old/config.xml"));
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, existing);

        URL newUrl = new URL("file:/new/config.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, newUrl);

        ConfigurationWatchList after = (ConfigurationWatchList) ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The same CWL instance should be reused", existing, after);
        assertEquals("Main URL must have been updated", newUrl, after.getMainURL());
    }

    @Test
    public void testGetMainWatchURLWhenNoCWL() {
        SimpleContext ctx = new SimpleContext();
        URL result = ConfigurationWatchListUtil.getMainWatchURL(ctx);
        assertNull("When no CWL is present, getMainWatchURL should return null", result);
    }

    @Test
    public void testGetMainWatchURLWhenCWLExists() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL url = new URL("file:/some/config.xml");
        cwl.setMainURL(url);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL result = ConfigurationWatchListUtil.getMainWatchURL(ctx);
        assertEquals("Should return the main URL stored in the CWL", url, result);
    }

    @Test
    public void testAddToWatchListWhenCWLExists() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);
        URL url = new URL("file:/watch/me.xml");

        ConfigurationWatchListUtil.addToWatchList(ctx, url);

        // Verify that an InfoStatus was added to the status manager
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, statuses.size());
        Status status = statuses.get(0);
        assertTrue("Status should be an InfoStatus", status instanceof InfoStatus);
        assertTrue("Message must contain the URL string",
                status.getMessage().contains(url.toString()));
    }

    @Test
    public void testAddToWatchListWhenCWLIsNull() throws Exception {
        SimpleContext ctx = new SimpleContext(); // no CWL stored
        URL url = new URL("file:/does/not/matter.xml");

        ConfigurationWatchListUtil.addToWatchList(ctx, url);

        // Expect a warning status because the CWL was null
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, statuses.size());
        Status status = statuses.get(0);
        assertTrue("Status should be a WarnStatus", status instanceof WarnStatus);
        assertTrue("Message must mention the URL", status.getMessage().contains(url.toString()));
        // No CWL should have been created automatically
        assertNull("Context should still have no CWL",
                ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST));
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case & exception handling tests
     *  ----------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testRegisterConfigurationWatchList_NullContext() {
        ConfigurationWatchListUtil.registerConfigurationWatchList(null, new ConfigurationWatchList());
    }

    @Test(expected = NullPointerException.class)
    public void testSetMainWatchURL_NullContext() throws Exception {
        ConfigurationWatchListUtil.setMainWatchURL(null, new URL("file:/some/url"));
    }

    @Test
    public void testSetMainWatchURL_NullURL() {
        SimpleContext ctx = new SimpleContext();
        // No exception should be thrown; main URL becomes null
        ConfigurationWatchListUtil.setMainWatchURL(ctx, null);
        ConfigurationWatchList cwl = (ConfigurationWatchList) ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("CWL must be created even when URL is null", cwl);
        assertNull("Main URL should be null", cwl.getMainURL());
    }

    @Test(expected = NullPointerException.class)
    public void testGetMainWatchURL_NullContext() {
        ConfigurationWatchListUtil.getMainWatchURL(null);
    }

    @Test(expected = NullPointerException.class)
    public void testAddToWatchList_NullContext() throws Exception {
        ConfigurationWatchListUtil.addToWatchList(null, new URL("file:/dummy"));
    }

    @Test
    public void testAddToWatchList_NullURL() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        // Adding a null URL – we expect the method to add an InfoStatus and then
        // let ConfigurationWatchList throw a NPE (its own contract). The test
        // verifies the status handling before the exception.
        try {
            ConfigurationWatchListUtil.addToWatchList(ctx, null);
            fail("Expected NullPointerException from ConfigurationWatchList.addToWatchList(null)");
        } catch (NullPointerException e) {
            // Expected – now check the status manager
            List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
            assertEquals("One InfoStatus should have been added before the exception", 1, statuses.size());
            Status s = statuses.get(0);
            assertTrue(s instanceof InfoStatus);
            assertTrue(s.getMessage().contains("null"));
        }
    }

    /** -----------------------------------------------------------------------
     *  4. Tests for package‑private helper methods (addInfo, addWarn, addStatus)
     *  ----------------------------------------------------------------------- */

    @Test
    public void testAddInfoAddsInfoStatus() {
        SimpleContext ctx = new SimpleContext();
        String msg = "information message";
        ConfigurationWatchListUtil.addInfo(ctx, msg);
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
    }

    @Test
    public void testAddWarnAddsWarnStatus() {
        SimpleContext ctx = new SimpleContext();
        String msg = "warning message";
        ConfigurationWatchListUtil.addWarn(ctx, msg);
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
    }

    @Test
    public void testAddStatusWithNullContextDoesNotThrow() {
        // The method should simply print to System.out and return.
        // No exception must be thrown.
        ConfigurationWatchListUtil.addStatus(null, new InfoStatus("msg", new Object()));
        // No assertion – the absence of an exception is the success condition.
    }

    @Test
    public void testAddStatusWithNullStatusManagerDoesNothing() {
        // Context with a null StatusManager
        SimpleContext ctx = new SimpleContext() {
            @Override public StatusManager getStatusManager() { return null; }
        };
        ConfigurationWatchListUtil.addStatus(ctx, new InfoStatus("msg", new Object()));
        // No status should be recorded, and no exception should be thrown.
        // (We can't retrieve a manager, but the test passes if no NPE occurs.)
    }

    /** -----------------------------------------------------------------------
     *  5. getConfigurationWatchList basic test
     *  ----------------------------------------------------------------------- */

    @Test
    public void testGetConfigurationWatchList() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertSame("Should return the stored ConfigurationWatchList", cwl, result);
    }
}
