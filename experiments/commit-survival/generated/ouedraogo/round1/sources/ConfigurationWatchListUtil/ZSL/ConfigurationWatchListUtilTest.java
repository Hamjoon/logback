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
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.URL;
import java.net.MalformedURLException;
import java.util.*;
import java.util.concurrent.*;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;

/**
 * Test suite for {@link ConfigurationWatchListUtil}.
 *
 * The tests use simple concrete implementations of {@link Context} and
 * {@link StatusManager} that are defined inside this test class.  They are
 * deliberately lightweight – they only implement the methods required for the
 * behaviour under test.
 *
 * All public static methods of {@code ConfigurationWatchListUtil} are exercised,
 * as well as the package‑private helper methods {@code addInfo},
 * {@code addWarn} and {@code addStatus}.
 */
public class ConfigurationWatchListUtilTest {

    // -----------------------------------------------------------------------
    // Simple concrete test doubles
    // -----------------------------------------------------------------------

    /**
     * Minimal {@link Context} implementation that stores objects, properties and
     * a {@link StatusManager}.  All other methods are either no‑ops or return
     * defaults – they are not needed for the current test suite.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return "SimpleContext"; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public Object getConfigurationLock() { return new Object(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Minimal {@link StatusManager} implementation that records added {@link Status}
     * objects in a list.
     */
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
    private URL sampleUrl1;
    private URL sampleUrl2;

    @Before
    public void setUp() throws MalformedURLException {
        context = new SimpleContext();
        sampleUrl1 = new URL("file:/tmp/config1.xml");
        sampleUrl2 = new URL("file:/tmp/config2.xml");
    }

    // -----------------------------------------------------------------------
    // Helper assertions
    // -----------------------------------------------------------------------

    private Status findStatusOfClass(Class<? extends Status> clazz) {
        for (Status s : context.getStatusManager().getCopyOfStatusList()) {
            if (clazz.isInstance(s)) {
                return s;
            }
        }
        return null;
    }

    // -----------------------------------------------------------------------
    // Tests for public static methods
    // -----------------------------------------------------------------------

    @Test
    public void testRegisterConfigurationWatchList() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(context);
        ConfigurationWatchListUtil.registerConfigurationWatchList(context, cwl);

