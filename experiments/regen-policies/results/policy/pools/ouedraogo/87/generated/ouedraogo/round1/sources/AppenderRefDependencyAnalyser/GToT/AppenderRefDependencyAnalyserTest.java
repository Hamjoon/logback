package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyserTest {

    /*** Minimal stub implementation of {@link Context} used only for testing. ***/
    private static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock configurationLock = new ReentrantLock();

        @Override
        public StatusManager getStatusManager() {
            return null;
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
            return "TestContext";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return 0L;
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return configurationLock;
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op (default method in interface)
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /*** Helper that creates a fresh MIC for each test. ***/
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext(new TestContext());
    }

    /*** 1. Verify that the analyser reports the correct supported model class. ***/
    @Test
    public void testGetSupportedModelClass() {
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new TestContext());
        assertEquals(AppenderRefModel.class, analyser.getSupportedModelClass());
    }

    /*** 2. Basic handling when the model stack is empty – the dependant should be the
     *    AppenderRefModel itself. ***/
    @Test
    public void testHandleWhenStackEmpty() throws ModelHandlerException {
        ModelInterpretationContext mic = createMic();

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("myAppender");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new TestContext());
        analyser.handle(mic, appenderRef);

        // The dependency should be recorded for the AppenderRefModel itself.
        List<String> dependeeNames = mic.getDependeeNamesForModel(appenderRef);
        assertNotNull(dependeeNames);
        assertTrue(dependeeNames.contains("myAppender"));
        assertEquals(1, mic.getDependencyDefinitions().size());
    }

    /*** 3. Handling when there is a parent model on the stack – the dependant should be
     *    the parent model, not the AppenderRefModel. ***/
    @Test
    public void testHandleWhenStackNotEmpty() throws ModelHandlerException {
        ModelInterpretationContext mic = createMic();

        // Parent model that will be on the stack.
        Model parentModel = new Model();
        mic.pushModel(parentModel);

        // AppenderRefModel that refers to an appender.
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("parentAppender");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new TestContext());
        analyser.handle(mic, appenderRef);

        // Dependency should be recorded for the parent model.
        List<String> dependeeNames = mic.getDependeeNamesForModel(parentModel);
        assertNotNull(dependeeNames);
        assertTrue(dependeeNames.contains("parentAppender"));
        assertEquals(1, mic.getDependencyDefinitions().size());
    }

    /*** 4. Edge case – the <ref> attribute is null. The analyser should not throw
     *    an exception; a dependency with a null name is still recorded. ***/
    @Test
    public void testHandleWithNullRef() throws ModelHandlerException {
        ModelInterpretationContext mic = createMic();

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(null); // explicitly null

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new TestContext());

        // Should not throw any exception.
        analyser.handle(mic, appenderRef);

        // Dependency list should contain exactly one entry (the null ref).
        assertEquals(1, mic.getDependencyDefinitions().size());
        List<String> dependeeNames = mic.getDependeeNamesForModel(appenderRef);
        assertNotNull(dependeeNames);
        assertTrue(dependeeNames.contains(null));
    }

    /*** 5. Edge case – the <ref> attribute is an empty string. ***/
    @Test
    public void testHandleWithEmptyRef() throws ModelHandlerException {
        ModelInterpretationContext mic = createMic();

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(""); // empty string

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new TestContext());
        analyser.handle(mic, appenderRef);

        List<String> dependeeNames = mic.getDependeeNamesForModel(appenderRef);
        assertNotNull(dependeeNames);
        assertTrue(dependeeNames.contains(""));
        assertEquals(1, mic.getDependencyDefinitions().size());
    }

    /*** 6. Multiple successive calls – each call should add a new dependency definition. ***/
    @Test
    public void testMultipleHandleCallsAccumulateDependencies() throws ModelHandlerException {
        ModelInterpretationContext mic = createMic();

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new TestContext());

        // First call
        AppenderRefModel firstRef = new AppenderRefModel();
        firstRef.setRef("first");
        analyser.handle(mic, firstRef);

        // Second call (different ref)
        AppenderRefModel secondRef = new AppenderRefModel();
        secondRef.setRef("second");
        analyser.handle(mic, secondRef);

        // Verify both dependencies are present.
        assertEquals(2, mic.getDependencyDefinitions().size());

        List<String> firstDependees = mic.getDependeeNamesForModel(firstRef);
        List<String> secondDependees = mic.getDependeeNamesForModel(secondRef);
        assertTrue(firstDependees.contains("first"));
        assertTrue(secondDependees.contains("second"));
    }

    /*** 7. Verify that the analyser correctly reports its string representation (inherited). ***/
    @Test
    public void testToStringDoesNotThrow() {
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new TestContext());
        // The default toString from ModelHandlerBase should be safe.
        assertNotNull(analyser.toString());
    }
}
