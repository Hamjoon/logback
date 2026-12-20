package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code validPreconditions} method of {@link SiftAction}.
 * The test creates a concrete subclass that exposes the method, then supplies
 * different {@link SaxEventInterpretationContext} setups to verify the boolean
 * result.
 */
public class SiftAction_validPreconditions_1_STest {

    /**
     * Concrete subclass exposing the protected method for testing.
     */
    private static class TestableSiftAction extends SiftAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Scenario 1: correct element name ("sift") and a proper parent model
        // (an AppenderModel). The method should return true.
        // --------------------------------------------------------------------
        TestableSiftAction action = new TestableSiftAction();

        // Mock the interpretation context to return an AppenderModel as the
        // current object on the stack.
        SaxEventInterpretationContext ctxOk = Mockito.mock(SaxEventInterpretationContext.class);
        AppenderModel appenderModel = Mockito.mock(AppenderModel.class);
        Mockito.when(ctxOk.peekObject()).thenReturn(appenderModel);

        // Mock Attributes – the method does not inspect them, so a simple mock
        // is sufficient.
        Attributes attrs = Mockito.mock(Attributes.class);

        boolean resultOk = action.callValidPreconditions(ctxOk, "sift", attrs);
        assertThat("validPreconditions should succeed with a proper parent and correct name",
                resultOk, is(true));

        // --------------------------------------------------------------------
        // Scenario 2: incorrect element name. The method should reject the
        // configuration and return false.
        // --------------------------------------------------------------------
        boolean resultBadName = action.callValidPreconditions(ctxOk, "wrongTag", attrs);
        assertThat("validPreconditions must fail when the element name is not \"sift\"",
                resultBadName, is(false));

        // --------------------------------------------------------------------
        // Scenario 3: correct element name but an invalid parent (not an
        // AppenderModel). The method should return false.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxBadParent = Mockito.mock(SaxEventInterpretationContext.class);
        Model genericModel = Mockito.mock(Model.class); // not an AppenderModel
        Mockito.when(ctxBadParent.peekObject()).thenReturn(genericModel);

        boolean resultBadParent = action.callValidPreconditions(ctxBadParent, "sift", attrs);
        assertThat("validPreconditions must fail when the parent object is not an AppenderModel",
                resultBadParent, is(false));

        // --------------------------------------------------------------------
        // Scenario 4: empty stack (peekObject returns null). The method should
        // also return false.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxEmpty = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxEmpty.peekObject()).thenReturn(null);

        boolean resultEmpty = action.callValidPreconditions(ctxEmpty, "sift", attrs);
        assertThat("validPreconditions must fail when there is no parent object on the stack",
                resultEmpty, is(false));
    }
}
