package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyserTest {

    /** -----------------------------------------------------------------
     *  Minimal stub implementations required for the test suite.
     *  -----------------------------------------------------------------
     */

    /** A very small {@link StatusManager} that does nothing. */
    private static class DummyStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getCount() { return 0; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** A minimal {@link Context} implementation – only the methods used by the
     *  classes under test are given real behaviour; everything else throws
     *  {@link UnsupportedOperationException}.
     */
    private static class DummyContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new DummyStatusManager();
        private String name = "dummy";
        private final ReentrantLock lock = new ReentrantLock();
        private final ScheduledExecutorService scheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return lock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return scheduledExecutor; }
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}

        // The rest of the methods are not needed for the tests; they throw if called.
        private void unsupported() { throw new UnsupportedOperationException(); }
        @Override public void setContext(ch.qos.logback.core.Context context) { unsupported(); }
        @Override public ch.qos.logback.core.Context getContext() { unsupported(); return null; }
        @Override public void addStatus(Status status) { unsupported(); }
        @Override public void addInfo(String msg) { unsupported(); }
        @Override public void addInfo(String msg, Throwable ex) { unsupported(); }
        @Override public void addWarn(String msg) { unsupported(); }
        @Override public void addWarn(String msg, Throwable ex) { unsupported(); }
        @Override public void addError(String msg) { unsupported(); }
        @Override public void addError(String msg, Throwable ex) { unsupported(); }
    }

    private DummyContext dummyContext;
    private ModelInterpretationContext mic;
    private AppenderRefDependencyAnalyser analyser;

    @Before
    public void setUp() {
        dummyContext = new DummyContext();
        mic = new ModelInterpretationContext(dummyContext);
        analyser = new AppenderRefDependencyAnalyser(dummyContext);
    }

    /** -----------------------------------------------------------------
     *  Helper to extract the private fields of {@link DependencyDefinition}
     *  using reflection. The production class is not part of the public API,
     *  therefore we must rely on reflection for verification.
     *  -----------------------------------------------------------------
     */
    private static class DDInfo {
        final Model depender;
        final String dependeeName;

        DDInfo(DependencyDefinition dd) throws Exception {
            java.lang.reflect.Field dependerField = DependencyDefinition.class.getDeclaredField("depender");
            dependerField.setAccessible(true);
            this.depender = (Model) dependerField.get(dd);

            java.lang.reflect.Field nameField = DependencyDefinition.class.getDeclaredField("dependeeName");
            nameField.setAccessible(true);
            this.dependeeName = (String) nameField.get(dd);
        }
    }

    /** -----------------------------------------------------------------
     *  Test that the analyser advertises the correct supported model class.
     *  -----------------------------------------------------------------
     */
    @Test
    public void testGetSupportedModelClass() {
        assertEquals(AppenderRefModel.class, analyser.getSupportedModelClass());
    }

    /** -----------------------------------------------------------------
     *  When the model stack is empty the depender should be the
     *  {@link AppenderRefModel} itself.
     *  -----------------------------------------------------------------
     */
    @Test
    public void testHandle_EmptyModelStack() throws Exception {
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("myAppender");

        // Ensure the stack is empty
        assertTrue(mic.isModelStackEmpty());

        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> dds = mic.getDependencyDefinitions();
        assertEquals(1, dds.size());

        DDInfo info = new DDInfo(dds.get(0));
        assertSame("Depender must be the appenderRef itself when stack is empty",
                appenderRef, info.depender);
        assertEquals("myAppender", info.dependeeName);
    }

    /** -----------------------------------------------------------------
     *  When the model stack is not empty the top model on the stack is the
     *  depender.
     *  -----------------------------------------------------------------
     */
    @Test
    public void testHandle_NonEmptyModelStack() throws Exception {
        // Parent model – any concrete Model instance works.
        Model parent = new Model();
        mic.pushModel(parent);
        assertFalse(mic.isModelStackEmpty());

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("parentAppender");

        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> dds = mic.getDependencyDefinitions();
        assertEquals(1, dds.size());

        DDInfo info = new DDInfo(dds.get(0));
        assertSame("Depender must be the model on top of the stack", parent, info.depender);
        assertEquals("parentAppender", info.dependeeName);
    }

    /** -----------------------------------------------------------------
     *  Verify that property substitution is performed via {@link ModelInterpretationContext#subst(String)}.
     *  -----------------------------------------------------------------
     */
    @Test
    public void testHandle_WithSubstitution() throws Exception {
        // Define a property that will be substituted.
        mic.addSubstitutionProperty("myRef", "realAppender");

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("${myRef}");

        // Stack empty – depender will be the appenderRef itself.
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> dds = mic.getDependencyDefinitions();
        assertEquals(1, dds.size());

        DDInfo info = new DDInfo(dds.get(0));
        assertEquals("realAppender", info.dependeeName);
    }

    /** -----------------------------------------------------------------
     *  The analyser must tolerate a null reference value – the resulting
     *  {@link DependencyDefinition} should contain a null dependee name.
     *  -----------------------------------------------------------------
     */
    @Test
    public void testHandle_NullRef() throws Exception {
        AppenderRefModel appenderRef = new AppenderRefModel();
        // Intentionally leave ref as null.

        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> dds = mic.getDependencyDefinitions();
        assertEquals(1, dds.size());

        DDInfo info = new DDInfo(dds.get(0));
        assertNull("Dependee name should be null when the ref attribute is null", info.dependeeName);
    }

    /** -----------------------------------------------------------------
     *  Ensure that the analyser does not alter the model stack (push/pop
     *  behaviour) after handling.
     *  -----------------------------------------------------------------
     */
    @Test
    public void testHandle_DoesNotModifyModelStack() throws Exception {
        Model parent = new Model();
        mic.pushModel(parent);
        assertEquals(1, mic.getObjectStack().size()); // sanity check

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("someAppender");

        analyser.handle(mic, appenderRef);

        // The stack must still contain exactly the same model.
        assertEquals(1, mic.getObjectStack().size());
        assertSame(parent, mic.peekModel());
    }
}
