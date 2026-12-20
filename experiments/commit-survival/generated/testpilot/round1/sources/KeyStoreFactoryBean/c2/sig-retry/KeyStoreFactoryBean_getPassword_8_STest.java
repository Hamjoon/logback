package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#getPassword()}.
 *
 * The original test used {@code bean.setPasswordFile(String)} which is not
 * present in the version of {@code KeyStoreFactoryBean} bundled with the
 * kata.  To keep the intent of the test (verify that the bean can read the
 * password from a file) we set the private {@code passwordFile} field via
 * reflection instead of a missing setter.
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

        try {
            // Use reflection to set the private 'passwordFile' field.
            Field passwordFileField = KeyStoreFactoryBean.class.getDeclaredField("passwordFile");
            passwordFileField.setAccessible(true);
            passwordFileField.set(bean, tempFile.toAbsolutePath().toString());

            // The bean should read the password from the file.
            assertEquals("fileSecret", bean.getPassword());
        } finally {
            // Clean up the temporary file.
            Files.deleteIfExists(tempFile);
        }
    }
}
