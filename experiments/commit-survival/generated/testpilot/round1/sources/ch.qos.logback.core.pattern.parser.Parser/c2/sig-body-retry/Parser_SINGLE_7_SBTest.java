package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_SINGLE_7_SBTest {

    @Test
    public void testSINGLE() throws ScanException, Exception {
        // ---------- case 1 : keyword with options ----------
        Parser parserWithOpts = new Parser("%msg{opt1,opt2}");
        // invoke SINGLE() directly (package‑private access is allowed because the test is in the same package)
        Object nodeWithOpts = parserWithOpts.SINGLE();

        // verify the returned node type (the concrete class is package‑private, so we check its name)
        assertNotNull("Returned node should not be null", nodeWithOpts);
        assertEquals("Node should be a SimpleKeywordNode",
                "SimpleKeywordNode", nodeWithOpts.getClass().getSimpleName());

        // use reflection to inspect the private fields of SimpleKeywordNode
        Class<?> sknClass = nodeWithOpts.getClass();

        // keyword field
        Field keywordField = sknClass.getDeclaredField("keyword");
        keywordField.setAccessible(true);
        String keyword = (String) keywordField.get(nodeWithOpts);
        assertEquals("Keyword should be 'msg'", "msg", keyword);

        // options field (may be null if no options were supplied)
        Field optionsField = sknClass.getDeclaredField("options");
        optionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> options = (List<String>) optionsField.get(nodeWithOpts);
        assertNotNull("Options list should not be null when options are present", options);
        assertEquals("There should be exactly two options", 2, options.size());
        assertEquals("First option should be 'opt1'", "opt1", options.get(0));
        assertEquals("Second option should be 'opt2'", "opt2", options.get(1));

        // ---------- case 2 : keyword without options ----------
        Parser parserNoOpts = new Parser("%level");
        Object nodeNoOpts = parserNoOpts.SINGLE();

        assertNotNull("Returned node should not be null", nodeNoOpts);
        assertEquals("Node should be a SimpleKeywordNode",
                "SimpleKeywordNode", nodeNoOpts.getClass().getSimpleName());

        Class<?> sknClassNoOpts = nodeNoOpts.getClass();

        Field keywordFieldNoOpts = sknClassNoOpts.getDeclaredField("keyword");
        keywordFieldNoOpts.setAccessible(true);
        String keywordNoOpts = (String) keywordFieldNoOpts.get(nodeNoOpts);
        assertEquals("Keyword should be 'level'", "level", keywordNoOpts);

        Field optionsFieldNoOpts = sknClassNoOpts.getDeclaredField("options");
        optionsFieldNoOpts.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> optionsNoOpts = (List<String>) optionsFieldNoOpts.get(nodeNoOpts);
        // When no options are supplied the parser leaves the field null
        assertNull("Options list should be null when no options are present", optionsNoOpts);
    }
}
