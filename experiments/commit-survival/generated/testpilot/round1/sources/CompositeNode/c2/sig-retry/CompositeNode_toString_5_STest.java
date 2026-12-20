package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// ch.qos.logback.core.pattern.parser.CompositeNode
// public String toString()
public class CompositeNode_toString_5_STest {

    @Test
    public void testToString() {
        // Create an empty CompositeNode (the constructor requires a String argument)
        CompositeNode node = new CompositeNode("");

        // Invoke toString()
        String result = node.toString();

        // Verify that the result is not null and contains the class name
        assertNotNull("CompositeNode.toString() should not return null", result);
        assertThat("CompositeNode.toString() should contain the class name",
                result, Matchers.containsString("CompositeNode"));
    }
}
