package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.GenericXMLConfigurator;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.*;

public class AppenderRefDependencyAnalyserTest {

    /**
     * Very small {@link Context} implementation that satisfies the contract
     * required by {@link ModelInterpretationContext}.  Only the methods that
     * are actually touched by the code under test are given a concrete
     * implementation; everything else returns a harmless default value.
     */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final List<ScheduledFuture<?>> scheduledFutures = new ArrayList<>();
        private final List<ConfigurationEventListener> listeners = new ArrayList<>();
        private String name = "simple-context";
        private SequenceNumberGenerator seqGen;

        @Override public StatusManager getStatusManager() { return new StatusManager() {
            @Override public void add(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        }; }

        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { scheduledFutures.add(scheduledFuture); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return seqGen; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { this.seqGen = sequenceNumberGenerator; }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { listeners.add(listener); }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { listeners.remove(listener); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Helper that extracts the dependant model and the dependee name from a
     * {@link DependencyDefinition} instance using reflection.  The Logback
     * class provides public getters, but they are not part of the public
     * contract supplied to us, therefore we fall back to field access when
     * the methods are not present.
     */
    private static class DependencyInfo {
        final Model depender;
        final String dependeeName;

        DependencyInfo(DependencyDefinition dd) throws Exception {
            // try public getters first
            Method getDepender = null, getDependeeName = null;
            try {
                getDepender = dd.getClass().getMethod("getDepender");
                getDependeeName = dd.getClass().getMethod("getDependeeName");
            } catch (NoSuchMethodException ignored) {}

            if (getDepender != null && getDependeeName != null) {
                this.depender = (Model) getDepender.invoke(dd);
                this.dependeeName = (String) getDependeeName.invoke(dd);
                return;
            }

            // fallback to field access (field names are what Logback uses)
            Field dependerField = dd.getClass().getDeclaredField("depender");
            dependerField.setAccessible(true);
            this.depender = (Model) dependerField.get(dd);

            Field nameField = dd.getClass().getDeclaredField("dependeeName");
            nameField.setAccessible(true);
            this.dependeeName = (String) nameField.get(dd);
        }
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("myAppender");

        // Act
        analyser.handle(mic, appenderRef);

        // Assert
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals("Exactly one dependency definition must be recorded", 1, defs.size());

        DependencyInfo info = new DependencyInfo(defs.get(0));
        // When the stack is empty the dependant is the AppenderRefModel itself.
        assertSame("Depender should be the AppenderRefModel instance", appenderRef, info.depender);
        assertEquals("Dependee name must be the original ref value", "myAppender", info.dependeeName);
    }

    @Test
    public void testHandleWhenModelStackIsNotEmpty() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);

        // Parent model that will sit on the MIC stack
        Model parent = new Model() {};
        mic.pushModel(parent);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("parentAppender");

        // Act
        analyser.handle(mic, appenderRef);

        // Assert
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(1, defs.size());

        DependencyInfo info = new DependencyInfo(defs.get(0));
        // When the stack is not empty the dependant should be the model on top of the stack.
        assertSame("Depender must be the model that was on the stack", parent, info.depender);
        assertEquals("Dependee name must be the ref from the AppenderRefModel", "parentAppender", info.dependeeName);
    }

    @Test
    public void testHandlePerformsSubstitution() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addSubstitutionProperty("refName", "substitutedAppender");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);

        AppenderRefModel appenderRef = new AppenderRefModel();
        // Use the substitution syntax that Logback understands (e.g. ${refName})
        appenderRef.setRef("${refName}");

        // Act
        analyser.handle(mic, appenderRef);

        // Assert
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(1, defs.size());

        DependencyInfo info = new DependencyInfo(defs.get(0));
        // The dependant is the AppenderRefModel itself because the stack is empty.
        assertSame(appenderRef, info.depender);
        // The ref must have been substituted.
        assertEquals("substitutedAppender", info.dependeeName);
    }

    @Test
    public void testSupportedModelClassIsAppenderRefModel() {
        // The analyser declares the model class it can handle.
        Context ctx = new SimpleContext();
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        assertEquals(AppenderRefModel.class, analyser.getSupportedModelClass());
    }

    @Test
    public void testIsSupportedModelTypeBehaviour() {
        // The base class provides a protected helper that checks the runtime type.
        Context ctx = new SimpleContext();
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);

        AppenderRefModel appenderRef = new AppenderRefModel();
        Model someOtherModel = new Model() {};

        // Using reflection to invoke the protected method.
        try {
            Method m = ModelHandlerBase.class.getDeclaredMethod("isSupportedModelType", Model.class);
            m.setAccessible(true);
            Boolean result1 = (Boolean) m.invoke(analyser, appenderRef);
            Boolean result2 = (Boolean) m.invoke(analyser, someOtherModel);
            assertTrue("AppenderRefModel should be supported", result1);
            assertFalse("Other Model types should not be supported", result2);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }
}
