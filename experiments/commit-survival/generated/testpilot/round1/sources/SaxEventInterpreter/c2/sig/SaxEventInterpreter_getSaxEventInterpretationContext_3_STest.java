package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpreter_getSaxEventInterpretationContext_3_STest {

    @Test
    public void testGetSaxEventInterpretationContext() {
        // Arrange – create a minimal, valid interpreter instance
        Context context = new ContextBase();                     // a concrete Context implementation
        Map<String, Action> actionMap = new HashMap<>();         // no actions are needed for this test
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, actionMap);

        // Act – obtain the interpretation context
        SaxEventInterpreter.SaxEventInterpretationContext ctx1 = interpreter.getSaxEventInterpretationContext();

        // Assert – the returned object must be non‑null
        assertNotNull("The SaxEventInterpretationContext should not be null", ctx1);
        // It must hold the same Context that we supplied to the interpreter
        assertSame("The Context inside the interpretation context must be the one supplied",
                context, ctx1.getContext());

        // Act again – the method should return the same instance (lazy‑initialised singleton)
        SaxEventInterpreter.SaxEventInterpretationContext ctx2 = interpreter.getSaxEventInterpretationContext();

        // Assert – both calls return the identical object
        assertSame("Subsequent calls must return the same SaxEventInterpretationContext instance", ctx1, ctx2);
    }
}
