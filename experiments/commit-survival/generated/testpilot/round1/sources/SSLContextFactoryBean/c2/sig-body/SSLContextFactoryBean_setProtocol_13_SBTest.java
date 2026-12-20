package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class SSLContextFactoryBean_setProtocol_13_SBTest {

    @Test
    public void testSetProtocol() {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        String expectedProtocol = "TLSv1.2";

        // Act
        bean.setProtocol(expectedProtocol);

        // Assert – try to read the value via a public getter if it exists,
        // otherwise fall back to reflective field access.
        try {
            Method getter = SSLContextFactoryBean.class.getMethod("getProtocol");
            String actual = (String) getter.invoke(bean);
            assertEquals("Protocol should be set via setter", expectedProtocol, actual);
        } catch (NoSuchMethodException nsme) {
            // No public getter – use reflection on the private field.
            try {
                Field protocolField = SSLContextFactoryBean.class.getDeclaredField("protocol");
                protocolField.setAccessible(true);
                String actual = (String) protocolField.get(bean);
                assertEquals("Protocol field should be set via setter", expectedProtocol, actual);
            } catch (Exception e) {
                fail("Unable to verify protocol field via reflection: " + e);
            }
        } catch (Exception e) {
            fail("Exception while invoking getProtocol(): " + e);
        }
    }
}
