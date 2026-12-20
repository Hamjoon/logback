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
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;

public class ConfigurationWatchListUtilTest {

    /** Simple in‑memory implementation of {@link Context} sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        // --- the remaining methods are not needed for the current test suite -----------------
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple in‑memory implementation of {@link StatusManager}. */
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

    @Test
    public void testRegisterConfigurationWatchList() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);
        Object retrieved = ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The watch list stored in the context must be the same instance that was registered.",
                cwl, retrieved);
    }

    @Test
    public void testSetMainWatchURLCreatesNewWatchList() throws Exception {
        SimpleContext ctx = new SimpleContext();
        URL url = new URL("file:/tmp/config.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, url);

        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertNotNull("A ConfigurationWatchList must be created when none existed.", cwl);
        assertEquals("The main URL must be set to the supplied URL.", url, cwl.getMainURL());
    }

    @Test
    public void testSetMainWatchURLReplacesExisting() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList existing = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, existing);
        URL oldUrl = new URL("file:/tmp/old.xml");
        existing.addToWatchList(oldUrl); // populate with a dummy entry

        URL newUrl = new URL("file:/tmp/new.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, newUrl);

        ConfigurationWatchList after = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertSame("The same instance must be reused (clear() is called, not a new object).",
                existing, after);
        assertTrue("The watch list must be cleared before setting the new main URL.",
                after.getCopyOfFileWatchList().isEmpty());
        assertEquals("The main URL must be updated to the new URL.", newUrl, after.getMainURL());
    }

    @Test
    public void testGetMainWatchURLWhenNoWatchList() {
        SimpleContext ctx = new SimpleContext();
        assertNull("When no ConfigurationWatchList is present, getMainWatchURL should return null.",
                ConfigurationWatchListUtil.getMainWatchURL(ctx));
    }

    @Test
    public void testAddToWatchListWhenWatchListExists() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL url = new URL("file:/tmp/add.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, url);

        // Verify the URL was added (the watch list stores Files internally)
        List<File> files = cwl.getCopyOfFileWatchList();
        assertEquals("Exactly one file must be in the watch list.", 1, files.size());
        assertEquals("The stored file must correspond to the URL that was added.",
                url.toURI(), files.get(0).toURI());

        // Verify an InfoStatus was recorded
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("One status (Info) must have been added.", 1, statuses.size());
        Status s = statuses.get(0);
        assertTrue("The status must be an InfoStatus.", s instanceof InfoStatus);
        assertThat("InfoStatus message must contain the URL.", s.getMessage(),
                org.hamcrest.Matchers.containsString(url.toString()));
    }

    @Test
    public void testAddToWatchListWhenWatchListMissing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        URL url = new URL("file:/tmp/missing.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, url);

        // No watch list should have been created
        assertNull("No ConfigurationWatchList should be created on failed add.", 
                ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST));

        // A WarnStatus must have been recorded
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("One status (Warn) must have been added.", 1, statuses.size());
        Status s = statuses.get(0);
        assertTrue("The status must be a WarnStatus.", s instanceof WarnStatus);
        assertThat("WarnStatus message must contain the URL.", s.getMessage(),
                org.hamcrest.Matchers.containsString(url.toString()));
    }

    @Test
    public void testAddInfoAndAddWarnDirectly() {
        SimpleContext ctx = new SimpleContext();

        ConfigurationWatchListUtil.addInfo(ctx, "my info");
        ConfigurationWatchListUtil.addWarn(ctx, "my warn");

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("Two statuses must have been added (Info and Warn).", 2, statuses.size());

        Status info = statuses.get(0);
        Status warn = statuses.get(1);

        assertTrue("First status must be InfoStatus.", info instanceof InfoStatus);
        assertEquals("Info message must match.", "my info", info.getMessage());

        assertTrue("Second status must be WarnStatus.", warn instanceof WarnStatus);
        assertEquals("Warn message must match.", "my warn", warn.getMessage());
    }

    @Test
    public void testAddStatusWithNullContextPrintsMessage() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ConfigurationWatchListUtil.addStatus(null, new InfoStatus("msg", new Object()));
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString();
        assertThat("Output must contain the null‑context warning.",
                output, org.hamcrest.Matchers.containsString("Null context in"));
    }
}
