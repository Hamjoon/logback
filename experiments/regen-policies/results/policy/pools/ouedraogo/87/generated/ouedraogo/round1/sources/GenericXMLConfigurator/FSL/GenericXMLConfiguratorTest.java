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
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Tests for {@link GenericXMLConfigurator}.
 *
 * The tests use a tiny concrete implementation of {@link GenericXMLConfigurator}
 * that implements the abstract methods with no‑op bodies.  A very small
 * {@link Context} implementation is provided so that status messages can be
 * inspected without requiring any external Logback classes.
 */
public class GenericXMLConfiguratorTest {

    /** Minimal {@link StatusManager} that records added {@link Status} objects. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        // The real StatusManager interface contains many more methods; for the
        // purpose of these tests only {@code add} is required.
        List<Status> getStatusList() {
            return statusList;
        }
    }

    /** Minimal {@link Context} implementation required for the tests. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final ReentrantLock configurationLock = new ReentrantLock();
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
        // PropertyContainer methods are already satisfied via default methods.
    }

    /** Concrete subclass of {@link GenericXMLConfigurator} used for testing. */
    static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rules needed for the unit tests.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for the unit tests.
        }

        /** Override to return a recorder that yields an empty event list. */
        @Override
        public SaxEventRecorder populateSaxEventRecorder(final InputSource inputSource) throws JoranException {
            return new EmptyRecorder(getContext());
        }
    }

    /** {@link SaxEventRecorder} that pretends the XML document produced no events. */
    static class EmptyRecorder extends SaxEventRecorder {
        EmptyRecorder(Context context) {
            super(context);
        }

        @Override
        public List<SaxEvent> getSaxEventList() {
            return Collections.emptyList(); // simulate an empty document
        }

        @Override
        public void recordEvents(InputSource inputSource) throws JoranException {
            // Do nothing – we deliberately produce an empty list.
        }
    }

    @Test
    public void testInformContextOfURLUsedForConfiguration_setsMainWatchURL() throws Exception {
        SimpleContext ctx = new SimpleContext();
        URL url = new File("dummy.xml").toURI().toURL();

        // static method under test
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(ctx, url);

        URL stored = ConfigurationWatchListUtil.getMainWatchURL(ctx);
        assertEquals("The URL stored in the context must be the one supplied", url, stored);
    }

    @Test
    public void testGetRuleStore_isLazyAndSingleton() {
        TestConfigurator cfg = new TestConfigurator();
        cfg.setContext(new SimpleContext());

        RuleStore first = cfg.getRuleStore();
        assertNotNull("First call to getRuleStore must return a non‑null instance", first);
        assertTrue("Instance must be of type SimpleRuleStore", first instanceof SimpleRuleStore);

        RuleStore second = cfg.getRuleStore();
        assertSame("Subsequent calls must return the same instance", first, second);
    }

    @Test
    public void testRegisterAndRecallSafeConfiguration() {
        TestConfigurator cfg = new TestConfigurator();
        SimpleContext ctx = new SimpleContext();
        cfg.setContext(ctx);

        Model model = new Model();
        cfg.registerSafeConfiguration(model);

        Model recalled = cfg.recallSafeConfiguration();
        assertSame("Recall must return the same model that was registered", model, recalled);
    }

    @Test
    public void testDoConfigureFile_NonExistingFile_throwsJoranException_andAddsErrorStatus() {
        SimpleContext ctx = new SimpleContext();
        TestConfigurator cfg = new TestConfigurator();
        cfg.setContext(ctx);

        File nonExisting = new File("this_file_does_not_exist_12345.xml");
        assertFalse("Test file must not exist", nonExisting.exists());

        try {
            cfg.doConfigure(nonExisting);
            fail("Expected JoranException because the file does not exist");
        } catch (JoranException je) {
            assertTrue("Exception message must contain the file path",
                    je.getMessage().contains(nonExisting.getPath()));
        }

        // Verify that an error status was added to the context's status manager.
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        boolean foundError = sm.getStatusList().stream()
                .anyMatch(s -> {
                    // The real Status class provides a getMessage() method.
                    try {
                        java.lang.reflect.Method m = s.getClass().getMethod("getMessage");
                        Object msg = m.invoke(s);
                        return msg instanceof String && ((String) msg).contains("Could not open");
                    } catch (Exception e) {
                        return false;
                    }
                });
        assertTrue("An error status about the missing file must have been recorded", foundError);
    }

    @Test
    public void testDoConfigureInputStream_EmptySaxEventListAddsWarn() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestConfigurator cfg = new TestConfigurator();
        cfg.setContext(ctx);

        // The EmptyRecorder (returned by the overridden populateSaxEventRecorder)
        // will produce an empty event list, causing the configurator to add a warning.
        InputStream is = new ByteArrayInputStream("<root/>".getBytes("UTF-8"));
        cfg.doConfigure(is); // should not throw

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        boolean foundWarn = sm.getStatusList().stream()
                .anyMatch(s -> {
                    try {
                        java.lang.reflect.Method m = s.getClass().getMethod("getMessage");
                        Object msg = m.invoke(s);
                        return msg instanceof String && ((String) msg).contains("Empty sax event list");
                    } catch (Exception e) {
                        return false;
                    }
                });
        assertTrue("A warning about an empty sax event list must have been added", foundWarn);
    }

    @Test
    public void testProcessModelCreatesModelInterpretationContext() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestConfigurator cfg = new TestConfigurator();
        cfg.setContext(ctx);

        Model topModel = new Model();
        // Directly invoke the protected method via the subclass (it is public for the test).
        cfg.processModel(topModel);

        ModelInterpretationContext mic = cfg.getModelInterpretationContext();
        assertNotNull("processModel must have created a ModelInterpretationContext", mic);
        assertSame("Top model must be set correctly", topModel, mic.getTopModel());
    }
}
