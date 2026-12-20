package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AppenderRefDependencyAnalyser}.
 *
 * The tests cover:
 * <ul>
 *   <li>public method signatures</li>
 *   <li>normal behaviour of {@code handle}</li>
 *   <li>edge‑cases such as empty model stack, parent model present and property substitution</li>
 *   <li>exception handling when the {@code ref} attribute is {@code null}</li>
 * </ul>
 */
public class AppenderRefDependencyAnalyserTest {

    /**
     * Very small {@link Context} implementation that satisfies the contract
     * required by {@link ModelInterpretationContext}.  All methods return
     * simple, deterministic values; no external resources are used.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, String> importMap = new HashMap<>();
        private String name = "simpleContext";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public String getImport(String stem) { return importMap.get(stem); }
        @Override public void addImport(String stem, String fqcn) { importMap.put(stem, fqcn); }
        @Override public Map<String, String> getImportMapCopy() { return new HashMap<>(importMap); }
    }

    /** Helper to create a fresh {@link ModelInterpretationContext}. */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /** ---------------------------------------------------------------------- *
     *  PUBLIC METHOD LISTING
     *
     *  The class under test declares the following public methods:
     *
     *  1. {@code public AppenderRefDependencyAnalyser(Context context)}
     *  2. {@code public void handle(ModelInterpretationContext mic, Model model)
     *                throws ModelHandlerException}
     *
     *  The remaining public methods are inherited from {@link ModelHandlerBase}
     *  (e.g. {@code toString()}, {@code postHandle(...)} etc.) and are not
     *  overridden here, therefore they are not the focus of these unit tests.
     *  ---------------------------------------------------------------------- */

    /** ---------------------------------------------------------------------- *
     *  BASIC FUNCTIONALITY TESTS
     *  ---------------------------------------------------------------------- */

    @Test
    public void testConstructorDoesNotThrow() {
        new AppenderRefDependencyAnalyser(new SimpleContext());
    }

    @Test
    public void testGetSupportedModelClass() throws Exception {
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        // The method is protected in the parent, we reach it via reflection.
        java.lang.reflect.Method m = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<AppenderRefModel> clazz = (Class<AppenderRefModel>) m.invoke(analyser);
        assertEquals(AppenderRefModel.class, clazz);
    }

    /** ---------------------------------------------------------------------- *
     *  EDGE‑CASE & EXCEPTION TESTS
     *  ---------------------------------------------------------------------- */

    @Test
    public void testHandleAddsDependencyWhenModelStackIsEmpty() throws Exception {
        ModelInterpretationContext mic = createMic();
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("myAppender");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        DependencyDefinition dd = deps.get(0);
        // Use reflection to inspect the private fields of DependencyDefinition
        Field dependerField = dd.getClass().getDeclaredField("depender");
        dependerField.setAccessible(true);
        Object depender = dependerField.get(dd);
        assertSame(appenderRef, depender);

        Field dependeeField = dd.getClass().getDeclaredField("dependeeName");
        dependeeField.setAccessible(true);
        Object dependeeName = dependeeField.get(dd);
        assertEquals("myAppender", dependeeName);
    }

    @Test
    public void testHandleAddsDependencyWithParentModelOnStack() throws Exception {
        ModelInterpretationContext mic = createMic();

        // parent model that will be on the stack
        Model parent = new Model() { };
        mic.pushModel(parent);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("parentAppender");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        DependencyDefinition dd = deps.get(0);
        Field dependerField = dd.getClass().getDeclaredField("depender");
        dependerField.setAccessible(true);
        Object depender = dependerField.get(dd);
        assertSame(parent, depender);

        Field dependeeField = dd.getClass().getDeclaredField("dependeeName");
        dependeeField.setAccessible(true);
        Object dependeeName = dependeeField.get(dd);
        assertEquals("parentAppender", dependeeName);
    }

    @Test
    public void testHandlePerformsPropertySubstitution() throws Exception {
        ModelInterpretationContext mic = createMic();
        mic.addSubstitutionProperty("appName", "substitutedAppender");

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("${appName}");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        DependencyDefinition dd = deps.get(0);
        Field dependeeField = dd.getClass().getDeclaredField("dependeeName");
        dependeeField.setAccessible(true);
        Object dependeeName = dependeeField.get(dd);
        assertEquals("substitutedAppender", dependeeName);
    }

    @Test(expected = NullPointerException.class)
    public void testHandleThrowsWhenRefIsNull() throws Exception {
        ModelInterpretationContext mic = createMic();
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(null); // explicitly set to null

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        analyser.handle(mic, appenderRef);
    }

    @Test
    public void testHandleWithEmptyStringRef() throws Exception {
        ModelInterpretationContext mic = createMic();
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(""); // empty string

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        DependencyDefinition dd = deps.get(0);
        Field dependeeField = dd.getClass().getDeclaredField("dependeeName");
        dependeeField.setAccessible(true);
        Object dependeeName = dependeeField.get(dd);
        assertEquals("", dependeeName);
    }
}
