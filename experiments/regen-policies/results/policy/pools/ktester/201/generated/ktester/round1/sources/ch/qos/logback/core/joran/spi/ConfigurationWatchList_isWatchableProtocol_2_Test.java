package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_isWatchableProtocol_2_Test {

    static Stream<String> watchableProtocolProvider() {
        return Stream.of(// exact lower‑case
        "file", "http", "https", // mixed case
        "FiLe", "HtTp", "HTtPs", // upper case
        "FILE", "HTTP", "HTTPS");
    }

    static Stream<String> nonWatchableProtocolProvider() {
        return Stream.of(// plain invalid protocols
        "ftp", "mailto", "xyz", // whitespace / empty strings
        "", "   ", "http ", " https", " http", "https ", // leading/trailing whitespace
        " http", "https ", "  file  ", // extra characters around protocol name
        "http://", "file://", "myhttp", "httpx", // non‑ASCII whitespace characters
        "\u2003https", "file\u00A0", // control characters embedded
        "http\n", "\thttps", // very long non‑watchable strings
        "x", "thisIsAVeryLongStringThatDoesNotMatchAnyWatchableProtocol");
    }

    @Test
    void shouldReturnTrueForHttpProtocol() {
        assertTrue(ConfigurationWatchList.isWatchableProtocol("http"));
    }

    @Test
    void shouldReturnTrueForHttpsProtocolCaseInsensitive() {
        assertTrue(ConfigurationWatchList.isWatchableProtocol("HTTPS"));
    }

    @Test
    void shouldReturnTrueForFileProtocolMixedCase() {
        assertTrue(ConfigurationWatchList.isWatchableProtocol("FiLe"));
    }

    @Test
    void shouldReturnFalseForNonWatchableProtocol() {
        assertFalse(ConfigurationWatchList.isWatchableProtocol("ftp"));
    }

    @Test
    void shouldReturnFalseForEmptyString() {
        assertFalse(ConfigurationWatchList.isWatchableProtocol(""));
    }

    @Test
    void shouldThrowNullPointerExceptionWhenProtocolIsNull() {
        // The implementation uses equalsIgnoreCase, which throws NPE for a null argument.
        // Cast null to String to disambiguate the overloaded method.
        assertThrows(NullPointerException.class, () -> ConfigurationWatchList.isWatchableProtocol((String) null));
    }

    /* -------------------------------------------------------------
     *  Positive cases – watchable protocols (case‑insensitive)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] protocol=''{0}'' → true")
    @MethodSource("watchableProtocolProvider")
    void shouldReturnTrueForWatchableProtocols(String protocol) {
        assertTrue(ConfigurationWatchList.isWatchableProtocol(protocol), () -> "Expected protocol '" + protocol + "' to be watchable");
    }

    /* -------------------------------------------------------------
     *  Negative cases – non‑watchable protocols or malformed strings
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] protocol=''{0}'' → false")
    @MethodSource("nonWatchableProtocolProvider")
    void shouldReturnFalseForNonWatchableProtocols(String protocol) {
        assertFalse(ConfigurationWatchList.isWatchableProtocol(protocol), () -> "Expected protocol '" + protocol + "' to be non‑watchable");
    }
}
