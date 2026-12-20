package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link Node#recursive(Node, StringBuilder)}.
 */
public class Node_recursive_4_STest {

    @Test
    public void testRecursive() throws Exception {
        // Obtain the constant values for node types via reflection
        int LITERAL = (int) Node.class.getDeclaredField("LITERAL").getInt(null);
        int COMPOSITE = (int) Node.class.getDeclaredField("COMPOSITE").getInt(null);

        // -------------------------------------------------
        // 1) Simple literal node – should append its token
        // -------------------------------------------------
        Node literalNode = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        Mockito.when(literalNode.getType()).thenReturn(LITERAL);
        Mockito.when(literalNode.getToken()).thenReturn("hello");
        Mockito.when(literalNode.getChildren()).thenReturn(Collections.emptyList());

        StringBuilder sbLiteral = new StringBuilder();
        literalNode.recursive(literalNode, sbLiteral);
        assertThat(sbLiteral.toString(), is("hello"));

        // -------------------------------------------------
        // 2) Composite node with a single literal child
        // -------------------------------------------------
        Node childNode = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        Mockito.when(childNode.getType()).thenReturn(LITERAL);
        Mockito.when(childNode.getToken()).thenReturn("world");
        Mockito.when(childNode.getChildren()).thenReturn(Collections.emptyList());

        Node compositeNode = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        Mockito.when(compositeNode.getType()).thenReturn(COMPOSITE);
        List<Node> children = Collections.singletonList(childNode);
        Mockito.when(compositeNode.getChildren()).thenReturn(children);

        StringBuilder sbComposite = new StringBuilder();
        compositeNode.recursive(compositeNode, sbComposite);
        // The recursive walk should have visited the child and appended its token
        assertThat(sbComposite.toString(), is("world"));
    }
}
