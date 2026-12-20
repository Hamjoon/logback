package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ParamAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // 1. Happy path – all pre‑conditions satisfied
        // -----------------------------------------------------------------
        // mock Attributes with both name and value present
        Attributes okAttrs = mock(Attributes.class);
        when(okAttrs.getValue(CoreConstants.NAME_ATTRIBUTE)).thenReturn("someName");
        when(okAttrs.getValue(CoreConstants.VALUE_ATTRIBUTE)).thenReturn("someValue");

        // mock a SaxEventInterpretationContext that returns a non‑null Model
        SaxEventInterpretationContext okCtx = mock(SaxEventInterpretationContext.class);
        Model parentModel = mock(Model.class);
        when(okCtx.peekObject()).thenReturn(parentModel);

        ParamAction action = new ParamAction();

        boolean okResult = action.validPreconditions(okCtx, "param", okAttrs);
        assertTrue("validPreconditions should return true when all conditions are met", okResult);

        // -----------------------------------------------------------------
        // 2. Missing parent model – peekObject() returns null
        // -----------------------------------------------------------------
        SaxEventInterpretationContext noParentCtx = mock(SaxEventInterpretationContext.class);
        when(noParentCtx.peekObject()).thenReturn(null);

        boolean noParentResult = action.validPreconditions(noParentCtx, "param", okAttrs);
        assertFalse("validPreconditions should return false when there is no parent model", noParentResult);

        // -----------------------------------------------------------------
        // 3. Missing name attribute
        // -----------------------------------------------------------------
        Attributes missingNameAttrs = mock(Attributes.class);
        when(missingNameAttrs.getValue(CoreConstants.NAME_ATTRIBUTE)).thenReturn(null);
        when(missingNameAttrs.getValue(CoreConstants.VALUE_ATTRIBUTE)).thenReturn("someValue");

        // reuse a context with a valid parent model
        boolean missingNameResult = action.validPreconditions(okCtx, "param", missingNameAttrs);
        assertFalse("validPreconditions should return false when the name attribute is missing", missingNameResult);

        // -----------------------------------------------------------------
        // 4. Missing value attribute
        // -----------------------------------------------------------------
        Attributes missingValueAttrs = mock(Attributes.class);
        when(missingValueAttrs.getValue(CoreConstants.NAME_ATTRIBUTE)).thenReturn("someName");
        when(missingValueAttrs.getValue(CoreConstants.VALUE_ATTRIBUTE)).thenReturn(null);

        boolean missingValueResult = action.validPreconditions(okCtx, "param", missingValueAttrs);
        assertFalse("validPreconditions should return false when the value attribute is missing", missingValueResult);
    }
}
