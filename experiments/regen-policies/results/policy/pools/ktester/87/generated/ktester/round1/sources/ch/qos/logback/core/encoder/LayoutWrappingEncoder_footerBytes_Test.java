package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LayoutWrappingEncoder_footerBytes_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> layoutMock;

    @BeforeEach
    void setupBeforeEach() {
        encoder = new LayoutWrappingEncoder<>();
        // Use a deterministic charset for byte conversion
        encoder.setCharset(StandardCharsets.UTF_8);
        // By default, encoder has no layout; individual tests will set it as needed
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination
        reset(layoutMock);
    }

    private static Stream<Arguments> additionalFooterProvider() {
        return Stream.of(// Both footers empty strings -> empty byte array
        Arguments.of("Both footers empty strings", "", "", new byte[0]), // Presentation empty, file non‑null
        Arguments.of("Empty presentation, non‑null file footer", "", "FILE", "FILE".getBytes(StandardCharsets.UTF_8)), // Presentation non‑null, file empty
        Arguments.of("Non‑null presentation, empty file footer", "PRE", "", "PRE".getBytes(StandardCharsets.UTF_8)), // Unicode characters
        Arguments.of("Unicode footers (π and 漢字)", "π", "漢字", "π漢字".getBytes(StandardCharsets.UTF_8)), // Whitespace characters (newline, tab)
        Arguments.of("Footers with newline and tab", "PRE\n", "\tFILE", "PRE\n\tFILE".getBytes(StandardCharsets.UTF_8)), // Different lengths
        Arguments.of("Presentation single char, long file footer", "A", "AAAAAAAAAA", "AAAAAAAAAAA".getBytes(StandardCharsets.UTF_8)));
    }

//     private static Stream<Arguments> exceptionFooterProvider() {
//         // Layout that throws on getPresentationFooter()
//         Layout<String> throwsOnPresentation = mock(Layout.class);
//         when(throwsOnPresentation.getPresentationFooter()).thenThrow(new RuntimeException("presentation error"));
//         // not used
//         when(throwsOnPresentation.getFileFooter()).thenReturn("FILE");
//         // Layout that throws on getFileFooter()
//         Layout<String> throwsOnFile = mock(Layout.class);
//         // not used
//         when(throwsOnFile.getPresentationFooter()).thenReturn("PRE");
//         when(throwsOnFile.getFileFooter()).thenThrow(new RuntimeException("file error"));
//         // Normal layout for charset‑null test
//         Layout<String> normalLayout = mock(Layout.class);
//         when(normalLayout.getPresentationFooter()).thenReturn("PRE");
//         when(normalLayout.getFileFooter()).thenReturn("FILE");
//         return Stream.of(Arguments.of("Layout throws RuntimeException on getPresentationFooter()", throwsOnPresentation, (Runnable) () -> {
//         }, RuntimeException.class), Arguments.of("Layout throws RuntimeException on getFileFooter()", throwsOnFile, (Runnable) () -> {
//         }, RuntimeException.class), Arguments.of("Encoder charset is null leading to NullPointerException", normalLayout, (Runnable) () -> encoder.setCharset(null), NullPointerException.class));
//     }

    @Test
    void whenLayoutIsNull_footerBytesReturnsNull() {
        // Given: encoder without a layout (default state)
        // When
        byte[] result = encoder.footerBytes();
        // Then
        assertNull(result, "footerBytes should return null when layout is not set");
    }

    @Test
    void whenBothFootersPresent_theyAreConcatenated() {
        // Given
        when(layoutMock.getPresentationFooter()).thenReturn("PRE");
        when(layoutMock.getFileFooter()).thenReturn("FILE");
        encoder.setLayout(layoutMock);
        // When
        byte[] result = encoder.footerBytes();
        // Then
        assertNotNull(result);
        String expected = "PREFILE";
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "footerBytes should concatenate presentation and file footers");
        verify(layoutMock).getPresentationFooter();
        verify(layoutMock).getFileFooter();
    }

    @Test
    void whenPresentationFooterIsNull_onlyFileFooterIsUsed() {
        // Given
        when(layoutMock.getPresentationFooter()).thenReturn(null);
        when(layoutMock.getFileFooter()).thenReturn("ONLYFILE");
        encoder.setLayout(layoutMock);
        // When
        byte[] result = encoder.footerBytes();
        // Then
        assertNotNull(result);
        String expected = "ONLYFILE";
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result);
        verify(layoutMock).getPresentationFooter();
        verify(layoutMock).getFileFooter();
    }

    @Test
    void whenFileFooterIsNull_onlyPresentationFooterIsUsed() {
        // Given
        when(layoutMock.getPresentationFooter()).thenReturn("ONLYPRE");
        when(layoutMock.getFileFooter()).thenReturn(null);
        encoder.setLayout(layoutMock);
        // When
        byte[] result = encoder.footerBytes();
        // Then
        assertNotNull(result);
        String expected = "ONLYPRE";
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result);
        verify(layoutMock).getPresentationFooter();
        verify(layoutMock).getFileFooter();
    }

    @Test
    void whenBothFootersNull_resultIsEmptyByteArray() {
        // Given
        when(layoutMock.getPresentationFooter()).thenReturn(null);
        when(layoutMock.getFileFooter()).thenReturn(null);
        encoder.setLayout(layoutMock);
        // When
        byte[] result = encoder.footerBytes();
        // Then
        assertNotNull(result);
        assertEquals(0, result.length, "Result should be an empty byte array when both footers are null");
        verify(layoutMock).getPresentationFooter();
        verify(layoutMock).getFileFooter();
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("additionalFooterProvider")
    void additionalFooterScenarios(String description, String presentationFooter, String fileFooter, byte[] expectedBytes) {
        // Arrange
        when(layoutMock.getPresentationFooter()).thenReturn(presentationFooter);
        when(layoutMock.getFileFooter()).thenReturn(fileFooter);
        encoder.setLayout(layoutMock);
        // Act
        byte[] result = encoder.footerBytes();
        // Assert
        assertNotNull(result, "Result should never be null when layout is set");
        assertArrayEquals(expectedBytes, result, description);
        verify(layoutMock).getPresentationFooter();
        verify(layoutMock).getFileFooter();
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionFooterProvider")
    void exceptionScenarios(String description, Layout<String> faultyLayout, Runnable charsetSetup, Class<? extends Throwable> expectedException) {
        // Arrange
        encoder.setLayout(faultyLayout);
        // charsetSetup may set charset to null or leave it unchanged
        charsetSetup.run();
        // Act & Assert
        assertThrows(expectedException, encoder::footerBytes, description);
    }
}