package ch.qos.logback.core.joran.conditional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

/**
 * Tests for {@link ElseAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class ElseAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // ---- Case 1: No attributes (should be valid) ----
        Attributes noAttrs = Mockito.mock(Attributes.class);
        Mockito.when(noAttrs.getLength()).thenReturn(0);

        // Act
        boolean resultNoAttrs = action.validPreconditions(ctx, "else", noAttrs);

        // Assert
        assertTrue("validPreconditions should return true when there are no attributes", resultNoAttrs);

        // ---- Case 2: One unexpected attribute (should be invalid) ----
        Attributes oneAttr = Mockito.mock(Attributes.class);
        Mockito.when(oneAttr.getLength()).thenReturn(1);
        Mockito.when(oneAttr.getQName(0)).thenReturn("unexpected");

        // Act
        boolean resultOneAttr = action.validPreconditions(ctx, "else", oneAttr);

        // Assert
        assertFalse("validPreconditions should return false when any attribute is present", resultOneAttr);
    }
}
