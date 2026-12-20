package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyStoreFactoryBean_getType_4_STest {

    @Test
    public void testGetType() {
        // Create a new instance of the bean
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // By default the type should be null (no value set yet)
        assertNull("Default type should be null", bean.getType());

        // Set a specific type and verify that getType returns it
        bean.setType("PKCS12");
        assertEquals("PKCS12", bean.getType());

        // Change the type again and verify the new value
        bean.setType("JKS");
        assertThat(bean.getType(), Matchers.is("JKS"));
    }
}
