package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_setProtocol_13_SBTest {

    @Test
    public void testSetProtocol() throws Exception {
        // Arrange: create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act: set a specific protocol
        String expectedProtocol = "TLSv1.2";
        bean.setProtocol(expectedProtocol);

        // Assert: the protocol field should now contain the value we set.
        // Prefer the public getter if it exists; otherwise fall back to reflection.
        String actualProtocol;
        try {
            actualProtocol = bean.getProtocol(); // may exist in the real class
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Use reflection as a safety‑net
            java.lang.reflect.Field f = SSLContextFactoryBean.class.getDeclaredField("protocol");
            f.setAccessible(true);
            actualProtocol = (String) f.get(bean);
        }

        assertEquals("The protocol set via setProtocol should be stored correctly",
                     expectedProtocol, actualProtocol);
    }
}
