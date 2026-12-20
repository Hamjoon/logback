package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.LiteralNode;
import ch.qos.logback.core.pattern.parser.ConverterNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link CompositeNode#toString()}.
 */
public class CompositeNode_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: build a composite node with two distinct child nodes.
        CompositeNode composite = new CompositeNode();
        composite.addChild(new LiteralNode("abc"));
        composite.addChild(new ConverterNode("msg"));

        // Act: obtain the string representation.
        String result = composite.toString();

        // Assert: the representation must contain the composite marker and the
        // string forms of the child nodes. The exact formatting is implementation
        // dependent, so we verify the essential parts rather than the whole string.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("CompositeNode"),
                Matchers.containsString("LiteralNode"),
                Matchers.containsString("abc"),
                Matchers.containsString("ConverterNode"),
                Matchers.containsString("msg")
        ));
    }
}
