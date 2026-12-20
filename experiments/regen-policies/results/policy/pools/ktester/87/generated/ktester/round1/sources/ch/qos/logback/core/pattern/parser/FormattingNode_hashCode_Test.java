package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.Mock;
// <-- added for Mockito.reset and other static helpers
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FormattingNode_hashCode_Test {

    private FormattingNode node;

    @Mock
    private FormatInfo mockFormatInfo;

    /**
     * Simple {@link FormatInfo} subclass with a deterministic {@code hashCode()} value.
     */
    private static final class FixedHashFormatInfo extends FormatInfo {

        private final int hash;

        FixedHashFormatInfo(int hash) {
            this.hash = hash;
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

    /**
     * {@link FormatInfo} subclass whose {@code hashCode()} throws a checked exception.
     */
    private static final class ExplodingFormatInfo extends FormatInfo {

        @Override
        public int hashCode() {
            throw new IllegalStateException("boom");
        }
    }

    /**
     * Helper subclass that exposes the {@code super.hashCode()} value for verification.
     */
    private static final class TestFormattingNode extends FormattingNode {

        TestFormattingNode(int type) {
            super(type);
        }

        int superHash() {
            return super.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The concrete type argument does not influence the hashCode logic.
        node = new FormattingNode(1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interference between tests
        reset(mockFormatInfo);
    }

    static Stream<Arguments> nonNullFormatInfoProvider() {
        // each Arguments supplies a single int – the hash value of the FormatInfo
        return Stream.of(Arguments.of(12_345), Arguments.of(0));
    }

    @Test
    void hashCode_returnsSuperHashWhenFormatInfoIsNull() {
        assertNull(node.getFormatInfo());
        int actual = node.hashCode();
        FormattingNode reference = new FormattingNode(1);
        int expected = reference.hashCode();
        assertEquals(expected, actual, "hashCode should equal the value produced by a node with a null formatInfo");
    }

    @Test
    void hashCode_incorporatesFormatInfoHashWhenNotNull() {
        // hash of the superclass part (independent of formatInfo)
        int superHash = new TestFormattingNode(1).superHash();
        FixedHashFormatInfo info = new FixedHashFormatInfo(42_007);
        node.setFormatInfo(info);
        assertNotNull(node.getFormatInfo());
        int actual = node.hashCode();
        int expected = 31 * superHash + info.hashCode();
        assertEquals(expected, actual, "hashCode should combine super hash and formatInfo hash as defined");
    }

    @Test
    void hashCode_changesWhenFormatInfoChanges() {
        FixedHashFormatInfo first = new FixedHashFormatInfo(100);
        node.setFormatInfo(first);
        int hashWithFirst = node.hashCode();
        FixedHashFormatInfo second = new FixedHashFormatInfo(200);
        node.setFormatInfo(second);
        int hashWithSecond = node.hashCode();
        assertNotEquals(hashWithFirst, hashWithSecond, "hashCode should reflect changes in the contained FormatInfo");
    }

    /**
     * Verify the exact formula when {@code formatInfo} is {@code null}.
     * Expected: result = 31 * superHash + 0
     */
    @Test
    void hashCode_nullFormatInfo_followsFormula() {
        TestFormattingNode testNode = new TestFormattingNode(1);
        // hash of the superclass part
        int superHash = testNode.superHash();
        // contract defined in FormattingNode: when formatInfo is null, hashCode == super.hashCode()
        int expected = superHash;
        // formatInfo is still null
        int actual = testNode.hashCode();
        assertEquals(expected, actual, "When formatInfo is null, hashCode should be equal to super.hashCode()");
    }

    /**
     * Parameterized test for non‑null {@code FormatInfo} with deterministic hash codes.
     */
    @ParameterizedTest(name = "[{index}] formatInfo.hashCode() = {0}")
    @MethodSource("nonNullFormatInfoProvider")
    void hashCode_nonNullFormatInfo_variousHashes(int formatInfoHash, int expectedMultiplier) {
        // hash of the superclass part (independent of formatInfo)
        int superHash = new TestFormattingNode(1).superHash();
        FixedHashFormatInfo info = new FixedHashFormatInfo(formatInfoHash);
        node.setFormatInfo(info);
        int actual = node.hashCode();
        int expected = 31 * superHash + formatInfoHash;
        assertEquals(expected, actual, "hashCode should equal 31 * superHash + formatInfo.hashCode()");
    }

    /**
     * Ensure that repeated invocations of {@code hashCode()} are deterministic.
     */
    @Test
    void hashCode_isDeterministic() {
        FixedHashFormatInfo info = new FixedHashFormatInfo(777);
        node.setFormatInfo(info);
        int first = node.hashCode();
        int second = node.hashCode();
        int third = node.hashCode();
        assertEquals(first, second, "hashCode should be deterministic (first vs second)");
        assertEquals(second, third, "hashCode should be deterministic (second vs third)");
    }

    /**
     * Two nodes with identical super state but different non‑null {@code FormatInfo}
     * instances must yield different hash codes.
     */
    @Test
    void hashCode_differentFormatInfoProduceDifferentHashes() {
        FormattingNode nodeA = new FormattingNode(1);
        FormattingNode nodeB = new FormattingNode(1);
        nodeA.setFormatInfo(new FixedHashFormatInfo(111));
        nodeB.setFormatInfo(new FixedHashFormatInfo(222));
        assertNotEquals(nodeA.hashCode(), nodeB.hashCode(), "Different FormatInfo hash codes should lead to different node hash codes");
    }

    /**
     * A node with {@code null} formatInfo must differ from a node with a non‑null formatInfo.
     */
    @Test
    void hashCode_nullVsNonNullFormatInfoDiffer() {
        FormattingNode nodeNull = new FormattingNode(1);
        FormattingNode nodeNonNull = new FormattingNode(1);
        nodeNonNull.setFormatInfo(new FixedHashFormatInfo(999));
        assertNotEquals(nodeNull.hashCode(), nodeNonNull.hashCode(), "A null formatInfo should produce a different hash than a non‑null formatInfo");
    }

    /**
     * Verify that equal nodes have identical hash codes (equals‑hashCode contract).
     */
    @Test
    void hashCode_equalsContract_hashedIdentically() {
        FormattingNode node1 = new FormattingNode(1);
        FormattingNode node2 = new FormattingNode(1);
        FixedHashFormatInfo sharedInfo = new FixedHashFormatInfo(555);
        node1.setFormatInfo(sharedInfo);
        node2.setFormatInfo(sharedInfo);
        // sanity check: the nodes should be equal according to their equals() implementation
        assertEquals(node1, node2, "Nodes with identical state and formatInfo should be equal");
        assertEquals(node1.hashCode(), node2.hashCode(), "Equal nodes must have identical hash codes");
    }

    /**
     * If {@code formatInfo.hashCode()} throws a runtime exception, it must propagate.
     */
    @Test
    void hashCode_propagatesExceptionFromFormatInfo() {
        ExplodingFormatInfo explodingInfo = new ExplodingFormatInfo();
        node.setFormatInfo(explodingInfo);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, node::hashCode, "Exception from formatInfo.hashCode() should propagate");
        assertEquals("boom", thrown.getMessage());
    }
}
