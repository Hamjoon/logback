package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.BasicRuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpreter_getSaxEventInterpretationContext_3_STest {

    @Test
    public void testGetSaxEventInterpretationContext() {
        // Arrange – create a minimal, valid interpreter instance
        Context context = new ContextBase();                     // a concrete Context implementation
        Map<String, Action> actionMap = new HashMap<>();         // not used by the constructor we need
        RuleStore ruleStore = new BasicRuleStore();              // a simple RuleStore implementation
        ElementPath elementPath = new ElementPath();             // empty element path
        List<SaxEvent> saxEventList = new ArrayList<>();         // no events are needed for this test

        // The SaxEventInterpreter constructor expects (Context, RuleStore, ElementPath, List<SaxEvent>)
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, saxEventList);

        // Act – obtain the interpretation context
        InterpretationContext ctx1 = interpreter.getInterpretationContext();

        // Assert – the returned object must be non‑null
        assertNotNull("The InterpretationContext should not be null", ctx1);
        // It must hold the same Context that we supplied to the interpreter
        assertSame("The Context inside the interpretation context must be the one supplied",
                context, ctx1.getContext());

        // Act again – the method should return the same instance (lazy‑initialised singleton)
        InterpretationContext ctx2 = interpreter.getInterpretationContext();

        // Assert – both calls return the identical object
        assertSame("Subsequent calls must return the same InterpretationContext instance", ctx1, ctx2);
    }
}
