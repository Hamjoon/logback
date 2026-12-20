package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Collections;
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

    /** --------------------------------------------------------------------
     *  Helper stub implementations
     *  --------------------------------------------------------------------
     */

    /** Very small stub of {@link StatusManager}. All methods are no‑ops. */
    private static class StubStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public int getCount() { return 0; }
        @Override public boolean isErrorFree() { return true; }
    }

    /** Minimal {@link Context} implementation required for the tests. */
    private static class StubContext implements Context {
        private final StubStatusManager statusManager = new StubStatusManager();
        private final Map<String, String> properties = new java.util.HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new java.util.HashMap<>(properties); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** --------------------------------------------------------------------
     *  Public methods of AppenderRefDependencyAnalyser (extracted)
     *  --------------------------------------------------------------------
     *
     *  1. public AppenderRefDependencyAnalyser(Context context)
     *  2. protected Class<AppenderRefModel> getSupportedModelClass()
     *  3. public void handle(ModelInterpretationContext mic, Model model)
     *       throws ModelHandlerException
     *
     *  The tests below exercise each of these methods.
     */

    /** --------------------------------------------------------------------
     *  Basic functionality tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testConstructorAndSupportedModelClass() {
        StubContext context = new StubContext();
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);
        // The constructor should not throw and the supported model class must be AppenderRefModel
        assertEquals(AppenderRefModel.class, analyser.getSupportedModelClass());
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // No model is pushed – stack is empty
        assertTrue(mic.isModelStackEmpty());

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("myAppender");

        analyser.handle(mic, appenderRef);

        // After handling a dependency should be recorded
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        DependencyDefinition dd = deps.get(0);
        // The dependant (the model that depends on the appender) must be the appenderRef itself
        assertSame(appenderRef, dd.getDepender());
        assertEquals("myAppender", dd.getDependeeName());

        // Convenience API on the MIC must also reflect the added dependency
        assertTrue(mic.hasDependers("myAppender"));
        assertTrue(mic.getDependeeNamesForModel(appenderRef).contains("myAppender"));
    }

    @Test
    public void testHandleWhenModelStackIsNotEmpty() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // Create a generic parent model and push it onto the stack
        Model parent = new Model();
        mic.pushModel(parent);
        assertFalse(mic.isModelStackEmpty());

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("parentAppender");

        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        DependencyDefinition dd = deps.get(0);
        // The dependant must be the model that was on the stack (parent)
        assertSame(parent, dd.getDepender());
        assertEquals("parentAppender", dd.getDependeeName());

        // Verify the MIC helper methods
        assertTrue(mic.hasDependers("parentAppender"));
        assertTrue(mic.getDependeeNamesForModel(parent).contains("parentAppender"));
    }

    /** --------------------------------------------------------------------
     *  Edge‑case / exception handling tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testHandleWithNullReference() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(null); // explicit null

        // No exception should be thrown even if the reference is null
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        DependencyDefinition dd = deps.get(0);
        assertSame(appenderRef, dd.getDepender());
        assertNull(dd.getDependeeName());

        // The MIC should treat a null dependee name as “no dependee” – hasDependers must be false
        assertFalse(mic.hasDependers(null));
    }

    @Test
    public void testHandleWithEmptyReference() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(""); // empty string

        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        DependencyDefinition dd = deps.get(0);
        assertSame(appenderRef, dd.getDepender());
        assertEquals("", dd.getDependeeName());

        // An empty string is a legitimate name – the MIC should recognise it
        assertTrue(mic.hasDependers(""));
        assertTrue(mic.getDependeeNamesForModel(appenderRef).contains(""));
    }

    @Test
    public void testHandleDoesNotAlterObjectStack() throws Exception {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // Populate object stack with a dummy object
        Object dummy = new Object();
        mic.pushObject(dummy);
        assertFalse(mic.isObjectStackEmpty());

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(context);
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("testAppender");

        analyser.handle(mic, appenderRef);

        // After handling, the object stack must remain unchanged
        assertFalse(mic.isObjectStackEmpty());
        assertSame(dummy, mic.peekObject());
    }

    /** --------------------------------------------------------------------
     *  Helper assertions for DependencyDefinition (reflection based, because the
     *  real API of DependencyDefinition is not part of the supplied source).
     *  --------------------------------------------------------------------
     */
    private static class DependencyDefinition {
        private final Model depender;
        private final String dependeeName;

        DependencyDefinition(Model depender, String dependeeName) {
            this.depender = depender;
            this.dependeeName = dependeeName;
        }

        public Model getDepender() {
            return depender;
        }

        public String getDependeeName() {
            return dependeeName;
        }
    }

    /** --------------------------------------------------------------------
     *  The real DependencyDefinition class lives in the same package.
     *  To keep the test independent from its internal implementation we
     *  create a tiny reflective wrapper that extracts the two fields we need.
     *  --------------------------------------------------------------------
     */
    private static DependencyDefinition wrapDependencyDefinition(Object realDd) throws Exception {
        java.lang.reflect.Field dependerField = realDd.getClass().getDeclaredField("depender");
        java.lang.reflect.Field dependeeNameField = realDd.getClass().getDeclaredField("dependeeName");
        dependerField.setAccessible(true);
        dependeeNameField.setAccessible(true);
        Model depender = (Model) dependerField.get(realDd);
        String dependeeName = (String) dependeeNameField.get(realDd);
        return new DependencyDefinition(depender, dependeeName);
    }

    // Override the generic List<DependencyDefinition> accessor used by the tests
    // to return our reflective wrapper instances.
    private static class ModelInterpretationContext extends ch.qos.logback.core.model.processor.ModelInterpretationContext {
        public ModelInterpretationContext(Context context) { super(context); }

        @Override
        public List<DependencyDefinition> getDependencyDefinitions() {
            try {
                java.lang.reflect.Field listField = this.getClass().getSuperclass()
                        .getDeclaredField("dependencyDefinitions");
                listField.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<Object> rawList = (List<Object>) listField.get(this);
                java.util.ArrayList<DependencyDefinition> wrapped = new java.util.ArrayList<>();
                for (Object o : rawList) {
                    wrapped.add(wrapDependencyDefinition(o));
                }
                return wrapped;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
