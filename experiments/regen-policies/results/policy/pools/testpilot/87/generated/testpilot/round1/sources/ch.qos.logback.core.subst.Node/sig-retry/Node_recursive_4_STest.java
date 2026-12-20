package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import org.mockito.Mockito;
import java.util.Collections;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#recursive(Node, StringBuilder)}.
 */
public class Node_recursive_4_STest {

    /**
     * Utility to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testRecursive() throws Exception {
        // Obtain the constant values for node types via reflection
        int LITERAL = (int) Node.class.getDeclaredField("LITERAL").getInt(null);
        int COMPOSITE = (int) Node.class.getDeclaredField("COMPOSITE").getInt(null);

        // -------------------------------------------------
        // 1) Simple literal node – should append its token
        // -------------------------------------------------
        Node literalNode = new Node(); // real instance, not a mock
        setField(literalNode, "type", LITERAL);
        setField(literalNode, "token", "hello");
        setField(literalNode, "children", Collections.emptyList());

        StringBuilder sbLiteral = new StringBuilder();
        literalNode.recursive(literalNode, sbLiteral);
        assertThat(sbLiteral.toString(), is("hello"));

        // -------------------------------------------------
        // 2) Composite node with a single literal child
        // -------------------------------------------------
        Node childNode = new Node();
        setField(childNode, "type", LITERAL);
        setField(childNode, "token", "world");
        setField(childNode, "children", Collections.emptyList());

        Node compositeNode = new Node();
        setField(compositeNode, "type", COMPOSITE);
        List<Node> children = Collections.singletonList(childNode);
        setField(compositeNode, "children", children);

        StringBuilder sbComposite = new StringBuilder();
        compositeNode.recursive(compositeNode, sbComposite);
        // The recursive walk should have visited the child and appended its token
        assertThat(sbComposite.toString(), is("world"));
    }
}
