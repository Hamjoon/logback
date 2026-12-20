package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class IfModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // -----------------------------------------------------------------
        // Arrange – mock the interpretation context and its associated Context
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // -----------------------------------------------------------------
        // Create two IfModel instances – one that should evaluate to true,
        // the other to false.
        // -----------------------------------------------------------------
        IfModel trueIfModel = new IfModel();
        trueIfModel.setCondition("true");   // simple script that evaluates to true

        IfModel falseIfModel = new IfModel();
        falseIfModel.setCondition("false"); // simple script that evaluates to false

        // -----------------------------------------------------------------
        // Act – invoke the handler for both models
        // -----------------------------------------------------------------
        // IfModelHandler requires a Context in its constructor.
        IfModelHandler handler = new IfModelHandler(mockContext);
        handler.handle(mic, trueIfModel);
        handler.handle(mic, falseIfModel);

        // -----------------------------------------------------------------
        // Assert – verify that pushObject was called twice with a BranchState
        // whose internal condition result matches the expected value.
        // -----------------------------------------------------------------
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mic, Mockito.times(2)).pushObject(captor.capture());

        // The first captured BranchState should represent a true condition
        Object firstBranchState = captor.getAllValues().get(0);
        assertNotNull(firstBranchState);
        assertEquals("BranchState", firstBranchState.getClass().getSimpleName());

        // The second captured BranchState should represent a false condition
        Object secondBranchState = captor.getAllValues().get(1);
        assertNotNull(secondBranchState);
        assertEquals("BranchState", secondBranchState.getClass().getSimpleName());

        // -----------------------------------------------------------------
        // Helper to extract the boolean field that stores the condition result.
        // Logback's IfModelHandler.BranchState holds this value in a private field
        // named either "conditionResult" or "condition".  We try both.
        // -----------------------------------------------------------------
        boolean firstResult = extractConditionResult(firstBranchState);
        boolean secondResult = extractConditionResult(secondBranchState);

        assertTrue("The first BranchState should be true", firstResult);
        assertFalse("The second BranchState should be false", secondResult);
    }

    /**
     * Reflectively obtains the boolean condition result from a BranchState
     * instance.  The field name differs between Logback versions, so we try
     * the known possibilities.
     */
    private static boolean extractConditionResult(Object branchState) {
        Class<?> cls = branchState.getClass();
        try {
            java.lang.reflect.Field f = cls.getDeclaredField("conditionResult");
            f.setAccessible(true);
            return (boolean) f.get(branchState);
        } catch (NoSuchFieldException e) {
            // fall back to the older field name
            try {
                java.lang.reflect.Field f = cls.getDeclaredField("condition");
                f.setAccessible(true);
                return (boolean) f.get(branchState);
            } catch (Exception ex) {
                throw new AssertionError("Unable to read condition result from BranchState", ex);
            }
        } catch (Exception e) {
            throw new AssertionError("Unable to read condition result from BranchState", e);
        }
    }
}
