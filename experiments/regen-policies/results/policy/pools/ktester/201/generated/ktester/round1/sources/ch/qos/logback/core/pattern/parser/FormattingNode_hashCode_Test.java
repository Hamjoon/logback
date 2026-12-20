import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormattingNode_hashCode_Test {

//     private FormattingNode node;

    // Mockito will create a mock for us
    @Mock
//     private FormatInfo mockFormatInfo;

//     class CustomSuperHashNode extends FormattingNode {

        private final int forcedSuperHash;

        CustomSuperHashNode(int type, int forcedSuperHash) {
            super(type);
            this.forcedSuperHash = forcedSuperHash;
        }

//         @Override
//         public int hashCode() {
//             // This method is *not* used by FormattingNode#hashCode() because it
//             // calls super.hashCode() (i.e., Node's implementation). To make the
//             // super call return a fixed value we rely on reflection later.
//             return forcedSuperHash;
//         }
    }

//     class SuperHashExceptionNode extends FormattingNode {

        SuperHashExceptionNode(int type) {
            super(type);
        }

//         @Override
//         public int hashCode() {
//             throw new RuntimeException("Super hash failure");
//         }
    }

//     class CustomSuperHashNode extends FormattingNode {

        private final int forcedSuperHash;

        CustomSuperHashNode(int type, int forcedSuperHash) {
            super(type);
            this.forcedSuperHash = forcedSuperHash;
        }

        @Override
        public int hashCode() {
            // This method is *not* used by FormattingNode#hashCode() because it
            // calls super.hashCode() (i.e., Node's implementation). To make the
            // super call return a fixed value we rely on reflection later.
            return forcedSuperHash;
        }
    }

