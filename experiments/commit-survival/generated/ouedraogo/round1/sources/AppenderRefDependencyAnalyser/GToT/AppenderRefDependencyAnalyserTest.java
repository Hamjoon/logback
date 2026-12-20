package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyserTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementation of {@link Context}. Only the methods that
     *  are required by the tests are implemented.
     * -------------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** --------------------------------------------------------------------
     *  Test‑specific {@link ModelInterpretationContext} that provides a
     *  deterministic implementation of {@code subst(String)} – it simply
     *  replaces occurrences of “${key}” with a value stored in a map.
     * -------------------------------------------------------------------- */
    private static class TestModelInterpretationContext extends ModelInterpretationContext {
        private final Map<String, String> substitutions = new HashMap<>();

        public TestModelInterpretationContext(Context ctx) {
            super(ctx);
        }

        public void addSubstitution(String key, String value) {
            substitutions.put(key, value);
        }

        @Override
        public String subst(String ref) {
            if (ref == null) {
                return null;
            }
            // Very small placeholder substitution logic
            for (Map.Entry<String, String> e : substitutions.entrySet()) {
                ref = ref.replace("${" + e.getKey() + "}", e.getValue());
            }
            return ref;
        }
    }

    /** --------------------------------------------------------------------
     *  Helper that extracts the first {@code String} field from a
     *  {@link DependencyDefinition}. The real Logback class stores the
     *  dependee name (the “ref”) as a String field – we do not rely on the
     *  exact field name, only on the fact that there is exactly one.
     * -------------------------------------------------------------------- */
    private static String extractStringField(Object obj) throws IllegalAccessException {
        for (Field f : obj.getClass().getDeclaredFields()) {
            if (f.getType().equals(String.class)) {
                f.setAccessible(true);
                String val = (String) f.get(obj);
                if (val != null) {
                    return val;
                }
            }
        }
        return null;
    }

    /** --------------------------------------------------------------------
     *  1. Verify that the analyser reports the correct supported model class.
     * -------------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        // The method is protected; use reflection to make it accessible.
        try {
            java.lang.reflect.Method m = AppenderRefDependencyAnalyser.class
                    .getDeclaredMethod("getSupportedModelClass");
            m.setAccessible(true);
            Class<?> result = (Class<?>) m.invoke(analyser);
            assertEquals(AppenderRefModel.class, result);
        } catch (Exception e) {
            fail("Reflection failure: " + e.getMessage());
        }
    }

    /** --------------------------------------------------------------------
     *  2. When the model stack is empty the dependant should be the
     *     {@link AppenderRefModel} itself.
     * -------------------------------------------------------------------- */
    @Test
    public void testHandle_StackEmpty() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("myAppender");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        // Verify that the stored reference has been substituted correctly
        String storedRef = extractStringField(deps.get(0));
        assertEquals("myAppender", storedRef);
    }

    /** --------------------------------------------------------------------
     *  3. When the model stack is NOT empty the dependant should be the model
     *     that is on top of the stack (the parent model).
     * -------------------------------------------------------------------- */
    @Test
    public void testHandle_WithParentModel() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);

        // Parent model that will be on the stack
        Model parent = new Model();
        parent.setTag("parent");
        mic.pushModel(parent);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("parentAppender");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        // The dependant stored inside DependencyDefinition should be the parent
        DependencyDefinition dd = deps.get(0);
        // Use reflection to inspect the private “depender” field (type Model)
        Field dependerField = null;
        for (Field f : dd.getClass().getDeclaredFields()) {
            if (Model.class.isAssignableFrom(f.getType())) {
                dependerField = f;
                break;
            }
        }
        assertNotNull("Depender field not found via reflection", dependerField);
        dependerField.setAccessible(true);
        Model storedDepender = (Model) dependerField.get(dd);
        assertSame(parent, storedDepender);

        // Verify the resolved reference string
        String storedRef = extractStringField(dd);
        assertEquals("parentAppender", storedRef);
    }

    /** --------------------------------------------------------------------
     *  4. Substitution logic – a reference containing a variable should be
     *     resolved by {@code ModelInterpretationContext.subst(String)} before
     *     being stored in the {@link DependencyDefinition}.
     * -------------------------------------------------------------------- */
    @Test
    public void testHandle_WithSubstitution() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);
        mic.addSubstitution("myKey", "resolvedAppender");

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("${myKey}");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        String storedRef = extractStringField(deps.get(0));
        assertEquals("resolvedAppender", storedRef);
    }

    /** --------------------------------------------------------------------
     *  5. Edge case – the reference is {@code null}. The analyser must not
     *     throw an exception; a {@link DependencyDefinition} with a null
     *     dependee name should be recorded.
     * -------------------------------------------------------------------- */
    @Test
    public void testHandle_NullReference() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(null);   // explicit null

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        // The stored reference string should be null
        String storedRef = extractStringField(deps.get(0));
        assertNull(storedRef);
    }

    /** --------------------------------------------------------------------
     *  6. Edge case – empty string reference. Should be stored unchanged.
     * -------------------------------------------------------------------- */
    @Test
    public void testHandle_EmptyReference() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        String storedRef = extractStringField(deps.get(0));
        assertEquals("", storedRef);
    }

    /** --------------------------------------------------------------------
     *  7. Verify that the constructor does not throw and correctly stores the
     *     supplied {@link Context}.
     * -------------------------------------------------------------------- */
    @Test
    public void testConstructor() {
        SimpleContext ctx = new SimpleContext();
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        assertSame(ctx, analyser.getContext());
    }
}
