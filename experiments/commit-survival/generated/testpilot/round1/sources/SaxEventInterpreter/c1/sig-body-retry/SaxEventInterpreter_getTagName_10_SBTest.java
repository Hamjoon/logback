package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.ContextBase;
import java.util.ArrayList;
import java.util.List;

/**
 * Test for {@link SaxEventInterpreter#getTagName(String, String)}.
 *
 * The original test failed because {@link SaxEventInterpreter} does not have a
 * no‑arg constructor.  The interpreter requires a {@link ch.qos.logback.core.Context},
 * a {@link RuleStore}, an {@link ElementPath} and a {@code List<SaxEvent>} to be
 * supplied.  This test creates minimal, non‑null instances of those objects and
 * verifies the behaviour of {@code getTagName}.
 */
public class SaxEventInterpreter_getTagName_10_SBTest {

    @Test
    public void testGetTagName() {
        // Minimal constructor arguments – they are not used by getTagName,
        // but the interpreter cannot be instantiated without them.
        ContextBase context = new ContextBase();
        RuleStore ruleStore = new RuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context, ruleStore, elementPath, eventList);

        // Case 1: non‑empty localName – should be returned unchanged.
        assertEquals("localTag", interpreter.getTagName("localTag", "qNameTag"));

        // Case 2: null localName – should fall back to qName.
        assertEquals("qNameTag", interpreter.getTagName(null, "qNameTag"));

        // Case 3: empty localName – should also fall back to qName.
        assertEquals("qNameTag", interpreter.getTagName("", "qNameTag"));
    }
}
