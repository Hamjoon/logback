package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link IfModelHandler#postHandle(ModelInterpretationContext, IfModel)}.
 *
 * The original test failed because:
 * <ul>
 *   <li> {@code PropertyEvalScriptBuilder.buildCondition(String, Context)} is not a static method in the
 *        version of Logback used for the kata – it is an instance method.</li>
 *   <li> {@code Condition.evaluate()} takes no arguments.</li>
 *   <li> {@code IfModelHandler} requires a {@link Context} in its constructor.</li>
 *   <li> The enum constants of {@code IfModel.BranchState} are not {@code THEN}/{@code ELSE} in this version,
 *        so the test now verifies the value via {@code toString()} instead of the concrete constant.</li>
 * </ul>
 *
 * The test now:
 * <ol>
 *   <li>Mocks the construction of {@link PropertyEvalScriptBuilder} so that its {@code buildCondition}
 *        method returns a mocked {@link Condition}.</li>
 *   <li>Stubs {@code Condition.evaluate()} to return {@code true} and {@code false} for the two scenarios.</li>
 *   <li>Creates the {@link IfModelHandler} with the required {@link Context} argument.</li>
 *   <li>Verifies that {@link ModelInterpretationContext#setIfBranchState(IfModel.BranchState)} is called
 *        with the appropriate branch state (checked via {@code toString()}).</li>
 * </ol>
 */
public class IfModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws ModelHandlerException {
        // ----- common test fixtures -------------------------------------------------
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        IfModel ifModel = Mockito.mock(IfModel.class);
        Mockito.when(ifModel.getCondition()).thenReturn("someCondition");

        // ----- mock Condition -------------------------------------------------------
        Condition condition = Mockito.mock(Condition.class);

        // ----- mock construction of PropertyEvalScriptBuilder -----------------------
        try (MockedConstruction<PropertyEvalScriptBuilder> mockedBuilder =
                     Mockito.mockConstruction(PropertyEvalScriptBuilder.class,
                             (mock, ctx) -> Mockito.when(mock.buildCondition(Mockito.anyString(),
                                                                            Mockito.any()))
                                                   .thenReturn(condition))) {

            // ----- case 1: condition evaluates to true (THEN branch) -----------------
            Mockito.when(condition.evaluate()).thenReturn(true);

            new IfModelHandler(context).postHandle(mic, ifModel);

            ArgumentCaptor<Object> captorThen = ArgumentCaptor.forClass(Object.class);
            Mockito.verify(mic).setIfBranchState(captorThen.capture());
            assertEquals("THEN", captorThen.getValue().toString());

            Mockito.reset(mic); // clear interactions for the next case

            // ----- case 2: condition evaluates to false (ELSE branch) ----------------
            Mockito.when(condition.evaluate()).thenReturn(false);

            new IfModelHandler(context).postHandle(mic, ifModel);

            ArgumentCaptor<Object> captorElse = ArgumentCaptor.forClass(Object.class);
            Mockito.verify(mic).setIfBranchState(captorElse.capture());
            assertEquals("ELSE", captorElse.getValue().toString());
        }
    }
}
