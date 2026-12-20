package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#toString()}.
 */
public class Node_toString_2_SBTest {

    @Test
    public void testToString() throws Exception {
        // ----- create a LITERAL node -----
        Node literalNode = Node.class.getDeclaredConstructor().newInstance();
        setField(literalNode, "type", Node.Type.LITERAL);
        setField(literalNode, "payload", "hello");

        // verify LITERAL representation
        String literalStr = literalNode.toString();
        assertEquals("Node{type=LITERAL, payload='hello'}", literalStr);

        // ----- create a default part (also LITERAL) -----
        Node defaultNode = Node.class.getDeclaredConstructor().newInstance();
        setField(defaultNode, "type", Node.Type.LITERAL);
        setField(defaultNode, "payload", "def");

        // ----- create a VARIABLE node whose payload is the literalNode and defaultPart is defaultNode -----
        Node variableNode = Node.class.getDeclaredConstructor().newInstance();
        setField(variableNode, "type", Node.Type.VARIABLE);
        setField(variableNode, "payload", literalNode);
        setField(variableNode, "defaultPart", defaultNode);

        // verify VARIABLE representation (focus on key substrings)
        String varStr = variableNode.toString();

        // starts with the correct header and payload string
        assertThat(varStr, Matchers.startsWith("Node{type=VARIABLE, payload='hello'"));
        // contains the default part representation
        assertThat(varStr, Matchers.containsString(", defaultPart=def"));
        // ends with the closing brace
        assertThat(varStr, Matchers.endsWith("}"));
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = Node.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
