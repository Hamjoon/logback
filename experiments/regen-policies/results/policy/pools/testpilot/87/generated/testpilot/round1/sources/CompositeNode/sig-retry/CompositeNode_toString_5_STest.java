package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link CompositeNode#toString()}.
 *
 * This version avoids the missing {@code LiteralNode} and {@code ConverterNode}
 * classes by using {@code CompositeNode} instances themselves as child nodes.
 * The {@code CompositeNode} constructor in the current Logback version requires a
 * {@code String} argument, so we provide distinct identifiers for the parent and
 * its children. The test then verifies that the string representation of the
 * parent contains the identifiers of its children.
 */
public class CompositeNode_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: build a composite node with two distinct child composite nodes.
        CompositeNode parent = new CompositeNode("parent");
        CompositeNode childA = new CompositeNode("childA");
        CompositeNode childB = new CompositeNode("childB");

        parent.addChild(childA);
        parent.addChild(childB);

        // Act: obtain the string representation.
        String result = parent.toString();

        // Assert: the representation must contain the composite marker and the
        // identifiers of the child nodes. The exact formatting is implementation
        // dependent, so we verify the essential parts rather than the whole string.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("CompositeNode"),
                Matchers.containsString("childA"),
                Matchers.containsString("childB")
        ));
    }
}
