package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConversionRuleAction_begin_1_SDTest {

    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Attributes object to return the required attribute values
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(CoreConstants.CONVERSION_WORD_ATTR))
               .thenReturn("myWord");
        Mockito.when(attrs.getValue(CoreConstants.CONVERTER_CLASS_ATTR))
               .thenReturn("java.lang.String");

        // create a map that will act as the pattern rule registry
        @SuppressWarnings("unchecked")
        Map<String, String> ruleRegistry = new HashMap<>();

        // use a real SaxEventInterpretationContext and register the rule map
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext();
        ec.putObject(JoranConstants.PATTERN_RULE_REGISTRY, ruleRegistry);

        // the action under test
        ConversionRuleAction action = new ConversionRuleAction();

        // ----- act -----------------------------------------------------------
        action.begin(ec, "conversionRule", attrs);

        // ----- assert --------------------------------------------------------
        // the rule registry should now contain the mapping we supplied
        assertEquals("The rule registry should contain exactly one entry", 1, ruleRegistry.size());
        assertTrue("The rule registry should contain the conversion word",
                ruleRegistry.containsKey("myWord"));
        assertEquals("The converter class should be stored correctly",
                "java.lang.String", ruleRegistry.get("myWord"));
    }
}
