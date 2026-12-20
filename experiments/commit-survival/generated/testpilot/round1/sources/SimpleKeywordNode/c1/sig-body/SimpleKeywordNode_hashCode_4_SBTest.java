package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SimpleKeywordNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Create a SimpleKeywordNode instance with a sample keyword.
        SimpleKeywordNode node = new SimpleKeywordNode("sampleKeyword");

        // Invoke hashCode multiple times and verify that the result is consistent.
        int firstHash = node.hashCode();
        int secondHash = node.hashCode();

        // The hash code should be the same on repeated invocations for the same object.
        assertEquals("hashCode should be consistent across multiple calls", firstHash, secondHash);

        // Additionally, verify that the hash code is not a default constant (e.g., 0) which would be suspicious.
        // This is a weak sanity check; the exact value is not defined, only that it is an int.
        assertThat("hashCode should be a valid int value", firstHash, Matchers.not(Matchers.equalTo(0)));
    }
}
