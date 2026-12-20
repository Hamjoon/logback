package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_toString_2_SBTest {

    @Test
    public void testToString() {
        // ----- LITERAL node -------------------------------------------------
        Node literal = new Node(Node.Type.LITERAL, "hello");
        assertEquals("Node{type=LITERAL, payload='hello'}", literal.toString());

        // ----- VARIABLE node with payload and defaultPart --------------------
        Node payload = new Node(Node.Type.LITERAL, "world");
        Node defaultPart = new Node(Node.Type.LITERAL, "default");
        Node variable = new Node(Node.Type.VARIABLE, payload, defaultPart);
        assertEquals("Node{type=VARIABLE, payload='world', defaultPart=default}", variable.toString());

        // ----- VARIABLE node without defaultPart -----------------------------
        Node variableNoDefault = new Node(Node.Type.VARIABLE, payload);
        assertEquals("Node{type=VARIABLE, payload='world'}", variableNoDefault.toString());
    }
}
