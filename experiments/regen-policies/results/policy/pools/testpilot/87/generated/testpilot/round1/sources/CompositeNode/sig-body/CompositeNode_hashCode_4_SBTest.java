// Use this package and copy the imports your test needs.
package ch.qos.logback.core.pattern.parser;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.pattern.parser.CompositeNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.pattern.parser.CompositeNode
// public int hashCode()
// @Override
//     public int hashCode() {
//         return super.hashCode();
//     }
public class CompositeNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Create a CompositeNode instance
        CompositeNode node = new CompositeNode();

        // Capture hashCode values on successive calls
        int firstHash = node.hashCode();
        int secondHash = node.hashCode();

        // Verify that hashCode is consistent across multiple invocations
        assertEquals("hashCode should be consistent across calls", firstHash, secondHash);

        // Verify that the implementation delegates to Object.identityHashCode (as it calls super.hashCode())
        assertEquals("hashCode should match System.identityHashCode", System.identityHashCode(node), firstHash);
    }
}
