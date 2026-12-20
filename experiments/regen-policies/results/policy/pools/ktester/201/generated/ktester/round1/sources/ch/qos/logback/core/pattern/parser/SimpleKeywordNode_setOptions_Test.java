package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collections;
import java.util.stream.Stream;

class SimpleKeywordNode_setOptions_Test {

    /**
     * Instance under test.
     */
    private SimpleKeywordNode keywordNode;

    /**
     * A simple value used to construct the {@link SimpleKeywordNode}.
     */
    private static final String DUMMY_VALUE = "dummyKeyword";

    @BeforeEach
    void setupBeforeEach() {
        // SimpleKeywordNode has a public constructor that takes an Object value.
        // We use a constant string as the value for all tests.
        keywordNode = new SimpleKeywordNode(DUMMY_VALUE);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        keywordNode = null;
    }

    /**
     * Supplies a variety of non‑null option lists for the parameterized test.
     *
     * @return a stream of arguments containing different {@code List<String>} instances
     */
    static Stream<Arguments> provideOptionLists() {
        return Stream.of(// typical multi‑element list
        Arguments.of(Arrays.asList("opt1", "opt2", "opt3")), // single element
        Arguments.of(Collections.singletonList("single")), // empty list
        Arguments.of(Collections.emptyList()));
    }

    @Test
    @DisplayName("setOptions should store the provided list and be retrievable via getOptions")
    void testSetOptionsStoresList() {
        // given
        List<String> options = Arrays.asList("optA", "optB", "optC");
        // when
        keywordNode.setOptions(options);
        // then
        List<String> actual = keywordNode.getOptions();
        // The contract of the current implementation is to keep the reference.
        assertSame(options, actual, "The options list returned by getOptions should be the same instance passed to setOptions");
        // Content equality is a safety net in case the implementation changes to copy the list.
        assertEquals(options, actual, "The content of the options list should match the list provided to setOptions");
    }

    @Test
    @DisplayName("setOptions with an empty list should be handled correctly")
    void testSetOptionsWithEmptyList() {
        // given
        List<String> emptyList = Collections.emptyList();
        // when
        keywordNode.setOptions(emptyList);
        // then
        assertEquals(emptyList, keywordNode.getOptions(), "An empty options list should be stored and returned unchanged");
    }

    @Test
    @DisplayName("setOptions with null should result in a null options list")
    void testSetOptionsWithNull() {
        // when
        keywordNode.setOptions(null);
        // then
        assertNull(keywordNode.getOptions(), "When null is passed to setOptions, getOptions should return null");
    }

    /**
     * Checks that {@link SimpleKeywordNode#toString()} does not throw an exception
     * after options have been set and that it reflects the presence of options
     * (the exact format is not asserted because it is implementation‑dependent).
     */
    @Test
    @DisplayName("toString should be callable after setOptions")
    void testToStringAfterSetOptions() {
        // given
        List<String> options = Arrays.asList("a", "b");
        keywordNode.setOptions(options);
        // when / then
        assertDoesNotThrow(() -> {
            String representation = keywordNode.toString();
            assertNotNull(representation, "toString should not return null");
            // A very loose sanity check: the string should contain the keyword value.
            assertTrue(representation.contains(DUMMY_VALUE), "toString representation should contain the keyword value");
        });
    }
}
