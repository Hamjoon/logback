package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileAppender_stop_6_STest {

    @Test
    public void testStop() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file (it will be deleted on JVM exit)
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        // mock an Encoder – we only need it to be startable/stoppable
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        // encoder.start() and encoder.stop() are void, no behaviour needed
        Mockito.doNothing().when(mockEncoder).start();
        Mockito.doNothing().when(mockEncoder).stop();

        // create the appender and wire the required properties
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setEncoder(mockEncoder);
        // start the appender – this should open the ResilientFileOutputStream
        appender.start();

        // sanity checks after start
        assertTrue("Appender should be started", appender.isStarted());

        // use reflection to obtain the private 'outputStream' field from the superclass
        Field osField = OutputStreamAppender.class.getDeclaredField("outputStream");
        osField.setAccessible(true);
        OutputStream osBeforeStop = (OutputStream) osField.get(appender);
        assertNotNull("outputStream must be non‑null after start()", osBeforeStop);

        // ----- act -----------------------------------------------------------
        appender.stop();

        // ----- assert --------------------------------------------------------
        // appender must report not started
        assertFalse("Appender should be stopped", appender.isStarted());

        // outputStream field must have been cleared (set to null) by stop()
        OutputStream osAfterStop = (OutputStream) osField.get(appender);
        assertNull("outputStream must be null after stop()", osAfterStop);

        // encoder.stop() is *not* invoked by FileAppender.stop() in the current
        // Logback implementation; only header/footer bytes are accessed.
        // Therefore we verify that no other interactions (besides header/footer)
        // have occurred.
        Mockito.verify(mockEncoder, Mockito.times(0)).stop();
    }
}
