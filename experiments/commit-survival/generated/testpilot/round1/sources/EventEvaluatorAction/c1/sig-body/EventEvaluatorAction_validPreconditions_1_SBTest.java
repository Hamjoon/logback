package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the protected {@code validPreconditions} method of {@link EventEvaluatorAction}.
 * The method delegates to {@code PreconditionValidator.validateNameAttribute()} and
 * returns the validator's {@code isValid()} result.  The validator considers the
 * {@code name} attribute mandatory, so the test verifies both the success and
 * failure paths by supplying a mock {@link Attributes} instance with and without
 * the required attribute.
 */
public class EventEvaluatorAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);

        // --------- case 1: name attribute present (valid) ----------
        Attributes attrsWithName = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithName.getValue("name")).thenReturn("myEvaluator");
        // The validator may also call getLength / getQName etc.; provide safe defaults.
        Mockito.when(attrsWithName.getLength()).thenReturn(1);
        Mockito.when(attrsWithName.getQName(0)).thenReturn("name");
        Mockito.when(attrsWithName.getValue(0)).thenReturn("myEvaluator");

        boolean resultWithName = action.validPreconditions(context, "eventEvaluator", attrsWithName);
        assertThat("validPreconditions should return true when the required 'name' attribute is present",
                resultWithName, is(true));

        // --------- case 2: name attribute missing (invalid) ----------
        Attributes attrsWithoutName = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutName.getValue("name")).thenReturn(null);
        Mockito.when(attrsWithoutName.getLength()).thenReturn(0);

        boolean resultWithoutName = action.validPreconditions(context, "eventEvaluator", attrsWithoutName);
        assertThat("validPreconditions should return false when the required 'name' attribute is absent",
                resultWithoutName, is(false));
    }
}
