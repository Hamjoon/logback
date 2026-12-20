package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyserTest {

    /** --------------------------------------------------------------------
     *  Public methods of {@link AppenderRefDependencyAnalyser}
     *  --------------------------------------------------------------------
     *  1. public AppenderRefDependencyAnalyser(Context context)
     *  2. public void handle(ModelInterpretationContext mic, Model model)
     *      throws ModelHandlerException
     *  --------------------------------------------------------------------
     */

    /** --------------------------------------------------------------------
     *  Minimal {@link Context} implementation required for the tests.
     *  --------------------------------------------------------------------
     */
    private static class SimpleContext implements Context {

        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** --------------------------------------------------------------------
     *  Helper to extract fields from {@link DependencyDefinition} via reflection.
     *  The real Logback class provides `getDepender()` and `getDependeeName()`.
     *  --------------------------------------------------------------------
     */
    private static Object getDepender(DependencyDefinition dd) throws Exception {
        try {
            return dd.getClass().getMethod("getDepender").invoke(dd);
        } catch (NoSuchMethodException e) {
            // Fallback to field access if the method does not exist
            return dd.getClass().getDeclaredField("depender").get(dd);
        }
    }

    private static String getDependeeName(DependencyDefinition dd) throws Exception {
        try {
            return (String) dd.getClass().getMethod("getDependeeName").invoke(dd);
        } catch (NoSuchMethodException e) {
            // Fallback to field access if the method does not exist
            return (String) dd.getClass().getDeclaredField("dependeeName").get(dd);
        }
    }

    /** --------------------------------------------------------------------
     *  1. Basic construction test
     *  --------------------------------------------------------------------
     */
    @Test
    public void testConstructorCreatesInstance() {
        Context ctx = new SimpleContext();
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        assertNotNull(analyser);
    }

    /** --------------------------------------------------------------------
     *  2. handle() when the model stack is empty – the dependant should be the
     *     AppenderRefModel itself.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandleWithEmptyStackUsesSelfAsDepender() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Ensure the stack is empty
        assertTrue(mic.isModelStackEmpty());

        AppenderRefModel appenderRef = new AppenderRefModel();
        String refName = "myAppender";
        appenderRef.setRef(refName);

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        DependencyDefinition dd = deps.get(0);
        assertSame(appenderRef, getDepender(dd));
        assertEquals(refName, getDependeeName(dd));
    }

    /** --------------------------------------------------------------------
     *  3. handle() when there is a parent model on the stack – the dependant
     *     should be that parent model, not the AppenderRefModel.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandleWithParentModelUsesParentAsDepender() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Push a dummy parent model onto the stack
        Model parent = new Model();   // concrete class, can be instantiated directly
        mic.pushModel(parent);
        assertFalse(mic.isModelStackEmpty());

        AppenderRefModel appenderRef = new AppenderRefModel();
        String refName = "parentAppender";
        appenderRef.setRef(refName);

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        DependencyDefinition dd = deps.get(0);
        assertSame(parent, getDepender(dd));
        assertEquals(refName, getDependeeName(dd));
    }

    /** --------------------------------------------------------------------
     *  4. Edge case – the ref attribute is null. The analyser should still
     *     create a DependencyDefinition whose dependee name is null.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandleWithNullRefCreatesDefinitionWithNullName() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(null);   // explicitly null

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        DependencyDefinition dd = deps.get(0);
        // The dependant is the appenderRef itself because the stack is empty
        assertSame(appenderRef, getDepender(dd));
        assertNull(getDependeeName(dd));
    }

    /** --------------------------------------------------------------------
     *  5. Error scenario – passing a Model that is NOT an AppenderRefModel.
     *     The method casts the Model to AppenderRefModel and therefore should
     *     throw a ClassCastException.
     *  --------------------------------------------------------------------
     */
    @Test(expected = ClassCastException.class)
    public void testHandleWithWrongModelTypeThrowsClassCastException() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        Model wrongModel = new Model(); // not an AppenderRefModel
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);
        analyser.handle(mic, wrongModel);
    }

    /** --------------------------------------------------------------------
     *  6. Verify that the analyser reports the correct supported model class.
     *     (Uses reflection because the method is protected.)
     *  --------------------------------------------------------------------
     */
    @Test
    public void testGetSupportedModelClassReturnsAppenderRefModel() throws Exception {
        Context ctx = new SimpleContext();
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(ctx);

        java.lang.reflect.Method m = AppenderRefDependencyAnalyser.class
                .getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<AppenderRefModel> clazz = (Class<AppenderRefModel>) m.invoke(analyser);
        assertEquals(AppenderRefModel.class, clazz);
    }
}
