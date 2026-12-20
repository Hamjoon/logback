package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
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
     *   <li>converts the file to a URL and stores it in the {@link ch.qos.logback.core.Context}
     *       under the key {@link JoranConfigurator#CONFIGURATION_URL}</li>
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
            // we have to implement the only abstract method in GenericXMLConfigurator
            @Override
            protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
                // no implicit rules needed for this test
            }
        }

        // a real Context implementation that stores objects (so we can read back the URL)
        ContextBase context = new ContextBase();

        // create a spy so we can intercept the final doConfigure(InputStream,String) method
        RecordingConfigurator realConfigurator = new RecordingConfigurator();
        realConfigurator.setContext(context);
        RecordingConfigurator configurator = Mockito.spy(realConfigurator);

        // containers for the arguments we want to capture
        final InputStream[] capturedInputStream = new InputStream[1];
        final String[] capturedUrlString = new String[1];

        // intercept the final method and capture its arguments without executing the real logic
        Mockito.doAnswer(invocation -> {
            capturedInputStream[0] = invocation.getArgument(0);
            capturedUrlString[0] = invocation.getArgument(1);
            // do nothing else – we only want to record the call
            return null;
        }).when(configurator).doConfigure(Mockito.any(InputStream.class), Mockito.anyString());

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        configurator.doConfigure(tempFile);

        // -----------------------------------------------------------------
        // 4. Verify that the internal hooks were called with the expected values.
        // -----------------------------------------------------------------
        assertNotNull("doConfigure(InputStream, String) should have been invoked",
                capturedInputStream[0]);
        assertNotNull("URL string passed to doConfigure should not be null",
                capturedUrlString[0]);

        URL expectedUrl = tempFile.toURI().toURL();
        assertEquals("URL string passed to doConfigure must match the file URL",
                expectedUrl.toExternalForm(),
                capturedUrlString[0]);

        // The URL must also have been stored in the context under the standard key
        Object stored = context.getObject(JoranConfigurator.CONFIGURATION_URL);
        assertNotNull("Context should contain the configuration URL", stored);
        assertTrue("Stored object must be a URL", stored instanceof URL);
        assertEquals("Context must contain the same URL as the file URL",
                expectedUrl,
                stored);
    }
}
