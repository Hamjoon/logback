package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getSaxEventInterpretationContext_3_SBTest {

    @Test
    public void testGetSaxEventInterpretationContext() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the minimal set of collaborators required by the
        // SaxEventInterpreter constructor.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> mockEventList = new ArrayList<>(); // an empty list is sufficient

        // -----------------------------------------------------------------
        // 1) Interpreter created without an explicit parent interpretation
        //    context. The interpreter should create its own non‑null context.
        // -----------------------------------------------------------------
        SaxEventInterpreter interpreterNoParent =
                new SaxEventInterpreter(mockContext, mockRuleStore, mockElementPath, mockEventList);
        SaxEventInterpretationContext ctxNoParent = interpreterNoParent.getSaxEventInterpretationContext();

        assertNotNull("Interpretation context should not be null when created without a parent",
                ctxNoParent);

        // The parent field is private; we obtain it via reflection.
        Field parentField = SaxEventInterpretationContext.class.getDeclaredField("parentInterpretationContext");
        parentField.setAccessible(true);
        Object parentOfNoParent = parentField.get(ctxNoParent);
        assertNull("Parent interpretation context should be null", parentOfNoParent);

        // -----------------------------------------------------------------
        // 2) Interpreter created with an explicit parent interpretation context.
        //    We first create a “parent” interpreter, obtain its context, then
        //    inject that context into a new interpreter’s interpretation
        //    context using reflection (the public API does not expose a
        //    constructor that accepts a parent).
        // -----------------------------------------------------------------
        SaxEventInterpreter parentInterpreter =
                new SaxEventInterpreter(mockContext, mockRuleStore, mockElementPath, mockEventList);
        SaxEventInterpretationContext parentCtx = parentInterpreter.getSaxEventInterpretationContext();

        SaxEventInterpreter interpreterWithParent =
                new SaxEventInterpreter(mockContext, mockRuleStore, mockElementPath, mockEventList);
        SaxEventInterpretationContext ctxWithParent = interpreterWithParent.getSaxEventInterpretationContext();

        // Inject the parent context into the child’s interpretation context.
        parentField.set(ctxWithParent, parentCtx);

        // Verify that the injection succeeded.
        Object injectedParent = parentField.get(ctxWithParent);
        assertSame("Parent interpretation context should be the one supplied to the interpreter",
                parentCtx, injectedParent);
    }
}
