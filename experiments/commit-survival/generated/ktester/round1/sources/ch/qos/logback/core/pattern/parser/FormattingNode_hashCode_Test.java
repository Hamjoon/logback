import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FormattingNode_hashCode_Test {

    /**
     * Subclass that forces {@code super.hashCode()} to throw an exception.
     * This allows us to test the propagation behaviour without needing to mock the
     * concrete {@code Node} class.
     */
//     class BadSuperHashFormattingNode extends FormattingNode {

        BadSuperHashFormattingNode(int type) {
            super(type);
        }

//         @Override
//         public int hashCode() {
//             // Simulate a failure in the call to Node.hashCode()
//             throw new RuntimeException("super hashCode failure");
//         }
    }

    /**
     * When {@code formatInfo} is {@code null} the {@code hashCode()}
     * implementation should delegate to {@code super.hashCode()} only.
     */
//     @Test
//     void hashCode_withoutFormatInfo_returnsSuperHashCode() {
//         // given
//         FormattingNode node = new FormattingNode(1);
//         // when
//         int actualHash = node.hashCode();
//         // then – create a second node with the same state and compare
//         FormattingNode anotherNode = new FormattingNode(1);
//         Assertions.assertEquals(anotherNode.hashCode(), actualHash, "hashCode should equal super.hashCode() when formatInfo is null");
//     }

    /**
     * When {@code formatInfo} is non‑null the hash code must be
     * {@code 31 * superHash + formatInfo.hashCode()}.
     */
//     @Test
//     void hashCode_withFormatInfo_combinesSuperAndFormatInfo(@Mock FormatInfo mockFormatInfo) {
//         // given
//         FormattingNode node = new FormattingNode(2);
//         int formatInfoHash = 123456;
//         when(mockFormatInfo.hashCode()).thenReturn(formatInfoHash);
//         node.setFormatInfo(mockFormatInfo);
//         // compute expected hash using the same algorithm as the implementation
//         FormattingNode nodeWithoutInfo = new FormattingNode(2);
//         int superHash = nodeWithoutInfo.hashCode();
//         int expectedHash = (31 * superHash) + formatInfoHash;
//         // when
//         int actualHash = node.hashCode();
//         // then
//         Assertions.assertEquals(expectedHash, actualHash, "hashCode should combine super hash and formatInfo hash when formatInfo is present");
//     }

    /**
     * If {@code formatInfo.hashCode()} throws a {@link RuntimeException},
     * {@code FormattingNode.hashCode()} must let that exception propagate.
     */
//     @Test
//     void hashCode_whenFormatInfoHashCodeThrows_propagatesException(@Mock FormatInfo mockFormatInfo) {
//         // given
//         FormattingNode node = new FormattingNode(3);
//         RuntimeException formatInfoException = new RuntimeException("formatInfo hashCode failure");
//         when(mockFormatInfo.hashCode()).thenThrow(formatInfoException);
//         node.setFormatInfo(mockFormatInfo);
//         // when / then
//         RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, node::hashCode, "hashCode should propagate RuntimeException from formatInfo.hashCode()");
//         Assertions.assertSame(formatInfoException, thrown, "The propagated exception must be the exact one thrown by formatInfo.hashCode()");
//     }

    /**
     * If {@code super.hashCode()} throws a {@link RuntimeException},
     * {@code FormattingNode.hashCode()} must propagate that exception.
     *
     * <p>We cannot mock the concrete {@code Node} class directly, but we can create a
     * specialised subclass that overrides {@code hashCode()} to delegate to a method
     * we control. By making that method throw, we simulate a failure in the
     * {@code super.hashCode()} call.</p>
     */
//     @Test
//     void hashCode_whenSuperHashCodeThrows_propagatesException() {
//         // given – a FormattingNode subclass whose hashCode is forced to throw
//         FormattingNode node = new BadSuperHashFormattingNode(4);
//         // when / then
//         RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, node::hashCode, "hashCode should propagate RuntimeException from super.hashCode()");
//         Assertions.assertEquals("super hashCode failure", thrown.getMessage(), "The exception message should match the simulated super hashCode failure");
//     }
}