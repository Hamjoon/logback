package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_setProtocol_13_SDTest {

    @Test
    public void testSetProtocol() {
        // Arrange: create a fresh bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Pre‑condition: the default protocol is "SSL" (as defined by SSLContextFactoryBean)
        assertEquals("Default protocol should be SSL before being set",
                     "SSL", bean.getProtocol());

        // Act: set a known protocol name
        String expectedProtocol = "TLSv1.2";
        bean.setProtocol(expectedProtocol);

        // Assert: the getter must return the same value that was set
        assertEquals("Protocol getter should return the value supplied to setProtocol",
                     expectedProtocol, bean.getProtocol());

        // Act: change the protocol to another valid value
        String anotherProtocol = "TLSv1.3";
        bean.setProtocol(anotherProtocol);

        // Assert: the new value must be reflected
        assertEquals("Protocol should be updated when setProtocol is called again",
                     anotherProtocol, bean.getProtocol());
    }
}
