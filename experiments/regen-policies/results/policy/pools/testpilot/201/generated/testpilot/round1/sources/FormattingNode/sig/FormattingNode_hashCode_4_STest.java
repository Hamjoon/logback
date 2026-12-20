package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FormattingNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // same formatInfo and same child -> equal hash codes
        FormatInfo fi1 = new FormatInfo(1, 2, false);
        Node child = Mockito.mock(Node.class);
        FormattingNode node1 = new FormattingNode(fi1, child);
        FormattingNode node2 = new FormattingNode(new FormatInfo(1, 2, false), child);
        assertEquals(node1.hashCode(), node2.hashCode());

        // hashCode must be consistent across invocations
        int hc = node1.hashCode();
        assertEquals(hc, node1.hashCode());

        // different formatInfo should (normally) produce a different hash code
        FormattingNode node3 = new FormattingNode(new FormatInfo(3, 4, true), child);
        assertThat(node1.hashCode(), Matchers.not(Matchers.equalTo(node3.hashCode())));

        // different child should (normally) produce a different hash code
        Node otherChild = Mockito.mock(Node.class);
        FormattingNode node4 = new FormattingNode(fi1, otherChild);
        assertThat(node1.hashCode(), Matchers.not(Matchers.equalTo(node4.hashCode())));
    }
}