//     class SuperHashExceptionNode extends FormattingNode {

        SuperHashExceptionNode(int type) {
            super(type);
        }

        @Override
        public int hashCode() {
            throw new RuntimeException("Super hash failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of FormattingNode expects a node type (int). The actual value
        // does not affect hashCode logic we are testing, so we use 0.
//         node = new FormattingNode(0);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests
        reset(mockFormatInfo);
    }

    @Test
    void hashCode_withoutFormatInfo_returnsSuperHashCode() {
        // When formatInfo is null, the implementation should delegate to super.hashCode()
        int expected = node.hashCode();
        // Ensure that calling again yields the same result (idempotent)
        assertEquals(expected, node.hashCode(), "hashCode should be identical when formatInfo is null");
    }

    @Test
    void hashCode_withFormatInfo_includesFormatInfoHash() {
        // Arrange: define a deterministic hashCode for the mocked FormatInfo
        int mockedFormatInfoHash = 1234567;
        when(mockFormatInfo.hashCode()).thenReturn(mockedFormatInfoHash);
        // Capture the super hashCode (i.e., the value before formatInfo is taken into account)
        int superHash = node.hashCode();
        // Act: set the formatInfo and compute hashCode again
        node.setFormatInfo(mockFormatInfo);
        int actualHash = node.hashCode();
        // Expected calculation according to the implementation:
        // result = (31 * superHash) + mockedFormatInfoHash
        int expectedHash = (31 * superHash) + mockedFormatInfoHash;
        // Assert
        assertEquals(expectedHash, actualHash, "hashCode should combine super hashCode and formatInfo hashCode");
    }

    /* -------------------------------------------------------------
    3. hashCode_ConsistencyAcrossCalls
    -------------------------------------------------------------
     */
    @ParameterizedTest(name = "Consistency test with formatInfo = {0}")
    @ValueSource(booleans = { false, true })
    void hashCode_consistencyAcrossCalls(boolean withFormatInfo) {
        if (withFormatInfo) {
            when(mockFormatInfo.hashCode()).thenReturn(42);
            node.setFormatInfo(mockFormatInfo);
        }
        int first = node.hashCode();
        int second = node.hashCode();
        int third = node.hashCode();
        assertEquals(first, second, "hashCode should be stable across calls (2nd call)");
        assertEquals(first, third, "hashCode should be stable across calls (3rd call)");
    }

    /* -------------------------------------------------------------
    4. hashCode_EqualityContract
    -------------------------------------------------------------
     */
//     @Test
//     void hashCode_equalObjects_haveSameHashCode() {
//         // Two nodes with identical state (same type, same FormatInfo mock)
//         FormattingNode nodeA = new FormattingNode(0);
//         FormattingNode nodeB = new FormattingNode(0);
//         // Use the same mock instance for both nodes to guarantee identical hashCode()
//         when(mockFormatInfo.hashCode()).thenReturn(99);
//         nodeA.setFormatInfo(mockFormatInfo);
//         nodeB.setFormatInfo(mockFormatInfo);
//         // The equals contract (assumed) should deem them equal
//         assertTrue(nodeA.equals(nodeB), "Nodes with same state should be equal");
//         // Therefore their hash codes must also be equal
//         assertEquals(nodeA.hashCode(), nodeB.hashCode(), "Equal objects must have identical hash codes");
//     }

//     @Test
//     void hashCode_unequalObjects_mayHaveDifferentHashCodes() {
//         // Node A: formatInfo = mock with hash 1
//         FormattingNode nodeA = new FormattingNode(0);
//         FormatInfo formatInfoA = mock(FormatInfo.class);
//         when(formatInfoA.hashCode()).thenReturn(1);
//         nodeA.setFormatInfo(formatInfoA);
//         // Node B: formatInfo = mock with hash 2 (different)
//         FormattingNode nodeB = new FormattingNode(0);
//         FormatInfo formatInfoB = mock(FormatInfo.class);
//         when(formatInfoB.hashCode()).thenReturn(2);
//         nodeB.setFormatInfo(formatInfoB);
//         // They are not equal because formatInfo hashes differ
//         assertFalse(nodeA.equals(nodeB), "Nodes with different formatInfo should not be equal");
//         // Hash codes are expected to differ, though the contract only requires they *may* differ
//         assertNotEquals(nodeA.hashCode(), nodeB.hashCode(), "Unequal objects often have different hash codes");
//     }

    /* -------------------------------------------------------------
    5. hashCode_WithCustomSuperHash
    -------------------------------------------------------------
     */
//     @Test
//     void hashCode_customSuperHash_isUsedInFormula() throws Exception {
//         /**
//          * We cannot directly change the implementation of {@code Node#hashCode()},
//          * but we can simulate a subclass whose {@code super.hashCode()} returns a
//          * constant value by overriding {@code hashCode()} in a *spy* and invoking the
//          * original {@code FormattingNode#hashCode()} via reflection.
//          *
//          * The reflection call bypasses the overridden method, ensuring the original
//          * implementation (which uses {@code super.hashCode()}) runs.
//          */
//         class CustomSuperHashNode extends FormattingNode {
// 
//             private final int forcedSuperHash;
// 
//             CustomSuperHashNode(int type, int forcedSuperHash) {
//                 super(type);
//                 this.forcedSuperHash = forcedSuperHash;
//             }
// 
//             @Override
//             public int hashCode() {
//                 // This method is *not* used by FormattingNode#hashCode() because it
//                 // calls super.hashCode() (i.e., Node's implementation). To make the
//                 // super call return a fixed value we rely on reflection later.
//                 return forcedSuperHash;
//             }
//         }
//         CustomSuperHashNode customNode = new CustomSuperHashNode(0, 42);
//         // Mock FormatInfo to return a known hash (7)
//         when(mockFormatInfo.hashCode()).thenReturn(7);
//         customNode.setFormatInfo(mockFormatInfo);
//         // Invoke FormattingNode#hashCode() via reflection to avoid the overridden method above
//         Method formattingHashMethod = FormattingNode.class.getDeclaredMethod("hashCode");
//         formattingHashMethod.setAccessible(true);
//         int actual = (int) formattingHashMethod.invoke(customNode);
//         // Expected according to the formula: 31 * 42 + 7 = 1309
//         int expected = (31 * 42) + 7;
//         assertEquals(expected, actual, "hashCode should use the custom super hash (42) and formatInfo hash (7)");
//     }

    /* -------------------------------------------------------------
    6. hashCode_SuperHashThrowsRuntimeException
    -------------------------------------------------------------
     */
//     @Test
//     void hashCode_whenSuperHashThrows_propagatesException() throws Exception {
//         /**
//          * Create a subclass that overrides {@code hashCode()} (the method that
//          * would be invoked by {@code super.hashCode()}) to throw a RuntimeException.
//          * Then, invoke {@code FormattingNode#hashCode()} via reflection so that the
//          * overridden method is *not* called directly, but the super call inside the
//          * original implementation will hit the overridden method and throw.
//          */
//         class SuperHashExceptionNode extends FormattingNode {
// 
//             SuperHashExceptionNode(int type) {
//                 super(type);
//             }
// 
//             @Override
//             public int hashCode() {
//                 throw new RuntimeException("Super hash failure");
//             }
//         }
//         SuperHashExceptionNode nodeWithBadSuper = new SuperHashExceptionNode(0);
//         Method formattingHashMethod = FormattingNode.class.getDeclaredMethod("hashCode");
//         formattingHashMethod.setAccessible(true);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> formattingHashMethod.invoke(nodeWithBadSuper), "RuntimeException from super.hashCode() should propagate");
//         // The reflection invocation wraps the original exception in an InvocationTargetException.
//         // The cause should be the RuntimeException we threw.
//         assertEquals("Super hash failure", thrown.getCause().getMessage(), "Exception message should match the one thrown by super.hashCode()");
//     }

    /* -------------------------------------------------------------
    7. hashCode_FormatInfoHashThrowsRuntimeException
    -------------------------------------------------------------
     */
//     @Test
//     void hashCode_whenFormatInfoHashThrows_propagatesException() {
//         // Create a real FormatInfo implementation whose hashCode throws
//         FormatInfo explodingInfo = new FormatInfo() {
// 
//             @Override
//             public int hashCode() {
//                 throw new RuntimeException("FormatInfo hash failure");
//             }
//         };
//         node.setFormatInfo(explodingInfo);
//         RuntimeException thrown = assertThrows(RuntimeException.class, node::hashCode, "RuntimeException from formatInfo.hashCode() should propagate");
//         assertEquals("FormatInfo hash failure", thrown.getMessage(), "Exception message should match the one thrown by formatInfo.hashCode()");
//     }
}