package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

class SSLContextFactoryBean_setProtocol_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        factoryBean = null;
    }

    @Test
    void setProtocolShouldStoreGivenValue() {
        // given
        String protocol = "TLSv1.2";
        // when
        factoryBean.setProtocol(protocol);
        // then
        assertEquals(protocol, factoryBean.getProtocol(), "The protocol set via setProtocol should be returned by getProtocol");
    }

    @Test
    void setProtocolShouldOverwritePreviousValue() {
        // given
        factoryBean.setProtocol("TLSv1");
        String newProtocol = "TLSv1.3";
        // when
        factoryBean.setProtocol(newProtocol);
        // then
        assertEquals(newProtocol, factoryBean.getProtocol(), "A subsequent call to setProtocol should replace the previous value");
    }

    @Test
    void setProtocolShouldAcceptNull() {
        // given
        // initialise with a non‑null value
        factoryBean.setProtocol("TLS");
        // when
        factoryBean.setProtocol(null);
        // then
        assertNull(factoryBean.getProtocol(), "setProtocol should allow null and getProtocol should then return null");
    }

    /**
     * Parameterized test covering a variety of inputs, including empty
     * strings, whitespace, and {@code null}. It confirms that the getter
     * mirrors whatever was supplied to the setter.
     *
     * @param protocol the protocol string to set; may be {@code null}
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "TLS", "TLSv1.2", "SSL", "   " })
    void setProtocolShouldStoreVariousValues(String protocol) {
        // when
        factoryBean.setProtocol(protocol);
        // then
        if (protocol == null) {
            assertNull(factoryBean.getProtocol(), "When null is set, getProtocol should return null");
        } else {
            assertEquals(protocol, factoryBean.getProtocol(), "The protocol set via setProtocol should be returned unchanged");
        }
    }

    /**
     * Repeatedly set different protocols to ensure the internal state
     * always reflects the most recent call. This mimics real‑world usage
     * where configuration may be changed programmatically.
     */
    @Test
    void setProtocolMultipleTimesKeepsLastValue() {
        // given a sequence of protocols
        String[] protocols = { "TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3", null, "SSL" };
        // when
        for (String p : protocols) {
            factoryBean.setProtocol(p);
        }
        // then
        assertEquals("SSL", factoryBean.getProtocol(), "After multiple calls, the last non‑null protocol should be stored");
    }
}
