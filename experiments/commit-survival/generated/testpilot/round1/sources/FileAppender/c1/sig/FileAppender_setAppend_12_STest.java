package ch.qos.logback.core;

import ch.qos.logback.core.encoder.EchoEncoder;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileAppender#setAppend(boolean)}.
 */
public class FileAppender_setAppend_12_STest {

    @Test
    public void testSetAppend() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a temporary file that the appender will write to.
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        // --------------------------------------------------------------------
        // 1) Verify that when append is set to false the underlying
        //    ResilientFileOutputStream is created with append = false.
        // --------------------------------------------------------------------
        FileAppender<Object> appenderFalse = new FileAppender<>();
        appenderFalse.setContext(new ContextBase());
        appenderFalse.setFile(tempFile.getAbsolutePath());
        appenderFalse.setEncoder(new EchoEncoder<>()); // a no‑op encoder is sufficient
        appenderFalse.setAppend(false);
        appenderFalse.start();

        // The OutputStreamAppender (super‑class) holds the concrete output stream
        // in a protected field named "outputStream".  We reach into it via reflection.
        Field osField = OutputStreamAppender.class.getDeclaredField("outputStream");
        osField.setAccessible(true);
        Object outputStreamFalse = osField.get(appenderFalse);
        assertNotNull("outputStream should have been created", outputStreamFalse);

        // ResilientFileOutputStream stores the append flag in a private field called "append".
        Field appendField = outputStreamFalse.getClass().getDeclaredField("append");
        appendField.setAccessible(true);
        boolean actualAppendFalse = (boolean) appendField.get(outputStreamFalse);
        assertFalse("Appender configured with setAppend(false) must use append = false",
                actualAppendFalse);

        appenderFalse.stop();

        // --------------------------------------------------------------------
        // 2) Verify that when append is set to true the underlying stream is
        //    created with append = true.
        // --------------------------------------------------------------------
        FileAppender<Object> appenderTrue = new FileAppender<>();
        appenderTrue.setContext(new ContextBase());
        appenderTrue.setFile(tempFile.getAbsolutePath());
        appenderTrue.setEncoder(new EchoEncoder<>());
        appenderTrue.setAppend(true);
        appenderTrue.start();

        Object outputStreamTrue = osField.get(appenderTrue);
        assertNotNull("outputStream should have been created", outputStreamTrue);

        Field appendFieldTrue = outputStreamTrue.getClass().getDeclaredField("append");
        appendFieldTrue.setAccessible(true);
        boolean actualAppendTrue = (boolean) appendFieldTrue.get(outputStreamTrue);
        assertTrue("Appender configured with setAppend(true) must use append = true",
                actualAppendTrue);

        appenderTrue.stop();
    }
}
