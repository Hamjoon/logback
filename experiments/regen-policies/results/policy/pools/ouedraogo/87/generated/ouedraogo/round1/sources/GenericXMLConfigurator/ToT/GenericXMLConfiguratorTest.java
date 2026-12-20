package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;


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
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Concrete implementation of {@link GenericXMLConfigurator} used for testing.
 * The abstract methods are implemented with no‑op behaviour – the tests focus on the
 * logic present in {@code GenericXMLConfigurator} itself.
 */
class TestConfigurator extends GenericXMLConfigurator {

    @Override
    protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        // No rules – the interpreter will just build a simple model.
    }

    @Override
    protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        // No implicit rules needed for the tests.
    }

    @Override
    protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
        // No special model handlers required.
    }
}

/**
 * Minimal {@link Context} implementation that records objects, properties and status messages.
 */
class SimpleContext implements Context {

    private final Map<String, Object> objectMap = new HashMap<>();
    private final Map<String, String> propertyMap = new HashMap<>();
    private final SimpleStatusManager statusManager = new SimpleStatusManager();
    private final ReentrantLock configurationLock = new ReentrantLock();
    private ConfigurationEvent lastEvent;

    @Override public StatusManager getStatusManager() { return statusManager; }

    @Override public Object getObject(String key) { return objectMap.get(key); }

    @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

    @Override public String getProperty(String key) { return propertyMap.get(key); }

    @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

    @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

    @Override public String getName() { return "testContext"; }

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

    @Override public void fireConfigurationEvent(ch.qos.logback.core.joran.spi.ConfigurationEvent configurationEvent) {
        this.lastEvent = configurationEvent;
    }

    // Helper for assertions
    ConfigurationEvent getLastEvent() { return lastEvent; }
}

/**
 * Very small {@link StatusManager} that simply stores added {@link Status} objects.
 */
class SimpleStatusManager implements StatusManager {

    private final List<Status> statusList = new ArrayList<>();

    @Override public void add(Status status) { statusList.add(status); }

    @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

    // The remaining methods are not needed for the current test suite.
    @Override public void addInfo(String msg) {}
    @Override public void addInfo(String msg, Throwable ex) {}
    @Override public void addWarn(String msg) {}
    @Override public void addWarn(String msg, Throwable ex) {}
    @Override public void addError(String msg) {}
    @Override public void addError(String msg, Throwable ex) {}
    @Override public void add(Status status, int i) {}
    @Override public void add(Status status, int i, int i1) {}
    @Override public void add(Status status, int i, int i1, int i2) {}
    @Override public void add(Status status, int i, int i1, int i2, int i3) {}
    @Override public void add(Status status, int i, int i1, int i2, int i3, int i4) {}
    @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5) {}
    @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6) {}
    @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7) {}
    @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {}
    @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9) {}
    @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10) {}
    @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11) {}
    @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12) {}
    @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13) {}
    @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14) {}
    @Override public void clear() {}
    @Override public void reset() {}
    @Override public List<Status> getCopyOfStatusList(int i) { return getCopyOfStatusList(); }
}

/**
 * JUnit‑4 test suite for {@link GenericXMLConfigurator}.
 */
public class GenericXMLConfiguratorTest {

