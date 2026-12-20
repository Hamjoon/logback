package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Node#getValue()}.
 */
public class Node_getValue_2_SBDTest {

    @Test
    public void testGetValue() {
        // 1. Non‑null immutable value
        String expectedString = "testValue";
        Node stringNode = new Node(Node.LITERAL, expectedString);
        assertSame("getValue should return the exact String instance supplied to the constructor",
                expectedString, stringNode.getValue());

        // 2. Null value
        Node nullNode = new Node(Node.LITERAL, null);
        assertNull("getValue should return null when the node was constructed with a null value",
                nullNode.getValue());

        // 3. Mutable object reference
        List<String> mutableList = new ArrayList<>();
        mutableList.add("first");
        Node listNode = new Node(Node.LITERAL, mutableList);
        assertSame("getValue should return the same mutable object reference",
                mutableList, listNode.getValue());

        // Mutate the list after the node has been created and verify the node reflects the change
        mutableList.add("second");
        @SuppressWarnings("unchecked")
        List<String> retrievedList = (List<String>) listNode.getValue();
        assertEquals("The list inside the node should reflect external mutations",
                2, retrievedList.size());
        assertEquals("first", retrievedList.get(0));
        assertEquals("second", retrievedList.get(1));
    }
}
