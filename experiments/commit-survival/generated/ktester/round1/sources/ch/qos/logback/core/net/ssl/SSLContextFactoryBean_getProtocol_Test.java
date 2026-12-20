package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getProtocol_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
    }

    /**
     * Provides a stream of arguments: the value passed to {@code setProtocol}
     * and the expected result from {@code getProtocol()}.
     */
    private static Stream<Arguments> protocolProvider() {
        // a very long string (1000 'A's)
        String longString = "A".repeat(1000);
        return Stream.of(// never set – covered by the simple test above, but kept for completeness
        Arguments.of(null, SSL.DEFAULT_PROTOCOL, "Never set (null) → default"), // explicit null
        Arguments.of(null, SSL.DEFAULT_PROTOCOL, "Explicit null → default"), // empty string – should be returned unchanged
        Arguments.of("", "", "Empty string should be returned as‑is"), // typical TLS version
        Arguments.of("TLSv1.3", "TLSv1.3", "Standard protocol name"), // legacy protocol name
        Arguments.of("SSLv3", "SSLv3", "Legacy protocol name"), // whitespace preservation
        Arguments.of("   TLSv1.2   ", "   TLSv1.2   ", "Leading/trailing whitespace is preserved"), // very long protocol name
        Arguments.of(longString, longString, "Very long protocol name is returned unchanged"));
    }

    @Test
    void getProtocol_returnsDefaultWhenNotSet() {
        // given: a freshly created bean with no protocol configured
        // when
        String protocol = factoryBean.getProtocol();
        // then
        assertEquals(SSL.DEFAULT_PROTOCOL, protocol, "When no protocol is set, getProtocol() should return SSL.DEFAULT_PROTOCOL");
    }

    @Test
    void getProtocol_returnsConfiguredValue() {
        // given
        String expected = "TLSv1.2";
        factoryBean.setProtocol(expected);
        // when
        String actual = factoryBean.getProtocol();
        // then
        assertEquals(expected, actual, "When a protocol is configured, getProtocol() should return the configured value");
    }

    @Test
    void getProtocol_returnsDefaultWhenExplicitlySetToNull() {
        // given
        factoryBean.setProtocol(null);
        // when
        String protocol = factoryBean.getProtocol();
        // then
        assertEquals(SSL.DEFAULT_PROTOCOL, protocol, "When protocol is explicitly set to null, getProtocol() should fall back to SSL.DEFAULT_PROTOCOL");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("protocolProvider")
    void getProtocol_variousInputs(String setValue, String expected, String description) {
        // given
        factoryBean.setProtocol(setValue);
        // when
        String actual = factoryBean.getProtocol();
        // then
        assertEquals(expected, actual, description);
    }

    @Test
    void getProtocol_multipleAssignments_lastOneWins() {
        // given: first assign a value, then a different one
        factoryBean.setProtocol("TLSv1.2");
        factoryBean.setProtocol("TLSv1.1");
        // when
        String actual = factoryBean.getProtocol();
        // then
        assertEquals("TLSv1.1", actual, "The most recent call to setProtocol should determine the returned value");
    }

    @Test
    void getProtocol_emptyStringThenNull_fallsBackToDefault() {
        // given: set to empty string first
        factoryBean.setProtocol("");
        // when: explicitly set to null afterwards
        factoryBean.setProtocol(null);
        String actual = factoryBean.getProtocol();
        // then
        assertEquals(SSL.DEFAULT_PROTOCOL, actual, "After setting an empty string, a subsequent null should cause fallback to the default protocol");
    }
}