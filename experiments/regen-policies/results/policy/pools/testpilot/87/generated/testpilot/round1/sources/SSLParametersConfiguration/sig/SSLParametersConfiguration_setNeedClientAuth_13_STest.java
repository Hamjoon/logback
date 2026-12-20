package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setNeedClientAuth(Boolean)}.
 */
public class SSLParametersConfiguration_setNeedClientAuth_13_STest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Use reflection to access the private field that stores the value.
        Field needClientAuthField = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        needClientAuthField.setAccessible(true);

        // Initially the field should be null.
        assertThat(needClientAuthField.get(config), Matchers.nullValue());

        // Act & Assert – set to TRUE
        config.setNeedClientAuth(Boolean.TRUE);
        assertThat(needClientAuthField.get(config), Matchers.equalTo(Boolean.TRUE));

        // Act & Assert – set to FALSE
        config.setNeedClientAuth(Boolean.FALSE);
        assertThat(needClientAuthField.get(config), Matchers.equalTo(Boolean.FALSE));

        // Act & Assert – set back to null
        config.setNeedClientAuth(null);
        assertThat(needClientAuthField.get(config), Matchers.nullValue());
    }
}
