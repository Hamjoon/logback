package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.AppenderRefDependencyAnalyser;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyserTest {

    /**
     * Very small stub implementation of {@link Context}.  Only the methods that are
     * required for the test are implemented; the rest return harmless defaults.
     */
    private static class StubContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return objects.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }

        @Override
        public String getName() {
            return "stub";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override
        public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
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
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Helper that extracts the private fields of {@link DependencyDefinition}
     * using reflection.  The real class is not part of the public API we are
     * allowed to depend on, therefore we inspect the fields directly.
     */
    private static class DependencyDefinitionInspector {
        private final Object dependencyDefinition;

        DependencyDefinitionInspector(Object dependencyDefinition) {
            this.dependencyDefinition = dependencyDefinition;
        }

        Model getDepender() throws Exception {
            Field f = dependencyDefinition.getClass().getDeclaredField("depender");
            f.setAccessible(true);
            return (Model) f.get(dependencyDefinition);
        }

        String getDependeeName() throws Exception {
            Field f = dependencyDefinition.getClass().getDeclaredField("dependeeName");
            f.setAccessible(true);
            return (String) f.get(dependencyDefinition);
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        StubContext context = new StubContext();
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);
        assertEquals(AppenderRefModel.class, analyser.getSupportedModelClass());
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);

        // create the model to be processed
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("myAppender");

        // ensure the model stack is empty
        assertTrue(mic.isModelStackEmpty());

        analyser.handle(mic, appenderRef);

        // one dependency definition must have been added
        List<DependencyDefinition> ddList = mic.getDependencyDefinitions();
        assertEquals(1, ddList.size());

        DependencyDefinitionInspector inspector = new DependencyDefinitionInspector(ddList.get(0));

        // because the stack was empty, the dependant should be the appenderRef itself
        assertSame(appenderRef, inspector.getDepender());

        // the dependee name should be the (substituted) ref value
        assertEquals("myAppender", inspector.getDependeeName());
    }

    @Test
    public void testHandleWhenModelStackIsNotEmpty() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);

        // parent model that will be on the stack
        Model parentModel = new Model();
        mic.pushModel(parentModel);
        assertFalse(mic.isModelStackEmpty());

        // the appender‑ref model
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("parentAppender");

        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> ddList = mic.getDependencyDefinitions();
        assertEquals(1, ddList.size());

        DependencyDefinitionInspector inspector = new DependencyDefinitionInspector(ddList.get(0));

        // the dependant should be the model that was on the top of the stack
        assertSame(parentModel, inspector.getDepender());

        // the dependee name should be the ref value
        assertEquals("parentAppender", inspector.getDependeeName());
    }

    @Test
    public void testHandleWithVariableSubstitution() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);

        // define a substitution property
        mic.addSubstitutionProperty("APP", "realAppender");

        // model uses the property syntax that Logback understands (simple ${...})
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("${APP}");

        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> ddList = mic.getDependencyDefinitions();
        assertEquals(1, ddList.size());

        DependencyDefinitionInspector inspector = new DependencyDefinitionInspector(ddList.get(0));

        // ref should have been substituted
        assertEquals("realAppender", inspector.getDependeeName());
    }

    @Test
    public void testHandleWithIncorrectModelTypeThrowsClassCastException() {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);

        // a generic Model (not an AppenderRefModel) – the handler expects an AppenderRefModel
        Model genericModel = new Model();

        try {
            analyser.handle(mic, genericModel);
            fail("Expected ClassCastException because the model is not an AppenderRefModel");
        } catch (ClassCastException e) {
            // expected – nothing to do
        } catch (ModelHandlerException e) {
            fail("Unexpected ModelHandlerException: " + e);
        }
    }

    @Test
    public void testHandleWithNullRefDoesNotThrow() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(null); // explicitly set a null ref

        // The implementation does not guard against null, but the test ensures it
        // does not cause an unchecked exception inside the handler.
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> ddList = mic.getDependencyDefinitions();
        assertEquals(1, ddList.size());

        DependencyDefinitionInspector inspector = new DependencyDefinitionInspector(ddList.get(0));

        // When the original ref is null, after substitution we expect null as well
        assertNull(inspector.getDependeeName());
    }
}
