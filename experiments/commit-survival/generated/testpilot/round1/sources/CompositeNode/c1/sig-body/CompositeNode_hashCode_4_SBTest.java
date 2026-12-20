package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CompositeNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Create two distinct CompositeNode instances
        CompositeNode node1 = new CompositeNode();
        CompositeNode node2 = new CompositeNode();

        // Capture hash codes
        int hash1FirstCall = node1.hashCode();
        int hash1SecondCall = node1.hashCode(); // should be consistent
        int hash2 = node2.hashCode();

        // Verify that repeated calls on the same instance return the same value
        assertEquals("hashCode should be consistent across multiple calls on the same instance",
                hash1FirstCall, hash1SecondCall);

        // Verify that two different instances normally have different hash codes
        // (collision is theoretically possible but extremely unlikely for Object.hashCode)
        assertThat("Different instances should produce different hash codes",
                hash1FirstCall, Matchers.not(Matchers.equalTo(hash2)));
    }
}
