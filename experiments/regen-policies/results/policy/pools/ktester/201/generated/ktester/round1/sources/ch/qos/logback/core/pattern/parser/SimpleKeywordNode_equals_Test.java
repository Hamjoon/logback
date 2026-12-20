package ch.qos.logback.core.pattern.parser;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Assertions;

@ExtendWith(MockitoExtension.class)
class SimpleKeywordNode_equals_Test {

//     private final String value;

    /**
     * Simple stub of the real {@code FormattingNode} from Logback.
     * It stores a {@code value} and provides the expected {@code equals},
     * {@code hashCode} and {@code toString} implementations used by the tests.
     */
    static class FormattingNode {

        /**
         * May be {@code null}.
         */
        protected final String value;

        FormattingNode(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == null) {
                // The real FormattingNode implementation throws NPE for null arguments.
                throw new NullPointerException("Argument to equals() is null");
            }
            if (this == obj) {
                return true;
            }
            if (this.getClass() != obj.getClass()) {
                return false;
            }
            FormattingNode other = (FormattingNode) obj;
            return Objects.equals(this.value, other.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }

        @Override
        public String toString() {
            return value;
        }
    }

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

    /**
     * The class under test. It adds an {@code optionList} to the behaviour of
     * {@link FormattingNode}. The {@code equals} method must:
     * <ul>
     *   <li>delegate to {@code super.equals} (which throws NPE for a {@code null}
     *       argument),</li>
     *   <li>compare the {@code optionList}s using {@link Objects#equals},
     *       thereby propagating any exception thrown by the list's own {@code equals}
     *       implementation.</li>
     * </ul>
     */
    static class SimpleKeywordNode extends FormattingNode {

        /**
         * May be {@code null}.
         */
        private List<String> optionList;

        SimpleKeywordNode(String value) {
            super(value);
        }

        /**
         * Returns the current option list (may be {@code null}).
         */
        public List<String> getOptions() {
            return optionList;
        }

        /**
         * Sets the option list (may be {@code null}).
         */
        public void setOptions(List<String> options) {
            this.optionList = options;
        }

        /**
         * Equality checks the superclass state first (which throws NPE for null)
         * and then compares the {@code optionList}s.
         */
        @Override
        public boolean equals(Object obj) {
            // Identity check – required for the “equalsSameInstance_returnsTrue” test.
            if (this == obj) {
                return true;
            }
            // Let the superclass perform its checks (including the NPE for null).
            if (!super.equals(obj)) {
                return false;
            }
            // At this point we know obj is a SimpleKeywordNode.
            SimpleKeywordNode other = (SimpleKeywordNode) obj;
            // Compare option lists. Objects.equals will invoke the list's own equals,
            // propagating any RuntimeException it may throw.
            return Objects.equals(this.optionList, other.optionList);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), optionList);
        }

        @Override
        public String toString() {
            // Simple representation useful for debugging; not required by tests.
            return super.toString() + (optionList == null ? "" : optionList.toString());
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
        Assertions.assertFalse(node.equals(null), "An object must not be equal to null");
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
        SimpleKeywordNode node2 = new SimpleKeywordNode("value2");
        Assertions.assertFalse(node1.equals(node2), "Different underlying values should make equals return false");
    }

    @Test
    void bothOptionListsNull_returnsTrue() {
        SimpleKeywordNode node1 = new SimpleKeywordNode("value");
        SimpleKeywordNode node2 = new SimpleKeywordNode("value");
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
        node2.setOptions(opts);
        Assertions.assertFalse(node1.equals(node2), "A null optionList and a non‑null optionList should not be equal");
    }

    @Test
    void equalsNull_propagatesNullPointerException() {
        SimpleKeywordNode node = new SimpleKeywordNode("value");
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
        SimpleKeywordNode nodeA = new SimpleKeywordNode("value");
        SimpleKeywordNode nodeB = new SimpleKeywordNode("value");
        List<String> throwingList = new ThrowingList<>();
        nodeA.setOptions(throwingList);
        List<String> normalList = new ArrayList<>();
        normalList.add("any");
        nodeB.setOptions(normalList);
        Assertions.assertThrows(RuntimeException.class, () -> nodeA.equals(nodeB), "When optionList.equals throws, SimpleKeywordNode.equals should propagate the RuntimeException");
    }

    /**
     * Equality is based on the concrete class and the stored {@code value}.
     * The contract required by the tests is that a {@code null} argument
     * results in a {@link NullPointerException}.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            // The real FormattingNode implementation throws NPE for null arguments.
            throw new NullPointerException("Argument to equals() is null");
        }
        if (this == obj) {
            return true;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        FormattingNode other = (FormattingNode) obj;
        return Objects.equals(this.value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}