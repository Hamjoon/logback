package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link KeyStoreFactoryBean#getPassword()}.
 */
public class KeyStoreFactoryBean_getPassword_8_STest {

    @Test
    public void testGetPassword() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1 – password set directly via the setter.
        // -----------------------------------------------------------------
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setPassword("directSecret");
        assertEquals("directSecret", bean.getPassword());

        // -----------------------------------------------------------------
        // Scenario 2 – password supplied via a file.
        // -----------------------------------------------------------------
        // Reset the bean so that the direct password does not interfere.
        bean.setPassword(null);
        // Create a temporary file containing the password.
        Path tempFile = Files.createTempFile("ksfb-test-pwd", ".txt");
        Files.write(tempFile, "fileSecret".getBytes(StandardCharsets.UTF_8));

        // Point the bean to the temporary file.
        bean.setPasswordFile(tempFile.toAbsolutePath().toString());

        // The bean should read the password from the file.
        assertEquals("fileSecret", bean.getPassword());

        // Clean up the temporary file.
        Files.deleteIfExists(tempFile);
    }
}
