package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusListener;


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
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Concrete subclass used only for testing.  The abstract methods are implemented
 * as no‑ops because the tests focus on the behaviour provided by
 * {@link GenericXMLConfigurator} itself.
 */
class TestConfigurator extends GenericXMLConfigurator {

    @Override
    protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        // No custom rules for the test – the default SimpleRuleStore is sufficient.
    }

    @Override
    protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        // No implicit rules needed for the tests.
    }

    // expose protected members for testing via reflection when necessary
}

/**
 * Very small {@link Context} implementation that satisfies the contract required
 * by {@link GenericXMLConfigurator}.  Only the methods exercised by the tests
 * are fully implemented; the remaining methods return harmless defaults.
 */
class SimpleContext implements Context {

    private final Map<String, Object> objectMap = new HashMap<>();
    private final Map<String, String> propertyMap = new HashMap<>();
    private final ReentrantLock configurationLock = new ReentrantLock();
    private final SimpleStatusManager statusManager = new SimpleStatusManager();
    private String name = "test-context";

    @Override public StatusManager getStatusManager() { return statusManager; }

    @Override public Object getObject(String key) { return objectMap.get(key); }

    @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

    @Override public String getProperty(String key) { return propertyMap.get(key); }

    @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

    @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

    @Override public String getName() { return name; }

    @Override public void setName(String name) { this.name = name; }

    @Override public long getBirthTime() { return System.currentTimeMillis(); }

    @Override public ReentrantLock getConfigurationLock() { return configurationLock; }

    @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }

    @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }

    @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }

    @Override public void register(LifeCycle component) {}

    @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}

    @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

    @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}

    @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}

    @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}

    @Override public void fireConfigurationEvent(ch.qos.logback.core.joran.spi.ConfigurationEvent configurationEvent) {}

    // ----------------------------------------------------------------------
    // Helper stub for StatusManager – it merely records statuses in a list.
    // ----------------------------------------------------------------------
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        @Override public void addInfo(String msg) {}

        @Override public void addInfo(String msg, Throwable ex) {}

        @Override public void addWarn(String msg) {}

        @Override public void addWarn(String msg, Throwable ex) {}

        @Override public void addError(String msg) {}

        @Override public void addError(String msg, Throwable ex) {}

        @Override public void add(Status status, int i) {}

        @Override public int getLevel() { return 0; }

        @Override public void setLevel(int i) {}

        @Override public void addListener(ch.qos.logback.core.spi.StatusListener listener) {}

        @Override public void removeListener(ch.qos.logback.core.spi.StatusListener listener) {}

        @Override public void clear() {}

        @Override public void addAll(List<Status> statusList) {}

        @Override public void addAll(StatusManager other) {}
    }
}

/**
 * JUnit‑4 test suite that exercises the public API of {@link GenericXMLConfigurator}
 * as well as the edge‑case / exception handling logic described in the task.
 */
public class GenericXMLConfiguratorTest {

