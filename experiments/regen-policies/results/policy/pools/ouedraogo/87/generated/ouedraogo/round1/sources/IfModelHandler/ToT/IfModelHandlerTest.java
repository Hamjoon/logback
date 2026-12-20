package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.model.processor.ModelHandlerBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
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

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link IfModelHandler}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal handling when the {@code condition} attribute is missing or empty.</li>
 *   <li>Handling of an illegal condition script – the handler must set the branch state to {@link BranchState#IN_ERROR}.</li>
 *   <li>Correct stack manipulation in {@code postHandle} (pop, empty‑stack error and mismatched top warning).</li>
 * </ul>
 *
 * <p>All objects are created through public constructors – no mocking or subclassing of
 * library abstract classes/interfaces is performed, in accordance with the exercise
 * constraints.
 */
public class IfModelHandlerTest {

    private Context context;
    private ModelInterpretationContext mic;
    private IfModelHandler handler;

    @Before
    public void setUp() {
        // ContextBase is the standard concrete implementation of Context used by Logback.
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
        handler = new IfModelHandler(context);
    }

    /** Helper that returns the text of all {@code Status} objects of a given level. */
    private List<String> getStatusMessages(StatusManager sm, Class<? extends Status> statusClass) {
        return sm.getCopyOfStatusList()
                .stream()
                .filter(statusClass::isInstance)
                .map(Status::getMessage)
                .collect(Collectors.toList());
    }

    /** --------------------------------------------------------------------- */
    /** 1. handle() – empty or missing condition attribute                       */
    /** --------------------------------------------------------------------- */
    @Test
    public void handle_WithEmptyCondition_DoesNotChangeBranchState() throws ModelHandlerException {
        IfModel model = new IfModel();
        model.setCondition(null);               // no condition attribute
        model.setLineNumber(42);
        handler.handle(mic, model);

        // No branch state should have been set – the default is null.
        assertNull("BranchState should stay null when no condition is supplied",
                model.getBranchState());

        // The model must have been pushed onto the MIC stack.
        assertSame("IfModel must be on top of the MIC stack after handle()",
                model, mic.peekModel());
    }

    /** --------------------------------------------------------------------- */
    /** 2. handle() – invalid script leads to IN_ERROR branch state               */
    /** --------------------------------------------------------------------- */
    @Test
    public void handle_WithInvalidCondition_SetsBranchStateInError() throws ModelHandlerException {
        // The string below is not a valid Janino script; compilation will fail.
        String badScript = "this is not a valid script";

        IfModel model = new IfModel();
        model.setCondition(badScript);
        model.setLineNumber(13);
        handler.handle(mic, model);

        // The handler should have caught the compilation exception and set IN_ERROR.
        assertEquals("BranchState must be IN_ERROR after a bad script",
                BranchState.IN_ERROR, model.getBranchState());

        // Verify that an error status was recorded.
        List<String> errors = getStatusMessages(context.getStatusManager(), Status.ERROR.getClass());
        assertTrue("An error message about the failed condition must have been logged",
                errors.stream().anyMatch(msg -> msg.contains("Failed to parse condition")));
    }

    /** --------------------------------------------------------------------- */
    /** 3. postHandle() – normal case (model correctly popped)                  */
    /** --------------------------------------------------------------------- */
    @Test
    public void postHandle_WithCorrectModel_PopsFromStack() throws ModelHandlerException {
        IfModel model = new IfModel();
        model.setCondition(null);
        model.setLineNumber(1);
        handler.handle(mic, model); // pushes the model

        // Pre‑condition: stack is not empty and top is the IfModel
        assertFalse("Stack must not be empty before postHandle", mic.isModelStackEmpty());
        assertSame("Top of stack must be the IfModel before postHandle",
                model, mic.peekModel());

        // Invoke postHandle – it should pop the model.
        handler.postHandle(mic, model);

        assertTrue("Stack must be empty after successful postHandle", mic.isModelStackEmpty());

        // No error or warning should have been emitted.
        List<String> errors = getStatusMessages(context.getStatusManager(), Status.ERROR.getClass());
        List<String> warns  = getStatusMessages(context.getStatusManager(), Status.WARN.getClass());
        assertTrue("No error messages expected", errors.isEmpty());
        assertTrue("No warning messages expected", warns.isEmpty());
    }

    /** --------------------------------------------------------------------- */
    /** 4. postHandle() – empty model stack (error case)                         */
    /** --------------------------------------------------------------------- */
    @Test
    public void postHandle_WithEmptyStack_LogsError() throws ModelHandlerException {
        // Ensure the stack is empty.
        while (!mic.isModelStackEmpty()) {
            mic.popModel();
        }

        IfModel dummy = new IfModel(); // model argument is irrelevant here
        handler.postHandle(mic, dummy);

        List<String> errors = getStatusMessages(context.getStatusManager(), Status.ERROR.getClass());
        assertTrue("An error about unexpected empty model stack must be logged",
                errors.stream().anyMatch(msg -> msg.contains("Unexpected unexpected empty model stack")));
    }

    /** --------------------------------------------------------------------- */
    /** 5. postHandle() – top of stack is a different model (warning case)      */
    /** --------------------------------------------------------------------- */
    @Test
    public void postHandle_WithMismatchedTop_LogsWarn() throws ModelHandlerException {
        // Push a different model onto the MIC stack.
        IfModel otherModel = new IfModel();
        otherModel.setCondition(null);
        mic.pushModel(otherModel);

        // The handler's internal ifModel reference will be a new instance.
        IfModel handlerModel = new IfModel();
        handler.ifModel = handlerModel; // simulate the state after handle()

        // Call postHandle – it should detect the mismatch and emit a warning.
        handler.postHandle(mic, handlerModel);

        List<String> warns = getStatusMessages(context.getStatusManager(), Status.WARN.getClass());
        assertTrue("A warning about mismatched top of model stack must be logged",
                warns.stream().anyMatch(msg -> msg.contains("The object [") && msg.contains("is not the expected")));
    }

    /** --------------------------------------------------------------------- */
    /** 6. makeInstance() – factory method returns a new handler instance         */
    /** --------------------------------------------------------------------- */
    @Test
    public void makeInstance_ReturnsNewHandler() {
        ModelHandlerBase instance = IfModelHandler.makeInstance(context, mic);
        assertNotNull("Factory method must return a non‑null handler", instance);
        assertTrue("Returned instance must be of type IfModelHandler",
                instance instanceof IfModelHandler);
    }
}
