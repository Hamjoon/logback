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
        encoder = new LayoutWrappingEncoder<>();
        // Use a known charset so we can predict the byte representation
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setLayout(layoutMock);
    }

    /**
     * Provides a matrix of footer values, charset and the expected byte array.
     */
    private static Stream<Arguments> footerBytesProvider() {
        return Stream.of(// both footers non‑null, UTF‑8
        Arguments.of("PRE_FOOTER", "FILE_FOOTER", StandardCharsets.UTF_8, "PRE_FOOTERFILE_FOOTER".getBytes(StandardCharsets.UTF_8), "both footers non‑null (UTF‑8)"), // presentationFooter null, fileFooter non‑null
        Arguments.of(null, "ONLY_FILE", StandardCharsets.UTF_8, "ONLY_FILE".getBytes(StandardCharsets.UTF_8), "presentationFooter null, fileFooter present"), // presentationFooter non‑null, fileFooter null
        Arguments.of("ONLY_PRESENT", null, StandardCharsets.UTF_8, "ONLY_PRESENT".getBytes(StandardCharsets.UTF_8), "presentationFooter present, fileFooter null"), // both footers null (layout present)
        Arguments.of(null, null, StandardCharsets.UTF_8, new byte[0], "both footers null"), // both footers empty strings
        Arguments.of("", "", StandardCharsets.UTF_8, new byte[0], "both footers empty strings"), // empty presentation, non‑empty file
        Arguments.of("", "NON_EMPTY", StandardCharsets.UTF_8, "NON_EMPTY".getBytes(StandardCharsets.UTF_8), "empty presentationFooter, non‑empty fileFooter"), // non‑empty presentation, empty file
        Arguments.of("NON_EMPTY", "", StandardCharsets.UTF_8, "NON_EMPTY".getBytes(StandardCharsets.UTF_8), "non‑empty presentationFooter, empty fileFooter"), // ISO‑8859‑1 charset handling (unrepresentable chars will be replaced)
        Arguments.of("çåß", "Ω≈ç√∫˜µ≤≥÷", Charset.forName("ISO-8859-1"), ("çåßΩ≈ç√∫˜µ≤≥÷".getBytes(Charset.forName("ISO-8859-1"))), "ISO‑8859‑1 charset handling"), // UTF‑8 charset handling with same Unicode characters
        Arguments.of("çåß", "Ω≈ç√∫˜µ≤≥÷", StandardCharsets.UTF_8, ("çåßΩ≈ç√∫˜µ≤≥÷".getBytes(StandardCharsets.UTF_8)), "UTF‑8 charset handling"));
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
    void whenBothFootersArePresent_thenBothAreConcatenated() {
        // given
        when(layoutMock.getPresentationFooter()).thenReturn("presFooter");
        when(layoutMock.getFileFooter()).thenReturn("fileFooter");
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNotNull(result, "Result should not be null when footers are present");
        String asString = new String(result, StandardCharsets.UTF_8);
        assertEquals("presFooterfileFooter", asString, "Both footers should be concatenated in the order: presentationFooter then fileFooter");
    }

    @Test
    void whenOnlyPresentationFooterIsPresent_thenOnlyThatIsReturned() {
        // given
        when(layoutMock.getPresentationFooter()).thenReturn("onlyPres");
        when(layoutMock.getFileFooter()).thenReturn(null);
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNotNull(result);
        String asString = new String(result, StandardCharsets.UTF_8);
        assertEquals("onlyPres", asString);
    }

    @Test
    void whenOnlyFileFooterIsPresent_thenOnlyThatIsReturned() {
        // given
        when(layoutMock.getPresentationFooter()).thenReturn(null);
        when(layoutMock.getFileFooter()).thenReturn("onlyFile");
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNotNull(result);
        String asString = new String(result, StandardCharsets.UTF_8);
        assertEquals("onlyFile", asString);
    }

    @Test
    void whenBothFootersAreNull_thenResultIsEmptyByteArray() {
        // given
        when(layoutMock.getPresentationFooter()).thenReturn(null);
        when(layoutMock.getFileFooter()).thenReturn(null);
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNotNull(result);
        assertEquals(0, result.length, "Result should be an empty byte array when both footers are null");
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("footerBytesProvider")
    void footerBytesParameterized(String presentationFooter, String fileFooter, Charset charset, byte[] expectedBytes, String description) {
        // Reset the mock to avoid interference between parameterized invocations
        reset(layoutMock);
        // Stub the layout according to the parameters (null values are allowed)
        when(layoutMock.getPresentationFooter()).thenReturn(presentationFooter);
        when(layoutMock.getFileFooter()).thenReturn(fileFooter);
        // Apply the charset required for this case
        encoder.setCharset(charset);
        // Execute the method under test
        byte[] result = encoder.footerBytes();
        // Verify the result
        assertNotNull(result, "Result must never be null");
        assertArrayEquals(expectedBytes, result, description);
    }

    @Test
    void whenPresentationFooterThrowsException_thenPropagate() {
        // Simulate a RuntimeException from getPresentationFooter()
        when(layoutMock.getPresentationFooter()).thenThrow(new RuntimeException("boom"));
        // The file footer is irrelevant but we stub it anyway
        when(layoutMock.getFileFooter()).thenReturn("ignored");
        // The exception should be propagated unchanged
        assertThrows(RuntimeException.class, () -> encoder.footerBytes(), "footerBytes() must propagate exceptions thrown by the layout");
    }
}
