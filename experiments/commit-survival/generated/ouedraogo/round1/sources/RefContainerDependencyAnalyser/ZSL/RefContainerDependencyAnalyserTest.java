package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class RefContainerDependencyAnalyserTest {

    private Context context;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        // ContextBase is a concrete implementation of Context provided by Logback.
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    /**
     * Helper to retrieve the latest error message from the context's StatusManager.
     */
    private String getLastErrorMessage() {
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        // Find the last error (if any)
        for (int i = statusList.size() - 1; i >= 0; i--) {
            Status s = statusList.get(i);
            if (s.getLevel() == Status.ERROR) {
                return s.getMessage();
            }
        }
        return null;
    }

    @Test
    public void testIsSupportedModelType_MatchingClass() {
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(context, Model.class);
        Model model = new Model();

        boolean supported = analyser.isSupportedModelType(model);
        assertTrue("Model should be supported when class matches", supported);

        // No error should have been recorded
        assertNull("No error should be logged for matching type", getLastErrorMessage());
    }

    @Test
    public void testIsSupportedModelType_NonMatchingClass() {
        // Use a class that Model is not assignable to (e.g., String.class)
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(context, String.class);
        Model model = new Model();

        boolean supported = analyser.isSupportedModelType(model);
        assertFalse("Model should NOT be supported when class does not match", supported);

        String errorMsg = getLastErrorMessage();
        assertNotNull("An error message should be logged for non‑matching type", errorMsg);
        assertTrue("Error message should contain the expected class name",
                errorMsg.contains(String.class.getName()));
    }

    @Test
    public void testHandle_PushesModelOntoStack() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(context, Model.class);
        Model model = new Model();

        assertTrue("Stack should be empty before handle", mic.isModelStackEmpty());

        analyser.handle(mic, model);

        assertFalse("Stack should not be empty after handle", mic.isModelStackEmpty());
        assertSame("Top of stack should be the model that was handled", model, mic.peekModel());
    }

    @Test
    public void testPostHandle_PopMatchesModel_NoError() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(context, Model.class);
        Model model = new Model();

        // Simulate normal processing: push then postHandle
        mic.pushModel(model);
        analyser.postHandle(mic, model);

        // After successful pop, stack must be empty and no error recorded
        assertTrue("Stack should be empty after successful postHandle", mic.isModelStackEmpty());
        assertNull("No error should be logged when popped model matches", getLastErrorMessage());
    }

    @Test
    public void testPostHandle_PopMismatchedModel_LogsError() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(context, Model.class);
        Model expectedModel = new Model();
        Model differentModel = new Model();

        // Push a model that is *different* from the one we will pass to postHandle
        mic.pushModel(differentModel);

        analyser.postHandle(mic, expectedModel);

        // The stack should now be empty (pop happened) but an error must be logged
        assertTrue("Stack should be empty after postHandle even when mismatched", mic.isModelStackEmpty());

        String errorMsg = getLastErrorMessage();
        assertNotNull("An error should be logged when popped model differs", errorMsg);
        assertTrue("Error message should contain the popped model's toString()", errorMsg.contains(differentModel.toString()));
        assertTrue("Error message should contain the expected model's toString()", errorMsg.contains(expectedModel.toString()));
    }

    @Test
    public void testIntegration_HandleAndPostHandle_CorrectStackBehavior() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(context, Model.class);
        Model modelA = new Model();
        Model modelB = new Model();

        // Handle first model
        analyser.handle(mic, modelA);
        assertEquals("Top of stack should be modelA after first handle", modelA, mic.peekModel());

        // Handle second model (nested)
        analyser.handle(mic, modelB);
        assertEquals("Top of stack should be modelB after second handle", modelB, mic.peekModel());

        // Post-handle modelB
        analyser.postHandle(mic, modelB);
        assertEquals("After popping modelB, top should be modelA", modelA, mic.peekModel());

        // Post-handle modelA
        analyser.postHandle(mic, modelA);
        assertTrue("Stack should be empty after both postHandle calls", mic.isModelStackEmpty());

        // No errors should have been recorded during the whole process
        assertNull("No error should be logged in successful integration scenario", getLastErrorMessage());
    }
}
