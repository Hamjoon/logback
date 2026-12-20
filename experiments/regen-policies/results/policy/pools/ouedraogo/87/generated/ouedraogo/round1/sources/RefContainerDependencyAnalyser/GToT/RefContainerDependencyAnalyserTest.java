package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

public class RefContainerDependencyAnalyserTest {

    /* ---------------------------------------------------------
     *  Minimal stub implementations required to instantiate the
     *  classes under test without pulling in the whole Logback
     *  implementation.
     *  ------------------------------------------------------- */
    private static class StubStatus implements Status {
        private final String message;

        StubStatus(String message) {
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }

        // The remaining methods of Status are not used by the tests.
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return 0; }
        @Override public Throwable getThrowable() { return null; }
        @Override public String getOrigin() { return null; }
        @Override public String getCallerData() { return null; }
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public void setLevel(int level) {}
        @Override public void setOrigin(String origin) {}
        @Override public void setTimeStamp(long timeStamp) {}
    }

    private static class StubStatusManager implements StatusManager {
        private final List<StubStatus> errors = new ArrayList<>();

        @Override
        public void add(Status status) {
            // Only keep error‑level statuses – in our stub every status is an error.
            if (status != null) {
                errors.add((StubStatus) status);
            }
        }

        // Helper to retrieve recorded error messages
        List<String> getErrorMessages() {
            List<String> msgs = new ArrayList<>();
            for (StubStatus s : errors) {
                msgs.add(s.getMessage());
            }
            return msgs;
        }

        // The remaining methods of StatusManager are not needed for these tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, int i1) {}
        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public boolean contains(Status status) { return false; }
        @Override public void remove(Status status) {}
        @Override public void clear() {}
    }

    private static class StubContext implements Context {
        private final StubStatusManager statusManager = new StubStatusManager();
        private String name = "stub";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /* ---------------------------------------------------------
     *  Helper Model implementation – a very small concrete subclass
     *  of Model that can be instantiated.
     *  ------------------------------------------------------- */
    private static class SimpleModel extends Model {
        private final String tag;

        SimpleModel(String tag) {
            this.tag = tag;
        }

        @Override public String getTag() { return tag; }

        // The remaining Model methods are inherited and not needed for testing.
    }

    /* ---------------------------------------------------------
     *  1. Tests for isSupportedModelType()
     *  ------------------------------------------------------- */

    @Test
    public void testIsSupportedModelType_MatchingType() {
        Context ctx = new StubContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, SimpleModel.class);

        Model model = new SimpleModel("test");
        assertTrue("The model should be recognised as supported", analyser.isSupportedModelType(model));

        // No error should have been recorded
        List<String> errors = ((StubStatusManager) ctx.getStatusManager()).getErrorMessages();
        assertTrue("No error messages expected", errors.isEmpty());
    }

    @Test
    public void testIsSupportedModelType_NonMatchingType() {
        Context ctx = new StubContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, SimpleModel.class);

        // Use an anonymous subclass of Model that is NOT a SimpleModel
        Model otherModel = new Model() { };
        assertFalse("The model should NOT be recognised as supported", analyser.isSupportedModelType(otherModel));

        // Verify that an appropriate error message has been added
        List<String> errors = ((StubStatusManager) ctx.getStatusManager()).getErrorMessages();
        assertEquals("Exactly one error message expected", 1, errors.size());
        assertTrue("Error message must contain the expected class name",
                errors.get(0).contains(SimpleModel.class.getName()));
    }

    /* ---------------------------------------------------------
     *  2. Tests for handle()
     *  ------------------------------------------------------- */

    @Test
    public void testHandle_PushesModelOntoStack() throws ModelHandlerException {
        Context ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, SimpleModel.class);

        Model model = new SimpleModel("handleTest");
        analyser.handle(mic, model);

        // After handling, the model should be on top of the MIC stack
        assertFalse("Model stack should not be empty after handle()", mic.isModelStackEmpty());
        assertSame("Top of the stack must be the model passed to handle()", model, mic.peekModel());
    }

    /* ---------------------------------------------------------
     *  3. Tests for postHandle()
     *  ------------------------------------------------------- */

    @Test
    public void testPostHandle_MatchingModel() throws ModelHandlerException {
        Context ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, SimpleModel.class);

        Model model = new SimpleModel("postMatch");
        // Simulate normal workflow: push the same model before postHandle
        mic.pushModel(model);

        analyser.postHandle(mic, model);

        // Stack should be empty after successful pop
        assertTrue("Model stack should be empty after matching postHandle()", mic.isModelStackEmpty());

        // No error should be recorded
        List<String> errors = ((StubStatusManager) ctx.getStatusManager()).getErrorMessages();
        assertTrue("No error messages expected for matching postHandle", errors.isEmpty());
    }

    @Test
    public void testPostHandle_MismatchingModel() throws ModelHandlerException {
        Context ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, SimpleModel.class);

        Model expected = new SimpleModel("expected");
        Model actual = new SimpleModel("actual");

        // Push a DIFFERENT model onto the stack
        mic.pushModel(actual);

        analyser.postHandle(mic, expected);

        // Stack is now empty (pop happened), but an error must be recorded
        assertTrue("Model stack should be empty after mismatching postHandle()", mic.isModelStackEmpty());

        List<String> errors = ((StubStatusManager) ctx.getStatusManager()).getErrorMessages();
        assertEquals("Exactly one error message expected for mismatching postHandle", 1, errors.size());
        String errMsg = errors.get(0);
        assertTrue("Error message must contain the popped model", errMsg.contains(actual.toString()));
        assertTrue("Error message must contain the expected model", errMsg.contains(expected.toString()));
    }
}
