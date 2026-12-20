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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;

/**
 * Unit tests for {@link ConfigurationWatchListUtil}.
 *
 * The tests use simple concrete implementations of {@link Context},
 * {@link StatusManager} and related interfaces because the library does
 * not expose public concrete classes for those types in the excerpt
 * provided.  The implementations are deliberately minimal – they only
 * support the operations exercised by the utility class.
 */
public class ConfigurationWatchListUtilTest {

    /** -----------------------------------------------------------------
     *  Simple in‑memory implementation of {@link StatusManager}.
     *  ----------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status)               { list.add(status); }
        @Override public List<Status> getCopyOfStatusList()    { return new ArrayList<>(list); }
        @Override public int getCount()                        { return list.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear()                         { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList()
                                                               { return Collections.emptyList(); }
    }

    /** -----------------------------------------------------------------
     *  Simple in‑memory implementation of {@link Context}.
     *  ----------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager()               { return statusManager; }
        @Override public Object getObject(String key)                   { return objectMap.get(key); }
        @Override public void putObject(String key, Object value)       { objectMap.put(key, value); }
        @Override public String getProperty(String key)                { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value)    { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap()    { return new HashMap<>(propertyMap); }
        @Override public String getName()                              { return "simple"; }
        @Override public void setName(String name)                     {}
        @Override public long getBirthTime()                           { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock()                 { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService()
                                                                   { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService()          { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component)            {}
        @Override public void addScheduledFuture(ScheduledFuture<?> f) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator()
                                                                   { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator g) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener l) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent e) {}
    }

    /** -----------------------------------------------------------------
     *  Helper to retrieve the last {@link Status} added to a context.
     *  ----------------------------------------------------------------- */
    private static Status getLastStatus(SimpleContext ctx) {
        List<Status> copy = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse("No status messages recorded", copy.isEmpty());
        return copy.get(copy.size() - 1);
    }

    /** -----------------------------------------------------------------
     *  1. registerConfigurationWatchList
     *  ----------------------------------------------------------------- */
    @Test
    public void testRegisterConfigurationWatchList() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();

        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);

        Object stored = ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The stored object must be the same ConfigurationWatchList instance",
                cwl, stored);
    }

    /** -----------------------------------------------------------------
     *  2. setMainWatchURL – creates a new watch list when none exists.
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetMainWatchURLCreatesNewWatchList() throws Exception {
        SimpleContext ctx = new SimpleContext();
        URL url = new URL("file:/tmp/main.xml");

        // No watch list present yet
        ConfigurationWatchListUtil.setMainWatchURL(ctx, url);

        ConfigurationWatchList cwl = (ConfigurationWatchList) ctx.getObject(
                CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("ConfigurationWatchList should have been created", cwl);
        assertEquals("Main URL must be stored", url, cwl.getMainURL());
    }

    /** -----------------------------------------------------------------
     *  2b. setMainWatchURL – clears existing watch list before setting.
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetMainWatchURLClearsExistingWatchList() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList existing = new ConfigurationWatchList();
        existing.setContext(ctx);
        existing.setMainURL(new URL("file:/tmp/old.xml"));
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, existing);

        URL newUrl = new URL("file:/tmp/new.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, newUrl);

        ConfigurationWatchList cwl = (ConfigurationWatchList) ctx.getObject(
                CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull(cwl);
        assertEquals("Main URL must be replaced with the new one", newUrl, cwl.getMainURL());
    }

    /** -----------------------------------------------------------------
     *  3. getMainWatchURL – normal case.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetMainWatchURL() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL url = new URL("file:/tmp/main.xml");
        cwl.setMainURL(url);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        assertEquals(url, ConfigurationWatchListUtil.getMainWatchURL(ctx));
    }

    /** -----------------------------------------------------------------
     *  3b. getMainWatchURL – when no watch list is registered.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetMainWatchURLWhenNoWatchList() {
        SimpleContext ctx = new SimpleContext();
        assertNull(ConfigurationWatchListUtil.getMainWatchURL(ctx));
    }

    /** -----------------------------------------------------------------
     *  4. addToWatchList – normal case (watch list present).
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddToWatchListWhenWatchListExists() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL url = new URL("file:/tmp/watch.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, url);

        // The method adds the URL to the internal list; we verify by checking
        // that an INFO status was recorded (the util logs an info message).
        Status last = getLastStatus(ctx);
        assertTrue("The last status must be an InfoStatus", last instanceof InfoStatus);
        assertThat(last.getMessage(), containsString(url.toString()));
    }

    /** -----------------------------------------------------------------
     *  4b. addToWatchList – watch list missing, should log a WARN.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddToWatchListWhenWatchListMissing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        URL url = new URL("file:/tmp/watch.xml");

        ConfigurationWatchListUtil.addToWatchList(ctx, url);

        Status last = getLastStatus(ctx);
        assertTrue("The last status must be a WarnStatus", last instanceof WarnStatus);
        assertThat(last.getMessage(), containsString("Null ConfigurationWatchList"));
    }

    /** -----------------------------------------------------------------
     *  5. getConfigurationWatchList – simple retrieval.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetConfigurationWatchList() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        assertSame(cwl, ConfigurationWatchListUtil.getConfigurationWatchList(ctx));
    }

    /** -----------------------------------------------------------------
     *  6. addStatus – null context handling (should print to stdout).
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddStatusWithNullContextPrintsMessage() {
        // Capture stdout
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ConfigurationWatchListUtil.addStatus(null, new InfoStatus("msg", this));
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString().trim();
        assertThat(output, containsString("Null context in"));
    }

    /** -----------------------------------------------------------------
     *  7. addInfo – stores an InfoStatus in the context's status manager.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddInfoCreatesInfoStatus() {
        SimpleContext ctx = new SimpleContext();
        String msg = "information message";

        ConfigurationWatchListUtil.addInfo(ctx, msg);

        Status last = getLastStatus(ctx);
        assertTrue(last instanceof InfoStatus);
        assertEquals(msg, last.getMessage());
        assertSame(ConfigurationWatchListUtil.origin, last.getOrigin());
    }

    /** -----------------------------------------------------------------
     *  8. addWarn – stores a WarnStatus in the context's status manager.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddWarnCreatesWarnStatus() {
        SimpleContext ctx = new SimpleContext();
        String msg = "warning message";

        ConfigurationWatchListUtil.addWarn(ctx, msg);

        Status last = getLastStatus(ctx);
        assertTrue(last instanceof WarnStatus);
        assertEquals(msg, last.getMessage());
        assertSame(ConfigurationWatchListUtil.origin, last.getOrigin());
    }

    /** -----------------------------------------------------------------
     *  Edge case: setMainWatchURL with a null URL – should still create a
     *  watch list and store a null main URL without throwing.
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetMainWatchURLWithNullURL() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchListUtil.setMainWatchURL(ctx, null);
        ConfigurationWatchList cwl = (ConfigurationWatchList) ctx.getObject(
                CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull(cwl);
        assertNull("Main URL should be null when a null URL is passed", cwl.getMainURL());
    }

    /** -----------------------------------------------------------------
     *  Edge case: addToWatchList with a null URL – should still log INFO and
     *  forward the null to the watch list (which accepts it).  The test only
     *  verifies that no exception is thrown and that an INFO status appears.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddToWatchListWithNullURL() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        // No exception should be thrown
        ConfigurationWatchListUtil.addToWatchList(ctx, null);

        Status last = getLastStatus(ctx);
        assertTrue(last instanceof InfoStatus);
        assertThat(last.getMessage(), containsString("null"));
    }
}
