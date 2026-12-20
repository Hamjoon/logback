package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

// Additional imports required for the test
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelHandlerException;

/**
 * Tests for {@link RefContainerDependencyAnalyser#postHandle(ModelInterpretationContext, Model)}.
 */
public class RefContainerDependencyAnalyser_postHandle_3_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // --------------------------------------------------------------------
        // 1. SUCCESS CASE – the popped model is the same as the supplied model.
        // --------------------------------------------------------------------
        Model model = Mockito.mock(Model.class);
        ModelInterpretationContext micSuccess = Mockito.mock(ModelInterpretationContext.class);
        // mic.popModel() should return the same instance that we pass to postHandle
        Mockito.when(micSuccess.popModel()).thenReturn(model);

        // RefContainerDependencyAnalyser requires a Context and a Class<?> in its constructor.
        Context mockContext = Mockito.mock(Context.class);
        RefContainerDependencyAnalyser analyserSuccess = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, Model.class));
        analyserSuccess.postHandle(micSuccess, model);

        // No error should be added when the models match
        Mockito.verify(analyserSuccess, Mockito.never()).addError(Mockito.anyString());

        // --------------------------------------------------------------------
        // 2. FAILURE CASE – the popped model differs from the supplied model.
        // --------------------------------------------------------------------
        Model otherModel = Mockito.mock(Model.class);
        ModelInterpretationContext micFailure = Mockito.mock(ModelInterpretationContext.class);
        // mic.popModel() returns a *different* model instance
        Mockito.when(micFailure.popModel()).thenReturn(otherModel);

        RefContainerDependencyAnalyser analyserFailure = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, Model.class));
        analyserFailure.postHandle(micFailure, model);

        // Capture the error message that was added
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(analyserFailure).addError(errorCaptor.capture());
        String errorMessage = errorCaptor.getValue();

        // Verify that the error message contains the expected information
        assertThat(errorMessage, Matchers.containsString("Popped model"));
        assertThat(errorMessage, Matchers.containsString(String.valueOf(otherModel)));
        assertThat(errorMessage, Matchers.containsString(String.valueOf(model)));
    }
}
