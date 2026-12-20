package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the protected {@code validPreconditions} method of {@link IfAction}.
 * The method delegates to {@link PreconditionValidator} which validates the
 * presence of the {@code condition} attribute.  This test verifies that the
 * method returns {@code true} when the attribute is supplied and {@code false}
 * when it is missing.
 */
public class IfAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        IfAction ifAction = new IfAction();

        // A mock interpretation context – its behaviour is not exercised by
        // validPreconditions, so a simple mock is sufficient.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // -----------------------------------------------------------------
        // Case 1: the required "condition" attribute is present.
        // -----------------------------------------------------------------
        Attributes attrsWithCondition = Mockito.mock(Attributes.class);
        // The attribute name used by IfAction is "condition".  The validator
        // checks that getValue returns a non‑null, non‑empty string.
        Mockito.when(attrsWithCondition.getValue("condition")).thenReturn("true");

        boolean resultWithCondition = ifAction.validPreconditions(mockContext, "if", attrsWithCondition);
        assertThat("validPreconditions should return true when the condition attribute is present",
                resultWithCondition, is(true));

        // -----------------------------------------------------------------
        // Case 2: the "condition" attribute is missing (null value).
        // -----------------------------------------------------------------
        Attributes attrsWithoutCondition = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutCondition.getValue("condition")).thenReturn(null);

        boolean resultWithoutCondition = ifAction.validPreconditions(mockContext, "if", attrsWithoutCondition);
        assertThat("validPreconditions should return false when the condition attribute is missing",
                resultWithoutCondition, is(false));
    }
}
