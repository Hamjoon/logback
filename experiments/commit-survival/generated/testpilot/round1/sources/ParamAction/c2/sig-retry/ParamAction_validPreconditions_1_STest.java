package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ParamAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // 1. Happy path – all pre‑conditions satisfied
        // -----------------------------------------------------------------
        // mock Attributes with both name and value present
        Attributes okAttrs = mock(Attributes.class);
        when(okAttrs.getValue("name")).thenReturn("someName");
        when(okAttrs.getValue("value")).thenReturn("someValue");

        // mock an InterpretationContext that returns a non‑null Model as parent
        InterpretationContext okCtx = mock(InterpretationContext.class);
        Model parentModel = mock(Model.class);
        when(okCtx.peekObject()).thenReturn(parentModel);

        ParamAction action = new ParamAction();

        boolean okResult = action.validPreconditions(okCtx, "param", okAttrs);
        assertTrue("validPreconditions should return true when all conditions are met", okResult);

        // -----------------------------------------------------------------
        // 2. Missing parent model – peekObject() returns null
        // -----------------------------------------------------------------
        InterpretationContext noParentCtx = mock(InterpretationContext.class);
        when(noParentCtx.peekObject()).thenReturn(null);

        boolean noParentResult = action.validPreconditions(noParentCtx, "param", okAttrs);
        assertFalse("validPreconditions should return false when there is no parent model", noParentResult);

        // -----------------------------------------------------------------
        // 3. Missing name attribute
        // -----------------------------------------------------------------
        Attributes missingNameAttrs = mock(Attributes.class);
        when(missingNameAttrs.getValue("name")).thenReturn(null);
        when(missingNameAttrs.getValue("value")).thenReturn("someValue");

        // reuse a context with a valid parent model
        boolean missingNameResult = action.validPreconditions(okCtx, "param", missingNameAttrs);
        assertFalse("validPreconditions should return false when the name attribute is missing", missingNameResult);

        // -----------------------------------------------------------------
        // 4. Missing value attribute
        // -----------------------------------------------------------------
        Attributes missingValueAttrs = mock(Attributes.class);
        when(missingValueAttrs.getValue("name")).thenReturn("someName");
        when(missingValueAttrs.getValue("value")).thenReturn(null);

        boolean missingValueResult = action.validPreconditions(okCtx, "param", missingValueAttrs);
        assertFalse("validPreconditions should return false when the value attribute is missing", missingValueResult);
    }
}
