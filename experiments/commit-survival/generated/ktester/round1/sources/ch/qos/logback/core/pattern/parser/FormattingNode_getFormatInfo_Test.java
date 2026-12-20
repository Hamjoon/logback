package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FormattingNode_getFormatInfo_Test {

    private FormattingNode node;

    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Use a simple node type; any valid type constant works (e.g., Node.LITERAL)
        node = new FormattingNode(Node.LITERAL);
        // FormatInfo has only (int min, int max) constructors in this version
        formatInfo = new FormatInfo(1, 2);
    }

    @AfterEach
    void teardownAfterEach() {
        node = null;
        formatInfo = null;
    }

    /**
     * Supplies sequences of FormatInfo objects to be set on the node and the
     *  expected final value after the whole sequence.
     */
    private static Stream<Arguments> provideFormatInfoSequences() {
        FormatInfo fi1 = new FormatInfo(1, 1);
        FormatInfo fi2 = new FormatInfo(2, 2);
        return Stream.of(// 1) set null only → expect null
        Arguments.of("Set null only", new FormatInfo[] { null }, null), // 2) set non‑null then null → expect null
        Arguments.of("Set non‑null then null", new FormatInfo[] { fi1, null }, null), // 3) set non‑null twice → expect second instance
        Arguments.of("Set two distinct non‑null values", new FormatInfo[] { fi1, fi2 }, fi2), // 4) set null, then non‑null → expect non‑null
        Arguments.of("Set null then non‑null", new FormatInfo[] { null, fi1 }, fi1));
    }

    @Test
    @DisplayName("getFormatInfo() returns the FormatInfo that was set via setFormatInfo()")
    void getFormatInfo_returnsSetValue() {
        // given
        node.setFormatInfo(formatInfo);
        // when
        FormatInfo result = node.getFormatInfo();
        // then
        assertSame(formatInfo, result, "The FormatInfo returned by getFormatInfo() should be the same instance that was set");
    }

    @Test
    @DisplayName("getFormatInfo() returns null when no FormatInfo has been set")
    void getFormatInfo_returnsNullWhenNotSet() {
        // given – node created in @BeforeEach, no setFormatInfo() call
        // when
        FormatInfo result = node.getFormatInfo();
        // then
        assertNull(result, "The default value of formatInfo should be null when not set");
    }

    @Test
    @DisplayName("setFormatInfo(null) clears the stored FormatInfo")
    void setFormatInfo_nullClearsField() {
        // given
        node.setFormatInfo(formatInfo);
        assertNotNull(node.getFormatInfo(), "Pre‑condition: formatInfo should be set");
        // when
        node.setFormatInfo(null);
        // then
        assertNull(node.getFormatInfo(), "After setting null, getFormatInfo() must return null, indicating the field was cleared");
    }

    @Test
    @DisplayName("Mutating the returned FormatInfo is reflected in subsequent calls")
    void getFormatInfo_mutationIsReflected() {
        // given
        node.setFormatInfo(formatInfo);
        FormatInfo first = node.getFormatInfo();
        assertSame(formatInfo, first, "Returned instance should be the same as the one set");
        // when – mutate the returned object (only leftPad is mutable in this version)
        first.setLeftPad(true);
        // then – a new call should see the mutated state
        FormatInfo second = node.getFormatInfo();
        assertSame(first, second, "The stored reference should still be the same object");
        assertTrue(second.isLeftPad(), "Mutation of leftPad should be visible");
    }

    @Test
    @DisplayName("The most recent FormatInfo set is returned")
    void setFormatInfo_multipleCalls_returnsLatest() {
        // given
        FormatInfo firstInfo = new FormatInfo(1, 2);
        FormatInfo secondInfo = new FormatInfo(3, 4);
        node.setFormatInfo(firstInfo);
        assertSame(firstInfo, node.getFormatInfo(), "First set should be returned");
        // when
        node.setFormatInfo(secondInfo);
        // then
        assertSame(secondInfo, node.getFormatInfo(), "After a second setFormatInfo call, the getter must return the latest instance");
    }

    @Test
    @DisplayName("Two distinct FormattingNode instances keep independent FormatInfo")
    void multipleNodes_independentState() {
        // given
        FormattingNode nodeA = new FormattingNode(Node.LITERAL);
        FormattingNode nodeB = new FormattingNode(Node.LITERAL);
        FormatInfo infoA = new FormatInfo(5, 6);
        FormatInfo infoB = new FormatInfo(7, 8);
        nodeA.setFormatInfo(infoA);
        nodeB.setFormatInfo(infoB);
        // when / then
        assertSame(infoA, nodeA.getFormatInfo(), "Node A should return its own FormatInfo instance");
        assertSame(infoB, nodeB.getFormatInfo(), "Node B should return its own FormatInfo instance");
        assertNotSame(nodeA.getFormatInfo(), nodeB.getFormatInfo(), "Instances must not share the same FormatInfo reference");
    }

    @Test
    @DisplayName("Mutating the second FormatInfo after replacement is reflected")
    void replaceAndMutateSecondFormatInfo() {
        // given
        FormatInfo first = new FormatInfo(1, 1);
        FormatInfo second = new FormatInfo(2, 2);
        node.setFormatInfo(first);
        // replace
        node.setFormatInfo(second);
        // when – mutate the second object (only leftPad is mutable)
        second.setLeftPad(true);
        // then
        FormatInfo retrieved = node.getFormatInfo();
        assertSame(second, retrieved, "Getter should return the second (latest) instance");
        assertTrue(retrieved.isLeftPad(), "Mutation of leftPad should be visible");
    }

    @Test
    @DisplayName("Repeated calls to getFormatInfo on a fresh node always return null")
    void repeatedCallsOnFreshNode_alwaysNull() {
        // given – a fresh node created in @BeforeEach, no setFormatInfo called
        // when / then
        assertNull(node.getFormatInfo(), "First call should return null");
        assertNull(node.getFormatInfo(), "Second call should also return null");
        assertNull(node.getFormatInfo(), "Third call should still return null");
    }

    /* -----------------------------------------------------------------------
     * Parameterized test covering a combination of set‑null, set‑non‑null,
     * and mutation scenarios. This demonstrates the use of @MethodSource
     * while keeping each assertion readable.
     * ----------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideFormatInfoSequences")
    @DisplayName("Sequence based tests for setFormatInfo/getFormatInfo")
    void sequenceBasedTests(String description, FormatInfo[] sequence, FormatInfo expectedFinal) {
        // Apply the sequence of setFormatInfo calls
        for (FormatInfo fi : sequence) {
            node.setFormatInfo(fi);
        }
        // Retrieve the result
        FormatInfo result = node.getFormatInfo();
        // Verify reference equality (or null) as dictated by the test data
        if (expectedFinal == null) {
            assertNull(result, description);
        } else {
            assertSame(expectedFinal, result, description);
        }
    }
}
