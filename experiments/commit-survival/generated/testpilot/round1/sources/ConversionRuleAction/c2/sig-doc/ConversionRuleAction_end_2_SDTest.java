package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ConversionRuleAction_end_2_SDTest {

    @Test
    public void testEnd() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a real Context and the corresponding InterpretationContext
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(context, null);

        // ------------------------------------------------------------
        // 2. Create the action and inject the required fields via reflection
        // ------------------------------------------------------------
        ConversionRuleAction action = new ConversionRuleAction();

        // conversionWord = "myWord"
        Field conversionWordField = ConversionRuleAction.class.getDeclaredField("conversionWord");
        conversionWordField.setAccessible(true);
        conversionWordField.set(action, "myWord");

        // converterClass = "com.example.MyConverter"
        Field converterClassField = ConversionRuleAction.class.getDeclaredField("converterClass");
        converterClassField.setAccessible(true);
        converterClassField.set(action, "com.example.MyConverter");

        // ------------------------------------------------------------
        // 3. Invoke the method under test
        // ------------------------------------------------------------
        action.end(ec, "conversionRule");

        // ------------------------------------------------------------
        // 4. Verify that the conversion rule has been registered in the context
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<String, String> ruleMap = (Map<String, String>) context.getObject(JoranConstants.CONVERSION_RULES);
        assertNotNull("The conversion rule map must have been created", ruleMap);
        assertEquals("The map must contain exactly one entry", 1, ruleMap.size());
        assertEquals("The converter class must be correctly associated with the word",
                "com.example.MyConverter", ruleMap.get("myWord"));
    }
}
