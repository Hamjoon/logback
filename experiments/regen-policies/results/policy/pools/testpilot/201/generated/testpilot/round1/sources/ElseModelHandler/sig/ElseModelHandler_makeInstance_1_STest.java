// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model.processor.conditional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link ElseModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class ElseModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // --------------------------------------------------------------------
        // 1) Happy path – an {@code IfModel} is on top of the model stack.
        // --------------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext ic = Mockito.mock(ModelInterpretationContext.class);

        // Create a real IfModel instance.  The branch state does not matter for the
        // happy‑path test; we simply ensure it is a valid IfModel.
        IfModel ifModel = new IfModel();

        // Some Logback versions keep the branch state in a private field named
        // "branchState".  If that field exists we set it to NOT_TAKEN so that the
        // ElseModelHandler will consider the <else> block eligible.
        try {
            java.lang.reflect.Field f = IfModel.class.getDeclaredField("branchState");
            f.setAccessible(true);
            f.set(ifModel, IfModel.BranchState.NOT_TAKEN);
        } catch (NoSuchFieldException ignored) {
            // The field is not present in this Logback version – the default state is fine.
        }

        // Mock the interpretation context to return the IfModel when peekModel() is called.
        Mockito.when(ic.peekModel()).thenReturn(ifModel);

        // Invoke the method under test.
        ModelHandlerBase handler = ElseModelHandler.makeInstance(context, ic);

        // Verify that a non‑null handler of the correct concrete type is returned.
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ElseModelHandler",
                handler instanceof ElseModelHandler);

        // --------------------------------------------------------------------
        // 2) Error path – the model stack does NOT contain an IfModel.
        // --------------------------------------------------------------------
        Model someOtherModel = Mockito.mock(Model.class);
        Mockito.when(ic.peekModel()).thenReturn(someOtherModel);

        try {
            ElseModelHandler.makeInstance(context, ic);
            fail("Expected ModelHandlerException because <else> is not preceded by <if>");
        } catch (ModelHandlerException e) {
            // The exception message should contain a hint about the missing <if>.
            assertThat(e.getMessage(), Matchers.containsString("<else> not preceded by <if>"));
        }
    }
}
