package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormattingNode_equals_Test {

    /* -------------------------------------------------------------
     *  1. super.equals(...) returns false → equals must return false
     * ------------------------------------------------------------- */
    @Test
    void equals_returnsFalse_whenSuperEqualsIsFalse() {
        // Two nodes with different "type" values (the exact constructor argument is
        // implementation‑specific). Node.equals will therefore return false.
        FormattingNode nodeA = new FormattingNode(1);
        // different type
        FormattingNode nodeB = new FormattingNode(2);
        // formatInfo does not matter for this branch
        assertFalse(nodeA.equals(nodeB), "FormattingNode.equals should return false when super.equals is false");
    }

    /* -------------------------------------------------------------
     *  2. argument is not a FormattingNode → equals must return false
     * ------------------------------------------------------------- */
    @Test
    void equals_returnsFalse_whenArgumentNotFormattingNode() {
        FormattingNode node = new FormattingNode(1);
        Object notANode = new Object();
        assertFalse(node.equals(notANode), "FormattingNode.equals should return false when argument is not a FormattingNode");
    }

    /* -------------------------------------------------------------
     *  3. Both formatInfo are null → equals must return true
     * ------------------------------------------------------------- */
    @Test
    void equals_returnsTrue_whenBothFormatInfoNull() {
        // Same type → super.equals will be true
        FormattingNode nodeA = new FormattingNode(1);
        FormattingNode nodeB = new FormattingNode(1);
        // Both have null formatInfo by default (no setter call)
        assertTrue(nodeA.equals(nodeB), "FormattingNode.equals should return true when both formatInfo are null and super.equals is true");
    }

    /* -------------------------------------------------------------
     *  4. Both formatInfo are non‑null and equal → equals must return true
     * ------------------------------------------------------------- */
    @Test
    void equals_returnsTrue_whenFormatInfoEqual(@Mock FormatInfo mockFormatInfo) {
        // same type → super.equals true
        FormattingNode nodeA = new FormattingNode(1);
        FormattingNode nodeB = new FormattingNode(1);
        // both receive the *same* mock instance → its equals method will return true
        nodeA.setFormatInfo(mockFormatInfo);
        nodeB.setFormatInfo(mockFormatInfo);
        // No need to stub mockFormatInfo.equals because the same reference is used
        assertTrue(nodeA.equals(nodeB), "FormattingNode.equals should return true when formatInfo objects are equal");
    }

    /* -------------------------------------------------------------
     *  5. Both formatInfo are non‑null but not equal → equals must return false
     * ------------------------------------------------------------- */
    @Test
    void equals_returnsFalse_whenFormatInfoNotEqual(@Mock FormatInfo formatInfoA, @Mock FormatInfo formatInfoB) {
        // same type → super.equals true
        FormattingNode nodeA = new FormattingNode(1);
        FormattingNode nodeB = new FormattingNode(1);
        nodeA.setFormatInfo(formatInfoA);
        nodeB.setFormatInfo(formatInfoB);
        // No stubbing of equals is required – different mock instances are not equal
        assertFalse(nodeA.equals(nodeB), "FormattingNode.equals should return false when formatInfo objects are not equal");
    }
}
