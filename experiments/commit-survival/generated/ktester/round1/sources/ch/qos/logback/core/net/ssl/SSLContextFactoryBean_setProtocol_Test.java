package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Assertions;

import java.lang.reflect.Field;
import java.util.stream.Stream;

/**
 * Unit tests for {@link SSLContextFactoryBean#setProtocol(String)} and the
 * corresponding stored value. The bean's {@code getProtocol()} method returns a
 * default value when no protocol has been set, therefore the tests retrieve the
 * actual stored field via reflection to verify that the value is stored
 * unchanged (including {@code null}).
 */
@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setProtocol_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple bean.
        factoryBean = null;
    }

    /**
     * Supplies the arguments for {@link #setProtocolStoresVariousValues(String, String)}.
     *
     * <ul>
     *   <li>Standard protocol string ("TLSv1.2")</li>
     *   <li>Null value</li>
     *   <li>Empty string</li>
     *   <li>Whitespace‑only string</li>
     *   <li>Arbitrary custom protocol identifier</li>
     * </ul>
     *
     * @return a stream of {@link Arguments}
     */
    static Stream<Arguments> protocolProvider() {
        return Stream.of(
                Arguments.of("TLSv1.2", "TLSv1.2"),
                Arguments.of(null, null),
                Arguments.of("", ""),
                Arguments.of("   ", "   "),
                Arguments.of("Custom-Protocol-123", "Custom-Protocol-123")
        );
    }

    /**
     * Retrieves the value of the private {@code protocol} field from the bean
     * using reflection. This bypasses the bean's {@code getProtocol()} defaulting
     * behaviour, allowing the tests to verify the exact stored value.
     *
     * @return the protocol stored inside {@code factoryBean}, possibly {@code null}
     */
    private String getStoredProtocol() {
        try {
            Field field = SSLContextFactoryBean.class.getDeclaredField("protocol");
            field.setAccessible(true);
            return (String) field.get(factoryBean);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access protocol field via reflection", e);
        }
    }

    @Test
    @DisplayName("Default protocol should be null")
    void defaultProtocolIsNull() {
        Assertions.assertNull(getStoredProtocol(),
                "When no protocol is set, the stored value should be null.");
    }

    @Test
    @DisplayName("setProtocol stores the supplied value")
    void setProtocolStoresValue() {
        String protocol = "TLSv1.3";
        // when
        factoryBean.setProtocol(protocol);
        // then
        Assertions.assertEquals(protocol, getStoredProtocol(),
                "The stored protocol should match the value set via setProtocol().");
    }

    @Test
    @DisplayName("setProtocol accepts null without throwing")
    void setProtocolAcceptsNull() {
        // when
        factoryBean.setProtocol(null);
        // then
        Assertions.assertNull(getStoredProtocol(),
                "After setting a null protocol, the stored value should be null.");
    }

    @Test
    @DisplayName("setProtocol can be called multiple times")
    void setProtocolCanBeCalledMultipleTimes() {
        String first = "TLSv1.2";
        String second = "TLSv1.3";
        factoryBean.setProtocol(first);
        Assertions.assertEquals(first, getStoredProtocol(),
                "First protocol value should be stored correctly.");
        factoryBean.setProtocol(second);
        Assertions.assertEquals(second, getStoredProtocol(),
                "Second protocol value should replace the first one.");
    }

    /**
     * Parameterized test that covers the set of protocol values described in the
     * JSON test cases: normal protocol, empty string, whitespace‑only string,
     * custom identifier and {@code null}.
     *
     * @param input    the value passed to {@code setProtocol}
     * @param expected the value we expect the bean to store
     */
    @ParameterizedTest(name = "setProtocol(''{0}'') → stored protocol ''{1}''")
    @MethodSource("protocolProvider")
    @DisplayName("setProtocol stores various kinds of input unchanged")
    void setProtocolStoresVariousValues(String input, String expected) {
        // when
        factoryBean.setProtocol(input);
        // then
        Assertions.assertEquals(expected, getStoredProtocol(),
                () -> "Expected stored protocol to be " + (expected == null ? "null" : "'" + expected + "'")
                        + " after setProtocol('" + input + "').");
    }
}