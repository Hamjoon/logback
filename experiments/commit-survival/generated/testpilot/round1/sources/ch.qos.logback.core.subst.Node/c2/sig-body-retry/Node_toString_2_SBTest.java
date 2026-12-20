package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_toString_2_SBTest {

    @Test
    public void testToString() {
        // ----- LITERAL node -------------------------------------------------
        Node literalNode = new Node(Node.Type.LITERAL, "literalPayload");
        String expectedLiteral = "Node{type=LITERAL, payload='literalPayload'}";
        assertEquals(expectedLiteral, literalNode.toString());

        // ----- VARIABLE node without a default part -------------------------
        Node innerLiteral = new Node(Node.Type.LITERAL, "inner");
        Node variableNode = new Node(Node.Type.VARIABLE, innerLiteral);
        String expectedVariable = "Node{type=VARIABLE, payload='Node{type=LITERAL, payload='inner'}', defaultPart=null}";
        assertEquals(expectedVariable, variableNode.toString());

        // ----- VARIABLE node with a default part -----------------------------
        Node defaultLiteral = new Node(Node.Type.LITERAL, "def");
        Node variableNodeWithDefault = new Node(Node.Type.VARIABLE, innerLiteral, defaultLiteral);
        String expectedVariableWithDefault = "Node{type=VARIABLE, payload='Node{type=LITERAL, payload='inner'}', defaultPart=Node{type=LITERAL, payload='def'}}";
        assertEquals(expectedVariableWithDefault, variableNodeWithDefault.toString());
    }
}
