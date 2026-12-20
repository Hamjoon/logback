package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyserTest {

    /**
     * Very small concrete {@link Context} implementation that satisfies the
     * contract required by {@link ModelInterpretationContext}.  All methods
     * return simple, deterministic values – the test does not depend on any real
     * logging infrastructure.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new java.util.HashMap<>();
        private final Map<String, String> propertyMap = new java.util.HashMap<>();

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
            return new java.util.HashMap<>(propertyMap);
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
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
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
            // no‑op for test
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op for test
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op for test
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op for test
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op for test
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op for test
        }
    }

    /**
     * Helper that extracts the private fields from {@link DependencyDefinition}
     * using reflection.  The production class is not part of the public API
     * used in the tests, therefore we rely on the field names that the library
     * uses internally (“model” for the depender and “ref” for the referenced
     * appender name).  If the names change, the test will fail – that is
     * acceptable because the test guarantees the contract of this analyser.
     */
    private static class DependencyDefinitionInspector {
        private final Object depender;
        private final String ref;

        DependencyDefinitionInspector(DependencyDefinition dd) throws Exception {
            // first try the field name used in the source we are testing
            java.lang.reflect.Field modelField;
            try {
                modelField = dd.getClass().getDeclaredField("model");
            } catch (NoSuchFieldException e) {
                // fallback to the name used in older versions
                modelField = dd.getClass().getDeclaredField("depender");
            }
            modelField.setAccessible(true);
            this.depender = modelField.get(dd);

            java.lang.reflect.Field refField;
            try {
                refField = dd.getClass().getDeclaredField("ref");
            } catch (NoSuchFieldException e) {
                // fallback – some versions use “name”
                refField = dd.getClass().getDeclaredField("name");
            }
            refField.setAccessible(true);
            this.ref = (String) refField.get(dd);
        }

        Object getDepender() {
            return depender;
        }

        String getRef() {
            return ref;
        }
    }

    @Test
    public void testHandleAddsDependencyWithSelfWhenStackEmpty() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("myAppender");

        // Act
        analyser.handle(mic, appenderRef);

        // Assert
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals("Exactly one dependency definition must be recorded", 1, deps.size());

        DependencyDefinitionInspector inspector = new DependencyDefinitionInspector(deps.get(0));
        assertSame("When the model stack is empty, the depender must be the AppenderRefModel itself",
                appenderRef, inspector.getDepender());
        assertEquals("The stored reference must be the raw value when no substitution is performed",
                "myAppender", inspector.getRef());
    }

    @Test
    public void testHandleAddsDependencyWithParentAndPerformsSubstitution() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);

        // Parent model that will sit on the stack
        Model parentModel = new Model();

        // Push the parent model so that the stack is not empty
        mic.pushModel(parentModel);

        // Set up a substitution property: ${refKey} -> actualAppender
        mic.addSubstitutionProperty("refKey", "actualAppender");

        // AppenderRefModel that uses a property placeholder
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("${refKey}");

        // Act
        analyser.handle(mic, appenderRef);

        // Assert
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals("Exactly one dependency definition must be recorded", 1, deps.size());

        DependencyDefinitionInspector inspector = new DependencyDefinitionInspector(deps.get(0));
        assertSame("When the model stack is not empty, the depender must be the model on the stack",
                parentModel, inspector.getDepender());
        assertEquals("The reference stored in the dependency must be the result of substitution",
                "actualAppender", inspector.getRef());
    }

    @Test
    public void testHandleWhenParentIsNullAndRefIsNull() throws Exception {
        // This test guarantees that the analyser does not throw NPE when the ref
        // attribute of the AppenderRefModel is null.  The expected behaviour is
        // that the dependency is still recorded with a null reference name.
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);

        // No parent on the stack – stack empty
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(null); // explicit null

        // Act
        analyser.handle(mic, appenderRef);

        // Assert
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        DependencyDefinitionInspector inspector = new DependencyDefinitionInspector(deps.get(0));
        assertSame(appenderRef, inspector.getDepender());
        assertNull("The reference name should remain null when the source ref is null", inspector.getRef());
    }
}
