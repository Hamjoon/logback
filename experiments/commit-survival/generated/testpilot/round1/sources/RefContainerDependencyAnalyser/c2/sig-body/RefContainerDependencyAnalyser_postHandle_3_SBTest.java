package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RefContainerDependencyAnalyser_postHandle_3_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ---------- case 1 : popped model equals the supplied model ----------
        ModelInterpretationContext micEqual = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);
        // mic.popModel() returns the same instance that we pass to postHandle
        Mockito.when(micEqual.popModel()).thenReturn(model);

        RefContainerDependencyAnalyser analyserEqual = Mockito.spy(new RefContainerDependencyAnalyser());

        // should not add any error
        analyserEqual.postHandle(micEqual, model);
        Mockito.verify(analyserEqual, Mockito.never()).addError(Mockito.anyString());

        // ---------- case 2 : popped model is different ----------
        ModelInterpretationContext micDiff = Mockito.mock(ModelInterpretationContext.class);
        Model otherModel = Mockito.mock(Model.class);
        // mic.popModel() returns a *different* model instance
        Mockito.when(micDiff.popModel()).thenReturn(otherModel);

        RefContainerDependencyAnalyser analyserDiff = Mockito.spy(new RefContainerDependencyAnalyser());

        // invoke the method – this time it must report an error
        analyserDiff.postHandle(micDiff, model);

        // capture the error message
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(analyserDiff, Mockito.times(1)).addError(captor.capture());

        String errorMsg = captor.getValue();
        // the message should contain both model representations
        assertThat(errorMsg, allOf(
                containsString("Popped model [" + otherModel + "]"),
                containsString("different than expected [" + model + "]")
        ));
    }
}
