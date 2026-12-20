package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_3_SBTest {

    /**
     * Verifies that {@code GenericXMLConfigurator#doConfigure(String)} correctly
     * converts the supplied filename into a {@link File} and forwards it to the
     * {@code doConfigure(File)} overload.  The test uses a subclass that overrides
     * {@code doConfigure(File)} to capture the argument without performing any
     * real configuration work.
     */
    @Test
    public void testDoConfigure() throws IOException, JoranException {
        // create a temporary empty file – its content is irrelevant for this test
        Path tempPath = Files.createTempFile("logback-test-", ".xml");
        tempPath.toFile().deleteOnExit();

        // subclass that records the File passed to doConfigure(File)
        class RecordingConfigurator extends GenericXMLConfigurator {
            File receivedFile = null;

            @Override
            protected void doConfigure(File file) throws JoranException {
                // simply record the file; do not invoke the real configuration logic
                this.receivedFile = file;
            }
        }

        RecordingConfigurator configurator = new RecordingConfigurator();

        // invoke the final String‑based method
        configurator.doConfigure(tempPath.toString());

        // verify that the File overload was called with the correct File instance
        assertNotNull("The File overload should have been invoked", configurator.receivedFile);
        assertEquals("The File passed to doConfigure(File) must match the supplied path",
                tempPath.toAbsolutePath().toFile().getCanonicalPath(),
                configurator.receivedFile.getCanonicalPath());
    }
}
