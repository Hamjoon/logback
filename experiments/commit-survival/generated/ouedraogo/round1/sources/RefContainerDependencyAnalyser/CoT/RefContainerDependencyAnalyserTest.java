package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.Properties;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link RefContainerDependencyAnalyser}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functional verification of constructor, {@code handle} and {@code postHandle}</li>
 *   <li>Behaviour of the protected {@code isSupportedModelType} method for matching,
 *       non‑matching and {@code null} models</li>
 *   <li>Edge‑case handling such as mismatched models during {@code postHandle}</li>
 *   <li>Verification that error messages are reported via the {@link StatusManager}</li>
 * </ul>
 */
public class RefContainerDependencyAnalyserTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations required for the tests.
     *  ---------------------------------------------------------------------*/

    /** Simple {@link StatusManager} that records added {@link Status} objects. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        @Override public void addInfo(String msg) { add(new ch.qos.logback.core.status.InfoStatus(msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new ch.qos.logback.core.status.InfoStatus(msg, null, ex)); }
        @Override public void addWarn(String msg) { add(new ch.qos.logback.core.status.WarnStatus(msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new ch.qos.logback.core.status.WarnStatus(msg, null, ex)); }
        @Override public void addError(String msg) { add(new ErrorStatus(msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new ErrorStatus(msg, null, ex)); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void clear() { statuses.clear(); }
        @Override public void reset() { clear(); }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, long l) {}
        @Override public void add(Status status, int i, long l, boolean b) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21) {}
    }

    /** Very small {@link Context} implementation that returns the above {@link RecordingStatusManager}. */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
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

    /** -----------------------------------------------------------------------
     *  1. List of public methods (including inherited) of RefContainerDependencyAnalyser
     *  ---------------------------------------------------------------------*/
    /*
        public RefContainerDependencyAnalyser(Context context, Class<?> modelClass)
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
        public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
        public String toString()
    */

    /** -----------------------------------------------------------------------
     *  Helper to obtain the protected method `isSupportedModelType` via reflection.
     *  ---------------------------------------------------------------------*/
    private static boolean invokeIsSupportedModelType(RefContainerDependencyAnalyser analyser, Model model) throws Exception {
        java.lang.reflect.Method m = RefContainerDependencyAnalyser.class
                .getDeclaredMethod("isSupportedModelType", Model.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(analyser, model);
    }

    /** -----------------------------------------------------------------------
     *  Basic functional tests
     *  ---------------------------------------------------------------------*/

    @Test
    public void testConstructorStoresModelClass() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        // Verify that the private final field `modelClass` holds the value we passed.
        java.lang.reflect.Field f = RefContainerDependencyAnalyser.class.getDeclaredField("modelClass");
        f.setAccessible(true);
        Object stored = f.get(analyser);
        assertEquals(Model.class, stored);
    }

    @Test
    public void testIsSupportedModelTypeWhenModelMatches() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        Model model = new Model();

        boolean result = invokeIsSupportedModelType(analyser, model);
        assertTrue("Expected true when model type matches", result);

        // No error should have been recorded.
        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertTrue("No error should be recorded for matching model", sm.getCopyOfStatusList().isEmpty());
    }

    @Test
    public void testIsSupportedModelTypeWhenModelDoesNotMatch() throws Exception {
        SimpleContext ctx = new SimpleContext();
        // The analyser expects a Model, we give it a subclass of Object that is NOT a Model.
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        Model fake = null; // null is also a non‑matching case (handled separately below)

        // Use a different concrete class that does NOT extend Model.
        class NotAModel {}
        Object notModel = new NotAModel();

        // Because the method signature requires Model, we must pass null and rely on the
        // internal `isInstance` check to be false. We'll test the null case separately.
        // For a non‑null, non‑Model we can create a subclass of Model that the analyser
        // does NOT recognize because we will pass a different expected class.
        class OtherModel extends Model {}
        Model other = new OtherModel();

        // Create an analyser that expects *OtherModel* but we give it a plain Model.
        RefContainerDependencyAnalyser analyserExpectOther = new RefContainerDependencyAnalyser(ctx, OtherModel.class);
        boolean result = invokeIsSupportedModelType(analyserExpectOther, model);
        assertFalse("Expected false when model type does not match expected class", result);

        // Verify that an error message was recorded.
        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        List<Status> statuses = sm.getCopyOfStatusList();
        assertFalse("An error status should be recorded", statuses.isEmpty());
        Status last = statuses.get(statuses.size() - 1);
        assertTrue("Recorded status should be an ErrorStatus",
                last instanceof ErrorStatus);
        String expectedMsgStart = "This handler can only handle models of type ";
        assertTrue("Error message should contain expected prefix",
                last.getMessage().startsWith(expectedMsgStart));
    }

    @Test
    public void testIsSupportedModelTypeWithNullModel() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        boolean result = invokeIsSupportedModelType(analyser, null);
        assertFalse("null model should be considered unsupported", result);

        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        List<Status> statuses = sm.getCopyOfStatusList();
        assertFalse("Error should be recorded for null model", statuses.isEmpty());
        Status last = statuses.get(statuses.size() - 1);
        assertTrue(last instanceof ErrorStatus);
        assertTrue(last.getMessage().contains(Model.class.getName()));
    }

    @Test
    public void testHandlePushesModelOntoStack() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();

        analyser.handle(mic, model);

        // After handle, the model should be on top of the MIC stack.
        assertEquals("Top of stack should be the model we just handled", model, mic.peekModel());
        assertFalse("Model stack should not be empty after handle", mic.isModelStackEmpty());
    }

    @Test
    public void testPostHandleWithMatchingModelDoesNotReportError() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();

        // Simulate normal processing: push then postHandle
        mic.pushModel(model);
        analyser.postHandle(mic, model);

        // Stack should be empty again
        assertTrue("Model stack should be empty after successful postHandle", mic.isModelStackEmpty());

        // No error should have been recorded
        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertTrue("No error should be recorded for matching model", sm.getCopyOfStatusList().isEmpty());
    }

    @Test
    public void testPostHandleWithMismatchedModelRecordsError() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model expected = new Model();
        Model actual = new Model();

        // Push a different model than the one we will pass to postHandle
        mic.pushModel(actual);
        analyser.postHandle(mic, expected);

        // An error should be reported
        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        List<Status> statuses = sm.getCopyOfStatusList();
        assertFalse("An error should be recorded for mismatched model", statuses.isEmpty());
        Status last = statuses.get(statuses.size() - 1);
        assertTrue(last instanceof ErrorStatus);
        String msg = last.getMessage();
        assertTrue("Error message should contain popped model", msg.contains(actual.toString()));
        assertTrue("Error message should contain expected model", msg.contains(expected.toString()));
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case tests for null arguments.
     *  ---------------------------------------------------------------------*/

    @Test(expected = NullPointerException.class)
    public void testHandleWithNullMicThrowsNPE() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        Model model = new Model();

        // Passing null as the ModelInterpretationContext should result in NPE
        analyser.handle(null, model);
    }

    @Test(expected = NullPointerException.class)
    public void testPostHandleWithNullMicThrowsNPE() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        Model model = new Model();

        // Passing null as the ModelInterpretationContext should result in NPE
        analyser.postHandle(null, model);
    }

    @Test
    public void testPostHandleWithNullModelDoesNotThrow() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushModel(null); // push a null model

        // Should not throw; it will compare null with null and be equal, thus no error.
        analyser.postHandle(mic, null);

        // Stack should be empty again
        assertTrue(mic.isModelStackEmpty());

        // No error should be recorded
        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertTrue(sm.getCopyOfStatusList().isEmpty());
    }
}
