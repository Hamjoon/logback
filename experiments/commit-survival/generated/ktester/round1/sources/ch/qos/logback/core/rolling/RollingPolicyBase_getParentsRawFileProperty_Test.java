import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.FileAppender;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_getParentsRawFileProperty_Test {

    // mock of the parent FileAppender
    @Mock
    FileAppender<?> mockParentAppender;

    // ----- object under test ------------------------------------------------
    private TestRollingPolicy policy;

    class CustomRuntimeException extends RuntimeException {

        CustomRuntimeException(String msg) {
            super(msg);
        }
    }

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase}
     * required for testing. No methods are overridden – we rely on the
     * default behaviour provided by {@link RollingPolicyBase}.
     */
//     private static class TestRollingPolicy extends RollingPolicyBase {
        // No additional implementation required.
    }

//     class CustomRuntimeException extends RuntimeException {

        CustomRuntimeException(String msg) {
            super(msg);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a concrete instance of the abstract RollingPolicyBase
        policy = new TestRollingPolicy();
        // By default inject the mocked parent appender – individual tests may
        // replace it with null or a real appender as required.
//         policy.setParent(mockParentAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated
        reset(mockParentAppender);
    }

    // ----- tests ------------------------------------------------------------
//     @Test
//     void getParentsRawFileProperty_returnsParentRawFileProperty() {
//         // given
//         String expectedRawFile = "myApp.log";
//         when(mockParentAppender.rawFileProperty()).thenReturn(expectedRawFile);
//         // when
//         String actualRawFile = policy.getParentsRawFileProperty();
//         // then
//         assertEquals(expectedRawFile, actualRawFile, "getParentsRawFileProperty should delegate to parent.rawFileProperty()");
//         verify(mockParentAppender, times(1)).rawFileProperty();
//     }

//     @Test
//     void getParentsRawFileProperty_returnsNullWhenParentReturnsNull() {
//         when(mockParentAppender.rawFileProperty()).thenReturn(null);
//         assertNull(policy.getParentsRawFileProperty(), "Method should propagate null return value from parent");
//         verify(mockParentAppender, times(1)).rawFileProperty();
//     }

//     @Test
//     void getParentsRawFileProperty_returnsEmptyString() {
//         when(mockParentAppender.rawFileProperty()).thenReturn("");
//         assertEquals("", policy.getParentsRawFileProperty(), "Method should return empty string unchanged");
//         verify(mockParentAppender, times(1)).rawFileProperty();
//     }

//     @Test
//     void getParentsRawFileProperty_returnsWhitespaceString() {
//         String spaces = "   ";
//         when(mockParentAppender.rawFileProperty()).thenReturn(spaces);
//         assertEquals(spaces, policy.getParentsRawFileProperty(), "Method should return whitespace string unchanged");
//         verify(mockParentAppender, times(1)).rawFileProperty();
//     }

//     @Test
//     void getParentsRawFileProperty_returnsUnicodeString() {
//         String unicode = "日志.log";
//         when(mockParentAppender.rawFileProperty()).thenReturn(unicode);
//         assertEquals(unicode, policy.getParentsRawFileProperty(), "Method should return Unicode string unchanged");
//         verify(mockParentAppender, times(1)).rawFileProperty();
//     }

//     @Test
//     void getParentsRawFileProperty_returnsVeryLongString() {
//         // generate a 10 000‑character string
//         StringBuilder sb = new StringBuilder(10_000);
//         for (int i = 0; i < 10_000; i++) {
//             sb.append('a');
//         }
//         String longString = sb.toString();
//         when(mockParentAppender.rawFileProperty()).thenReturn(longString);
//         assertEquals(longString, policy.getParentsRawFileProperty(), "Method should return very long string without truncation");
//         verify(mockParentAppender, times(1)).rawFileProperty();
//     }

    // ------------------------------------------------------------------------
//     @Test
//     void getParentsRawFileProperty_propagatesIllegalStateException() {
//         when(mockParentAppender.rawFileProperty()).thenThrow(new IllegalStateException("boom"));
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> policy.getParentsRawFileProperty(), "Method should propagate IllegalStateException from parent");
//         assertEquals("boom", thrown.getMessage());
//     }

//     @Test
//     void getParentsRawFileProperty_propagatesNullPointerExceptionFromParent() {
//         when(mockParentAppender.rawFileProperty()).thenThrow(new NullPointerException("null"));
//         assertThrows(NullPointerException.class, () -> policy.getParentsRawFileProperty(), "Method should propagate NullPointerException from parent");
//     }

//     @Test
//     void getParentsRawFileProperty_propagatesIllegalArgumentException() {
//         when(mockParentAppender.rawFileProperty()).thenThrow(new IllegalArgumentException("bad arg"));
//         assertThrows(IllegalArgumentException.class, () -> policy.getParentsRawFileProperty(), "Method should propagate IllegalArgumentException from parent");
//     }

//     @Test
//     void getParentsRawFileProperty_propagatesCustomRuntimeException() {
//         // local custom exception (shadows the outer one, which is fine)
//         class CustomRuntimeException extends RuntimeException {
// 
//             CustomRuntimeException(String msg) {
//                 super(msg);
//             }
//         }
//         when(mockParentAppender.rawFileProperty()).thenThrow(new CustomRuntimeException("custom"));
//         assertThrows(CustomRuntimeException.class, () -> policy.getParentsRawFileProperty(), "Method should propagate custom unchecked exception");
//     }

    // ------------------------------------------------------------------------
//     @Test
//     void getParentsRawFileProperty_throwsNullPointerExceptionWhenParentIsNull() {
//         // explicitly set parent to null for this test
//         policy.setParent(null);
//         assertThrows(NullPointerException.class, () -> policy.getParentsRawFileProperty(), "Calling method with null parent should throw NPE");
//     }

    // ------------------------------------------------------------------------
//     @Test
//     void getParentsRawFileProperty_multipleInvocationsReturnConsistentValue() {
//         when(mockParentAppender.rawFileProperty()).thenReturn("log.txt");
//         String first = policy.getParentsRawFileProperty();
//         String second = policy.getParentsRawFileProperty();
//         assertAll(() -> assertEquals("log.txt", first, "First call should return expected value"), () -> assertEquals("log.txt", second, "Second call should return same value"), () -> assertEquals(first, second, "Both calls should be consistent"));
//         // each call should delegate once, total two invocations
//         verify(mockParentAppender, times(2)).rawFileProperty();
//     }

//     @Test
//     void getParentsRawFileProperty_invokesParentExactlyOncePerCall() {
//         when(mockParentAppender.rawFileProperty()).thenReturn("once");
//         policy.getParentsRawFileProperty();
//         verify(mockParentAppender, times(1)).rawFileProperty();
//     }

    // ------------------------------------------------------------------------
//     @Test
//     void getParentsRawFileProperty_worksWithRealFileAppender() {
//         // Create a real (non‑mock) FileAppender instance.
//         // The generic type is Object because we are not using any specific event type.
//         FileAppender<Object> realAppender = new FileAppender<>();
//         realAppender.setFile("realFile.log");
//         // The appender must be started before its rawFileProperty() can be used.
//         realAppender.start();
//         // Inject the real appender as the parent.
//         policy.setParent(realAppender);
//         // Verify that the method returns the file name that we configured.
//         assertEquals("realFile.log", policy.getParentsRawFileProperty(), "Method should return the file name from a real FileAppender");
//         // Clean up the real appender.
//         realAppender.stop();
//     }
}