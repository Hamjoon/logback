package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import org.junit.Test;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class IncludeAction_openURL_4_STest {

    @Test
    public void testOpenURL() throws Exception {
        // ----- happy path: existing temporary file -----
        // create a temporary file with known content
        Path tempFile = Files.createTempFile("include-action-test", ".txt");
        try {
            String expected = "Logback IncludeAction test content";
            Files.writeString(tempFile, expected);

            // obtain a URL pointing to the temporary file
            URL url = tempFile.toUri().toURL();

            // invoke the method under test
            IncludeAction action = new IncludeAction();
            InputStream is = action.openURL(url);
            assertNotNull("InputStream should not be null for a valid URL", is);

            // read the content back
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            assertEquals("Content read from InputStream must match the file content", expected, sb.toString());

            // ----- error path: non‑existent file -----
            // delete the file so the URL now points to a missing resource
            Files.deleteIfExists(tempFile);
            URL missingUrl = tempFile.toUri().toURL();

            try {
                action.openURL(missingUrl);
                fail("Expected an IOException when opening a non‑existent URL");
            } catch (IOException e) {
                // expected – the implementation should propagate the IOException
                assertTrue("Exception message should mention the missing file",
                        e.getMessage().contains(tempFile.getFileName().toString()));
            }
        } finally {
            // ensure cleanup in case the test fails before deletion
            Files.deleteIfExists(tempFile);
        }
    }
}
