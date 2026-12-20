package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileAppender#setBufferSize(FileSize)}.
 */
public class FileAppender_setBufferSize_13_STest {

    @Test
    public void testSetBufferSize() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary file that the appender will write to.
        // -----------------------------------------------------------------
        File tempFile = FileUtil.createTempFile("fa-test", ".log");
        tempFile.deleteOnExit();

        // -----------------------------------------------------------------
        // 2. Create a concrete FileAppender instance (anonymous subclass)
        // -----------------------------------------------------------------
        FileAppender<Object> appender = new FileAppender<Object>() {
            // No extra behaviour – we just need a concrete class.
        };
        appender.setContext(ContextUtil.getContextBase());
        appender.setFile(tempFile.getAbsolutePath());

        // -----------------------------------------------------------------
        // 3. Verify the default buffer size (should be CoreConstants.DEFAULT_BUFFER_SIZE)
        // -----------------------------------------------------------------
        assertEquals(CoreConstants.DEFAULT_BUFFER_SIZE,
                appender.getBufferSize().getSize());

        // -----------------------------------------------------------------
        // 4. Change the buffer size via the setter under test.
        // -----------------------------------------------------------------
        final long newSize = 32 * 1024L; // 32 KiB
        FileSize newBufferSize = new FileSize(newSize);
        appender.setBufferSize(newBufferSize);

        // -----------------------------------------------------------------
        // 5. The getter must now return the value we set.
        // -----------------------------------------------------------------
        assertEquals(newSize, appender.getBufferSize().getSize());

        // -----------------------------------------------------------------
        // 6. Start the appender – this creates the underlying ResilientFileOutputStream.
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
        assertEquals((int) newSize, actualBufferSize);
    }
}
