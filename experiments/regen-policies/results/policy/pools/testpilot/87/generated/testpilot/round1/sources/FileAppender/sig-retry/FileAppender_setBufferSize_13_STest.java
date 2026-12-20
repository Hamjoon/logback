package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileAppender#setBufferSize(int)}.
 */
public class FileAppender_setBufferSize_13_STest {

    @Test
    public void testSetBufferSize() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary file that the appender will write to.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("fa-test", ".log");
        tempFile.deleteOnExit();

        // -----------------------------------------------------------------
        // 2. Create a concrete FileAppender instance (anonymous subclass)
        // -----------------------------------------------------------------
        FileAppender<Object> appender = new FileAppender<Object>() {
            // No extra behaviour – we just need a concrete class.
        };
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());

        // -----------------------------------------------------------------
        // 3. Verify the default buffer size (should be the default used by
        //    OutputStreamAppender, typically 8192 bytes).
        // -----------------------------------------------------------------
        int defaultBufferSize = appender.getBufferSize();
        // The exact default value is defined in OutputStreamAppender; we just
        // ensure it is a positive number.
        assertTrue("Default buffer size should be positive", defaultBufferSize > 0);

        // -----------------------------------------------------------------
        // 4. Change the buffer size via the setter under test.
        // -----------------------------------------------------------------
        final int newSize = 32 * 1024; // 32 KiB
        appender.setBufferSize(newSize);

        // -----------------------------------------------------------------
        // 5. The getter must now return the value we set.
        // -----------------------------------------------------------------
        assertEquals(newSize, appender.getBufferSize());

        // -----------------------------------------------------------------
        // 6. Start the appender – this creates the underlying
        //    ResilientFileOutputStream.
        // -----------------------------------------------------------------
        appender.start();
        assertTrue(appender.isStarted());

        // -----------------------------------------------------------------
        // 7. Retrieve the private 'outputStream' field via reflection.
        // -----------------------------------------------------------------
        Field osField = FileAppender.class.getDeclaredField("outputStream");
        osField.setAccessible(true);
        OutputStream os = (OutputStream) osField.get(appender);
        assertNotNull(os);
        assertTrue(os instanceof ResilientFileOutputStream);

        // -----------------------------------------------------------------
        // 8. Verify that the ResilientFileOutputStream was configured with the
        //    buffer size we supplied.
        // -----------------------------------------------------------------
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) os;
        Field bufSizeField = ResilientFileOutputStream.class.getDeclaredField("bufferSize");
        bufSizeField.setAccessible(true);
        int actualBufferSize = (int) bufSizeField.get(rfos);
        assertEquals(newSize, actualBufferSize);
    }
}
