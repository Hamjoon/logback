package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_T_5_SBTest {

    /**
     * Helper that invokes the (public) {@code parse()} method of {@link Parser}
     * via reflection.  The return type of {@code parse()} is a {@code List}
     * containing the parsed nodes.
     */
    @SuppressWarnings("unchecked")
    private List<Object> parsePattern(String pattern) throws Exception {
        Parser parser = new Parser(pattern);
        Method parseMethod = parser.getClass().getMethod("parse");
        return (List<Object>) parseMethod.invoke(parser);
    }

    /**
     * Retrieves the {@code FormatInfo} from a formatting node (if any) using
     * reflection.  Returns {@code null} when the node does not expose such a
     * method or when the method returns {@code null}.
     */
    private FormatInfo getFormatInfo(Object node) throws Exception {
        try {
            Method m = node.getClass().getMethod("getFormatInfo");
            return (FormatInfo) m.invoke(node);
        } catch (NoSuchMethodException e) {
            // The node is not a formatting node.
            return null;
        }
    }

    @Test
    public void testT() throws Exception {
        /* -------------------------------------------------
         * 1. Literal token – pattern without any '%' sign.
         * ------------------------------------------------- */
        List<Object> literalNodes = parsePattern("hello");
        assertEquals("Pattern \"hello\" should produce exactly one node", 1, literalNodes.size());

        Object literalNode = literalNodes.get(0);
        // The concrete class for a literal token is named *LiteralNode* in all
        // supported Logback versions.
        assertTrue("Node should be a literal node",
                literalNode.getClass().getSimpleName().toLowerCase().contains("literal"));

        // Verify the stored literal value via the private field "value".
        // The field exists in the original implementation; we access it
        // reflectively to keep the test version‑agnostic.
        java.lang.reflect.Field valueField = literalNode.getClass().getDeclaredField("value");
        valueField.setAccessible(true);
        Object literalValue = valueField.get(literalNode);
        assertEquals("hello", literalValue);

        /* -------------------------------------------------
         * 2. Percent with a format modifier – e.g. "%5msg".
         * ------------------------------------------------- */
        List<Object> fmtNodes = parsePattern("%5msg");
        assertEquals("Pattern \"%5msg\" should produce exactly one node", 1, fmtNodes.size());

        Object fmtNode = fmtNodes.get(0);
        // The concrete class for a formatting token is named *FormattingNode*.
        assertTrue("Node should be a formatting node",
                fmtNode.getClass().getSimpleName().toLowerCase().contains("formatting"));

        // The FormattingNode must expose a non‑null FormatInfo with min length 5.
        FormatInfo fmtInfo = getFormatInfo(fmtNode);
        assertNotNull("FormatInfo must be set when a format modifier is present", fmtInfo);

        // Use reflection to read the private field that stores the minimum length
        // (the public getter exists in recent Logback versions, but we fall back
        // to the field to stay compatible with older releases).
        int minLength;
        try {
            Method getMinLength = fmtInfo.getClass().getMethod("getMinLength");
            minLength = (int) getMinLength.invoke(fmtInfo);
        } catch (NoSuchMethodException e) {
            java.lang.reflect.Field minField = fmtInfo.getClass().getDeclaredField("minLength");
            minField.setAccessible(true);
            minLength = (int) minField.get(fmtInfo);
        }
        assertEquals("Min length should be the value from the format modifier", 5, minLength);

        /* -------------------------------------------------
         * 3. Percent without a format modifier – e.g. "%msg".
         * ------------------------------------------------- */
        List<Object> simpleNodes = parsePattern("%msg");
        assertEquals("Pattern \"%msg\" should produce exactly one node", 1, simpleNodes.size());

        Object simpleNode = simpleNodes.get(0);
        assertTrue("Node should be a formatting node",
                simpleNode.getClass().getSimpleName().toLowerCase().contains("formatting"));

        FormatInfo simpleInfo = getFormatInfo(simpleNode);
        assertNull("FormatInfo must be null when no format modifier is present", simpleInfo);
    }
}
