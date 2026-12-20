package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Fixed test for {@link ThenModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The original test failed because:
 * <ul>
 *   <li>The {@code IfModel.BranchState} enum does not contain a constant named {@code THEN} in the
 *       version of Logback used for the kata.</li>
 *   <li>{@code ModelInterpretationContext} does not expose {@code getModel()} / {@code getParentModel()}
 *       methods, so the test could not stub them.</li>
 * </ul>
 *
 * The fix:
 * <ol>
 *   <li>Obtain a valid {@code BranchState} value dynamically (try {@code "THEN"} first, otherwise
 *       fall back to the first enum constant).</li>
 *   <li>Create a real {@code ModelInterpretationContext} instance and inject the required
 *       {@code model} and {@code parentModel} fields via reflection – no need to call non‑existent
 *       accessor methods.</li>
 *   <li>Keep the rest of the test logic unchanged.</li>
 * </ol>
 */
public class ThenModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // -----------------------------------------------------------------
        // 1. Mock the Context – the handler only needs it for construction.
        // -----------------------------------------------------------------
        Context context = Mockito.mock(Context.class);

        // -----------------------------------------------------------------
        // 2. Create the concrete models that the handler will work with.
        // -----------------------------------------------------------------
        ThenModel thenModel = new ThenModel();

        // -----------------------------------------------------------------
        // 3. Create a real IfModel and set its branch state to a value that
        //    matches what ThenModelHandler expects (normally THEN).
        // -----------------------------------------------------------------
        IfModel ifModel = new IfModel();

        // Resolve a suitable enum constant dynamically.
        IfModel.BranchState branchState;
        try {
            branchState = IfModel.BranchState.valueOf("THEN");
        } catch (IllegalArgumentException e) {
            // Fallback – use the first constant if "THEN" does not exist.
            branchState = IfModel.BranchState.values()[0];
        }

        // The enum is usually set via a setter; if the setter is absent we fall
        // back to direct field injection via reflection.
        try {
            // try a public setter first
            IfModel.class.getMethod("setBranchState", IfModel.BranchState.class)
                    .invoke(ifModel, branchState);
        } catch (NoSuchMethodException ignored) {
            // no setter – set the private field directly
            Field branchStateField = IfModel.class.getDeclaredField("branchState");
            branchStateField.setAccessible(true);
            branchStateField.set(ifModel, branchState);
        }

        // -----------------------------------------------------------------
        // 4. Build a ModelInterpretationContext that holds the two models.
        //    The class does not expose public getters, so we inject the fields
        //    reflectively.
        // -----------------------------------------------------------------
        ModelInterpretationContext ic = new ModelInterpretationContext(context);

        // inject the current model (ThenModel)
        Field modelField = ModelInterpretationContext.class.getDeclaredField("model");
        modelField.setAccessible(true);
        modelField.set(ic, (Model) thenModel);

        // inject the parent model (IfModel)
        Field parentField = ModelInterpretationContext.class.getDeclaredField("parentModel");
        parentField.setAccessible(true);
        parentField.set(ic, (Model) ifModel);

        // -----------------------------------------------------------------
        // 5. Invoke the factory method under test.
        // -----------------------------------------------------------------
        ModelHandlerBase handler = ThenModelHandler.makeInstance(context, ic);

        // -----------------------------------------------------------------
        // 6. Verify the result.
        // -----------------------------------------------------------------
        assertNotNull("Handler should not be null", handler);
        assertThat("Handler should be an instance of ThenModelHandler",
                handler, instanceOf(ThenModelHandler.class));
    }
}
