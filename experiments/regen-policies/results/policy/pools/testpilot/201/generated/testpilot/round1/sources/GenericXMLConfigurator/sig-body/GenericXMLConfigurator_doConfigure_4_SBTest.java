package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.net.URL;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_4_SBTest {

    /**
     * Verifies that {@link GenericXMLConfigurator#doConfigure(File)}:
     * <ul>
     *   <li>converts the file to a URL and passes it to {@code informContextOfURLUsedForConfiguration}</li>
     *   <li>opens a {@link java.io.FileInputStream} and forwards it together with the URL string to
     *       {@code doConfigure(InputStream, String)}</li>
     * </ul>
     */
    @Test
    public void testDoConfigure() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a tiny, well‑formed XML configuration file on disk.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("<configuration></configuration>");
        }

        // -----------------------------------------------------------------
        // 2. Prepare a configurator that records the calls we are interested in.
        // -----------------------------------------------------------------
        class RecordingConfigurator extends GenericXMLConfigurator {
            boolean doConfigureInputStreamCalled = false;
            InputStream receivedInputStream = null;
            String receivedUrlString = null;
            URL receivedContextUrl = null;

            @Override
            protected void doConfigure(InputStream is, String url) throws JoranException {
                doConfigureInputStreamCalled = true;
                receivedInputStream = is;
                receivedUrlString = url;
                // Do NOT call super – we only want to record the invocation.
            }

            @Override
            protected void informContextOfURLUsedForConfiguration(Context context, URL url) {
                receivedContextUrl = url;
                // Again, avoid the real implementation – we only need to know it was called.
            }
        }

        RecordingConfigurator configurator = new RecordingConfigurator();

        // -----------------------------------------------------------------
        // 3. Attach a mock Context (the configurator only stores it, we never use it).
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        configurator.doConfigure(tempFile);

        // -----------------------------------------------------------------
        // 5. Verify that the internal hooks were called with the expected values.
        // -----------------------------------------------------------------
        assertTrue("doConfigure(InputStream, String) should have been invoked",
                configurator.doConfigureInputStreamCalled);
        assertNotNull("InputStream passed to doConfigure should not be null",
                configurator.receivedInputStream);
        assertNotNull("URL string passed to doConfigure should not be null",
                configurator.receivedUrlString);

        URL expectedUrl = tempFile.toURI().toURL();
        assertEquals("URL string passed to doConfigure must match the file URL",
                expectedUrl.toExternalForm(),
                configurator.receivedUrlString);
        assertEquals("informContextOfURLUsedForConfiguration must receive the same URL",
                expectedUrl,
                configurator.receivedContextUrl);
    }
}
