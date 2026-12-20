package ch.qos.logback.core.testUtil;

import java.nio.charset.Charset;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_footerBytes_Test {

    /**
     * The encoder under test – created as a spy to allow stubbing of {@code encodeString()}.
     */
    private DummyEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy before each test to avoid cross‑test interference.
        encoder = spy(new DummyEncoder<>());
        // The default charset is not relevant for the stubbed encodeString,
        // but we set it to avoid any NPEs if the real implementation were called.
        encoder.setCharset(Charset.defaultCharset());
    }

    /**
     * Supplies the two null‑footer scenarios for the parameterised test.
     */
    private static Stream<Arguments> nullFooterProvider() {
        return Stream.of(
                Arguments.of("default null (no call to setFileFooter)", false),
                Arguments.of("explicit null via setFileFooter(null)", true)
        );
    }

    @Test
    @DisplayName("footerBytes() returns null when fileFooter is not set")
    void whenFileFooterIsNull_thenFooterBytesReturnsNull() {
        // given – fileFooter is left as null (default state)
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNull(result, "footerBytes() should return null when fileFooter is null");
    }

    @Test
    @DisplayName("footerBytes() returns encoded bytes when fileFooter is set")
    void whenFileFooterIsSet_thenFooterBytesReturnsEncodedBytes() {
        // given
        String footer = "myFooter";
        encoder.setFileFooter(footer);
        // Stub the encodeString method to return a deterministic byte array.
        byte[] expectedBytes = new byte[] { 10, 20, 30 };
        doReturn(expectedBytes).when(encoder).encodeString(footer);
        // when
        byte[] actual = encoder.footerBytes();
        // then
        assertArrayEquals(expectedBytes, actual,
                "footerBytes() should return the bytes produced by encodeString()");
        // Verify that encodeString was invoked exactly once with the correct argument.
        verify(encoder, times(1)).encodeString(footer);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullFooterProvider")
    @DisplayName("footerBytes() returns null when fileFooter is null")
    void footerBytesReturnsNullWhenFileFooterIsNull(String caseDescription, boolean setExplicitNull) {
        // given
        if (setExplicitNull) {
            encoder.setFileFooter(null);
        }
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNull(result, "footerBytes() should return null when fileFooter is null");
    }

    @Test
    @DisplayName("footerBytes() throws NullPointerException when charset is null")
    void footerBytesThrowsNPEWhenCharsetNullAndFileFooterSet() {
        // given: a non‑null footer but no charset (null)
        encoder.setCharset(null);
        encoder.setFileFooter("someFooter");
        // when / then
        assertThrows(NullPointerException.class,
                () -> encoder.footerBytes(),
                "When charset is null, encodeString should throw NullPointerException");
    }
}