package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link RefContainerDependencyAnalyser#postHandle(ModelInterpretationContext, Model)}.
 */
public class RefContainerDependencyAnalyser_postHandle_3_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Scenario 1: popped model equals the supplied model (no error expected) -----
        ModelInterpretationContext micSame = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);
        Mockito.when(micSame.popModel()).thenReturn(model);

        // RefContainerDependencyAnalyser requires a Context and a target Class in its constructor.
        Context ctx = Mockito.mock(Context.class);
        RefContainerDependencyAnalyser analyserSame = Mockito.spy(new RefContainerDependencyAnalyser(ctx, Model.class));
        analyserSame.postHandle(micSame, model);

        // verify that addError was never called
        Mockito.verify(analyserSame, Mockito.never()).addError(Mockito.anyString());

        // ----- Scenario 2: popped model differs from the supplied model (error expected) -----
        ModelInterpretationContext micDiff = Mockito.mock(ModelInterpretationContext.class);
        Model otherModel = Mockito.mock(Model.class);
        Mockito.when(micDiff.popModel()).thenReturn(otherModel);

        RefContainerDependencyAnalyser analyserDiff = Mockito.spy(new RefContainerDependencyAnalyser(ctx, Model.class));
        analyserDiff.postHandle(micDiff, model);

        // verify that addError was called exactly once with a message containing both model representations
        Mockito.verify(analyserDiff, Mockito.times(1))
                .addError(Mockito.matches("Popped model \\[.*\\] different than expected \\[.*\\]"));
    }
}
