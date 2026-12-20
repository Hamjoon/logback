package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getTagName_10_SBTest {

    @Test
    public void testGetTagName() {
        // SaxEventInterpreter requires a Context, RuleStore, ElementPath and a List<SaxEvent>
        // We can safely pass minimal concrete implementations (or empty collections) for the test.
        ContextBase context = new ContextBase();
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, eventList);

        // 1. Normal case: localName is non‑empty, should be returned.
        assertEquals("foo", interpreter.getTagName("foo", "bar"));

        // 2. localName is null, qName should be used.
        assertEquals("bar", interpreter.getTagName(null, "bar"));

        // 3. localName is empty string, qName should be used.
        assertEquals("bar", interpreter.getTagName("", "bar"));

        // 4. localName is whitespace only (length > 0), it is returned as‑is.
        assertEquals("   ", interpreter.getTagName("   ", "bar"));

        // 5. Both arguments are null – method returns null (no NPE).
        assertNull(interpreter.getTagName(null, null));
    }
}
