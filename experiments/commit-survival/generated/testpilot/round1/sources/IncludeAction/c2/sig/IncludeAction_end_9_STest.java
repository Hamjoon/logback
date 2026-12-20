package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit test for {@link IncludeAction#end(SaxEventInterpretationContext, String)}.
 *
 * The test verifies that the {@code end} method correctly pops the {@link IncludeModel}
 * from the {@link SaxEventInterpretationContext} even when the required {@code resource}
 * attribute is missing (empty). This is the most straightforward execution path that
 * does not require any static‑method mocking or file‑system access.
 */
public class IncludeAction_end_9_STest {

    @Test
    public void testEnd() throws ActionException {
        // Arrange ------------------------------------------------------------
        IncludeAction action = new IncludeAction();

        // Mock the interpretation context
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);

        // Prepare an IncludeModel with an empty resource (triggers early‑return path)
        IncludeModel includeModel = new IncludeModel();
        includeModel.setResource("");               // empty → treated as missing

        // The action expects the model to be on top of the context stack
        Mockito.when(context.peekObject()).thenReturn(includeModel);

        // Act ----------------------------------------------------------------
        action.end(context, "include");

        // Assert -------------------------------------------------------------
        // Verify that the model was removed from the stack
        Mockito.verify(context).popObject();

        // No further interactions are required for this simple path
    }
}
