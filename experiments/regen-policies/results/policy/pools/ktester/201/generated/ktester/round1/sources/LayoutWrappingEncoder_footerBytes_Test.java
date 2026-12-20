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
import java.nio.charset.Charset;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_footerBytes_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> layoutMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test and inject the mocked layout
        encoder = new LayoutWrappingEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setLayout(layoutMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interaction bleed‑through
        reset(layoutMock);
    }

    /**
     * Provides arguments for footers that may be null, empty or non‑null.
     * The charset is always UTF‑8 for this group.
     */
    private static Stream<Arguments> footerCombinationsProvider() {
        return Stream.of(// both null – already covered, but kept for completeness
        Arguments.of(null, null, "", "both null → empty string"), // both empty strings
        Arguments.of("", "", "", "both empty → empty string"), // presentation empty, file non‑empty
        Arguments.of("", "FILE_FOOTER", "FILE_FOOTER", "empty presentation, non‑empty file"), // presentation non‑empty, file empty
        Arguments.of("PRE_FOOTER", "", "PRE_FOOTER", "non‑empty presentation, empty file"), // presentation non‑null, file null
        Arguments.of("PRE_FOOTER", null, "PRE_FOOTER", "non‑null presentation, null file"), // presentation null, file non‑null
        Arguments.of(null, "FILE_FOOTER", "FILE_FOOTER", "null presentation, non‑null file"), // both non‑null
        Arguments.of("PRE_FOOTER", "FILE_FOOTER", "PRE_FOOTERFILE_FOOTER", "both non‑null"));
    }

    @Test
    void whenLayoutIsNull_thenFooterBytesReturnsNull() {
        // given
        encoder.setLayout(null);
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNull(result, "footerBytes() should return null when layout is not set");
    }

    @Test
    void whenBothFootersPresent_thenConcatenatedBytesReturned() {
        // given
        String presentationFooter = "PRESENTATION";
        String fileFooter = "FILE";
        when(layoutMock.getPresentationFooter()).thenReturn(presentationFooter);
        when(layoutMock.getFileFooter()).thenReturn(fileFooter);
        // when
        byte[] result = encoder.footerBytes();
        // then
        String expected = presentationFooter + fileFooter;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "footerBytes() should concatenate presentation and file footers");
    }

    @Test
    void whenOneFooterIsNull_thenOnlyNonNullFooterReturned() {
        // given
        String presentationFooter = null;
        String fileFooter = "ONLY_FILE";
        when(layoutMock.getPresentationFooter()).thenReturn(presentationFooter);
        when(layoutMock.getFileFooter()).thenReturn(fileFooter);
        // when
        byte[] result = encoder.footerBytes();
        // then
        // only the non‑null footer should appear
        String expected = fileFooter;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "footerBytes() should ignore null footers and return bytes of the non‑null footer");
    }

    @Test
    void whenBothFootersAreNull_thenEmptyByteArrayReturned() {
        // given
        when(layoutMock.getPresentationFooter()).thenReturn(null);
        when(layoutMock.getFileFooter()).thenReturn(null);
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertArrayEquals(new byte[0], result, "footerBytes() should return an empty byte array when both footers are null");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("footerCombinationsProvider")
    void footerBytes_variousCombinations(String presentationFooter, String fileFooter, String expectedString, String description) {
        // given
        when(layoutMock.getPresentationFooter()).thenReturn(presentationFooter);
        when(layoutMock.getFileFooter()).thenReturn(fileFooter);
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertArrayEquals(expectedString.getBytes(StandardCharsets.UTF_8), result, () -> "Unexpected bytes for case: " + description);
    }

    @Test
    void footerBytes_unicodeUtf8() {
        // given
        String presentation = "ΩΩΩ";
        when(layoutMock.getPresentationFooter()).thenReturn(presentation);
        when(layoutMock.getFileFooter()).thenReturn(null);
        encoder.setCharset(StandardCharsets.UTF_8);
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertArrayEquals(presentation.getBytes(StandardCharsets.UTF_8), result, "UTF‑8 encoded Unicode footer should round‑trip correctly");
    }

    @Test
    void footerBytes_unicodeUtf16() {
        // given
        String presentation = "ΩΩΩ";
        String file = "ßßß";
        when(layoutMock.getPresentationFooter()).thenReturn(presentation);
        when(layoutMock.getFileFooter()).thenReturn(file);
        Charset utf16 = Charset.forName("UTF-16");
        encoder.setCharset(utf16);
        // when
        byte[] result = encoder.footerBytes();
        // then
        String expected = presentation + file;
        assertArrayEquals(expected.getBytes(utf16), result, "UTF‑16 encoded concatenated footers should round‑trip correctly");
    }

    @Test
    void footerBytes_largeFooters() {
        // given
        int repeat = 10_000;
        String largeA = "A".repeat(repeat);
        String largeB = "B".repeat(repeat);
        when(layoutMock.getPresentationFooter()).thenReturn(largeA);
        when(layoutMock.getFileFooter()).thenReturn(largeB);
        // charset stays UTF‑8 (default in @BeforeEach)
        // when
        byte[] result = encoder.footerBytes();
        // then
        String expected = largeA + largeB;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "Footer bytes should contain the full concatenation of large footers");
    }

    @Test
    void footerBytes_presentationFooterThrowsException() {
        // given
        Layout<String> throwingLayout = mock(Layout.class);
        when(throwingLayout.getPresentationFooter()).thenThrow(new RuntimeException("boom"));
        when(throwingLayout.getFileFooter()).thenReturn(null);
        encoder.setLayout(throwingLayout);
        encoder.setCharset(StandardCharsets.UTF_8);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, encoder::footerBytes, "Exception from getPresentationFooter() should propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void footerBytes_fileFooterThrowsException() {
        // given
        Layout<String> throwingLayout = mock(Layout.class);
        when(throwingLayout.getPresentationFooter()).thenReturn(null);
        when(throwingLayout.getFileFooter()).thenThrow(new RuntimeException("boom"));
        encoder.setLayout(throwingLayout);
        encoder.setCharset(StandardCharsets.UTF_8);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, encoder::footerBytes, "Exception from getFileFooter() should propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void footerBytes_nullCharset_throwsNullPointerException() {
        // given
        when(layoutMock.getPresentationFooter()).thenReturn(null);
        when(layoutMock.getFileFooter()).thenReturn(null);
        // explicitly set to null
        encoder.setCharset(null);
        // when / then
        assertThrows(NullPointerException.class, encoder::footerBytes, "A null charset should cause a NullPointerException when converting to bytes");
    }
}
