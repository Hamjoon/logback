package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;

public class CompositeNode_getChildNode_1_STest {

    @Test
    public void testGetChildNode() throws Exception {
        // CompositeNode requires a name for its constructor
        CompositeNode composite = new CompositeNode("root");

        // When no child has been added, getChildNode() should return null
        assertThat(composite.getChildNode(), Matchers.nullValue());

        // Create a mock child node
        Node child = Mockito.mock(Node.class);

        // addChild(Node) is protected in the current Logback version,
        // so we use reflection to invoke it
        Method addChildMethod = CompositeNode.class.getDeclaredMethod("addChild", Node.class);
        addChildMethod.setAccessible(true);
        addChildMethod.invoke(composite, child);

        // After adding, getChildNode() should return the exact child that was added
        assertThat(composite.getChildNode(), Matchers.sameInstance(child));
    }
}
