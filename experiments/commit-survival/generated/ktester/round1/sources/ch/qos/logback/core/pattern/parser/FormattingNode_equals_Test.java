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
     * Supplies the test data extracted from the JSON document.
     *
     * <p>All cases are built using the public API; no reflection is required
     * because {@code FormattingNode} exposes a setter for {@code formatInfo}.</p>
     */
    static Stream<Arguments> equalsTestCases() {
        // Helper to create a FormattingNode with a given “type” (the int ctor argument
        // mirrors the original library – we assume it exists).
        java.util.function.Function<Integer, FormattingNode> nodeFactory = type -> new FormattingNode(type);
        // 1. Super equals false – two distinct nodes (different type → super.equals false)
        FormattingNode superFalseNode1 = nodeFactory.apply(1);
        FormattingNode superFalseNode2 = nodeFactory.apply(2);
        Arguments case1 = Arguments.of("Super equals false – distinct nodes with different type", superFalseNode1, superFalseNode2, false);
        // 2. Same instance, no formatInfo
        FormattingNode sameInstanceNoInfo = nodeFactory.apply(3);
        Arguments case2 = Arguments.of("Same instance, no formatInfo – should be true", sameInstanceNoInfo, sameInstanceNoInfo, true);
        // 3. Same instance, with formatInfo
        FormattingNode sameInstanceWithInfo = nodeFactory.apply(4);
        sameInstanceWithInfo.setFormatInfo(new FormatInfo(1, 2, true, false));
        Arguments case3 = Arguments.of("Same instance, with formatInfo – should be true", sameInstanceWithInfo, sameInstanceWithInfo, true);
        // 4. Null argument
        FormattingNode nodeForNull = nodeFactory.apply(5);
        Arguments case4 = Arguments.of("Null argument – should be false", nodeForNull, null, false);
        // 5. Different class instance
        FormattingNode nodeForOtherClass = nodeFactory.apply(6);
        Object otherClassInstance = new Object();
        Arguments case5 = Arguments.of("Argument of unrelated class – should be false", nodeForOtherClass, otherClassInstance, false);
        // 6. Different FormattingNode instance, formatInfo null vs non‑null (super.equals false)
        FormattingNode nodeA = nodeFactory.apply(7);
        FormattingNode nodeB = nodeFactory.apply(8);
        nodeB.setFormatInfo(new FormatInfo(3, 4, false, false));
        Arguments case6 = Arguments.of("Different FormattingNode instances, super.equals false – should be false", nodeA, nodeB, false);
        return Stream.of(case1, case2, case3, case4, case5, case6);
    }

    /**
     * When the super implementation of {@code equals} returns {@code false}
     * the method must return {@code false} without checking {@code formatInfo}.
     */
    @Test
    void equals_returnsFalse_whenSuperEqualsIsFalse() {
        // two nodes with different “type” values – super.equals will be false
        FormattingNode node1 = new FormattingNode(1);
        FormattingNode node2 = new FormattingNode(2);
        assertFalse(node1.equals(node2), "equals should be false when super.equals is false");
    }

    /**
     * When the argument is not a {@link FormattingNode} the method must return {@code false}.
     */
    @Test
    void equals_returnsFalse_whenArgumentIsNotFormattingNode() {
        FormattingNode node = new FormattingNode(1);
        Object notANode = new Object();
        // super.equals will be false (different class), but we still assert the contract
        assertFalse(node.equals(notANode), "equals should be false for non‑FormattingNode argument");
    }

    /**
     * Both nodes have {@code null} formatInfo – after super.equals succeeds the method
     * should return {@code true}.
     */
    @Test
    void equals_returnsTrue_whenBothFormatInfoAreNull() {
        FormattingNode node1 = new FormattingNode(1);
        // same type → super.equals true
        FormattingNode node2 = new FormattingNode(1);
        // formatInfo is null by default
        assertTrue(node1.equals(node2), "equals should be true when both formatInfo are null");
    }

    /**
     * Both nodes have equal, non‑null {@link FormatInfo} – the method must return {@code true}.
     */
    @Test
    void equals_returnsTrue_whenFormatInfoAreEqual() {
        FormattingNode node1 = new FormattingNode(1);
        FormattingNode node2 = new FormattingNode(1);
        FormatInfo fi = new FormatInfo(2, 5, true, false);
        node1.setFormatInfo(fi);
        // a distinct but equal instance
        node2.setFormatInfo(new FormatInfo(2, 5, true, false));
        assertTrue(node1.equals(node2), "equals should be true when formatInfo objects are equal");
    }

    /**
     * Both nodes have non‑null {@link FormatInfo} that are not equal – the method must return {@code false}.
     */
    @Test
    void equals_returnsFalse_whenFormatInfoDiffer() {
        FormattingNode node1 = new FormattingNode(1);
        FormattingNode node2 = new FormattingNode(1);
        node1.setFormatInfo(new FormatInfo(2, 5, true, false));
        // different “min” value
        node2.setFormatInfo(new FormatInfo(3, 5, true, false));
        assertFalse(node1.equals(node2), "equals should be false when formatInfo objects differ");
    }

    /**
     * One node has a null formatInfo while the other has a non‑null formatInfo – the method must return {@code false}.
     */
    @Test
    void equals_returnsFalse_whenOneFormatInfoIsNull() {
        FormattingNode nodeWithNull = new FormattingNode(1);
        FormattingNode nodeWithInfo = new FormattingNode(1);
        nodeWithInfo.setFormatInfo(new FormatInfo(1, 2, false, false));
        assertFalse(nodeWithNull.equals(nodeWithInfo), "equals should be false when only one formatInfo is null");
        assertFalse(nodeWithInfo.equals(nodeWithNull), "equals should be false when only one formatInfo is null (symmetry)");
    }

    /**
     * Executes the scenarios described in the supplied JSON.  Each
     * {@code Arguments} entry corresponds to one test case.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("equalsTestCases")
    void equals_parameterized(String description, FormattingNode subject, Object argument, boolean expected) {
        boolean actual = subject.equals(argument);
        assertEquals(expected, actual, description);
    }
}
