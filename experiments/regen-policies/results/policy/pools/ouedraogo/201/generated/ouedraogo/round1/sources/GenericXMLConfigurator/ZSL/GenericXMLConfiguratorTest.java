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
import org.xml.sax.InputSource;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link GenericXMLConfigurator}.
 *
 * The tests use a very small concrete subclass of {@link GenericXMLConfigurator}
 * that provides no‑op implementations for the abstract methods.  A lightweight
 * {@link StubContext} is used to avoid any external Logback dependencies.
 */
public class GenericXMLConfiguratorTest {

    /**
     * Minimal {@link Context} implementation that stores objects and properties
     * in maps and provides a {@link ReentrantLock} for configuration locking.
     */
    private static class StubContext implements Context {

        private final Map<String, Object> objectMap = new ConcurrentHashMap<>();
        private final Map<String, String> propertyMap = new ConcurrentHashMap<>();
        private final ReentrantLock configurationLock = new ReentrantLock();
        private final StubStatusManager statusManager = new StubStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return propertyMap.get("name"); }
        @Override public void setName(String name) { propertyMap.put("name", name); }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.joran.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Minimal {@link StatusManager} implementation – all methods are no‑ops.
     */
    private static class StubStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, String origin) {}
        @Override public void addInfo(String origin, String msg) {}
        @Override public void addInfo(String origin, String msg, Throwable ex) {}
        @Override public void addWarn(String origin, String msg) {}
        @Override public void addWarn(String origin, String msg, Throwable ex) {}
        @Override public void addError(String origin, String msg) {}
        @Override public void addError(String origin, String msg, Throwable ex) {}
        @Override public void add(Status status, String origin, int i) {}
        @Override public boolean isErrorFree() { return true; }
        @Override public boolean isErrorFree(int i) { return true; }
        @Override public boolean isErrorFree(long l) { return true; }
        @Override public boolean isErrorFree(int i, long l) { return true; }
        @Override public boolean isWarnOrErrorFree() { return true; }
        @Override public boolean isWarnOrErrorFree(int i) { return true; }
        @Override public boolean containsMatch(String regex) { return false; }
        @Override public boolean containsMatch(int i, String regex) { return false; }
        @Override public boolean containsMatch(long l, int i, String regex) { return false; }
        @Override public int countMatches(String regex) { return 0; }
        @Override public int countMatches(int i, String regex) { return 0; }
        @Override public int countMatches(long l, int i, String regex) { return 0; }
        @Override public List<String> getCopyOfFormattedList() { return Collections.emptyList(); }
        @Override public List<String> getCopyOfFormattedList(int i) { return Collections.emptyList(); }
        @Override public List<String> getCopyOfFormattedList(long l) { return Collections.emptyList(); }
        @Override public List<String> getCopyOfFormattedList(int i, long l) { return Collections.emptyList(); }
        @Override public void clear() {}
        @Override public void reset() {}
        @Override public void add(Status status, long l) {}
        @Override public void add(Status status, long l, int i) {}
        @Override public void add(Status status, long l, int i, boolean b) {}
        @Override public void add(Status status, long l, int i, boolean b, int j) {}
        @Override public void add(Status status, long l, int i, boolean b, int j, int k) {}
        @Override public void add(Status status, int i, int j) {}
        @Override public void add(Status status, int i, int j, boolean b) {}
        @Override public void add(Status status, int i, int j, boolean b, int k) {}
        @Override public void add(Status status, int i, int j, boolean b, int k, int l) {}
        @Override public void add(Status status, int i, int j, boolean b, int k, int l, int m) {}
        @Override public void add(Status status, int i, int j, boolean b, int k, int l, int m, int n) {}
        @Override public void add(Status status, long l, int i, boolean b, int j, int k, int m) {}
        @Override public void add(Status status, long l, int i, boolean b, int j, int k) {}
        @Override public void add(Status status, long l, int i, boolean b, int j) {}
        @Override public void add(Status status, long l, int i, boolean b) {}
        @Override public void add(Status status, long l, int i) {}
        @Override public void add(Status status, long l, int i, int j) {}
        @Override public void add(Status status, long l, int i, int j, boolean b) {}
        @Override public void add(Status status, long l, int i, int j, boolean b, int k) {}
    }

    /**
     * A concrete subclass of {@link GenericXMLConfigurator} that supplies no‑op
     * implementations for the abstract methods.  It is sufficient for exercising
     * the non‑abstract behaviour of the base class.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No custom rules – the tests that need rules are not exercised here.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for the current test suite.
        }
    }

    @Test
    public void testGetRuleStoreSingleton() {
        TestConfigurator cfg = new TestConfigurator();
        RuleStore rs1 = cfg.getRuleStore();
        RuleStore rs2 = cfg.getRuleStore();

        assertNotNull("RuleStore should not be null", rs1);
        assertSame("Subsequent calls should return the same instance", rs1, rs2);
        assertTrue("RuleStore should be an instance of SimpleRuleStore", rs1 instanceof SimpleRuleStore);
    }

    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        StubContext context = new StubContext();
        URL url = new File("dummy.xml").toURI().toURL();

        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, url);
        URL retrieved = ConfigurationWatchListUtil.getMainWatchURL(context);

        assertEquals("The URL stored in the context must be the same as the one supplied",
                url, retrieved);
    }

    @Test
    public void testRegisterAndRecallSafeConfiguration() {
        StubContext context = new StubContext();
        TestConfigurator cfg = new TestConfigurator();
        cfg.setContext(context);

        Model model = new Model(); // Model has a public no‑arg constructor
        cfg.registerSafeConfiguration(model);

        Model recalled = cfg.recallSafeConfiguration();
        assertSame("Recalled model must be the same instance that was registered", model, recalled);
    }

    @Test(expected = JoranException.class)
    public void testDoConfigureFileNotFound() throws Exception {
        StubContext context = new StubContext();
        TestConfigurator cfg = new TestConfigurator();
        cfg.setContext(context);

        // Use a file that does not exist
        File missing = new File("this_file_does_not_exist_12345.xml");
        cfg.doConfigure(missing);
    }

    @Test(expected = JoranException.class)
    public void testDoConfigureURLIOException() throws Exception {
        StubContext context = new StubContext();
        TestConfigurator cfg = new TestConfigurator();
        cfg.setContext(context);

        // Construct a URL that points to a non‑existent location.
        // Using the "file" protocol guarantees an IOException when trying to open it.
        URL badUrl = new URL("file:/nonexistent_path_98765.xml");
        cfg.doConfigure(badUrl);
    }

    @Test
    public void testPopulateSaxEventRecorder() throws Exception {
        StubContext context = new StubContext();
        TestConfigurator cfg = new TestConfigurator();
        cfg.setContext(context);

        String xml = "<root><child>text</child></root>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes("UTF-8")));

        SaxEventRecorder recorder = cfg.populateSaxEventRecorder(source);
        List<SaxEvent> events = recorder.getSaxEventList();

        assertNotNull("Event list must not be null", events);
        assertFalse("Event list should contain events for a non‑empty XML", events.isEmpty());
    }

    @Test
    public void testDoConfigureInputStreamDelegatesToInputSource() throws Exception {
        StubContext context = new StubContext();
        TestConfigurator cfg = new TestConfigurator();
        cfg.setContext(context);

        // Simple XML that will be parsed; no custom rules are required because we
        // only assert that no exception propagates.
        String xml = "<configuration></configuration>";
        ByteArrayInputStream bais = new ByteArrayInputStream(xml.getBytes("UTF-8"));

        // The method should complete without throwing.
        cfg.doConfigure(bais);
    }
}
