package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_setLayout_Test {

    /**
     * Instance of the class under test.
     */
    private PatternLayoutEncoderBase<String> encoder;

    /**
     * A mock layout that will be passed to {@code setLayout}.
     */
    @Mock
    private Layout<String> mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        // PatternLayoutEncoderBase is not abstract, but its superclass
        // LayoutWrappingEncoder does not have a public constructor with
        // arguments, so we can instantiate it directly via an anonymous subclass.
        encoder = new PatternLayoutEncoderBase<>() {
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        encoder = null;
    }

    /**
     * Supplies a stream of arguments covering the required test cases:
     * <ul>
     *   <li> {@code null} layout
     *   <li> Mockito mock layout
     *   <li> Anonymous concrete {@link Layout} implementation
     *   <li> Dynamic proxy implementing {@link Layout}
     * </ul>
     *
     * @return stream of {@link Arguments}
     */
//     private static Stream<Arguments> layoutProvider() {
//         // 1. null layout
//         Layout<String> nullLayout = null;
//         // 2. Mockito mock layout
//         Layout<String> mockLayout = Mockito.mock(Layout.class);
//         // 3. Anonymous concrete Layout implementation (all methods are stubbed)
//         Layout<String> anonymousLayout = new Layout<String>() {
// 
//             @Override
//             public String doLayout(String event) {
//                 return null;
//             }
// 
//             @Override
//             public String getContentType() {
//                 return null;
//             }
// 
//             @Override
//             public void start() {
//                 /* no‑op */
//             }
// 
//             @Override
//             public void stop() {
//                 /* no‑op */
//             }
// 
//             @Override
//             public boolean isStarted() {
//                 return false;
//             }
// 
//             @Override
//             public String getFileHeader() {
//                 return null;
//             }
// 
//             @Override
//             public void setFileHeader(String fileHeader) {
//                 /* no‑op */
//             }
// 
//             @Override
//             public String getFileFooter() {
//                 return null;
//             }
// 
//             @Override
//             public void setFileFooter(String fileFooter) {
//                 /* no‑op */
//             }
// 
//             // New methods required by the Layout interface in this version
//             @Override
//             public String getPresentationHeader() {
//                 return null;
//             }
// 
//             @Override
//             public String getPresentationFooter() {
//                 return null;
//             }
//         };
//         // 4. Dynamic proxy Layout implementation
//         Layout<String> proxyLayout = (Layout<String>) Proxy.newProxyInstance(Layout.class.getClassLoader(), new Class[] { Layout.class }, (proxy, method, args) -> {
//             // Return sensible defaults for the methods we might encounter.
//             String name = method.getName();
//             switch(name) {
//                 case "doLayout":
//                 case "getContentType":
//                 case "getFileHeader":
//                 case "getFileFooter":
//                 case "getPresentationHeader":
//                 case "getPresentationFooter":
//                     return null;
//                 case "setFileHeader":
//                 case "setFileFooter":
//                     return null;
//                 case "start":
//                 case "stop":
//                     return null;
//                 case "isStarted":
//                     return false;
//                 case "toString":
//                     return "ProxyLayout";
//                 default:
//                     // Fallback for any other Object methods.
//                     return method.invoke(proxy, args);
//             }
//         });
//         return Stream.of(Arguments.of("null layout", nullLayout), Arguments.of("mock layout", mockLayout), Arguments.of("anonymous layout", anonymousLayout), Arguments.of("proxy layout", proxyLayout));
//     }

    @Test
    void setLayout_shouldThrowUnsupportedOperationException_withClassNameInMessage() {
        // When
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> encoder.setLayout(mockLayout), "Expected setLayout() to throw, but it didn't");
        // Then
        String expectedMessagePart = encoder.getClass().getName();
        assertTrue(thrown.getMessage().contains(expectedMessagePart), () -> "Exception message should contain the class name '" + expectedMessagePart + "' but was: " + thrown.getMessage());
    }

    /**
     * Parameterized test that verifies {@code setLayout} throws the expected
     * {@link UnsupportedOperationException} for every kind of {@link Layout}
     * argument supplied.
     *
     * @param description textual description of the layout argument (used only for readability)
     * @param layout      the layout instance passed to {@code setLayout}
     */
    @ParameterizedTest(name = "{index}: setLayout with {0}")
    @MethodSource("layoutProvider")
    void setLayout_shouldThrowUnsupportedOperationException(String description, Layout<String> layout) {
        // When & Then
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> encoder.setLayout(layout), "Expected setLayout() to throw, but it didn't");
        // The exception message must contain the concrete class name.
        String expectedClassName = encoder.getClass().getName();
        assertTrue(thrown.getMessage().contains(expectedClassName), () -> "Exception message should contain the class name '" + expectedClassName + "' but was: " + thrown.getMessage());
    }
}