package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 *
 * The test verifies the two most important branches:
 * <ul>
 *   <li>When both the {@code class} and {@code name} attributes are present the method returns {@code true}.</li>
 *   <li>When the mandatory {@code class} attribute is missing the method returns {@code false}.</li>
 * </ul>
 *
 * The test lives in the same package as {@link AppenderAction} so it can invoke the
 * protected {@code validPreconditions} method directly.
 */
public class AppenderAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // Arrange – a real AppenderAction instance and a mock interpretation
        // context. The context does not need to provide any specific behavior
        // for the scenarios exercised here.
        // -----------------------------------------------------------------
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        // No stubbing required for ic – validPreconditions does not use it.

        // -----------------------------------------------------------------
        // Scenario 1 – both required attributes are present → valid.
        // -----------------------------------------------------------------
        Attributes validAttrs = Mockito.mock(Attributes.class);
        Mockito.when(validAttrs.getValue("class")).thenReturn("ch.qos.logback.core.ConsoleAppender");
        Mockito.when(validAttrs.getValue("name")).thenReturn("CONSOLE");

        boolean validResult = action.validPreconditions(ic, "appender", validAttrs);
        assertTrue(
                "validPreconditions should return true when both 'class' and 'name' attributes are supplied",
                validResult);

        // -----------------------------------------------------------------
        // Scenario 2 – missing the mandatory 'class' attribute → invalid.
        // -----------------------------------------------------------------
        Attributes missingClassAttrs = Mockito.mock(Attributes.class);
        Mockito.when(missingClassAttrs.getValue("class")).thenReturn(null); // class attribute absent
        Mockito.when(missingClassAttrs.getValue("name")).thenReturn("CONSOLE");

        boolean invalidResult = action.validPreconditions(ic, "appender", missingClassAttrs);
        assertFalse(
                "validPreconditions should return false when the 'class' attribute is missing",
                invalidResult);
    }
}
