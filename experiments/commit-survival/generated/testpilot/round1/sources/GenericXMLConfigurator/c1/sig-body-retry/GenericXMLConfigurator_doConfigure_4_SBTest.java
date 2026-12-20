package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.classic.joran.JoranConfigurator;   // concrete implementation
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link GenericXMLConfigurator#doConfigure(java.io.File)}.
 * The test verifies that a non‑existent configuration file triggers a
 * {@link JoranException} with the expected error message.
 */
public class GenericXMLConfigurator_doConfigure_4_SBTest {

    @Test
    public void testDoConfigure_fileNotFound_throwsJoranException() {
        // Arrange: a file that definitely does not exist
        File missingFile = new File("this_file_should_not_exist_12345.xml");
        assertFalse("Pre‑condition: file must not exist", missingFile.exists());

        // Use a real Context implementation – it does not need any special behaviour
        ContextBase context = new ContextBase();

        // The class under test – use a concrete subclass of GenericXMLConfigurator
        GenericXMLConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // Act & Assert
        try {
            configurator.doConfigure(missingFile);
            fail("Expected JoranException because the file does not exist");
        } catch (JoranException je) {
            // Verify that the exception message contains the expected fragment
            String msg = je.getMessage();
            assertNotNull("Exception message should not be null", msg);
            assertTrue("Exception message should mention the missing file path",
                    msg.contains("Could not open"));
            assertTrue("Exception message should contain the file name",
                    msg.contains(missingFile.getPath()));
        }
    }
}
