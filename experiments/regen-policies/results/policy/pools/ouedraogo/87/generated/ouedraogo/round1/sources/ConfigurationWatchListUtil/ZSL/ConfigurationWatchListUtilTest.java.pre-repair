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
import org.junit.Test;

import java.io.File;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtilTest {

    /** Simple in‑memory implementation of {@link Context} used only for testing. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple";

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

        // ----- The rest of the methods are not needed for the tests -----------------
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
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Simple {@link StatusManager} that only records added statuses. */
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

    // -------------------------------------------------------------------------
    //  Tests for public static methods
    // -------------------------------------------------------------------------

    @Test
    public void testRegisterConfigurationWatchList() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);

        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);

        Object retrieved = ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The watch list retrieved from the context must be the one we registered",
                cwl, retrieved);
    }

    @Test
    public void testSetMainWatchURLCreatesNewWatchListWhenAbsent() throws Exception {
        SimpleContext ctx = new SimpleContext();
        URL url = new URL("file:/tmp/main.xml");

        // No watch list present initially
        assertNull(ConfigurationWatchListUtil.getConfigurationWatchList(ctx));

        ConfigurationWatchListUtil.setMainWatchURL(ctx, url);

        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertNotNull("A ConfigurationWatchList must be created when none existed", cwl);
        assertEquals("Main URL must be stored in the newly created watch list", url, cwl.getMainURL());
        // The newly created list should be empty (no extra files)
        assertTrue("The newly created watch list must be empty", cwl.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testSetMainWatchURLReplacesExistingWatchList() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList existing = new ConfigurationWatchList();
        existing.setContext(ctx);
        URL oldUrl = new URL("file:/old/main.xml");
        existing.setMainURL(oldUrl);
        // add a dummy extra file so we can verify that clear() is called
        existing.addToWatchList(new URL("file:/old/extra.xml"));
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, existing);

        URL newUrl = new URL("file:/new/main.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, newUrl);

        ConfigurationWatchList after = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertSame("The same ConfigurationWatchList instance should be reused", existing, after);
        assertEquals("Main URL must be replaced with the new one", newUrl, after.getMainURL());
        assertTrue("The watch list must have been cleared", after.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testGetMainWatchURLWhenNoWatchList() {
        SimpleContext ctx = new SimpleContext();
        assertNull("When there is no watch list, getMainWatchURL must return null",
                ConfigurationWatchListUtil.getMainWatchURL(ctx));
    }

    @Test
    public void testAddToWatchListWhenWatchListExists() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL extra = new URL("file:/some/extra.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, extra);

        // Verify that the URL has been added (the watch list stores Files internally)
        List<File> files = cwl.getCopyOfFileWatchList();
        assertEquals("Exactly one extra file must have been added", 1, files.size());
        assertTrue("The added file must correspond to the supplied URL",
                files.get(0).toURI().toURL().equals(extra));

        // Verify that an INFO status was recorded
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("One status should have been added", 1, statuses.size());
        Status s = statuses.get(0);
        assertTrue("The status must be an InfoStatus", s instanceof InfoStatus);
        assertTrue("Message must contain the URL string", s.getMessage().contains(extra.toString()));
    }

    @Test
    public void testAddToWatchListWhenWatchListMissing() throws Exception {
        SimpleContext ctx = new SimpleContext(); // no watch list stored
        URL extra = new URL("file:/missing/extra.xml");

        ConfigurationWatchListUtil.addToWatchList(ctx, extra);

        // Expect a WARN status
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("One warning status must be recorded", 1, statuses.size());
        Status s = statuses.get(0);
        assertTrue("The status must be a WarnStatus", s instanceof WarnStatus);
        assertTrue("Message must contain the URL string", s.getMessage().contains(extra.toString()));
    }

    // -------------------------------------------------------------------------
    //  Tests for package‑private helper methods (addInfo, addWarn, addStatus)
    // -------------------------------------------------------------------------

    @Test
    public void testAddInfoAddsInfoStatus() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchListUtil.addInfo(ctx, "my info message");

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("my info message", s.getMessage());
    }

    @Test
    public void testAddWarnAddsWarnStatus() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchListUtil.addWarn(ctx, "my warn message");

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("my warn message", s.getMessage());
    }

    @Test
    public void testAddStatusWithNullContextWritesToStdOut() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // The status instance can be any concrete Status; use InfoStatus.
            Status dummy = new InfoStatus("dummy", new Object());
            ConfigurationWatchListUtil.addStatus(null, dummy);
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString();
        assertTrue("Output must contain a message about a null context",
                output.contains("Null context in"));
    }

    @Test
    public void testAddStatusWithContextHavingNoStatusManagerDoesNothing() {
        // Context with a null status manager
        SimpleContext ctx = new SimpleContext() {
            @Override
            public StatusManager getStatusManager() {
                return null; // deliberately return null
            }
        };
        // No exception should be thrown
        ConfigurationWatchListUtil.addStatus(ctx, new InfoStatus("msg", new Object()));
        // Nothing to assert – the test passes if no exception is raised
    }

    // -------------------------------------------------------------------------
    //  Additional sanity check for getConfigurationWatchList
    // -------------------------------------------------------------------------

    @Test
    public void testGetConfigurationWatchListReturnsStoredInstance() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        ConfigurationWatchList retrieved = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertSame("The retrieved watch list must be the same instance that was stored", cwl, retrieved);
    }
}
