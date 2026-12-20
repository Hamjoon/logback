package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@link IfAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)} method.
 * The method delegates to {@link PreconditionValidator} and returns {@code true} only when the
 * required {@code condition} attribute is present and non‑empty.
 */
public class IfAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange – common objects
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        IfAction ifAction = new IfAction();

        // -------------------------------------------------
        // 1️⃣  Positive case – attribute "condition" present and non‑empty
        // -------------------------------------------------
        Attributes attrsPresent = Mockito.mock(Attributes.class);
        Mockito.when(attrsPresent.getValue("condition")).thenReturn("true");
        // The PreconditionValidator only cares about the value, other methods are irrelevant
        boolean resultPresent = ifAction.validPreconditions(ctx, "if", attrsPresent);
        assertThat("validPreconditions should return true when the condition attribute is present",
                resultPresent, is(true));

        // -------------------------------------------------
        // 2️⃣  Negative case – attribute "condition" missing (null)
        // -------------------------------------------------
        Attributes attrsMissing = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissing.getValue("condition")).thenReturn(null);
        boolean resultMissing = ifAction.validPreconditions(ctx, "if", attrsMissing);
        assertThat("validPreconditions should return false when the condition attribute is missing",
                resultMissing, is(false));

        // -------------------------------------------------
        // 3️⃣  Negative case – attribute "condition" empty string
        // -------------------------------------------------
        Attributes attrsEmpty = Mockito.mock(Attributes.class);
        Mockito.when(attrsEmpty.getValue("condition")).thenReturn("");
        boolean resultEmpty = ifAction.validPreconditions(ctx, "if", attrsEmpty);
        assertThat("validPreconditions should return false when the condition attribute is empty",
                resultEmpty, is(false));
    }
}
