package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test class for {@link SSLContextFactoryBean#getProtocol()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The default protocol is {@code null} (i.e., not set).</li>
 *   <li>After invoking {@code setProtocol(String)} the getter returns the exact value supplied.</li>
 * </ul>
 *
 * Only a single {@code @Test} method is provided as required.
 */
public class SSLContextFactoryBean_getProtocol_12_STest {

    @Test
    public void testGetProtocol() {
        // Arrange: create the bean and inject a mock ContextAware (required by the bean)
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        ContextAware mockContext = Mockito.mock(ContextAware.class);
        bean.setContext(mockContext);

        // Act & Assert: default protocol should be null
        assertNull("Protocol should be null before it is set", bean.getProtocol());

        // Act: set a specific protocol
        String expectedProtocol = "TLSv1.2";
        bean.setProtocol(expectedProtocol);

        // Assert: getter must return the value that was set
        assertEquals("Getter should return the protocol that was set", expectedProtocol, bean.getProtocol());
    }
}
