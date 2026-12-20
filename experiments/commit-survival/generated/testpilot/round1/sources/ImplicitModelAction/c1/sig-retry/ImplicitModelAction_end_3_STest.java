package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.assertTrue;

public class ImplicitModelAction_end_3_STest {

    @Test
    public void testEnd() throws ActionException {
        // ----- Arrange -------------------------------------------------------
        // Use a real InterpretationContext – the required methods are not part
        // of the public API of SaxEventInterpretationContext, so they cannot be
        // mocked directly.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext();

        // The implicit model that the action is supposed to pop from the stack.
        ImplicitModel implicitModel = new ImplicitModel();

        // A mock Model so we can verify that setImplicitModel(..) is called.
        Model model = Mockito.mock(Model.class);

        // Populate the context exactly as the action expects.
        ic.pushObject(implicitModel);   // top‑most object on the stack
        ic.setModel(model);             // current model held by the context

        // ----- Act -----------------------------------------------------------
        ImplicitModelAction action = new ImplicitModelAction();
        action.end(ic, "implicitModel");

        // ----- Assert --------------------------------------------------------
        // Verify that the model was informed about the implicit model.
        Mockito.verify(model, Mockito.times(1)).setImplicitModel(implicitModel);

        // Verify that the implicit model was removed from the object stack.
        List<Object> stack = ic.getObjectStack();
        assertTrue("The object stack should be empty after end()", stack.isEmpty());
    }
}
