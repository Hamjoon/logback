package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.model.Model;


import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class IfModelHandlerTest {

    private ContextBase context;
    private IfModelHandler handler;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        // ContextBase is the standard concrete implementation of Context.
        context = new ContextBase();
        handler = new IfModelHandler(context);
        mic = new ModelInterpretationContext(context);
    }

    /**
     * Helper to retrieve the latest status messages of a given type.
     */
    private List<Status> getStatusList() {
        StatusManager sm = context.getStatusManager();
        // ContextBase returns a mutable copy; the concrete method is getCopyOfStatusList().
        return sm.getCopyOfStatusList();
    }

    @Test
    public void testHandleWithNullConditionDoesNotChangeBranchState() throws Exception {
        IfModel ifModel = new IfModel();
        ifModel.setLineNumber(42);
        ifModel.setCondition(null); // null condition

        handler.handle(mic, ifModel);

        // The model should be on the stack because handle pushes it before returning.
        assertSame(ifModel, mic.peekModel());

        // Branch state must stay unchanged (default is null until explicitly set).
        assertNull(ifModel.getBranchState());

        // No error or warning should have been recorded.
        List<Status> statuses = getStatusList();
        assertTrue(statuses.isEmpty());
    }

    @Test
    public void testHandleTrueConditionSetsIfBranch() throws Exception {
        IfModel ifModel = new IfModel();
        ifModel.setLineNumber(10);
        // Simple script that evaluates to true – Janino can compile this.
        ifModel.setCondition("true");

        handler.handle(mic, ifModel);

        // Condition should have been evaluated to true.
        assertEquals(BranchState.IF_BRANCH, ifModel.getBranchState());

        // Verify that an INFO status containing the evaluation result was added.
        List<Status> statuses = getStatusList();
        assertFalse(statuses.isEmpty());
        boolean foundInfo = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.INFO && s.getMessage().contains("evaluated to true"));
        assertTrue("Expected an INFO status about successful evaluation", foundInfo);
    }

    @Test
    public void testHandleFalseConditionSetsElseBranch() throws Exception {
        IfModel ifModel = new IfModel();
        ifModel.setLineNumber(11);
        // Simple script that evaluates to false.
        ifModel.setCondition("false");

        handler.handle(mic, ifModel);

        // Condition should have been evaluated to false.
        assertEquals(BranchState.ELSE_BRANCH, ifModel.getBranchState());

        // Verify INFO status about evaluation.
        List<Status> statuses = getStatusList();
        assertFalse(statuses.isEmpty());
        boolean foundInfo = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.INFO && s.getMessage().contains("evaluated to false"));
        assertTrue("Expected an INFO status about successful evaluation", foundInfo);
    }

    @Test
    public void testHandleInvalidScriptPutsHandlerInErrorState() throws Exception {
        IfModel ifModel = new IfModel();
        ifModel.setLineNumber(12);
        // This script is syntactically invalid for Janino and will cause a compilation error.
        ifModel.setCondition("this_is_not_a_valid_expression");

        handler.handle(mic, ifModel);

        // The handler should mark the branch as IN_ERROR.
        assertEquals(BranchState.IN_ERROR, ifModel.getBranchState());

        // An error status must have been recorded.
        List<Status> statuses = getStatusList();
        assertFalse(statuses.isEmpty());
        boolean foundError = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Failed to parse condition"));
        assertTrue("Expected an ERROR status about parsing the condition", foundError);
    }

    @Test
    public void testPostHandlePopsModelWhenStackIsCorrect() throws Exception {
        IfModel ifModel = new IfModel();
        ifModel.setLineNumber(20);
        ifModel.setCondition("true");

        handler.handle(mic, ifModel);
        // Stack now contains the IfModel at the top.
        assertFalse(mic.isModelStackEmpty());

        handler.postHandle(mic, ifModel);

        // After postHandle the stack must be empty.
        assertTrue(mic.isModelStackEmpty());

        // No warning or error should have been added.
        List<Status> statuses = getStatusList();
        assertTrue(statuses.isEmpty());
    }

    @Test
    public void testPostHandleWarnsWhenTopOfStackIsNotIfModel() throws Exception {
        // Push a dummy model that is *not* the IfModel handled earlier.
        Model dummy = new Model();
        dummy.setLineNumber(30);
        mic.pushModel(dummy);

        IfModel ifModel = new IfModel();
        ifModel.setLineNumber(31);
        ifModel.setCondition("true");

        // Simulate a situation where the handler's internal ifModel is different from the
        // object on top of the stack.
        handler.handle(mic, ifModel); // pushes the correct IfModel on top
        // Now replace the top with the dummy model to provoke the warning.
        mic.popModel(); // remove the correct IfModel
        mic.pushModel(dummy); // push dummy again

        // Call postHandle – it should detect the mismatch and issue a warning.
        handler.postHandle(mic, ifModel);

        List<Status> statuses = getStatusList();
        assertFalse(statuses.isEmpty());
        boolean foundWarn = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("The object ["));
        assertTrue("Expected a WARN status about unexpected object on stack", foundWarn);
    }

    @Test
    public void testPostHandleReportsErrorWhenStackIsEmpty() throws Exception {
        // Ensure the stack is empty.
        assertTrue(mic.isModelStackEmpty());

        IfModel ifModel = new IfModel();
        ifModel.setLineNumber(40);
        ifModel.setCondition("true");

        // Directly invoke postHandle without a prior handle.
        handler.postHandle(mic, ifModel);

        List<Status> statuses = getStatusList();
        assertFalse(statuses.isEmpty());
        boolean foundError = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Unexpected unexpected empty model stack"));
        assertTrue("Expected an ERROR status about empty model stack", foundError);
    }
}
