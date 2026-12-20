package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SimpleKeywordNode_equals_Test {

    /**
     * A {@link java.util.ArrayList} that throws a {@link RuntimeException}
     * from its {@code equals} method. This helps us verify that
     * {@link SimpleKeywordNode#equals(Object)} does not catch unexpected
     * exceptions coming from the {@code optionList}.
     *
     * @param <E> element type
     */
    private static class ThrowingList<E> extends ArrayList<E> {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Intentional exception from ThrowingList.equals");
        }
    }

    @Test
    void equalsSameInstance_returnsTrue() {
        SimpleKeywordNode node = new SimpleKeywordNode("value");
        Assertions.assertTrue(node.equals(node), "An object must be equal to itself");
    }

    @Test
    void equalsNull_returnsFalse() {
        SimpleKeywordNode node = new SimpleKeywordNode("value");
        assertFalse(node.equals(null), "An object must not be equal to null");
    }

    @Test
    void equalsDifferentClass_returnsFalse() {
        SimpleKeywordNode node = new SimpleKeywordNode("value");
        Object other = new Object();
        Assertions.assertFalse(node.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    void superEqualsReturnsFalse_dueToDifferentValue_returnsFalse() {
        SimpleKeywordNode node1 = new SimpleKeywordNode("value1");
        // different underlying value
        SimpleKeywordNode node2 = new SimpleKeywordNode("value2");
        Assertions.assertFalse(node1.equals(node2), "Different underlying values should make equals return false");
    }

    @Test
    void bothOptionListsNull_returnsTrue() {
        SimpleKeywordNode node1 = new SimpleKeywordNode("value");
        SimpleKeywordNode node2 = new SimpleKeywordNode("value");
        // optionList is null by default for both nodes
        Assertions.assertTrue(node1.equals(node2), "Both optionList null should be considered equal");
    }

    @Test
    void equalOptionLists_returnsTrue() {
        SimpleKeywordNode node1 = new SimpleKeywordNode("value");
        SimpleKeywordNode node2 = new SimpleKeywordNode("value");
        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");
        node1.setOptions(opts);
        // Create a separate list with the same content to ensure equals works on content, not identity
        List<String> optsCopy = new ArrayList<>(opts);
        node2.setOptions(optsCopy);
        Assertions.assertTrue(node1.equals(node2), "Nodes with equal option lists should be equal");
    }

    @Test
    void differentOptionLists_returnsFalse() {
        SimpleKeywordNode node1 = new SimpleKeywordNode("value");
        SimpleKeywordNode node2 = new SimpleKeywordNode("value");
        List<String> opts1 = new ArrayList<>();
        opts1.add("opt1");
        node1.setOptions(opts1);
        List<String> opts2 = new ArrayList<>();
        // different content
        opts2.add("opt2");
        node2.setOptions(opts2);
        Assertions.assertFalse(node1.equals(node2), "Nodes with different option lists should not be equal");
    }

    @Test
    void oneOptionListNull_otherNotNull_returnsFalse() {
        SimpleKeywordNode node1 = new SimpleKeywordNode("value");
        SimpleKeywordNode node2 = new SimpleKeywordNode("value");
        List<String> opts = new ArrayList<>();
        opts.add("opt");
        // node1 still has null optionList
        node2.setOptions(opts);
        Assertions.assertFalse(node1.equals(node2), "A null optionList and a non‑null optionList should not be equal");
    }

    @Test
    void equalsNull_propagatesNullPointerException() {
        SimpleKeywordNode node = new SimpleKeywordNode("value");
        // According to the contract of the superclass, super.equals(null) throws NPE.
        Assertions.assertThrows(NullPointerException.class, () -> node.equals(null), "Calling equals(null) should propagate NullPointerException from the superclass");
    }

    /**
     * The superclass {@code FormattingNode#equals(Object)} is expected to throw a
     * {@link NullPointerException} when the argument is {@code null}. This test
     * verifies that {@link SimpleKeywordNode#equals(Object)} does not swallow the
     * exception but propagates it.
     */
    @Test
    void testEquals_NullArgument_ThrowsException() {
        SimpleKeywordNode node = new SimpleKeywordNode("value");
        Assertions.assertThrows(NullPointerException.class, () -> node.equals(null), "Calling equals(null) should propagate NullPointerException from the superclass implementation");
    }

    /**
     * A custom {@code List} implementation whose {@code equals} method deliberately
     * throws a {@link RuntimeException}. When such a list is used as the
     * {@code optionList} of a {@code SimpleKeywordNode}, invoking {@code equals}
     * on another node must propagate that exception.
     */
    @Test
    void testEquals_OptionListEqualsThrows_PropagatesException() {
        // Arrange: nodeA has a throwing list, nodeB has a regular list (or null)
        SimpleKeywordNode nodeA = new SimpleKeywordNode("value");
        SimpleKeywordNode nodeB = new SimpleKeywordNode("value");
        List<String> throwingList = new ThrowingList<>();
        nodeA.setOptions(throwingList);
        List<String> normalList = new ArrayList<>();
        normalList.add("any");
        nodeB.setOptions(normalList);
        // Act & Assert: the RuntimeException from ThrowingList.equals must bubble up
        Assertions.assertThrows(RuntimeException.class, () -> nodeA.equals(nodeB), "When optionList.equals throws, SimpleKeywordNode.equals should propagate the RuntimeException");
    }
}
