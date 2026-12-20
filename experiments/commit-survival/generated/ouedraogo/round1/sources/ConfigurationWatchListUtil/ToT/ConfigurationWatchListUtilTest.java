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
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtilTest {

    /** Simple in‑memory implementation of {@link Context} used for all tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "test-context";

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
        // The remaining Context methods are not needed for the unit tests.
        // They are implemented with minimal behaviour or throw
        // UnsupportedOperationException to make any accidental usage obvious.
        // -----------------------------------------------------------------
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Simple {@link StatusManager} that just records the added {@link Status} objects. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public int getCount() { return statusList.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) { }
        @Override public void clear() { statusList.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    private SimpleContext context;
    private URL sampleUrl;
    private URL anotherUrl;

    @Before
    public void setUp() throws Exception {
        context = new SimpleContext();
        sampleUrl = new URL("file:/tmp/sample.xml");
        anotherUrl = new URL("file:/tmp/another.xml");
    }

    @After
    public void tearDown() {
        context = null;
    }

    // -----------------------------------------------------------------
    //  registerConfigurationWatchList
    // -----------------------------------------------------------------
    @Test
    public void testRegisterConfigurationWatchList_putsCwlIntoContext() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ConfigurationWatchListUtil.registerConfigurationWatchList(context, cwl);

        Object stored = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The ConfigurationWatchList must be stored under the proper key", cwl, stored);
    }

    // -----------------------------------------------------------------
    //  setMainWatchURL – no existing Cwl (creation path)
    // -----------------------------------------------------------------
    @Test
    public void testSetMainWatchURL_createsCwlWhenMissing() {
        // pre‑condition: context does NOT contain a Cwl
        assertNull(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST));

        ConfigurationWatchListUtil.setMainWatchURL(context, sampleUrl);

        Object stored = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("A ConfigurationWatchList must be created", stored);
        assertTrue(stored instanceof ConfigurationWatchList);

        ConfigurationWatchList created = (ConfigurationWatchList) stored;
        assertEquals("Main URL must be set on the newly created Cwl", sampleUrl, created.getMainURL());
        // the watch list should be empty because clear() was called on a brand‑new instance
        assertTrue("Watch list should be empty after creation", created.getCopyOfFileWatchList().isEmpty());
    }

    // -----------------------------------------------------------------
    //  setMainWatchURL – existing Cwl (clear path)
    // -----------------------------------------------------------------
    @Test
    public void testSetMainWatchURL_clearsExistingCwl() throws Exception {
        ConfigurationWatchList existing = new ConfigurationWatchList();
        existing.setContext(context);
        existing.addToWatchList(anotherUrl); // populate with a dummy entry
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, existing);

        // sanity check before invoking the method
        assertFalse("Pre‑condition: watch list is not empty", existing.getCopyOfFileWatchList().isEmpty());

        ConfigurationWatchListUtil.setMainWatchURL(context, sampleUrl);

        Object stored = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The same Cwl instance must be reused", existing, stored);
        assertEquals("Main URL must be updated", sampleUrl, existing.getMainURL());
        assertTrue("The Cwl must have been cleared", existing.getCopyOfFileWatchList().isEmpty());
    }

    // -----------------------------------------------------------------
    //  getMainWatchURL – null Cwl case
    // -----------------------------------------------------------------
    @Test
    public void testGetMainWatchURL_returnsNullWhenNoCwl() {
        assertNull("When no Cwl is present the method must return null",
                ConfigurationWatchListUtil.getMainWatchURL(context));
    }

    // -----------------------------------------------------------------
    //  getMainWatchURL – normal case
    // -----------------------------------------------------------------
    @Test
    public void testGetMainWatchURL_returnsStoredUrl() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setMainURL(sampleUrl);
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL result = ConfigurationWatchListUtil.getMainWatchURL(context);
        assertEquals("The stored main URL must be returned", sampleUrl, result);
    }

    // -----------------------------------------------------------------
    //  addToWatchList – when Cwl is missing (warn path)
    // -----------------------------------------------------------------
    @Test
    public void testAddToWatchList_warnsWhenCwlIsNull() {
        // No Cwl in the context
        ConfigurationWatchListUtil.addToWatchList(context, sampleUrl);

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status must be added", 1, statuses.size());

        Status s = statuses.get(0);
        assertTrue("The status must be a WarnStatus", s instanceof WarnStatus);
        assertTrue("Message must contain the URL and mention null Cwl",
                s.getMessage().contains("Null ConfigurationWatchList. Cannot add") &&
                s.getMessage().contains(sampleUrl.toString()));
    }

    // -----------------------------------------------------------------
    //  addToWatchList – normal case (info path)
    // -----------------------------------------------------------------
    @Test
    public void testAddToWatchList_addsUrlAndInfoStatus() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        ConfigurationWatchListUtil.addToWatchList(context, sampleUrl);

        // Verify that the URL is now part of the watch list
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals("One info status must be added", 1, statuses.size());

        Status s = statuses.get(0);
        assertTrue("The status must be an InfoStatus", s instanceof InfoStatus);
        assertTrue("Message must contain the URL",
                s.getMessage().contains(sampleUrl.toString()));

        // The Cwl must contain the URL
        assertTrue("Watch list must contain the added URL",
                cwl.getCopyOfFileWatchList().stream()
                        .anyMatch(file -> file.toURI().toString().equals(sampleUrl.toString())));
    }

    // -----------------------------------------------------------------
    //  getConfigurationWatchList – simple retrieval
    // -----------------------------------------------------------------
    @Test
    public void testGetConfigurationWatchList_returnsStoredInstance() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        ConfigurationWatchList retrieved = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertSame("Should retrieve the exact instance stored in the context", cwl, retrieved);
    }

    // -----------------------------------------------------------------
    //  addInfo / addWarn indirect verification via addStatus
    // -----------------------------------------------------------------
    @Test
    public void testAddInfoAddsInfoStatusViaAddStatus() {
        ConfigurationWatchListUtil.addInfo(context, "Test info message");

        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("Test info message", s.getMessage());
    }

    @Test
    public void testAddWarnAddsWarnStatusViaAddStatus() {
        ConfigurationWatchListUtil.addWarn(context, "Test warn message");

        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("Test warn message", s.getMessage());
    }

    // -----------------------------------------------------------------
    //  addStatus – null context case (System.out output)
    // -----------------------------------------------------------------
    @Test
    public void testAddStatus_handlesNullContextGracefully() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ConfigurationWatchListUtil.addStatus(null, new InfoStatus("msg", new Object()));
            String out = baos.toString();
            assertTrue("A helpful message must be printed when context is null",
                    out.contains("Null context"));
        } finally {
            System.setOut(originalOut);
        }
    }

    // -----------------------------------------------------------------
    //  addStatus – context with null StatusManager (no exception)
    // -----------------------------------------------------------------
    @Test
    public void testAddStatus_ignoresWhenStatusManagerIsNull() {
        // Context that returns null for getStatusManager()
        Context ctx = new SimpleContext() {
            @Override public StatusManager getStatusManager() { return null; }
        };
        // No exception should be thrown
        ConfigurationWatchListUtil.addStatus(ctx, new WarnStatus("msg", new Object()));
        // Nothing to assert – the absence of an exception is the success condition
    }
}
