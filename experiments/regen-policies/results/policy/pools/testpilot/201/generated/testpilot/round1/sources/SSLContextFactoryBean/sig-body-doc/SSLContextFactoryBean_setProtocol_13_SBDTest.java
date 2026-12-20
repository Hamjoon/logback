package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests for {@link SSLContextFactoryBean#setProtocol(String)}.
 */
public class SSLContextFactoryBean_setProtocol_13_SBDTest {

    @Test
    public void testSetProtocol() throws Exception {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        String expectedProtocol = "TLSv1.2";

        // Act
        bean.setProtocol(expectedProtocol);

        // Assert – first try the public getter (if it exists)
        try {
            Method getter = SSLContextFactoryBean.class.getMethod("getProtocol");
            String actual = (String) getter.invoke(bean);
            assertEquals("Getter should return the protocol set via setProtocol()", expectedProtocol, actual);
        } catch (NoSuchMethodException e) {
            // Fallback to direct field access via reflection if no getter is present
            java.lang.reflect.Field field = SSLContextFactoryBean.class.getDeclaredField("protocol");
            field.setAccessible(true);
            String actual = (String) field.get(bean);
            assertEquals("Field 'protocol' should contain the value set via setProtocol()", expectedProtocol, actual);
        }

        // Additional sanity check: setting a different protocol overwrites the previous value
        String newProtocol = "TLSv1.3";
        bean.setProtocol(newProtocol);
        try {
            Method getter = SSLContextFactoryBean.class.getMethod("getProtocol");
            String actual = (String) getter.invoke(bean);
            assertEquals("Subsequent call to setProtocol should overwrite previous value", newProtocol, actual);
        } catch (NoSuchMethodException e) {
            java.lang.reflect.Field field = SSLContextFactoryBean.class.getDeclaredField("protocol");
            field.setAccessible(true);
            String actual = (String) field.get(bean);
            assertEquals("Subsequent call to setProtocol should overwrite previous value", newProtocol, actual);
        }
    }
}
