package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getSaxEventInterpretationContext_3_SBTest {

    @Test
    public void testGetSaxEventInterpretationContext() {
        // Arrange – a mock Context is sufficient for the interpreter constructor
        Context mockContext = Mockito.mock(Context.class);

        // 1) Interpreter created with a null parent interpretation context
        SaxEventInterpreter interpreterNoParent = new SaxEventInterpreter(mockContext, null);
        SaxEventInterpretationContext ctxNoParent = interpreterNoParent.getSaxEventInterpretationContext();

        // Assert – the returned context must be non‑null and have no parent
        assertNotNull("Interpretation context should not be null when created with null parent", ctxNoParent);
        assertNull("Parent interpretation context should be null", ctxNoParent.getParentInterpretationContext());

        // 2) Interpreter created with an explicit parent interpretation context
        SaxEventInterpretationContext parentCtx = new SaxEventInterpretationContext(null);
        SaxEventInterpreter interpreterWithParent = new SaxEventInterpreter(mockContext, parentCtx);
        SaxEventInterpretationContext ctxWithParent = interpreterWithParent.getSaxEventInterpretationContext();

        // Assert – the returned context must be non‑null and its parent must be the one supplied
        assertNotNull("Interpretation context should not be null when created with a parent", ctxWithParent);
        assertSame("Parent interpretation context should be the one supplied to the constructor",
                parentCtx, ctxWithParent.getParentInterpretationContext());
    }
}
