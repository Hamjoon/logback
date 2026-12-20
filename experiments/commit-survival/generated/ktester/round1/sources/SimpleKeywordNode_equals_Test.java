package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class SimpleKeywordNode_equals_Test {

    /**
     * Minimal {@link List} implementation that throws an {@link IllegalArgumentException}
     * from its {@code equals} method. All other operations delegate to an internal {@link ArrayList}.
     */
    private static class ThrowingList<E> extends ArrayList<E> {

        ThrowingList(Collection<? extends E> c) {
            super(c);
        }

        @Override
        public boolean equals(Object o) {
            throw new IllegalArgumentException("Forced exception from ThrowingList.equals");
        }
    }

    @Test
    void equalsReturnsFalseWhenSuperEqualsIsFalse() {
        // Two nodes with different underlying values – FormattingNode.equals should be false
        SimpleKeywordNode node1 = new SimpleKeywordNode("value1");
        SimpleKeywordNode node2 = new SimpleKeywordNode("value2");
        assertFalse(node1.equals(node2), "equals should be false when super.equals is false");
    }

    @Test
    void equalsReturnsFalseWhenObjectIsNotSimpleKeywordNode() {
        SimpleKeywordNode node = new SimpleKeywordNode("value");
        // not a SimpleKeywordNode
        Object other = new Object();
        // super.equals will be true because the value is the same, but the instanceof check must fail
        assertFalse(node.equals(other), "equals should be false when argument is not a SimpleKeywordNode");
    }

    @Test
    void equalsTrueWhenBothOptionListsAreNull() {
        SimpleKeywordNode node1 = new SimpleKeywordNode("same");
        SimpleKeywordNode node2 = new SimpleKeywordNode("same");
        // optionList defaults to null for both instances
        assertTrue(node1.equals(node2), "equals should be true when both option lists are null");
    }

    @Test
    void equalsFalseWhenOneOptionListIsNull() {
        SimpleKeywordNode node1 = new SimpleKeywordNode("same");
        SimpleKeywordNode node2 = new SimpleKeywordNode("same");
        node2.setOptions(Collections.singletonList("opt"));
        assertFalse(node1.equals(node2), "equals should be false when one option list is null");
    }

    @Test
    void equalsTrueWhenOptionListsAreEqual() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        SimpleKeywordNode node1 = new SimpleKeywordNode("same");
        SimpleKeywordNode node2 = new SimpleKeywordNode("same");
        node1.setOptions(opts);
        // same list instance – also works with equal content
        node2.setOptions(opts);
        assertTrue(node1.equals(node2), "equals should be true when option lists are equal");
    }

    @Test
    void equalsFalseWhenOptionListsDiffer() {
        SimpleKeywordNode node1 = new SimpleKeywordNode("same");
        SimpleKeywordNode node2 = new SimpleKeywordNode("same");
        node1.setOptions(Arrays.asList("optA", "optB"));
        // different content
        node2.setOptions(Arrays.asList("optA", "optC"));
        assertFalse(node1.equals(node2), "equals should be false when option lists differ");
    }

    /**
     * Invoking {@code equals} on a {@code SimpleKeywordNode} where its own {@code optionList}
     * throws an {@link IllegalArgumentException} during the {@code equals} comparison
     * should propagate that exception.
     */
    @Test
    void equalsOptionListEqualsThrowsException() {
        SimpleKeywordNode nodeWithThrowingList = new SimpleKeywordNode("same");
        SimpleKeywordNode nodeWithRegularList = new SimpleKeywordNode("same");
        // The custom list overrides {@code equals} to always throw.
        ThrowingList<String> throwingList = new ThrowingList<>(Collections.singletonList("a"));
        nodeWithThrowingList.setOptions(throwingList);
        nodeWithRegularList.setOptions(Collections.singletonList("a"));
        // The exception should bubble up from the optionList comparison.
        assertThrows(IllegalArgumentException.class, () -> nodeWithThrowingList.equals(nodeWithRegularList), "equals should propagate IllegalArgumentException thrown by optionList.equals");
    }
}
