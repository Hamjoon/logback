package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ParamAction_validPreconditions_1_STest {

    /**
     * Subclass that exposes the protected {@code validPreconditions} method for testing.
     */
    private static class TestableParamAction extends ParamAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestableParamAction action = new TestableParamAction();

        // Mock the interpretation context and the SAX attributes
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // -----------------------------------------------------------------
        // 1. Happy path – parent Model present and name attribute supplied
        // -----------------------------------------------------------------
        Model parentModel = Mockito.mock(Model.class);
        Mockito.when(ctx.peekObject()).thenReturn(parentModel);
        Mockito.when(attrs.getValue(CoreConstants.NAME_ATTR)).thenReturn("myParam");

        boolean happyResult = action.callValidPreconditions(ctx, "param", attrs);
        assertTrue("When a parent Model exists and a name attribute is present, validPreconditions should return true",
                happyResult);

        // --------------------------------------------------------------
        // 2. No parent object – the method should reject the precondition
        // --------------------------------------------------------------
        Mockito.when(ctx.peekObject()).thenReturn(null);
        // name attribute can stay the same; it is irrelevant when parent is missing
        boolean noParentResult = action.callValidPreconditions(ctx, "param", attrs);
        assertFalse("When there is no parent object, validPreconditions should return false",
                noParentResult);

        // --------------------------------------------------------------
        // 3. Missing name attribute – should also reject the precondition
        // --------------------------------------------------------------
        Mockito.when(ctx.peekObject()).thenReturn(parentModel);
        Mockito.when(attrs.getValue(CoreConstants.NAME_ATTR)).thenReturn(null);
        boolean missingNameResult = action.callValidPreconditions(ctx, "param", attrs);
        assertFalse("When the name attribute is missing, validPreconditions should return false",
                missingNameResult);
    }
}
