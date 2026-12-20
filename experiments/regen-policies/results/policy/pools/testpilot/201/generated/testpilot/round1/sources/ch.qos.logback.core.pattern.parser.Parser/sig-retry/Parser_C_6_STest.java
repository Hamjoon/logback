package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_C_6_STest {

    /**
     * This test verifies that the {@code %C} conversion word is parsed correctly
     * both with and without an option (depth).  The original test accessed the
     * internal {@code FormattingNode} and {@code Node} classes directly, but
     * those classes are package‑private in Logback and therefore not visible to
     * external code.  To keep the test robust and compilable we use reflection
     * to interact with the parser's internal representation.
     */
    @Test
    public void testC() throws Exception {
        // -----------------------------------------------------------------
        // 1. Pattern with an option (depth)
        // -----------------------------------------------------------------
        Parser parserWithOption = new Parser("%C{2}");
        Object rootWithOption = parserWithOption.parse(); // root node (package‑private)

        // obtain the list of children via reflection
        Method getChildren = rootWithOption.getClass().getMethod("getChildren");
        @SuppressWarnings("unchecked")
        List<Object> childrenWithOption = (List<Object>) getChildren.invoke(rootWithOption);
        assertEquals("Pattern should produce exactly one node", 1, childrenWithOption.size());

        Object firstWithOption = childrenWithOption.get(0);

        // conversion word
        Method getConverterClassName = firstWithOption.getClass().getMethod("getConverterClassName");
        String converterClassName = (String) getConverterClassName.invoke(firstWithOption);
        assertEquals("Conversion word must be 'C'", "C", converterClassName);

        // options (depth)
        Method getOptions = firstWithOption.getClass().getMethod("getOptions");
        @SuppressWarnings("unchecked")
        List<String> optionsWithOption = (List<String>) getOptions.invoke(firstWithOption);
        assertNotNull("Options list should not be null", optionsWithOption);
        assertEquals("There should be exactly one option", 1, optionsWithOption.size());
        assertEquals("Option should be the depth value '2'", "2", optionsWithOption.get(0));

        // -----------------------------------------------------------------
        // 2. Pattern without an option
        // -----------------------------------------------------------------
        Parser parserWithoutOption = new Parser("%C");
        Object rootWithoutOption = parserWithoutOption.parse();

        @SuppressWarnings("unchecked")
        List<Object> childrenWithoutOption = (List<Object>) getChildren.invoke(rootWithoutOption);
        assertEquals("Pattern should produce exactly one node", 1, childrenWithoutOption.size());

        Object firstWithoutOption = childrenWithoutOption.get(0);

        // conversion word again
        String converterClassNameNoOpt = (String) getConverterClassName.invoke(firstWithoutOption);
        assertEquals("Conversion word must be 'C'", "C", converterClassNameNoOpt);

        // options should be empty
        @SuppressWarnings("unchecked")
        List<String> optionsWithoutOption = (List<String>) getOptions.invoke(firstWithoutOption);
        // Logback returns an empty list (never null) when no option is supplied
        assertTrue("Options list should be empty when no option is supplied",
                optionsWithoutOption == null || optionsWithoutOption.isEmpty());
    }
}
