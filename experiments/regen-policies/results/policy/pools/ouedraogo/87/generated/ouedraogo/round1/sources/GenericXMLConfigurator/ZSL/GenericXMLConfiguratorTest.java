package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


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
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.*;
import java.net.URL;
import java.net.MalformedURLException;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class GenericXMLConfiguratorTest {

    /** -----------------------------------------------------------------------
     *  Simple in‑memory implementation of {@link Context}.  Only the methods
     *  required by the tests are implemented.
     * ----------------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final ReentrantLock lock = new ReentrantLock();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "testContext";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return lock; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.joran.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** -----------------------------------------------------------------------
     *  Minimal {@link StatusManager} implementation – it merely stores statuses.
     * ----------------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addStatus(Status status) { statusList.add(status); }
        @Override public void addInfo(Status status) { statusList.add(status); }
        @Override public void addWarn(Status status) { statusList.add(status); }
        @Override public void addError(Status status) { statusList.add(status); }
        @Override public void addInfo(String msg, Object... args) { /* no‑op */ }
        @Override public void addWarn(String msg, Object... args) { /* no‑op */ }
        @Override public void addError(String msg, Object... args) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable t, Object... args) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable t, Object... args) { /* no‑op */ }
        @Override public void addError(String msg, Throwable t, Object... args) { /* no‑op */ }
        @Override public boolean isReset() { return false; }
        @Override public void reset() { statusList.clear(); }
    }

    /** -----------------------------------------------------------------------
     *  Concrete subclass of {@link GenericXMLConfigurator} used for testing.
     *  All abstract methods are implemented as no‑ops and the class records
     *  messages passed to {@code addInfo}/{@code addWarn}/{@code addError}
     *  for later assertions.
     * ----------------------------------------------------------------------- */
    private static class TestConfigurator extends GenericXMLConfigurator {
        String lastInfo;
        String lastWarn;
        String lastError;
        boolean doConfigureInputSourceCalled = false;

        @Override protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rules – we are testing infrastructure, not model building.
        }

        @Override protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for the tests.
        }

        @Override public void addInfo(String msg) {
            this.lastInfo = msg;
        }

        @Override public void addWarn(String msg) {
            this.lastWarn = msg;
        }

        @Override public void addError(String msg) {
            this.lastError = msg;
        }

        @Override public void doConfigure(InputSource inputSource) throws JoranException {
            // Capture that this overload is invoked.
            this.doConfigureInputSourceCalled = true;
            // Delegate to the real implementation to keep behaviour realistic.
            super.doConfigure(inputSource);
        }
    }

    private SimpleContext context;
    private TestConfigurator configurator;

    @Before
    public void setUp() {
        context = new SimpleContext();
        configurator = new TestConfigurator();
        configurator.setContext(context);
    }

    @After
    public void tearDown() {
        context = null;
        configurator = null;
    }

    /** -----------------------------------------------------------------------
     *  1. Verify that {@code getRuleStore()} lazily creates a {@link SimpleRuleStore}
     *     and returns the same instance on subsequent calls.
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetRuleStoreSingleton() {
        RuleStore rs1 = configurator.getRuleStore();
        RuleStore rs2 = configurator.getRuleStore();
        assertNotNull("RuleStore should not be null", rs1);
        assertTrue("RuleStore should be an instance of SimpleRuleStore", rs1 instanceof SimpleRuleStore);
        assertSame("Subsequent calls must return the same instance", rs1, rs2);
    }

    /** -----------------------------------------------------------------------
     *  2. {@code informContextOfURLUsedForConfiguration} must store the URL in the
     *     context through {@link ConfigurationWatchListUtil}.
     * ----------------------------------------------------------------------- */
    @Test
    public void testInformContextOfURLUsedForConfiguration() throws MalformedURLException {
        File tmp = File.createTempFile("config", ".xml");
        tmp.deleteOnExit();
        URL url = tmp.toURI().toURL();

        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, url);
        URL stored = ConfigurationWatchListUtil.getMainWatchURL(context);
        assertEquals("The URL stored in the context must be the same as the one supplied",
                url, stored);
    }

    /** -----------------------------------------------------------------------
     *  3. {@code doConfigure(File)} must throw {@link JoranException} when the file
     *     cannot be opened.
     * ----------------------------------------------------------------------- */
    @Test(expected = JoranException.class)
    public void testDoConfigureFileNotFound() throws Exception {
        File nonExistent = new File("nonexistent-" + System.nanoTime() + ".xml");
        configurator.doConfigure(nonExistent);
    }

    /** -----------------------------------------------------------------------
     *  4. {@code doConfigure(URL)} must propagate IO errors as {@link JoranException}.
     * ----------------------------------------------------------------------- */
    @Test(expected = JoranException.class)
    public void testDoConfigureUrlIOException() throws Exception {
        // Construct a URL that points to a non‑existent file.
        File nonExistent = new File("nonexistent-" + System.nanoTime() + ".xml");
        URL badUrl = nonExistent.toURI().toURL();
        configurator.doConfigure(badUrl);
    }

    /** -----------------------------------------------------------------------
     *  5. Verify that {@code doConfigure(InputStream)} delegates to the
     *     {@code doConfigure(InputSource)} overload.
     * ----------------------------------------------------------------------- */
    @Test
    public void testDoConfigureInputStreamDelegates() throws Exception {
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        configurator.doConfigure(is);
        assertTrue("doConfigure(InputSource) should have been called", configurator.doConfigureInputSourceCalled);
    }

    /** -----------------------------------------------------------------------
     *  6. Verify that {@code doConfigure(InputStream, String)} also delegates.
     * ----------------------------------------------------------------------- */
    @Test
    public void testDoConfigureInputStreamWithSystemIdDelegates() throws Exception {
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        configurator.doConfigure(is, "mySystemId");
        assertTrue("doConfigure(InputSource) should have been called", configurator.doConfigureInputSourceCalled);
    }

    /** -----------------------------------------------------------------------
     *  7. The {@code populateSaxEventRecorder} method must return a recorder whose
     *     event list contains at least one event for a well‑formed XML document.
     * ----------------------------------------------------------------------- */
    @Test
    public void testPopulateSaxEventRecorder() throws Exception {
        String xml = "<configuration><appender name=\"A\" class=\"ch.qos.logback.core.ConsoleAppender\"/></configuration>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes("UTF-8")));
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull("Event list must not be null", events);
        assertFalse("Event list should contain events for a non‑empty XML", events.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  8. The {@code registerSafeConfiguration} / {@code recallSafeConfiguration}
     *     pair must store and retrieve the supplied {@link Model} instance.
     * ----------------------------------------------------------------------- */
    @Test
    public void testRegisterAndRecallSafeConfiguration() {
        Model model = new Model();
        configurator.registerSafeConfiguration(model);
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("The recalled model must be the same instance that was registered", model, recalled);
    }

    /** -----------------------------------------------------------------------
     *  9. Ensure that {@code getModelInterpretationContext()} returns the object
     *     built by {@code buildModelInterpretationContext()}.
     * ----------------------------------------------------------------------- */
    @Test
    public void testModelInterpretationContextCreation() {
        // The protected method is invoked indirectly via processModel().
        // To trigger it we call processModel with a dummy model.
        Model dummy = new Model();
        configurator.processModel(dummy);
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext should have been created", mic);
        assertSame("Top model set in MIC must be the dummy model", dummy, mic.getTopModel());
    }

    /** -----------------------------------------------------------------------
     *  10. Verify that {@code getModelInterpretationContext()} returns {@code null}
     *      before any configuration work has been performed.
     * ----------------------------------------------------------------------- */
    @Test
    public void testModelInterpretationContextInitiallyNull() {
        assertNull("Before any processing the modelInterpretationContext must be null",
                configurator.getModelInterpretationContext());
    }
}
