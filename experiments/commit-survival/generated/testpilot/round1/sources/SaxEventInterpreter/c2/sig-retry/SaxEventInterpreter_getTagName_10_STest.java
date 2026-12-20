package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getTagName_10_STest {

    @Test
    public void testGetTagName() {
        // Prepare the required constructor arguments
        Context context = new ContextBase();
        RuleStore ruleStore = new SimpleRuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> eventList = new ArrayList<>();

        // Create the interpreter with the proper constructor
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, eventList);

        // Case 1: localName is non‑empty – should be returned.
        String tag1 = interpreter.getTagName("localTag", "prefix:localTag");
        assertEquals("localTag", tag1);

        // Case 2: localName is empty – qName should be returned.
        String tag2 = interpreter.getTagName("", "prefix:emptyTag");
        assertEquals("prefix:emptyTag", tag2);

        // Case 3: localName is null – qName should be returned.
        String tag3 = interpreter.getTagName(null, "onlyQName");
        assertEquals("onlyQName", tag3);
    }
}
