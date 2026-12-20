package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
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
import java.lang.reflect.Field;

/**
 * Unit tests for {@link AppenderRefDependencyAnalyser}.
 *
 * The tests use a very small concrete implementation of {@link Context}
 * (named {@code SimpleContext}) because the library only provides the
 * {@code Context} interface.  All other collaborators are created through
 * their public constructors – no mocking frameworks are used, as required.
 */
public class AppenderRefDependencyAnalyserTest {

    /**
     * Minimal {@link Context} implementation sufficient for the tests.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Helper that extracts the internal fields of a {@link DependencyDefinition}
     * instance via reflection.  The library does not expose getters, therefore
     * the test inspects the private fields directly.
     *
     * @param dd the dependency definition to inspect
     * @return a map containing field name → value
     */
    private Map<String, Object> extractDependencyDefinitionFields(DependencyDefinition dd) {
        Map<String, Object> result = new HashMap<>();
        for (Field f : dd.getClass().getDeclaredFields()) {
            f.setAccessible(true);
            try {
                result.put(f.getName(), f.get(dd));
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        assertEquals(AppenderRefModel.class, analyser.getSupportedModelClass());
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);

        // Ensure the model stack is empty
        assertTrue(mic.isModelStackEmpty());

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("myAppender");

        analyser.handle(mic, appenderRef);

        // One dependency definition must have been added
        List<DependencyDefinition> ddList = mic.getDependencyDefinitions();
        assertEquals(1, ddList.size());

        DependencyDefinition dd = ddList.get(0);
        Map<String, Object> fields = extractDependencyDefinitionFields(dd);

        // The dependant should be the appenderRef itself (stack empty case)
        assertSame(appenderRef, fields.get("depender"));
        // The dependee name must be the substituted reference
        assertEquals("myAppender", fields.get("dependee"));
    }

    @Test
    public void testHandleWhenModelStackIsNotEmpty() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);

        // Create a parent model and push it onto the stack
        Model parent = new Model() {}; // anonymous concrete instance
        mic.pushModel(parent);
        assertFalse(mic.isModelStackEmpty());

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("parentAppender");

        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> ddList = mic.getDependencyDefinitions();
        assertEquals(1, ddList.size());

        DependencyDefinition dd = ddList.get(0);
        Map<String, Object> fields = extractDependencyDefinitionFields(dd);

        // When the stack is not empty, the dependant is the parent model
        assertSame(parent, fields.get("depender"));
        assertEquals("parentAppender", fields.get("dependee"));
    }

    @Test
    public void testHandleWithPropertySubstitution() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addSubstitutionProperty("appName", "substitutedAppender");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("${appName}");

        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> ddList = mic.getDependencyDefinitions();
        assertEquals(1, ddList.size());

        DependencyDefinition dd = ddList.get(0);
        Map<String, Object> fields = extractDependencyDefinitionFields(dd);

        // The substitution should have happened
        assertEquals("substitutedAppender", fields.get("dependee"));
    }

    @Test
    public void testToStringIsNonNullAndDescriptive() {
        SimpleContext ctx = new SimpleContext();
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        String s = analyser.toString();
        assertNotNull(s);
        // The default implementation from ContextAwareBase returns the class name;
        // we only assert that the string contains the simple class name.
        assertTrue(s.contains(AppenderRefDependencyAnalyser.class.getSimpleName()));
    }
}