        Object stored = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The ConfigurationWatchList should be stored under the proper key", cwl, stored);
    }

    @Test
    public void testSetMainWatchURLCreatesNewWatchListWhenMissing() throws Exception {
        // No watch list present initially
        assertNull("Pre‑condition: no watch list should exist",
                ConfigurationWatchListUtil.getConfigurationWatchList(context));

        ConfigurationWatchListUtil.setMainWatchURL(context, sampleUrl1);

        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertNotNull("A new ConfigurationWatchList must have been created", cwl);
        assertSame("The watch list stored in the context must be the same instance",
                cwl, context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST));

        assertEquals("Main URL must be set to the supplied URL", sampleUrl1, cwl.getMainURL());
    }

    @Test
    public void testSetMainWatchURLClearsExistingWatchList() throws Exception {
        // Prepare an existing watch list with a dummy URL
        ConfigurationWatchList existing = new ConfigurationWatchList();
        existing.setContext(context);
        existing.addToWatchList(sampleUrl2);
        existing.setMainURL(sampleUrl2);
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, existing);

        // Verify pre‑condition
        assertEquals(sampleUrl2, existing.getMainURL());

        // Now set a new main URL – this should clear the existing list first
        ConfigurationWatchListUtil.setMainWatchURL(context, sampleUrl1);

        ConfigurationWatchList after = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertSame("The same instance should be reused after clearing", existing, after);
        assertEquals("Main URL must be updated to the new value", sampleUrl1, after.getMainURL());
        // The internal watch list should be empty – we check that changeDetected() is false
        // (changeDetected() returns true only after a change is detected; after clear it is false)
        assertFalse("After clearing, changeDetected() should be false", after.changeDetected());
    }

    @Test
    public void testGetMainWatchURLReturnsNullWhenNoWatchList() {
        assertNull("When no watch list is present, getMainWatchURL must return null",
                ConfigurationWatchListUtil.getMainWatchURL(context));
    }

    @Test
    public void testGetMainWatchURLReturnsStoredUrl() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(context);
        cwl.setMainURL(sampleUrl2);
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        URL result = ConfigurationWatchListUtil.getMainWatchURL(context);
        assertEquals("Should return the URL previously set as main URL", sampleUrl2, result);
    }

    @Test
    public void testAddToWatchListWhenWatchListExistsAddsUrlAndInfoStatus() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(context);
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        ConfigurationWatchListUtil.addToWatchList(context, sampleUrl1);

        // Verify that the URL was added to the watch list
        // ConfigurationWatchList stores URLs as Files; we can at least check that the list is non‑empty
        assertFalse("The internal watch list should contain at least one entry",
                cwl.getCopyOfFileWatchList().isEmpty());

        // Verify that an InfoStatus was added with the expected message
        Status info = findStatusOfClass(InfoStatus.class);
        assertNotNull("An InfoStatus must have been added", info);
        assertThat(info.getMessage(), containsString(sampleUrl1.toString()));
        assertSame("Origin of the status must be ConfigurationWatchListUtil.origin",
                ConfigurationWatchListUtil.origin, info.getOrigin());
    }

    @Test
    public void testAddToWatchListWhenWatchListIsNullAddsWarnStatus() throws Exception {
        // No watch list stored in the context
        assertNull(ConfigurationWatchListUtil.getConfigurationWatchList(context));

        ConfigurationWatchListUtil.addToWatchList(context, sampleUrl1);

        // Verify that a WarnStatus was added
        Status warn = findStatusOfClass(WarnStatus.class);
        assertNotNull("A WarnStatus must have been added when the watch list is null", warn);
        assertThat(warn.getMessage(), containsString(sampleUrl1.toString()));
        assertSame("Origin of the warning must be ConfigurationWatchListUtil.origin",
                ConfigurationWatchListUtil.origin, warn.getOrigin());

        // Ensure that no watch list was created implicitly
        assertNull("No ConfigurationWatchList should have been created by addToWatchList",
                ConfigurationWatchListUtil.getConfigurationWatchList(context));
    }

    @Test
    public void testGetConfigurationWatchListReturnsStoredInstance() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setContext(context);
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        ConfigurationWatchList retrieved = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertSame("The retrieved watch list must be the same instance stored in the context",
                cwl, retrieved);
    }

    // -----------------------------------------------------------------------
    // Tests for package‑private helper methods (addInfo, addWarn, addStatus)
    // -----------------------------------------------------------------------

    @Test
    public void testAddInfoCreatesInfoStatusWithCorrectOrigin() {
        String msg = "test info message";
        ConfigurationWatchListUtil.addInfo(context, msg);

        Status status = findStatusOfClass(InfoStatus.class);
        assertNotNull("InfoStatus should have been added", status);
        assertEquals("Message must match the supplied one", msg, status.getMessage());
        assertSame("Origin must be the internal singleton 'origin'", ConfigurationWatchListUtil.origin, status.getOrigin());
    }

    @Test
    public void testAddWarnCreatesWarnStatusWithCorrectOrigin() {
        String msg = "test warning message";
        ConfigurationWatchListUtil.addWarn(context, msg);

        Status status = findStatusOfClass(WarnStatus.class);
        assertNotNull("WarnStatus should have been added", status);
        assertEquals("Message must match the supplied one", msg, status.getMessage());
        assertSame("Origin must be the internal singleton 'origin'", ConfigurationWatchListUtil.origin, status.getOrigin());
    }

    @Test
    public void testAddStatusHandlesNullContextGracefully() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ConfigurationWatchListUtil.addStatus(null, new InfoStatus("msg", ConfigurationWatchListUtil.origin));
            String output = baos.toString().trim();
            assertTrue("When context is null, a diagnostic line must be printed",
                    output.contains("Null context in " + ConfigurationWatchList.class.getName()));
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testAddStatusHandlesNullStatusManagerGracefully() {
        // Context with a null StatusManager
        Context ctx = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) { }
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) { }
            @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
            @Override public String getName() { return "nullSM"; }
            @Override public void setName(String name) { }
            @Override public long getBirthTime() { return 0; }
            @Override public Object getConfigurationLock() { return new Object(); }
            @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public ExecutorService getExecutorService() { return null; }
            @Override public ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(LifeCycle component) { }
            @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        };

        // Should not throw any exception
        ConfigurationWatchListUtil.addStatus(ctx, new WarnStatus("warn", ConfigurationWatchListUtil.origin));
        // No status should be recorded because the manager is null
        // (nothing to assert – just the absence of NPE is the success criterion)
    }
}
