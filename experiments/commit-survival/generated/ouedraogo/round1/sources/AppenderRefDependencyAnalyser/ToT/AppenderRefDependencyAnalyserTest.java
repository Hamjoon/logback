package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyserTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementation of {@link Context}. Only the methods that
     *  are required by {@link ModelInterpretationContext} are implemented.
     *  -------------------------------------------------------------------- */
    private static class StubContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final StubStatusManager statusManager = new StubStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** --------------------------------------------------------------------
     *  Very small {@link StatusManager} stub – the test does not need any
     *  behaviour, only a concrete instance to satisfy the interface.
     *  -------------------------------------------------------------------- */
    private static class StubStatusManager implements StatusManager {
        @Override public void add(ch.qos.logback.core.status.Status status) { }
        @Override public List<ch.qos.logback.core.status.Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void add(Status status) { }
        @Override public void addAll(List<ch.qos.logback.core.status.Status> statusList) { }
        @Override public void addAll(ch.qos.logback.core.status.StatusManager other) { }
        @Override public List<ch.qos.logback.core.status.Status> filterStatusListByTimeStamp(long timestamp) { return Collections.emptyList(); }
    }

    private ModelInterpretationContext mic;
    private AppenderRefDependencyAnalyser analyser;

    @Before
    public void setUp() {
        Context stubContext = new StubContext();
        mic = new ModelInterpretationContext(stubContext);
        analyser = new AppenderRefDependencyAnalyser(stubContext);
    }

    /** --------------------------------------------------------------------
     *  1️⃣  Verify that the analyser advertises the correct supported model class.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        assertEquals(AppenderRefModel.class, analyser.getSupportedModelClass());
    }

    /** --------------------------------------------------------------------
     *  2️⃣  When the MIC’s model stack is **empty**, the dependant model used
     *      to build the {@link DependencyDefinition} must be the
     *      {@link AppenderRefModel} itself.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleWhenStackIsEmpty() throws Exception {
        // mic.isModelStackEmpty() is true because we never push a model.
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("myAppender");

        analyser.handle(mic, appenderRef);

        // Exactly one DependencyDefinition must have been recorded.
        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(1, defs.size());

        DependencyDefinition dd = defs.get(0);

        // Use reflection to inspect the private fields of DependencyDefinition.
        // Expected fields: Model depender; String dependeeName (or similar).
        Class<?> ddClass = dd.getClass();

        // ---- dependant (the model that depends on the appender) -----------------
        java.lang.reflect.Field dependerField = ddClass.getDeclaredField("depender");
        dependerField.setAccessible(true);
        Object dependerValue = dependerField.get(dd);
        assertSame("Depender should be the AppenderRefModel itself when stack is empty",
                appenderRef, dependerValue);

        // ---- dependee name (the referenced appender) ----------------------------
        java.lang.reflect.Field nameField = null;
        // The field may be called "ref", "dependeeName", or similar – try a few.
        for (String possible : new String[]{"ref", "dependeeName", "dependencyName"}) {
            try {
                nameField = ddClass.getDeclaredField(possible);
                nameField.setAccessible(true);
                break;
            } catch (NoSuchFieldException ignored) { }
        }
        assertNotNull("Could not locate the field that stores the referenced appender name", nameField);
        Object nameValue = nameField.get(dd);
        assertEquals("myAppender", nameValue);
    }

    /** --------------------------------------------------------------------
     *  3️⃣  When the MIC’s model stack is **not empty**, the dependant model must
     *      be the model on the top of the stack (the parent model), not the
     *      {@link AppenderRefModel}.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleWhenStackIsNotEmpty() throws Exception {
        // Create a generic parent model and push it onto the MIC stack.
        Model parent = new Model();
        mic.pushModel(parent);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("parentAppender");

        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(1, defs.size());

        DependencyDefinition dd = defs.get(0);

        // Verify that the dependant is the *parent* model.
        java.lang.reflect.Field dependerField = dd.getClass().getDeclaredField("depender");
        dependerField.setAccessible(true);
        Object dependerValue = dependerField.get(dd);
        assertSame("Depender should be the parent model when stack is not empty", parent, dependerValue);

        // Verify that the referenced appender name is stored correctly.
        java.lang.reflect.Field nameField = null;
        for (String possible : new String[]{"ref", "dependeeName", "dependencyName"}) {
            try {
                nameField = dd.getClass().getDeclaredField(possible);
                nameField.setAccessible(true);
                break;
            } catch (NoSuchFieldException ignored) { }
        }
        assertNotNull("Could not locate the field that stores the referenced appender name", nameField);
        Object nameValue = nameField.get(dd);
        assertEquals("parentAppender", nameValue);
    }

    /** --------------------------------------------------------------------
     *  4️⃣  Edge case – the reference string may be **null**. The analyser must
     *      still create a {@link DependencyDefinition} with a null dependant name.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleWithNullReference() throws Exception {
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(null); // explicit null

        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(1, defs.size());

        DependencyDefinition dd = defs.get(0);

        // Depender should still be the appenderRef itself (stack empty case)
        java.lang.reflect.Field dependerField = dd.getClass().getDeclaredField("depender");
        dependerField.setAccessible(true);
        assertSame(appenderRef, dependerField.get(dd));

        // The stored reference should be null.
        java.lang.reflect.Field nameField = null;
        for (String possible : new String[]{"ref", "dependeeName", "dependencyName"}) {
            try {
                nameField = dd.getClass().getDeclaredField(possible);
                nameField.setAccessible(true);
                break;
            } catch (NoSuchFieldException ignored) { }
        }
        assertNotNull(nameField);
        assertNull(nameField.get(dd));
    }

    /** --------------------------------------------------------------------
     *  5️⃣  Verify that the analyser correctly respects variable substitution
     *      performed by {@link ModelInterpretationContext#subst(String)}.
     *      The test adds a substitution property and checks that the
     *      DependencyDefinition contains the *substituted* value.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleWithSubstitution() throws Exception {
        // Define a property that will be substituted.
        mic.addSubstitutionProperty("APP_NAME", "substitutedAppender");

        AppenderRefModel appenderRef = new AppenderRefModel();
        // Use the property placeholder syntax that Logback understands.
        appenderRef.setRef("${APP_NAME}");

        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> defs = mic.getDependencyDefinitions();
        assertEquals(1, defs.size());

        DependencyDefinition dd = defs.get(0);

        // Verify the substituted name.
        java.lang.reflect.Field nameField = null;
        for (String possible : new String[]{"ref", "dependeeName", "dependencyName"}) {
            try {
                nameField = dd.getClass().getDeclaredField(possible);
                nameField.setAccessible(true);
                break;
            } catch (NoSuchFieldException ignored) { }
        }
        assertNotNull(nameField);
        assertEquals("substitutedAppender", nameField.get(dd));
    }
}
