package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyserTest {

    /**
     * Very small in‑memory {@link Context} implementation that satisfies the
     * methods used by {@link ModelInterpretationContext} during the tests.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for the current tests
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
        public Object getConfigurationLock() {
            return this; // any object works as a lock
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
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Helper that extracts the private fields of {@link DependencyDefinition}
     * using reflection.  The real class in Logback has a {@code depender}
     * field (the model that depends on something) and a {@code dependeeName}
     * field (the name of the appender being referenced).  The test does not
     * depend on the exact visibility of those fields – it merely verifies that
     * they contain the expected values.
     */
    private static class DependencyDefinitionAccessor {
        private final DependencyDefinition dd;

        DependencyDefinitionAccessor(DependencyDefinition dd) {
            this.dd = dd;
        }

        Model getDepender() {
            try {
                java.lang.reflect.Field f = dd.getClass().getDeclaredField("depender");
                f.setAccessible(true);
                return (Model) f.get(dd);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        String getDependeeName() {
            try {
                java.lang.reflect.Field f = dd.getClass().getDeclaredField("dependeeName");
                f.setAccessible(true);
                return (String) f.get(dd);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws Exception {
        // Arrange
        Context context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.addSubstitutionProperty("myRef", "actualAppender");

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("${myRef}");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);

        // Act
        analyser.handle(mic, appenderRef);

        // Assert
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals("Exactly one dependency definition should be recorded", 1, deps.size());

        DependencyDefinition dd = deps.get(0);
        DependencyDefinitionAccessor accessor = new DependencyDefinitionAccessor(dd);

        // The depender should be the AppenderRefModel itself because the stack was empty
        assertSame("Depender must be the AppenderRefModel when stack is empty",
                appenderRef, accessor.getDepender());

        // The dependee name must be the substituted value
        assertEquals("Dependee name must be the substituted reference",
                "actualAppender", accessor.getDependeeName());
    }

    @Test
    public void testHandleWhenModelStackIsNotEmpty() throws Exception {
        // Arrange
        Context context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.addSubstitutionProperty("refKey", "parentAppender");

        // Parent model that will act as the depender
        Model parentModel = new Model(); // Model is concrete; no extra configuration needed
        mic.pushModel(parentModel);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("${refKey}");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);

        // Act
        analyser.handle(mic, appenderRef);

        // Assert
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals("Exactly one dependency definition should be recorded", 1, deps.size());

        DependencyDefinition dd = deps.get(0);
        DependencyDefinitionAccessor accessor = new DependencyDefinitionAccessor(dd);

        // The depender must be the model that was on top of the stack (parentModel)
        assertSame("Depender must be the parent model when stack is not empty",
                parentModel, accessor.getDepender());

        // The dependee name must be the substituted reference value
        assertEquals("Dependee name must be the substituted reference",
                "parentAppender", accessor.getDependeeName());
    }

    @Test
    public void testSupportedModelClassIsAppenderRefModel() {
        // Simple sanity check for the overridden method
        Context context = new SimpleContext();
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);
        assertEquals("Supported model class must be AppenderRefModel",
                AppenderRefModel.class, analyser.getSupportedModelClass());
    }
}
