package ch.qos.logback.core.joran.conditional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.conditional.ThenAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.assertTrue;

/**
 * Tests the protected {@code validPreconditions} method of {@link ThenAction}.
 * The method is exercised via a small public wrapper defined in a test‑only subclass.
 */
public class ThenAction_validPreconditions_1_STest {

    /**
     * Test‑only subclass that exposes the protected {@code validPreconditions} method.
     */
    private static class TestableThenAction extends ThenAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // ------------------------------------------------------------
        // Arrange – create a minimal interpretation context with a
        //           ThenModel on the model stack (no preconditions set).
        // ------------------------------------------------------------
        ContextBase contextBase = new ContextBase();

        // SaxEventInterpretationContext now requires a SaxEventInterpreter as second argument.
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext interp = new SaxEventInterpretationContext(contextBase, interpreter);

        ThenModel thenModel = new ThenModel();          // empty model → no preconditions
        interp.pushModel(thenModel);

        // Mock Attributes – the method does not inspect them for this case.
        Attributes attrs = Mockito.mock(Attributes.class);

        // ------------------------------------------------------------
        // Act – invoke the protected method via the testable subclass.
        // ------------------------------------------------------------
        TestableThenAction action = new TestableThenAction();
        boolean result = action.callValidPreconditions(interp, "then", attrs);

        // ------------------------------------------------------------
        // Assert – with an empty model the pre‑condition validation should succeed.
        // ------------------------------------------------------------
        assertTrue("validPreconditions should return true when no preconditions are defined", result);
    }
}
