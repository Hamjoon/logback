package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FormattingNode_equals_Test {

    /**
     * Creates a {@link FormattingNode} with the given {@code type} and (optionally)
     * assigns a {@link FormatInfo}.
     */
    private static FormattingNode createNode(int type, FormatInfo fmt) {
        FormattingNode n = new FormattingNode(type);
        if (fmt != null) {
            n.setFormatInfo(fmt);
        }
        return n;
    }

    private static Stream<Arguments> provideSuperEqualsFalseInputs() {
        return // null
        Stream.// null
        of(// unrelated String
        Arguments.of((Object) null), // generic Object
        Arguments.of((Object) "some string"), Arguments.of(new Object()));
    }

    private static Stream<Arguments> provideSelfComparisonScenarios() {
        FormattingNode nodeWithNullInfo = new FormattingNode(1);
        FormattingNode nodeWithInfo = new FormattingNode(1);
        nodeWithInfo.setFormatInfo(new FormatInfo(3, 5, true, false));
        return Stream.of(Arguments.of(nodeWithNullInfo, "Self‑comparison with null formatInfo must be true"), Arguments.of(nodeWithInfo, "Self‑comparison with equal non‑null formatInfo must be true"));
    }

    private static Stream<Arguments> provideDifferentInstanceSuperFalseScenarios() {
        // Different type → super.equals false
        FormattingNode a1 = new FormattingNode(1);
        // different type, both null formatInfo
        FormattingNode b1 = new FormattingNode(2);
        // Same type but we force super.equals false by using distinct subclass instances
        FormattingNode a2 = new FormattingNode(1);
        FormattingNode b2 = new FormattingNode(1);
        a2.setFormatInfo(new FormatInfo(0, 0, false, false));
        b2.setFormatInfo(new FormatInfo(0, 0, false, false));
        // One null formatInfo, the other non‑null
        FormattingNode a3 = new FormattingNode(1);
        FormattingNode b3 = new FormattingNode(1);
        a3.setFormatInfo(new FormatInfo(1, 1, true, false));
        return Stream.of(Arguments.of(a1, b1, "Different type → super.equals false, formatInfo irrelevant"), Arguments.of(a2, b2, "Same type but distinct instances → super.equals false, even though formatInfo equal"), Arguments.of(a3, b3, "One null formatInfo, one non‑null → super.equals false"));
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        FormattingNode node = new FormattingNode(1);
        assertTrue(node.equals(node), "An object must be equal to itself");
    }

    @Test
    void equals_null_returnsFalse() {
        FormattingNode node = new FormattingNode(1);
        assertFalse(node.equals(null), "Equals must return false when compared with null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        FormattingNode node = new FormattingNode(1);
        Object other = new Object();
        assertFalse(node.equals(other), "Equals must return false when compared with an object of another class");
    }

    @Test
    void equals_differentSuperProperties_returnsFalse() {
        // Node's equals (the super implementation) checks the `type` field.
        FormattingNode node1 = new FormattingNode(1);
        // different type
        FormattingNode node2 = new FormattingNode(2);
        assertFalse(node1.equals(node2), "If super.equals returns false, FormattingNode.equals must return false");
    }

    @Test
    void equals_sameSuperAndSameNonNullFormatInfo_returnsTrue() {
        FormattingNode node1 = new FormattingNode(1);
        FormattingNode node2 = new FormattingNode(1);
        FormatInfo fmt = new FormatInfo(0, 0, false, false);
        node1.setFormatInfo(fmt);
        // equal content
        node2.setFormatInfo(new FormatInfo(0, 0, false, false));
        assertTrue(node1.equals(node2), "Nodes with same type and equal non‑null FormatInfo must be equal");
    }

    @Test
    void equals_sameSuperOneNullFormatInfo_returnsFalse() {
        FormattingNode node1 = new FormattingNode(1);
        FormattingNode node2 = new FormattingNode(1);
        FormatInfo fmt = new FormatInfo(0, 0, false, false);
        node1.setFormatInfo(fmt);
        // node2.formatInfo stays null
        assertFalse(node1.equals(node2), "When one FormatInfo is null and the other is not, equals must return false");
    }

    @Test
    void equals_sameSuperBothNullFormatInfo_returnsTrue() {
        FormattingNode node1 = new FormattingNode(1);
        FormattingNode node2 = new FormattingNode(1);
        // both formatInfo are null by default
        assertTrue(node1.equals(node2), "Nodes with same type and both null FormatInfo must be equal");
    }

    @Test
    void equals_sameSuperDifferentNonNullFormatInfo_returnsFalse() {
        FormattingNode node1 = new FormattingNode(1);
        FormattingNode node2 = new FormattingNode(1);
        FormatInfo fmt1 = new FormatInfo(0, 0, false, false);
        // different content
        FormatInfo fmt2 = new FormatInfo(1, 2, true, false);
        node1.setFormatInfo(fmt1);
        node2.setFormatInfo(fmt2);
        assertFalse(node1.equals(node2), "Nodes with same type but different FormatInfo must not be equal");
    }

    /**
     * Group: Super equals false (different object types)
     * Verifies that for inputs where {@code super.equals} is expected to be false,
     * {@code FormattingNode.equals} returns false irrespective of the {@code instanceof}
     * or {@code formatInfo} checks.
     */
    @ParameterizedTest(name = "[{index}] other = {0}")
    @MethodSource("provideSuperEqualsFalseInputs")
    void equals_superEqualsFalse_returnsFalse(Object other) {
        FormattingNode node = new FormattingNode(1);
        assertFalse(node.equals(other), "When super.equals is false, FormattingNode.equals must return false");
    }

    /**
     * Group: Super equals true (same instance) – formatInfo handling
     * Two sub‑cases:
     *   a) formatInfo is null on both sides.
     *   b) formatInfo is a non‑null, equal object on both sides.
     */
    @ParameterizedTest(name = "[{index}] description = {1}")
    @MethodSource("provideSelfComparisonScenarios")
    void equals_selfComparison_returnsTrue(FormattingNode node, String description) {
        assertTrue(node.equals(node), description);
    }

    /**
     * Group: Different instances – super.equals false, formatInfo irrelevant
     * Even when {@code formatInfo} values match, if {@code super.equals} is false
     * the method must return false.
     */
    @ParameterizedTest(name = "[{index}] description = {2}")
    @MethodSource("provideDifferentInstanceSuperFalseScenarios")
    void equals_differentInstancesSuperFalse_returnsFalse(FormattingNode a, FormattingNode b, String description) {
        assertFalse(a.equals(b), description);
    }

    /**
     * Group: Super equals true (different instances) – formatInfo equal
     */
    @Test
    void equals_differentInstancesSuperTrue_formatInfoEqual_returnsTrue() {
        FormattingNode nodeA = createNode(1, new FormatInfo(2, 4, false, false));
        FormattingNode nodeB = createNode(1, new FormatInfo(2, 4, false, false));
        assertTrue(nodeA.equals(nodeB), "When super.equals is true and both FormatInfo objects are equal, equals must return true");
    }

    /**
     * Group: Super equals true (different instances) – formatInfo not equal
     */
    @Test
    void equals_differentInstancesSuperTrue_formatInfoNotEqual_returnsFalse() {
        FormattingNode nodeA = createNode(1, new FormatInfo(2, 4, false, false));
        FormattingNode nodeB = createNode(1, new FormatInfo(3, 5, true, false));
        assertFalse(nodeA.equals(nodeB), "When super.equals is true but FormatInfo differ, equals must return false");
    }

    /**
     * Group: Super equals true (different instances) – one formatInfo null
     */
    @Test
    void equals_differentInstancesSuperTrue_oneNullFormatInfo_returnsFalse() {
        FormattingNode nodeA = createNode(1, null);
        FormattingNode nodeB = createNode(1, new FormatInfo(1, 1, false, false));
        assertFalse(nodeA.equals(nodeB), "When super.equals is true and only one FormatInfo is null, equals must return false");
    }

    /**
     * Group: Super equals true (different instances) – both formatInfo null
     */
    @Test
    void equals_differentInstancesSuperTrue_bothNullFormatInfo_returnsTrue() {
        FormattingNode nodeA = createNode(1, null);
        FormattingNode nodeB = createNode(1, null);
        assertTrue(nodeA.equals(nodeB), "When super.equals is true and both FormatInfo are null, equals must return true");
    }

    /**
     * Group: Instance of subclass – instanceof handling
     */
    @Test
    void equals_subclassInstance_superEqualsFalse_returnsFalse() {
        // Anonymous subclass, different reference → super.equals false
        FormattingNode original = new FormattingNode(1);
        FormattingNode subNode = new FormattingNode(1) {
        };
        assertFalse(original.equals(subNode), "Subclass instance with different reference should yield false because super.equals is false");
    }

    @Test
    void equals_subclassInstance_sameState_superEqualsTrue_returnsTrue() {
        // Two distinct objects, one is a subclass, but they share the same Node state (type)
        FormattingNode original = new FormattingNode(1);
        FormattingNode subNodeSameState = new FormattingNode(1) {
        };
        assertTrue(original.equals(subNodeSameState), "Subclass instance with identical Node state should be considered equal (super.equals true, instanceof passes)");
    }

    /**
     * Group: FormatInfo equals contract – null safety
     */
    @Test
    void equals_bothFormatInfoExplicitlyNull_returnsTrue() {
        FormattingNode a = createNode(1, null);
        FormattingNode b = createNode(1, null);
        assertTrue(a.equals(b), "Both formatInfo explicitly set to null → equals must be true");
    }

    @Test
    void equals_sameFormatInfoReference_returnsTrue() {
        FormatInfo shared = new FormatInfo(7, 9, true, false);
        FormattingNode a = createNode(1, shared);
        // same reference
        FormattingNode b = createNode(1, shared);
        assertTrue(a.equals(b), "Both nodes reference the same FormatInfo instance → equals must be true");
    }
}
