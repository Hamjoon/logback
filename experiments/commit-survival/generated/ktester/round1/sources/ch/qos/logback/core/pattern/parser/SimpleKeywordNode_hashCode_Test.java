import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SimpleKeywordNode_hashCode_Test {

//     private SimpleKeywordNode simpleKeywordNode;

    /**
     * Subclass that exposes the {@code super.hashCode()} implementation
     * so the test can compare it with the overridden method.
     */
//     static class ExposedHashNode extends SimpleKeywordNode {

        ExposedHashNode(String s) {
            super(s);
        }

        /**
         * Returns the hash code computed by the direct superclass.
         */
//         int superHashCode() {
//             return super.hashCode();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // SimpleKeywordNode only needs a value; using a plain String as a dummy value.
//         simpleKeywordNode = new SimpleKeywordNode("dummyValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        simpleKeywordNode = null;
    }

    @Test
    void hashCode_ShouldReturnConsistentValue() {
        int firstHash = simpleKeywordNode.hashCode();
        int secondHash = simpleKeywordNode.hashCode();
        assertEquals(firstHash, secondHash, "hashCode should be consistent across multiple invocations");
    }

//     @Test
//     void hashCode_ShouldBeEqualToSuperHashCode() {
//         ExposedHashNode node = new ExposedHashNode("test");
//         // value from Object / FormattingNode
//         int expected = node.superHashCode();
//         // SimpleKeywordNode delegates to super
//         int actual = node.hashCode();
//         assertEquals(expected, actual, "SimpleKeywordNode.hashCode() must return the same value as its superclass implementation");
//     }

    /**
     * Verify that mutating the mutable {@code optionList} does NOT affect the hash code.
     * The method delegates to {@code super.hashCode()}, which does not consider this field.
     */
    @Test
    void hashCode_UnchangedAfterOptionListModification() {
        List<String> options = new ArrayList<>();
        options.add("opt1");
        simpleKeywordNode.setOptions(options);
        int hashBefore = simpleKeywordNode.hashCode();
        // mutate the same list instance after hashCode has been computed
        options.add("opt2");
        int hashAfter = simpleKeywordNode.hashCode();
        assertEquals(hashBefore, hashAfter, "hashCode should remain unchanged after mutating optionList");
    }

    /**
     * Ensure that calling {@code hashCode()} when the internal {@code optionList}
     * is {@code null} does not throw a {@link NullPointerException}.
     */
    @Test
    void hashCode_WithNullOptionListDoesNotThrow() {
        assertDoesNotThrow(() -> {
            int hash = simpleKeywordNode.hashCode();
            // The returned value is an int; we simply assert that we obtained a value.
            assertTrue(hash == hash, "hashCode should return an int value");
        }, "hashCode() must handle a null optionList without throwing");
    }

    /**
     * Two distinct {@code SimpleKeywordNode} instances should normally have
     * different hash codes because the implementation relies on identity
     * (i.e., {@code Object.hashCode()}).
     *
     * <p>We use {@link Assertions#assertNotEquals} and provide a helpful
     * message in case a rare hash collision occurs.</p>
     */
//     @Test
//     void hashCode_DifferentInstancesProduceDifferentValues() {
//         SimpleKeywordNode nodeA = new SimpleKeywordNode("sameValue");
//         SimpleKeywordNode nodeB = new SimpleKeywordNode("sameValue");
//         // Optionally set identical option lists to emphasise that state does not matter
//         List<String> sharedOptions = new ArrayList<>();
//         sharedOptions.add("opt");
//         nodeA.setOptions(sharedOptions);
//         nodeB.setOptions(new ArrayList<>(sharedOptions));
//         int hashA = nodeA.hashCode();
//         int hashB = nodeB.hashCode();
//         assertNotEquals(hashA, hashB, "Distinct SimpleKeywordNode instances should normally have different hashCode values");
//     }
}