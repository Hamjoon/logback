package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link IfModelHandler}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>normal handling when Janino is present and the condition is empty;</li>
 *   <li>early exit when Janino is missing;</li>
 *   <li>error handling when variable substitution fails (ScanException);</li>
 *   <li>post‑handling correctness – proper stack pop and warning when the top of the stack is unexpected;</li>
 *   <li>the static factory method and the supported‑model query.</li>
 * </ul>
 *
 * <p>All dependencies are created as real objects except where static behaviour must be
 * overridden – this is achieved with {@code Mockito.mockStatic(...)} which is allowed
 * by the problem statement.</p>
 */
public class IfModelHandlerTest {

    // -------------------------------------------------------------------------
    // Helper test infrastructure
    // -------------------------------------------------------------------------

    /** Minimal {@link Context} implementation that records added {@link Status} objects. */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager = mock(StatusManager.class);
        private final java.util.Map<String, String> properties = new java.util.HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return new java.util.HashMap<>(properties); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private IfModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new IfModelHandler(context);
    }

    // -------------------------------------------------------------------------
    // 1. makeInstance() and getSupportedModelClass()
    // -------------------------------------------------------------------------

    @Test
    public void testFactoryAndSupportedClass() {
        ModelHandlerBase instance = IfModelHandler.makeInstance(context, mic);
        assertThat(instance, instanceOf(IfModelHandler.class));
        assertEquals(IfModel.class, ((IfModelHandler) instance).getSupportedModelClass());
    }

    // -------------------------------------------------------------------------
    // 2. Early exit when Janino is not available
    // -------------------------------------------------------------------------

    @Test
    public void testHandleWhenJaninoMissing() {
        // Arrange – force EnvUtil.isJaninoAvailable() → false
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(false);

            IfModel ifModel = new IfModel();
            ifModel.setCondition("any"); // condition is irrelevant – we should return before it is used
            ifModel.setLineNumber(42);

            // Act
            handler.handle(mic, ifModel);

            // Assert – the model stack must stay empty (push happens *after* the Janino check)
            assertTrue("model stack must be empty when Janino is missing", mic.isModelStackEmpty());

            // Verify that two error messages have been sent to the StatusManager
            verify(context.getStatusManager(), times(2)).add(any(Status.class));
        }
    }

    // -------------------------------------------------------------------------
    // 3. Normal handling with an empty condition string
    // -------------------------------------------------------------------------

    @Test
    public void testHandleWithEmptyCondition() throws Exception {
        // Arrange – Janino is present, condition is empty
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);

            IfModel ifModel = new IfModel();
            ifModel.setCondition("");          // empty → no evaluation
            ifModel.setLineNumber(10);

            // Act
            handler.handle(mic, ifModel);

            // Assert – model must be on the stack and branch state unchanged (still null)
            assertFalse("model stack should contain the IfModel", mic.isModelStackEmpty());
            assertSame("top of the stack must be the same IfModel instance", ifModel, mic.peekModel());
            assertNull("branch state must stay null when condition is empty", ifModel.getBranchState());
        }
    }

    // -------------------------------------------------------------------------
    // 4. Variable substitution throws ScanException
    // -------------------------------------------------------------------------

    @Test
    public void testHandleSubstitutionErrorSetsInErrorState() {
        // Arrange – Janino present, non‑empty condition, but substitution fails
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class);
             MockedStatic<OptionHelper> optMock = Mockito.mockStatic(OptionHelper.class)) {

            envMock.when(EnvUtil::isJaninoAvailable).thenReturn(true);
            optMock.when(() -> OptionHelper.substVars(eq("badVar"), any(), any()))
                   .thenThrow(new ScanException("cannot substitute"));

            IfModel ifModel = new IfModel();
            ifModel.setCondition("badVar");
            ifModel.setLineNumber(77);

            // Act
            handler.handle(mic, ifModel);

            // Assert – branch state must be IN_ERROR and an error status recorded
            assertEquals("branch state must be IN_ERROR after substitution failure",
                         BranchState.IN_ERROR, ifModel.getBranchState());

            verify(context.getStatusManager(), atLeastOnce()).add(any(Status.class));
        }
    }

    // -------------------------------------------------------------------------
    // 5. postHandle – normal pop
    // -------------------------------------------------------------------------

    @Test
    public void testPostHandlePopsCorrectModel() throws Exception {
        // Arrange – push an IfModel onto the stack (as handle would have done)
        IfModel ifModel = new IfModel();
        mic.pushModel(ifModel);

        // Act
        handler.postHandle(mic, ifModel);

        // Assert – stack is empty after successful pop
        assertTrue("model stack must be empty after postHandle", mic.isModelStackEmpty());
    }

    // -------------------------------------------------------------------------
    // 6. postHandle – unexpected object on top of stack
    // -------------------------------------------------------------------------

    @Test
    public void testPostHandleUnexpectedTopObjectLogsWarning() throws Exception {
        // Arrange – push a *different* model on the stack
        Model otherModel = new Model() {}; // anonymous concrete subclass
        mic.pushModel(otherModel);

        // Act
        handler.postHandle(mic, new IfModel()); // pass a fresh IfModel (handler.ifModel is still null)

        // Assert – a warning must have been added
        verify(context.getStatusManager(), atLeastOnce()).add(any(Status.class));
        // The stack should remain unchanged (the unexpected model is still on top)
        assertSame("top of the stack must still be the other model", otherModel, mic.peekModel());
    }

    // -------------------------------------------------------------------------
    // 7. postHandle – empty stack
    // -------------------------------------------------------------------------

    @Test
    public void testPostHandleEmptyStackLogsError() throws Exception {
        // Ensure the stack is empty
        assertTrue(mic.isModelStackEmpty());

        // Act
        handler.postHandle(mic, new IfModel());

        // Assert – an error status must be recorded
        verify(context.getStatusManager(), atLeastOnce()).add(any(Status.class));
    }
}