    private TestConfigurator configurator;
    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
        configurator = new TestConfigurator();
        configurator.setContext(context);
    }

    // ----------------------------------------------------------------------
    // 1.  Public method signatures (extracted for documentation)
    // ----------------------------------------------------------------------
    //   ModelInterpretationContext getModelInterpretationContext()
    //   void doConfigure(URL) throws JoranException
    //   void doConfigure(String) throws JoranException
    //   void doConfigure(File) throws JoranException
    //   static void informContextOfURLUsedForConfiguration(Context, URL)
    //   void doConfigure(InputStream) throws JoranException
    //   void doConfigure(InputStream, String) throws JoranException
    //   RuleStore getRuleStore()
    //   void doConfigure(InputSource) throws JoranException
    //   SaxEventRecorder populateSaxEventRecorder(InputSource) throws JoranException
    //   Model buildModelFromSaxEventList(List<SaxEvent>) throws JoranException
    //   void processModel(Model)
    //   void registerSafeConfiguration(Model)
    //   Model recallSafeConfiguration()
    //   void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry)
    //   ElementPath initialElementPath()
    //   void buildSaxEventInterpreter(List<SaxEvent>)
    //   void buildModelInterpretationContext()
    //   void sanityCheck(Model)
    //   void addModelHandlerAssociations(DefaultProcessor)
    // ----------------------------------------------------------------------

    // ----------------------------------------------------------------------
    // 2.  Basic functionality tests
    // ----------------------------------------------------------------------
    @Test
    public void testGetModelInterpretationContextInitiallyNull() {
        assertNull("ModelInterpretationContext should be null before any configuration",
                configurator.getModelInterpretationContext());
    }

    @Test
    public void testGetRuleStoreCreatesSimpleRuleStore() {
        RuleStore rs = configurator.getRuleStore();
        assertNotNull("RuleStore must not be null", rs);
        assertTrue("RuleStore should be an instance of SimpleRuleStore",
                rs instanceof SimpleRuleStore);
        // subsequent call must return the same instance (lazy initialisation)
        RuleStore rs2 = configurator.getRuleStore();
        assertSame("Subsequent calls must return the same RuleStore instance", rs, rs2);
    }

    @Test
    public void testRegisterAndRecallSafeConfiguration() {
        Model model = new Model();
        model.setTag("test-tag");
        configurator.registerSafeConfiguration(model);
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("Recalled model must be the same instance that was registered", model, recalled);
    }

    @Test
    public void testInformContextOfURLUsedForConfigurationDoesNotThrow() throws Exception {
        // Use a temporary file to obtain a valid URL.
        File tmp = File.createTempFile("configurator-test", ".xml");
        tmp.deleteOnExit();
        URL url = tmp.toURI().toURL();

        // The method is static and returns void – we only verify that it does not
        // raise an exception.
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, url);
    }

    @Test
    public void testDoConfigureWithMinimalValidXMLRegistersSafeConfiguration() throws Exception {
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        configurator.doConfigure(is); // uses the InputStream overload

        Model safe = configurator.recallSafeConfiguration();
        assertNotNull("A safe configuration should be registered for valid XML", safe);
        // The top model's tag is expected to be "configuration" (the root element)
        assertEquals("configuration", safe.getTag());
    }

    // ----------------------------------------------------------------------
    // 3.  Edge‑case / exception handling tests
    // ----------------------------------------------------------------------
    @Test(expected = JoranException.class)
    public void testDoConfigureFileNotFoundThrowsJoranException() throws Exception {
        // Provide a File object that does not exist.
        File nonExistent = new File("non_existent_file_12345.xml");
        configurator.doConfigure(nonExistent);
    }

    @Test(expected = JoranException.class)
    public void testDoConfigureWithInvalidURLThrowsJoranException() throws Exception {
        // Create a URL that points to a non‑existent location.
        URL badUrl = new URL("file:/non_existent_path_98765.xml");
        configurator.doConfigure(badUrl);
    }

    @Test
    public void testPopulateSaxEventRecorderProducesNonEmptyEventListForValidXML() throws Exception {
        String xml = "<configuration><appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/></configuration>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        source.setSystemId("test-system-id");

        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);
        List<SaxEvent> events = recorder.getSaxEventList();

        assertNotNull("Event list must not be null", events);
        assertFalse("Event list should contain events for a non‑empty XML", events.isEmpty());
    }

    @Test
    public void testBuildModelFromSaxEventListCreatesModel() throws Exception {
        // Re‑use the XML from the previous test to obtain a list of SaxEvents.
        String xml = "<configuration><appender name=\"A\" class=\"X\"/></configuration>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);
        List<SaxEvent> events = recorder.getSaxEventList();

        Model model = configurator.buildModelFromSaxEventList(events);
        assertNotNull("Model built from sax events must not be null", model);
        assertEquals("Root tag should be 'configuration'", "configuration", model.getTag());
    }

    @Test
    public void testProcessModelDoesNotThrowAndLeavesModelIntact() throws Exception {
        // Build a tiny model manually.
        Model root = new Model();
        root.setTag("configuration");
        Model child = new Model();
        child.setTag("appender");
        root.addSubModel(child);

        // The processModel method internally locks the context; we just verify no
        // exception propagates.
        configurator.processModel(root);

        // After processing the model, the top model stored in the internal
        // ModelInterpretationContext should be the same instance.
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext should have been created", mic);
        assertSame("Top model in the MIC must be the same as the one processed",
                root, mic.getTopModel());
    }

    @Test
    public void testDoConfigureInputStreamWithEmptyContentDoesNotRegisterSafeConfig() throws Exception {
        String emptyXml = ""; // empty content leads to an empty SaxEvent list
        InputStream is = new ByteArrayInputStream(emptyXml.getBytes(StandardCharsets.UTF_8));

        configurator.doConfigure(is);

        // No safe configuration should be stored because the event list is empty.
        assertNull("Safe configuration must be null for empty XML", configurator.recallSafeConfiguration());
    }

    // ----------------------------------------------------------------------
    // 4.  Additional sanity checks for protected helpers (via reflection)
    // ----------------------------------------------------------------------
    @Test
    public void testInitialElementPathReturnsEmptyPath() throws Exception {
        // The method is protected; we use reflection to invoke it.
        java.lang.reflect.Method method = GenericXMLConfigurator.class
                .getDeclaredMethod("initialElementPath");
        method.setAccessible(true);
        ElementPath path = (ElementPath) method.invoke(configurator);
        assertNotNull("initialElementPath must not return null", path);
        assertEquals("Initial element path should be empty", 0, path.size());
    }

    @Test
    public void testBuildSaxEventInterpreterCreatesInterpreter() throws Exception {
        // Build a minimal list of SaxEvents (the recorder does this for us).
        String xml = "<configuration></configuration>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);
        List<SaxEvent> events = recorder.getSaxEventList();

        // Invoke the protected method via reflection.
        java.lang.reflect.Method method = GenericXMLConfigurator.class
                .getDeclaredMethod("buildSaxEventInterpreter", List.class);
        method.setAccessible(true);
        method.invoke(configurator, events);

        // The interpreter field is protected – obtain it via reflection.
        java.lang.reflect.Field field = GenericXMLConfigurator.class
                .getDeclaredField("saxEventInterpreter");
        field.setAccessible(true);
        SaxEventInterpreter interpreter = (SaxEventInterpreter) field.get(configurator);

        assertNotNull("SaxEventInterpreter should have been created", interpreter);
        // The interpreter must have a non‑null RuleStore (the SimpleRuleStore we
        // lazily created).
        assertNotNull("Interpreter's RuleStore must not be null",
                interpreter.getRuleStore());
    }
}
