package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import org.junit.Before;

import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class GenericXMLConfiguratorTest {

    private TestContext testContext;
    private TestConfigurator configurator;

    @Before
    public void setUp() {
        testContext = new TestContext();
        configurator = new TestConfigurator();
        configurator.setContext(testContext);
    }

    /**
     * Verify that {@code informContextOfURLUsedForConfiguration} correctly stores the
     * URL in the {@link ConfigurationWatchListUtil}.
     */
    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL url = tempFile.toURI().toURL();

        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(testContext, url);
        URL stored = ConfigurationWatchListUtil.getMainWatchURL(testContext);
        assertEquals("The URL stored in the watch list must be the one passed in", url, stored);
    }

    /**
     * {@code getRuleStore()} must lazily create a {@link SimpleRuleStore}
     * and return the same instance on subsequent calls.
     */
    @Test
    public void testGetRuleStoreLazyInit() {
        RuleStore rs1 = configurator.getRuleStore();
        RuleStore rs2 = configurator.getRuleStore();

        assertNotNull("RuleStore must be created", rs1);
        assertSame("Subsequent calls must return the same instance", rs1, rs2);
        assertTrue("RuleStore should be a SimpleRuleStore", rs1 instanceof SimpleRuleStore);
    }

    /**
     * The safe‑configuration registration/retrieval pair must store and retrieve the
     * same {@link Model} instance.
     */
    @Test
    public void testRegisterAndRecallSafeConfiguration() {
        Model model = new Model();
        configurator.registerSafeConfiguration(model);
        Model retrieved = configurator.recallSafeConfiguration();
        assertSame("The recalled model must be the same instance that was registered", model, retrieved);
    }

    /**
     * When {@code buildModelFromSaxEventList} returns {@code null} the configurator
     * must add an error with {@link ErrorCodes#EMPTY_MODEL_STACK}.
     */
    @Test
    public void testDoConfigureWithNullModelTriggersError() throws Exception {
        // Force the configurator to return null for the model.
        configurator.setForceNullModel(true);

        // An empty (but syntactically valid) XML input – the content does not matter because
        // the overridden method will ignore it.
        InputStream is = new ByteArrayInputStream("<configuration/>".getBytes("UTF-8"));
        InputSource source = new InputSource(is);
        source.setSystemId("test.xml");

        configurator.doConfigure(source);

        assertEquals("Configurator must record the EMPTY_MODEL_STACK error",
                ErrorCodes.EMPTY_MODEL_STACK, configurator.getLastErrorMessage());
    }

    /**
     * After {@code processModel} the internal {@code modelInterpretationContext}
     * must be non‑null and must contain the supplied top model.
     */
    @Test
    public void testProcessModelCreatesModelInterpretationContext() throws Exception {
        Model model = new Model();
        model.setTag("configuration");

        configurator.processModel(model);

        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext must be created", mic);
        assertSame("The top model stored in the MIC must be the one supplied",
                model, mic.getTopModel());
    }

    /**
     * Verify that the {@code doConfigure(File)} overload correctly opens a file,
     * parses it and registers a safe configuration.
     */
    @Test
    public void testDoConfigureFile() throws Exception {
        // Create a tiny valid XML file.
        File tempFile = File.createTempFile("logback-config", ".xml");
        tempFile.deleteOnExit();
        try (Writer w = new OutputStreamWriter(new FileOutputStream(tempFile), "UTF-8")) {
            w.write("<configuration></configuration>");
        }

        configurator.doConfigure(tempFile);

        // The safe configuration must have been stored.
        Model safe = configurator.recallSafeConfiguration();
        assertNotNull("Safe configuration should be stored after successful file configure", safe);
        assertEquals("Root tag of the stored model must be 'configuration'",
                "configuration", safe.getTag());
    }

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * Minimal {@link Context} implementation used only for the unit tests.
     */
    private static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final List<ConfigurationEvent> events = new ArrayList<>();
        private final StatusManager statusManager = new NoOpStatusManager();
        private String name = "test-context";
        private final ReentrantLock configurationLock = new ReentrantLock();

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
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return configurationLock;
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
        public void register(LifeCycle component) {
            // no‑op for tests
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op for tests
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op for tests
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op for tests
        }

        @Override
        public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op for tests
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            events.add(configurationEvent);
        }

        // -----------------------------------------------------------------
        // Helper to retrieve captured events
        // -----------------------------------------------------------------
        List<ConfigurationEvent> getCapturedEvents() {
            return events;
        }
    }

    /**
     * Very small {@link StatusManager} implementation that discards everything.
     */
    private static class NoOpStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s) {}
        @Override public void addError(String s, Throwable throwable) {}
        @Override public void addError(Status status) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s) {}
        @Override public void addError(String s, Throwable throwable) {}
        @Override public void addError(Status status) {}
        @Override public void addInfo(String s, Throwable throwable, int i) {}
        @Override public void addWarn(String s, Throwable throwable, int i) {}
        @Override public void addError(String s, Throwable throwable, int i) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status) {}
        @Override public void addInfo(String s, Throwable throwable) {}
    }

    /**
     * Concrete subclass used for testing.  It provides no‑op implementations for the
     * abstract methods and allows us to capture error messages.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        private boolean forceNullModel = false;
        private String lastErrorMessage = null;

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rules needed for the unit tests.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed.
        }

        // -----------------------------------------------------------------
        // Helper to force a null model from {@code buildModelFromSaxEventList}
        // -----------------------------------------------------------------
        void setForceNullModel(boolean flag) {
            this.forceNullModel = flag;
        }

        @Override
        public Model buildModelFromSaxEventList(List<SaxEvent> saxEvents) throws JoranException {
            if (forceNullModel) {
                return null;
            }
            return super.buildModelFromSaxEventList(saxEvents);
        }

        // -----------------------------------------------------------------
        // Capture the last error message for assertions.
        // -----------------------------------------------------------------
        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
            super.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.lastErrorMessage = msg;
            super.addError(msg, ex);
        }

        String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }
}
