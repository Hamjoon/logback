package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class TrustManagerFactoryFactoryBean_setAlgorithm_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    static Stream<String> validNonEmptyAlgorithmProvider() {
        return Stream.of("PKIX");
    }

    static Stream<String> emptyStringProvider() {
        return Stream.of("");
    }

    static Stream<String> whitespaceStringProvider() {
        return Stream.of("   ");
    }

    static Stream<String> veryLongStringProvider() {
        String longStr = "AABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZ" + "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZ";
        return Stream.of(longStr);
    }

    static Stream<String> specialCharactersProvider() {
        return Stream.of("!@#$%^&*()_+-=[]{}|;':\",.<>/?`~");
    }

    static Stream<String> numericStringProvider() {
        return Stream.of("1234567890");
    }

    static Stream<String> unicodeStringProvider() {
        return Stream.of("アルゴリズム-测试-🚀");
    }

    static Stream<String> leadingTrailingWhitespaceProvider() {
        return Stream.of("  PKIX  ");
    }

    @Test
    void shouldStoreAlgorithmWhenSet() {
        // given
        String expectedAlgorithm = "MyCustomAlgorithm";
        // when
        factoryBean.setAlgorithm(expectedAlgorithm);
        // then
        assertEquals(expectedAlgorithm, factoryBean.getAlgorithm(), "The algorithm set via setAlgorithm should be retrievable via getAlgorithm");
    }

    @Test
    void shouldCreateTrustManagerFactoryUsingExplicitAlgorithm() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        String defaultAlgorithm = TrustManagerFactory.getDefaultAlgorithm();
        factoryBean.setAlgorithm(defaultAlgorithm);
        // when
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        // then
        assertNotNull(tmf, "TrustManagerFactory should not be null");
        assertEquals(defaultAlgorithm, tmf.getAlgorithm(), "The TrustManagerFactory should be created with the algorithm supplied via setAlgorithm");
    }

    @Test
    void shouldFallbackToDefaultAlgorithmWhenNoneIsSet() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given – no explicit algorithm is set
        // when
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        // then
        assertNotNull(tmf, "TrustManagerFactory should not be null");
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm(), "When no algorithm is set, the default algorithm should be used");
    }

    /**
     * Group: setAlgorithm - valid non‑empty string
     */
    @ParameterizedTest(name = "algorithm=''{0}''")
    @MethodSource("validNonEmptyAlgorithmProvider")
    void setAlgorithm_validNonEmptyString(String algorithm) {
        factoryBean.setAlgorithm(algorithm);
        assertEquals(algorithm, factoryBean.getAlgorithm(), "Non‑empty algorithm should be stored unchanged");
    }

    /**
     * Group: setAlgorithm - empty string
     */
    @ParameterizedTest(name = "algorithm=''{0}'' (empty)")
    @MethodSource("emptyStringProvider")
    void setAlgorithm_emptyString(String algorithm) {
        factoryBean.setAlgorithm(algorithm);
        assertEquals(algorithm, factoryBean.getAlgorithm(), "Empty string should be stored without alteration");
    }

    /**
     * Group: setAlgorithm - null value
     */
    @Test
    void setAlgorithm_nullValue() {
        factoryBean.setAlgorithm(null);
        assertNull(factoryBean.getAlgorithm(), "Null algorithm should be stored as null without throwing");
    }

    /**
     * Group: setAlgorithm - whitespace string
     */
    @ParameterizedTest(name = "algorithm=''{0}'' (whitespace only)")
    @MethodSource("whitespaceStringProvider")
    void setAlgorithm_whitespaceString(String algorithm) {
        factoryBean.setAlgorithm(algorithm);
        assertEquals(algorithm, factoryBean.getAlgorithm(), "Whitespace‑only string should be stored exactly as provided");
    }

    /**
     * Group: setAlgorithm - override previous value
     */
    @Test
    void setAlgorithm_overridePreviousValue() {
        // first value
        factoryBean.setAlgorithm("PKIX");
        // second value overrides the first
        factoryBean.setAlgorithm("SunX509");
        assertEquals("SunX509", factoryBean.getAlgorithm(), "The last call to setAlgorithm should overwrite any previous value");
    }

    /**
     * Group: setAlgorithm - very long string
     */
    @ParameterizedTest(name = "algorithm length={0}")
    @MethodSource("veryLongStringProvider")
    void setAlgorithm_veryLongString(String algorithm) {
        factoryBean.setAlgorithm(algorithm);
        assertEquals(algorithm, factoryBean.getAlgorithm(), "Very long algorithm strings should be stored unchanged");
    }

    /**
     * Group: setAlgorithm - special characters
     */
    @ParameterizedTest(name = "algorithm=''{0}'' (special chars)")
    @MethodSource("specialCharactersProvider")
    void setAlgorithm_specialCharacters(String algorithm) {
        factoryBean.setAlgorithm(algorithm);
        assertEquals(algorithm, factoryBean.getAlgorithm(), "Algorithm containing special characters should be stored exactly");
    }

    /**
     * Group: setAlgorithm - numeric string
     */
    @ParameterizedTest(name = "algorithm=''{0}'' (numeric)")
    @MethodSource("numericStringProvider")
    void setAlgorithm_numericString(String algorithm) {
        factoryBean.setAlgorithm(algorithm);
        assertEquals(algorithm, factoryBean.getAlgorithm(), "Numeric algorithm strings should be treated like any other string");
    }

    /**
     * Group: setAlgorithm - Unicode characters
     */
    @ParameterizedTest(name = "algorithm=''{0}'' (Unicode)")
    @MethodSource("unicodeStringProvider")
    void setAlgorithm_unicodeCharacters(String algorithm) {
        factoryBean.setAlgorithm(algorithm);
        assertEquals(algorithm, factoryBean.getAlgorithm(), "Unicode algorithm strings should be stored unchanged");
    }

    /**
     * Group: setAlgorithm - leading and trailing whitespace preserved
     */
    @ParameterizedTest(name = "algorithm=''{0}'' (leading/trailing whitespace)")
    @MethodSource("leadingTrailingWhitespaceProvider")
    void setAlgorithm_leadingAndTrailingWhitespace(String algorithm) {
        factoryBean.setAlgorithm(algorithm);
        assertEquals(algorithm, factoryBean.getAlgorithm(), "Leading and trailing whitespace must be preserved");
    }
}
