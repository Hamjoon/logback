package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderRefDependencyAnalyser}.
 *
 * The tests cover:
 *   1. Public API surface (constructor, {@code getSupportedModelClass()}, {@code handle()}).
 *   2. Normal behaviour when the model‑stack is empty and when it contains a parent model.
 *   3. Property substitution handling.
 *   4. Edge cases such as empty / null {@code ref} values and illegal model types.
 *
 * No external mocking framework is used – all required objects are instantiated
 * directly (a tiny {@link SimpleContext} stub implements {@link Context}).
 */
public class AppenderRefDependencyAnalyserTest {

    /** -----------------------------------------------------------------------
     *  Helper – a minimal {@link Context} implementation sufficient for the
     *  tests.  All methods return harmless defaults (null, empty maps, etc.).
     *  ----------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------------
     *  1. Verify that the analyser reports the correct supported model class.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        assertEquals(AppenderRefModel.class, analyser.getSupportedModelClass());
    }

    /** -----------------------------------------------------------------------
     *  2. Normal handling when the model‑stack is empty.
     *
     *  Expected behaviour:
     *    – the {@code AppenderRefModel} itself is used as the dependant.
     *    – the reference string is stored unchanged (after substitution).
     *  ----------------------------------------------------------------------- */
    @Test
    public void testHandle_StackEmpty_UsesSelfAsDepender() throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        // no model pushed → stack is empty
        assertTrue(mic.isModelStackEmpty());

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("myAppender");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertThat(deps, hasSize(1));

        DependencyDefinition dd = deps.get(0);

        // Verify that the dependant recorded inside the definition is the same instance
        // (use reflection to stay independent of the concrete API of DependencyDefinition).
        Object dependant = getFieldValue(dd, "depender");
        assertSame(appenderRef, dependant);

        // Verify stored dependee name (the reference after substitution)
        Object dependeeName = getFieldValue(dd, "dependeeName");
        assertEquals("myAppender", dependeeName);
    }

    /** -----------------------------------------------------------------------
     *  3. Normal handling when the model‑stack contains a parent model.
     *
     *  Expected behaviour:
     *    – the parent model (the one on top of the stack) is used as the dependant.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testHandle_StackNotEmpty_UsesParentAsDepender() throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        // create a generic parent model and push it onto the MIC stack
        Model parent = new Model();
        mic.pushModel(parent);
        assertFalse(mic.isModelStackEmpty());

        // appender‑ref model
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("parentAppender");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertThat(deps, hasSize(1));

        DependencyDefinition dd = deps.get(0);

        // dependant must be the parent we pushed, not the appender‑ref itself
        Object dependant = getFieldValue(dd, "depender");
        assertSame(parent, dependant);

        Object dependeeName = getFieldValue(dd, "dependeeName");
        assertEquals("parentAppender", dependeeName);
    }

    /** -----------------------------------------------------------------------
     *  4. Property substitution – the analyser must use the result of
     *     {@code ModelInterpretationContext.subst(String)}.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testHandle_SubstitutionIsApplied() throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        // define a substitution property
        mic.addSubstitutionProperty("appName", "substitutedAppender");

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("${appName}");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertThat(deps, hasSize(1));

        DependencyDefinition dd = deps.get(0);
        Object dependeeName = getFieldValue(dd, "dependeeName");
        assertEquals("substitutedAppender", dependeeName);
    }

    /** -----------------------------------------------------------------------
     *  5. Edge case – empty reference string.
     *
     *  The analyser should still create a dependency definition with an empty
     *  depender name; no exception is expected.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testHandle_EmptyRef() throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("");   // empty ref

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertThat(deps, hasSize(1));

        DependencyDefinition dd = deps.get(0);
        Object dependeeName = getFieldValue(dd, "dependeeName");
        assertEquals("", dependeeName);
    }

    /** -----------------------------------------------------------------------
     *  6. Edge case – {@code null} reference.
     *
     *  The {@code AppenderRefModel.getRef()} contract allows {@code null}.
     *  After substitution the analyser should store {@code null} (or an empty
     *  string – we accept both behaviours).  The test asserts that no NPE is
     *  thrown and that a dependency definition is still recorded.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testHandle_NullRef() throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(null);   // explicit null

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertThat(deps, hasSize(1));

        DependencyDefinition dd = deps.get(0);
        Object dependeeName = getFieldValue(dd, "dependeeName");
        // The implementation may keep the null or turn it into an empty string.
        assertTrue(dependeeName == null || "".equals(dependeeName));
    }

    /** -----------------------------------------------------------------------
     *  7. Illegal model type – passing a {@link Model} that is *not* an
     *     {@link AppenderRefModel} should result in a {@link ClassCastException}
     *     because the analyser casts without checking.
     *  ----------------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testHandle_WrongModelType_ThrowsClassCastException() throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        Model wrongModel = new Model(); // not an AppenderRefModel
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(new SimpleContext());

        analyser.handle(mic, wrongModel); // expected to fail
    }

    /** -----------------------------------------------------------------------
     *  Utility: reflectively read a private field from {@link DependencyDefinition}.
     *  This keeps the test independent from the actual public API of that class.
     *  ----------------------------------------------------------------------- */
    private static Object getFieldValue(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