    private SimpleContext createContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.setContext(ctx); // ContextAwareBase expects a context – set it to itself.
        return ctx;
    }

    /**
     * Helper that writes a minimal XML document into a temporary file and returns the file.
     */
    private File writeTempXmlFile(String xmlContent) throws IOException {
        File temp = File.createTempFile("logback-test", ".xml");
        temp.deleteOnExit();
        try (Writer w = new OutputStreamWriter(new FileOutputStream(temp), "UTF-8")) {
            w.write(xmlContent);
        }
        return temp;
    }

    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        SimpleContext ctx = createContext();
        URL url = new URL("file:/tmp/dummy.xml");
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(ctx, url);
        assertThat(ConfigurationWatchListUtil.getMainWatchURL(ctx), is(url));
    }

    @Test
    public void testDoConfigureWithValidURL() throws Exception {
        SimpleContext ctx = createContext();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(ctx);

        File xmlFile = writeTempXmlFile("<root><child/></root>");
        URL url = xmlFile.toURI().toURL();

        configurator.doConfigure(url);

        // After a successful configuration the model should be stored as a safe configuration.
        Model safe = (Model) ctx.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
        assertNotNull("Safe configuration should be registered", safe);
    }

    @Test(expected = JoranException.class)
    public void testDoConfigureWithInvalidURL() throws Exception {
        SimpleContext ctx = createContext();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(ctx);

        // URL points to a non‑existent file.
        URL badUrl = new URL("file:/nonexistent-xyz-12345.xml");
        configurator.doConfigure(badUrl);
    }

    @Test(expected = JoranException.class)
    public void testDoConfigureFileOpenError() throws Exception {
        SimpleContext ctx = createContext();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(ctx);

        // File does not exist.
        File nonExistent = new File("does-not-exist-abc.xml");
        configurator.doConfigure(nonExistent);
    }

    @Test
    public void testPopulateSaxEventRecorderProducesEvents() throws Exception {
        SimpleContext ctx = createContext();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(ctx);

        String xml = "<root><child>text</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        InputSource source = new InputSource(is);
        source.setSystemId("test.xml");

        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);
        List<SaxEvent> events = recorder.getSaxEventList();

        assertFalse("Recorder should have produced at least one event", events.isEmpty());
        // The first event should correspond to the start of the document (a StartEvent inside the list)
        // Since SaxEvent is generic we only check that the list size reflects the XML structure.
        assertThat(events.size(), greaterThanOrEqualTo(2));
    }

    @Test
    public void testDoConfigureEmptySaxEventListProducesWarning() throws Exception {
        // Subclass that forces an empty SaxEventRecorder.
        class EmptyRecorderConfigurator extends TestConfigurator {
            @Override
            public SaxEventRecorder populateSaxEventRecorder(final InputSource inputSource) throws JoranException {
                // Return a recorder that never records any events.
                return new SaxEventRecorder(getContext());
            }
        }

        SimpleContext ctx = createContext();
        EmptyRecorderConfigurator configurator = new EmptyRecorderConfigurator();
        configurator.setContext(ctx);

        String xml = "<root></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        InputSource source = new InputSource(is);
        source.setSystemId("empty.xml");

        configurator.doConfigure(source);

        // Verify that a warning status was added.
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        boolean found = statuses.stream()
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("Empty sax event list"));
        assertTrue("A warning about an empty sax event list should have been logged", found);
    }

    @Test
    public void testBuildModelFromSaxEventListCreatesModel() throws Exception {
        SimpleContext ctx = createContext();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(ctx);

        String xml = "<root><leaf/></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        InputSource source = new InputSource(is);
        source.setSystemId("model.xml");

        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);
        List<SaxEvent> events = recorder.getSaxEventList();

        Model model = configurator.buildModelFromSaxEventList(events);
        assertNotNull("Model should be built from sax events", model);
        // The top model's tag should be "root" for this simple XML.
        assertEquals("root", model.getTag());
    }

    @Test
    public void testRegisterAndRecallSafeConfiguration() throws Exception {
        SimpleContext ctx = createContext();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(ctx);

        // Build a dummy model manually.
        Model dummy = new Model() {
            @Override public String getTag() { return "dummy"; }
        };
        configurator.registerSafeConfiguration(dummy);

        Model recalled = configurator.recallSafeConfiguration();
        assertSame("Recalled model should be the same instance that was registered", dummy, recalled);
    }

    @Test
    public void testProcessModelUsesConfigurationLock() throws Exception {
        SimpleContext ctx = createContext();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(ctx);

        // Build a minimal model.
        Model model = new Model() {
            @Override public String getTag() { return "root"; }
        };

        // Ensure the lock is not held before processing.
        assertFalse("Lock should be free before processModel", ctx.getConfigurationLock().isLocked());

        configurator.processModel(model);

        // After processing the lock must be released again.
        assertFalse("Lock must be released after processModel", ctx.getConfigurationLock().isLocked());

        // Verify that the modelInterpretationContext was correctly populated.
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext must be created", mic);
        assertSame("Top model must be stored in the MIC", model, mic.getTopModel());
    }

    @Test
    public void testSanityCheckDefaultDoesNothing() throws Exception {
        // The default implementation is empty – we just ensure it does not throw.
        SimpleContext ctx = createContext();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(ctx);

        Model dummy = new Model() {
            @Override public String getTag() { return "dummy"; }
        };
        configurator.sanityCheck(dummy); // should complete without exception
    }
}
