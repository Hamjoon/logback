package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import org.junit.Test;

import java.io.*;
import java.net.*;

import static org.junit.Assert.*;

public class IncludeAction_openURL_4_SBTest {

    @Test
    public void testOpenURL() throws Exception {
        // ----- successful case -------------------------------------------------
        // create a temporary file with known content
        File tempFile = File.createTempFile("include-action-test", ".txt");
        tempFile.deleteOnExit();
        String expected = "logback-test-content";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(tempFile), "UTF-8")) {
            w.write(expected);
        }

        URL goodUrl = tempFile.toURI().toURL();

        IncludeAction action = new IncludeAction();

        InputStream is = action.openURL(goodUrl);
        assertNotNull("InputStream should not be null for a reachable URL", is);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            String line = br.readLine();
            assertEquals("Content read from InputStream must match the file content", expected, line);
        }

        // ----- failure case ----------------------------------------------------
        // URL that throws IOException when openStream() is invoked
        URL badUrl = new URL(null, "test://unreachable", new URLStreamHandler() {
            @Override
            protected URLConnection openConnection(URL u) {
                return new URLConnection(u) {
                    @Override
                    public void connect() throws IOException {
                        // no real connection
                    }

                    @Override
                    public InputStream getInputStream() throws IOException {
                        throw new IOException("forced failure for testing");
                    }
                };
            }
        });

        InputStream badIs = action.openURL(badUrl);
        assertNull("InputStream should be null when URL.openStream() throws IOException", badIs);
    }
}
