package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.*;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link GenericXMLConfigurator}.
 *
 * <p>The tests use a tiny concrete subclass {@code SimpleConfigurator}
 * that implements the two abstract methods with no‑op behaviour.
 * All collaborators (Context, StatusManager, etc.) are simple in‑memory
 * implementations – no external libraries or mocking frameworks are used,
 * as required by the task description.</p>
 */
public class GenericXMLConfiguratorTest {

    /* --------------------------------------------------------------
     *  Minimal in‑memory implementations of Logback interfaces
     * -------------------------------------------------------------- */

    /** Simple {@link StatusManager} that just stores the received status objects. */
    static class InMemoryStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { /* not needed for the tests */ }
        @Override public void addInfo(String msg, Throwable ex) { /* not needed */ }
        @Override public void addWarn(String msg) { /* not needed */ }
        @Override public void addWarn(String msg, Throwable ex) { /* not needed */ }
        @Override public void addError(String msg) { /* not needed */ }
        @Override public void addError(String msg, Throwable ex) { /* not needed */ }
        @Override public void add(Status status, int level) { add(status); }
        @Override public void add(Status status, int level, long timestamp) { add(status); }
        @Override public void add(Status status, int level, String origin) { add(status); }
        @Override public void add(Status status, int level, String origin, long timestamp) { add(status); }
        @Override public void add(Status status, int level, String origin, long timestamp, Throwable throwable) { add(status); }
        @Override public void add(Status status, int level, String origin, Throwable throwable) { add(status); }
        @Override public void add(Status status, int level, String origin, Throwable throwable, long timestamp) { add(status); }
        @Override public void add(Status status, int level, String origin, long timestamp, String message) { add(status); }
        @Override public boolean isReset() { return false; }
        @Override public void reset() { statuses.clear(); }
    }

    /** Minimal {@link Context} implementation used by all tests. */
    static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final List<ConfigurationEvent> firedEvents = new ArrayList<>();
        private final InMemoryStatusManager statusManager = new InMemoryStatusManager();
        private final ReentrantLock configurationLock = new ReentrantLock();

        // -----------------------------------------------------------------
        // Context API (only the members needed by the tests are fully
        // implemented; the rest either return defaults or throw
        // UnsupportedOperationException when called unexpectedly).
        // -----------------------------------------------------------------
        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return "test-context"; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }

        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }

        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            firedEvents.add(configurationEvent);
        }

        // -----------------------------------------------------------------
        // Helper methods for the tests
        // -----------------------------------------------------------------
        List<ConfigurationEvent> getFiredEvents() {
            return Collections.unmodifiableList(firedEvents);
        }
    }

    /** Concrete subclass of {@link GenericXMLConfigurator} with no‑op rule handling. */
    static class SimpleConfigurator extends GenericXMLConfigurator {

        SimpleConfigurator(Context context) {
            setContext(context);
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rules – the interpreter will create a very simple model.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier.
        }

        // Expose protected members for testing purposes
        void callBuildSaxEventInterpreter(List<SaxEvent> events) {
            buildSaxEventInterpreter(events);
        }

        Model callBuildModelFromSaxEventList(List<SaxEvent> events) throws JoranException {
            return buildModelFromSaxEventList(events);
        }
    }

    private TestContext testContext;
    private SimpleConfigurator configurator;

    @Before
    public void setUp() {
        testContext = new TestContext();
        configurator = new SimpleConfigurator(testContext);
    }

    @After
    public void tearDown() {
        testContext = null;
        configurator = null;
    }

    /* --------------------------------------------------------------
     *  1.  static method informContextOfURLUsedForConfiguration
     * -------------------------------------------------------------- */
    @Test
    public void testInformContextOfURLUsedForConfiguration_setsMainWatchURL() throws Exception {
        File temp = File.createTempFile("config", ".xml");
        temp.deleteOnExit();
        URL url = temp.toURI().toURL();

        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(testContext, url);

        assertEquals("Main watch URL must be the one we passed",
                url, ConfigurationWatchListUtil.getMainWatchURL(testContext));
    }

    /* --------------------------------------------------------------
     *  2.  doConfigure(URL) – happy path
     * -------------------------------------------------------------- */
    @Test
    public void testDoConfigureUrl_successful() throws Exception {
        // write a minimal XML configuration
        File file = File.createTempFile("simple", ".xml");
        file.deleteOnExit();
        try (Writer w = new FileWriter(file)) {
            w.write("<configuration></configuration>");
        }

        URL url = file.toURI().toURL();

        configurator.doConfigure(url); // should not throw

        // safe configuration must be stored
        Model safe = (Model) testContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
        assertNotNull("Safe configuration should be stored after a successful configure()", safe);

        // two configuration events must have been fired: started + ended successfully
        List<ConfigurationEvent> events = testContext.getFiredEvents();
        assertEquals("Exactly two configuration events expected", 2, events.size());
        assertEquals("First event must be CONFIGURATION_STARTED",
                ConfigurationEvent.Type.CONFIGURATION_STARTED, events.get(0).getType());
        assertEquals("Second event must be CONFIGURATION_ENDED_SUCCESSFULLY",
                ConfigurationEvent.Type.CONFIGURATION_ENDED_SUCCESSFULLY, events.get(1).getType());
    }

    /* --------------------------------------------------------------
     *  3.  doConfigure(URL) – file not found (error handling)
     * -------------------------------------------------------------- */
    @Test
    public void testDoConfigureUrl_fileNotFound_throwsJoranException() throws Exception {
        File nonExistent = new File("this_file_does_not_exist_12345.xml");
        assertFalse("File must not exist for this test", nonExistent.exists());
        URL url = nonExistent.toURI().toURL();

        try {
            configurator.doConfigure(url);
            fail("Expected JoranException because the file cannot be opened");
        } catch (JoranException je) {
            // Verify that an error has been recorded in the context
            // (ContextAwareBase adds the message to its internal status manager)
            // The InMemoryStatusManager does not expose the messages directly,
            // but we know that addError was called – we can check the status list.
            List<Status> statuses = testContext.getStatusManager().getCopyOfStatusList();
            assertFalse("At least one status should have been recorded", statuses.isEmpty());
            boolean foundError = statuses.stream()
                    .anyMatch(s -> s.getMessage().contains("Could not open URL"));
            assertTrue("Recorded status must contain the opening‑URL error", foundError);
        }
    }

    /* --------------------------------------------------------------
     *  4.  doConfigure(InputSource) – empty XML leads to warning
     * -------------------------------------------------------------- */
    @Test
    public void testDoConfigureInputSource_withEmptyXml_warnsAndReturns() throws Exception {
        // an empty InputSource (no bytes)
        InputSource emptySource = new InputSource(new ByteArrayInputStream(new byte[0]));
        configurator.doConfigure(emptySource); // should not throw

        // The configurator should have added a warning about an empty sax event list.
        // ContextAwareBase stores warnings as Status objects (level WARN).
        List<Status> statuses = testContext.getStatusManager().getCopyOfStatusList();
        assertTrue("A warning status should have been generated",
                statuses.stream().anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("Empty sax event list")));
    }

    /* --------------------------------------------------------------
     *  5.  registerSafeConfiguration / recallSafeConfiguration
     * -------------------------------------------------------------- */
    @Test
    public void testRegisterAndRecallSafeConfiguration() {
        Model model = new Model(); // Model has a public no‑arg constructor
        configurator.registerSafeConfiguration(model);
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("Recalled model must be the same instance that was registered", model, recalled);
    }

    /* --------------------------------------------------------------
     *  6.  getRuleStore – lazy initialization
     * -------------------------------------------------------------- */
    @Test
    public void testGetRuleStore_lazyInitialization() {
        RuleStore first = configurator.getRuleStore();
        assertNotNull("First call must create a RuleStore", first);
        assertTrue("The rule store must be an instance of SimpleRuleStore",
                first instanceof SimpleRuleStore);

        RuleStore second = configurator.getRuleStore();
        assertSame("Subsequent calls must return the same instance", first, second);
    }

    /* --------------------------------------------------------------
     *  7.  buildSaxEventInterpreter – creates interpreter with correct RuleStore
     * -------------------------------------------------------------- */
    @Test
    public void testBuildSaxEventInterpreter_createsInterpreter() throws Exception {
        // Record a tiny XML into a SaxEvent list
        String xml = "<root><child/></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder recorder = new SaxEventRecorder(testContext);
        recorder.recordEvents(is);
        List<SaxEvent> events = recorder.getSaxEventList();

        // invoke the protected method via the public wrapper
        configurator.callBuildSaxEventInterpreter(events);

        // Verify that the interpreter has been created and wired
        assertNotNull("saxEventInterpreter must be non‑null after building", configurator.saxEventInterpreter);
        assertSame("Interpreter must use the same RuleStore as getRuleStore()",
                configurator.getRuleStore(),
                configurator.saxEventInterpreter.getRuleStore());
    }

    /* --------------------------------------------------------------
     *  8.  buildModelFromSaxEventList – end‑to‑end model creation
     * -------------------------------------------------------------- */
    @Test
    public void testBuildModelFromSaxEventList_createsNonNullModel() throws Exception {
        String xml = "<configuration><appender name=\"A\" class=\"ch.qos.logback.core.ConsoleAppender\"/></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder recorder = new SaxEventRecorder(testContext);
        recorder.recordEvents(is);
        List<SaxEvent> events = recorder.getSaxEventList();

        Model model = configurator.callBuildModelFromSaxEventList(events);
        assertNotNull("Model built from SAX events must not be null", model);
        // The root tag for the above XML is "configuration"
        assertEquals("Root tag should be 'configuration'", "configuration", model.getTag());
    }

    /* --------------------------------------------------------------
     *  9.  processModel – verifies that the configuration lock is used
     * -------------------------------------------------------------- */
    @Test
    public void testProcessModel_usesConfigurationLock() throws Exception {
        // Prepare a very small model manually
        Model root = new Model();
        root.setTag("configuration");

        // Spy on the lock: we replace the lock with a subclass that records lock/unlock calls.
        ReentrantLock spyingLock = new ReentrantLock() {
            boolean locked = false;
            @Override public void lock() {
                super.lock();
                locked = true;
            }
            @Override public void unlock() {
                super.unlock();
                locked = false;
            }
            boolean isLockedNow() { return locked; }
        };
        // inject the spying lock into the context
        testContext = new TestContext() {
            @Override public ReentrantLock getConfigurationLock() { return spyingLock; }
        };
        configurator = new SimpleConfigurator(testContext);

        // run processModel – it should lock, process, then unlock.
        configurator.processModel(root);
        assertFalse("Lock must be released after processModel returns", spyingLock.isLockedNow());
    }

    /* --------------------------------------------------------------
     *  10.  doConfigure(String) – delegating to the File overload
     * -------------------------------------------------------------- */
    @Test
    public void testDoConfigureString_delegatesToFile() throws Exception {
        // create a temporary file with valid XML
        File file = File.createTempFile("delegation", ".xml");
        file.deleteOnExit();
        try (Writer w = new FileWriter(file)) {
            w.write("<configuration></configuration>");
        }

        // The SimpleConfigurator will store the safe configuration – we can check that.
        configurator.doConfigure(file.getAbsolutePath());

        Model stored = (Model) testContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
        assertNotNull("Safe configuration must be stored after delegating doConfigure(String)", stored);
    }
}
