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

public class ConfigurationWatchListUtilTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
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

        @Override
        public String getName() {
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no‑op for test
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public java.util.concurrent.locks.ReentrantLock getConfigurationLock() {
            return new java.util.concurrent.locks.ReentrantLock();
        }

        @Override
        public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public java.util.concurrent.ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public java.util.concurrent.ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op for test
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op for test
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op for test
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op for test
        }

        @Override
        public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op for test
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op for test
        }
    }

    /**
     * Minimal {@link StatusManager} that records added {@link Status} objects.
     */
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
        public boolean add(ch.qos.logback.core.status.StatusListener listener) {
            return false;
        }

        @Override
        public void remove(ch.qos.logback.core.status.StatusListener listener) {
            // no‑op
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public List<ch.qos.logback.core.status.StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    @Test
    public void testRegisterConfigurationWatchList() {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ConfigurationWatchListUtil.registerConfigurationWatchList(ctx, cwl);
        Object retrieved = ctx.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The registered ConfigurationWatchList should be stored in the context", cwl, retrieved);
    }

    @Test
    public void testSetMainWatchURLCreatesNewCWLWhenMissing() throws MalformedURLException {
        SimpleContext ctx = new SimpleContext();
        URL url = new URL("file:/tmp/main.xml");
        // No C WL attached yet
        ConfigurationWatchListUtil.setMainWatchURL(ctx, url);
        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertNotNull("A new ConfigurationWatchList should be created", cwl);
        assertEquals("The main URL should be set on the newly created watch list", url, cwl.getMainURL());
    }

    @Test
    public void testSetMainWatchURLReplacesExistingMainURL() throws MalformedURLException {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);
        URL first = new URL("file:/tmp/first.xml");
        cwl.setMainURL(first);
        // Now replace
        URL second = new URL("file:/tmp/second.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx, second);
        assertEquals("The main URL should be replaced with the new one", second, cwl.getMainURL());
    }

    @Test
    public void testWatchPredicateFulfilledWhenNoCWL() {
        SimpleContext ctx = new SimpleContext();
        assertFalse("watchPredicateFulfilled should return false when no ConfigurationWatchList is present",
                ConfigurationWatchListUtil.watchPredicateFulfilled(ctx));
    }

    @Test
    public void testGetMainWatchURLWhenNoCWL() {
        SimpleContext ctx = new SimpleContext();
        assertNull("getMainWatchURL should return null when no ConfigurationWatchList is present",
                ConfigurationWatchListUtil.getMainWatchURL(ctx));
    }

    @Test
    public void testAddToWatchListCreatesCWLWhenAskedAndProtocolIsWatchable() throws MalformedURLException {
        SimpleContext ctx = new SimpleContext();
        URL url = new URL("file:/tmp/config.xml");
        // No C WL yet, ask to create one
        ConfigurationWatchListUtil.addToWatchList(ctx, url, true);
        ConfigurationWatchList cwl = ConfigurationWatchListUtil.getConfigurationWatchList(ctx);
        assertNotNull("CWL should have been created", cwl);
        // The URL should now be part of the watch list – we can verify via the internal file list
        assertFalse("The watch list should contain at least one entry after addition",
                cwl.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testAddToWatchListDoesNotCreateCWLWhenCreateFlagFalse() throws MalformedURLException {
        SimpleContext ctx = new SimpleContext();
        URL url = new URL("file:/tmp/ignore.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, url, false);
        // No CWL should be present
        assertNull("CWL should not be created when createCWL flag is false", ConfigurationWatchListUtil.getConfigurationWatchList(ctx));
        // A WarnStatus should have been added to the status manager
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, statuses.size());
        Status status = statuses.get(0);
        assertTrue("The status should be a WarnStatus", status instanceof WarnStatus);
        assertTrue("Warn message should contain the word 'Null ConfigurationWatchList'",
                status.getMessage().contains("Null ConfigurationWatchList"));
    }

    @Test
    public void testAddToWatchListIgnoresNonWatchableProtocol() throws MalformedURLException {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);
        URL ftpUrl = new URL("ftp://example.com/config.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, ftpUrl);
        // No entry should be added to the watch list
        assertTrue("Watch list should stay empty for non‑watchable protocol", cwl.getCopyOfFileWatchList().isEmpty());
        // Two InfoStatus messages should have been emitted
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("Two info statuses should have been added", 2, statuses.size());
        assertTrue("First status should be InfoStatus", statuses.get(0) instanceof InfoStatus);
        assertTrue("Second status should be InfoStatus", statuses.get(1) instanceof InfoStatus);
        assertTrue("First message should mention that the URL will not be added",
                statuses.get(0).getMessage().contains("Will not add configuration file"));
        assertTrue("Second message should list the watchable protocols",
                statuses.get(1).getMessage().contains("Only the protocols"));
    }

    @Test
    public void testAddToWatchListAddsInfoWhenProtocolIsWatchable() throws MalformedURLException {
        SimpleContext ctx = new SimpleContext();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        ctx.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);
        URL httpUrl = new URL("http://example.com/config.xml");
        ConfigurationWatchListUtil.addToWatchList(ctx, httpUrl);
        // The URL should be added
        assertFalse("Watch list should contain the URL after addition", cwl.getCopyOfFileWatchList().isEmpty());
        // One InfoStatus should have been added
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("One info status should have been added", 1, statuses.size());
        assertTrue("Status should be InfoStatus", statuses.get(0) instanceof InfoStatus);
        assertTrue("Info message should mention that the URL will be added",
                statuses.get(0).getMessage().contains("Will add"));
    }
}
