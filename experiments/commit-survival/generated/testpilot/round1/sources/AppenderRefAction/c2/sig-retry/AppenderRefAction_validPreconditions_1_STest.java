package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderRefAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class AppenderRefAction_validPreconditions_1_STest {

    /**
     * Subclass that makes the protected method visible for testing.
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // -------------------------------------------------
        // 1. Happy path – parent model present and "ref" attribute supplied
        // -------------------------------------------------
        SaxEventInterpretationContext icValid = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext icContextValid = Mockito.mock(InterpretationContext.class);
        Model parentModel = Mockito.mock(Model.class);
        Mockito.when(icValid.getInterpretationContext()).thenReturn(icContextValid);
        Mockito.when(icContextValid.peekObject()).thenReturn(parentModel);

        Attributes attrsValid = Mockito.mock(Attributes.class);
        Mockito.when(attrsValid.getValue("ref")).thenReturn("MY_APPENDER");

        boolean happyResult = action.callValidPreconditions(icValid, "appender-ref", attrsValid);
        assertTrue("When a parent model exists and the ref attribute is present, validPreconditions should return true", happyResult);

        // -------------------------------------------------
        // 2. Missing "ref" attribute – should fail
        // -------------------------------------------------
        SaxEventInterpretationContext icMissingRef = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext icContextMissingRef = Mockito.mock(InterpretationContext.class);
        Mockito.when(icMissingRef.getInterpretationContext()).thenReturn(icContextMissingRef);
        Mockito.when(icContextMissingRef.peekObject()).thenReturn(parentModel);

        Attributes attrsMissingRef = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissingRef.getValue("ref")).thenReturn(null);

        boolean missingRefResult = action.callValidPreconditions(icMissingRef, "appender-ref", attrsMissingRef);
        assertFalse("When the ref attribute is missing, validPreconditions should return false", missingRefResult);

        // -------------------------------------------------
        // 3. No parent object on the stack – should fail
        // -------------------------------------------------
        SaxEventInterpretationContext icNoParent = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext icContextNoParent = Mockito.mock(InterpretationContext.class);
        Mockito.when(icNoParent.getInterpretationContext()).thenReturn(icContextNoParent);
        Mockito.when(icContextNoParent.peekObject()).thenReturn(null);

        Attributes attrsAny = Mockito.mock(Attributes.class);
        Mockito.when(attrsAny.getValue("ref")).thenReturn("ANY_APPENDER");

        boolean noParentResult = action.callValidPreconditions(icNoParent, "appender-ref", attrsAny);
        assertFalse("When there is no parent object, validPreconditions should return false", noParentResult);
    }
}
