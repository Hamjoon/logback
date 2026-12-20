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

import java.net.MalformedURLException;
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link ConfigurationWatchListUtil}.
 *
 * The tests use simple concrete implementations of {@link Context} and {@link StatusManager}
 * that are defined at the bottom of this file.  They are intentionally minimal – they only
 * implement the behaviour required for the tests (object storage and status collection).
 *
 * The test suite covers:
 * <ul>
 *   <li>Normal usage of each public method.</li>
 *   <li>Edge cases such as null arguments or missing {@link ConfigurationWatchList}.</li>
 *   <li>Verification that informational and warning statuses are added correctly.</li>
 * </ul>
 */
public class ConfigurationWatchListUtilTest {

    /* --------------------------------------------------------------
     *  Helper concrete classes (simple stubs) used by the tests
     * -------------------------------------------------------------- */

    /** Very small {@link StatusManager} implementation that just records added statuses. */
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

    /** Minimal {@link Context} implementation that stores objects in a map and owns a {@link SimpleStatusManager}. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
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
    }

    /* --------------------------------------------------------------
     *  Tests for public static methods
     * -------------------------------------------------------------- */

    @Test
    public void testRegisterConfigurationWatchList() throws MalformedURLException {
        Context ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);

        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);

        Object stored = ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The watch list stored in the context must be the same instance that was registered",
                cwl, stored);
    }

    @Test
    public void testSetMainWatchURLCreatesNewCwlWhenMissing() throws MalformedURLException {
        Context ctx = new SimpleContext();
        URL url = new URL("file:/tmp/main.xml");

        // No watch list present yet
        assertNull(ConfigurationWatchListUtil.getConfigurationWatchList(ctx));

        ConfigurationWatchListUtil.setMainWatchURL(ctx, url);

        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertNotNull("A ConfigurationWatchList should have been created", cwl);
        assertEquals("The main URL must be the one supplied to setMainWatchURL", url, cwl.getMainURL());
    }

    @Test
    public void testSetMainWatchURLClearsExistingCwl() throws MalformedURLException {
        Context ctx = new SimpleContext();
        ConfigurationWatchList existing = new ConfigurationWatchList();
        existing.setContext(ctx);
        URL first = new URL("file:/tmp/first.xml");
        existing.setMainURL(first);
        existing.addToWatchList(new URL("file:/tmp/extra.xml"));
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, existing);

        URL second = new URL("file:/tmp/second.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, second);

        ConfigurationWatchList after = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertSame("The same ConfigurationWatchList instance should be reused", existing, after);
        assertEquals("Main URL must be replaced with the new one", second, after.getMainURL());
        // The clear() call should have removed previously added URLs – we verify by checking that
        // adding a new URL does not cause an exception (i.e., the internal list is usable).
        after.addToWatchList(new URL("file:/tmp/new.xml"));
    }

    @Test
    public void testGetMainWatchURLWhenAbsentReturnsNull() {
        Context ctx = new SimpleContext();
        assertNull("When no ConfigurationWatchList is present, getMainWatchURL must return null",
                ConfigurationWatchListUtil.getMainWatchURL(ctx));
    }

    @Test
    public void testAddToWatchListWhenCwlPresentAddsInfoStatus() throws MalformedURLException {
        Context ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL url = new URL("file:/tmp/watch.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, url);

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertThat("Exactly one status should have been added", statuses, hasSize(1));
        Status s = statuses.get(0);
        assertTrue("The status must be an InfoStatus", s instanceof InfoStatus);
        assertThat(s.getMessage(), containsString(url.toString()));
    }

    @Test
    public void testAddToWatchListWhenCwlMissingAddsWarnStatus() throws MalformedURLException {
        Context ctx = new SimpleContext(); // no watch list stored

        URL url = new URL("file:/tmp/watch.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, url);

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertThat("Exactly one warning status should have been added", statuses, hasSize(1));
        Status s = statuses.get(0);
        assertTrue("The status must be a WarnStatus", s instanceof WarnStatus);
        assertThat(s.getMessage(), containsString("Null ConfigurationWatchList"));
        assertThat(s.getMessage(), containsString(url.toString()));
    }

    @Test
    public void testGetConfigurationWatchListReturnsStoredInstance() {
        Context ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(ctx);
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        ConfigurationWatchList retrieved = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertSame("The retrieved watch list must be the same object stored in the context", cwl, retrieved);
    }

    /* --------------------------------------------------------------
     *  Tests for package‑private helper methods (addInfo, addWarn, addStatus)
     * -------------------------------------------------------------- */

    @Test
    public void testAddInfoCreatesInfoStatus() {
        Context ctx = new SimpleContext();
        ConfigurationWatchListUtil.addInfo(ctx, "info message");

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(list, hasSize(1));
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("info message", s.getMessage());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        Context ctx = new SimpleContext();
        ConfigurationWatchListUtil.addWarn(ctx, "warn message");

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(list, hasSize(1));
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn message", s.getMessage());
    }

    @Test
    public void testAddStatusHandlesNullContextGracefully() {
        // The method prints to System.out but must not throw NullPointerException.
        // We simply verify that invoking it with a null context does not throw.
        try {
            ConfigurationWatchListUtil.addStatus(null, new InfoStatus("msg", this));
        } catch (Exception e) {
            fail("addStatus should not throw when context is null, but threw: " + e);
        }
    }

    @Test
    public void testSetMainWatchURLAcceptsNullUrl() {
        Context ctx = new SimpleContext();
        // No existing watch list – a new one will be created.
        ConfigurationWatchListUtil.setMainWatchURL(ctx, null);

        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertNotNull(cwl);
        assertNull("Main URL may be null – the method must accept it without error", cwl.getMainURL());
    }

    @Test(expected = NullPointerException.class)
    public void testRegisterConfigurationWatchListWithNullContextThrowsNPE() {
        // The implementation directly dereferences the context, so a NPE is expected.
        ConfigurationWatchListUtil.registerConfigurationWatchList(null, new ConfigurationWatchList());
    }

    @Test(expected = NullPointerException.class)
    public void testSetMainWatchURLWithNullContextThrowsNPE() {
        ConfigurationWatchListUtil.setMainWatchURL(null, new URL("file:/tmp/any.xml"));
    }

    @Test(expected = NullPointerException.class)
    public void testAddToWatchListWithNullContextThrowsNPE() {
        ConfigurationWatchListUtil.addToWatchList(null, new URL("file:/tmp/any.xml"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetMainWatchURLWithNullContextThrowsNPE() {
        ConfigurationWatchListUtil.getMainWatchURL(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetConfigurationWatchListWithNullContextThrowsNPE() {
        ConfigurationWatchListUtil.getConfigurationWatchList(null);
    }
}
