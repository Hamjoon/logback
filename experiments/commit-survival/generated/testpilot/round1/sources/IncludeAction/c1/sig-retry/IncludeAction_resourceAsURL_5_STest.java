package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;

import static org.junit.Assert.*;

public class IncludeAction_resourceAsURL_5_STest {

    @Test
    public void testResourceAsURL() throws ActionException, IOException {
        // Prepare the action with a real Context
        IncludeAction action = new IncludeAction();
        action.setContext(new ContextBase());

        // 1. Class‑path resource – should be resolved to a non‑null URL
        String classpathResource = "java/lang/String.class";
        URL classpathUrl = action.resourceAsURL(classpathResource);
        assertNotNull("Classpath resource should be resolved", classpathUrl);
        assertTrue("URL should point to a .class file",
                classpathUrl.toString().endsWith(classpathResource));

        // 2. File system resource – create a temporary file and resolve it
        File tempFile = File.createTempFile("include-action-test", ".txt");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("logback test");
        }

        // Use a proper file URL (e.g. "file:/...") – this is what IncludeAction expects
        String fileUrlString = tempFile.toURI().toURL().toString();
        URL fileUrl = action.resourceAsURL(fileUrlString);
        assertNotNull("File resource should be resolved", fileUrl);
        assertEquals("file", fileUrl.getProtocol());
        assertEquals("URL should point to the temporary file",
                tempFile.getCanonicalFile().toURI().toURL(), fileUrl);

        // Clean‑up
        assertTrue("Temporary file should be deleted", tempFile.delete());

        // 3. Empty attribute – should return null (and not throw)
        URL emptyUrl = action.resourceAsURL("");
        assertNull("Empty resource attribute should return null", emptyUrl);
    }
}
