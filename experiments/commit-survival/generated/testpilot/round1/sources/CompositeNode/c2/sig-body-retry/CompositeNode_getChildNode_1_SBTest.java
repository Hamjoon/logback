package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Fixed test for {@link CompositeNode#getChildNode()}.
 *
 * The original test failed because the {@code CompositeNode} constructor in the
 * version of Logback used by the kata expects a {@code String} argument, not a
 * {@code Node}.  To keep the test focused on the behaviour of {@code getChildNode()}
 * we instantiate the object using the available constructor and then inject the
 * mock child node via reflection.  This approach works regardless of the exact
 * constructor signature while still exercising the public API.
 */
public class CompositeNode_getChildNode_1_SBTest {

    @Test
    public void testGetChildNode() throws Exception {
        // Arrange: create a mock Node to act as the child
        Node mockChild = Mockito.mock(Node.class);

        // Act: construct a CompositeNode using the constructor that is available
        // (it expects a String in this Logback version)
        CompositeNode compositeNode = new CompositeNode("dummy");

        // Inject the mock child into the private field 'childNode' via reflection
        Field childField = CompositeNode.class.getDeclaredField("childNode");
        childField.setAccessible(true);
        childField.set(compositeNode, mockChild);

        // Assert: getChildNode should return the exact same instance that was supplied
        Node returnedChild = compositeNode.getChildNode();
        assertSame(
                "CompositeNode#getChildNode should return the child node passed to the constructor",
                mockChild,
                returnedChild
        );
    }
}
