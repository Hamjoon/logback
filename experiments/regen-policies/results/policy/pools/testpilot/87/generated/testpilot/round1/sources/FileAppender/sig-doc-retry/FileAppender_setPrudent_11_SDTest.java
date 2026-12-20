package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;

import java.io.File;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileAppender_setPrudent_11_SDTest {

    @Test
    public void testSetPrudent() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary file that the appender will write to.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        // -----------------------------------------------------------------
        // 2. Create a FileAppender with prudent = true and verify that it
        //    uses ResilientFileOutputStream with the prudent flag enabled.
        // -----------------------------------------------------------------
        FileAppender<Object> prudentAppender = new FileAppender<>();
        // ContextUtil#getContext() is an instance method in this version of Logback
        prudentAppender.setContext(new ContextUtil().getContext());
        prudentAppender.setFile(tempFile.getAbsolutePath());
        prudentAppender.setPrudent(true);
        prudentAppender.start();

        // obtain the (protected) outputStream field via reflection
        Field osField = OutputStreamAppender.class.getDeclaredField("outputStream");
        osField.setAccessible(true);
        OutputStream osPrudent = (OutputStream) osField.get(prudentAppender);

        assertTrue(
                "When prudent is true the output stream must be a ResilientFileOutputStream",
                osPrudent instanceof ResilientFileOutputStream);

        // verify that the ResilientFileOutputStream is actually in prudent mode
        ResilientFileOutputStream rfosPrudent = (ResilientFileOutputStream) osPrudent;
        // the prudent flag is private – access it via reflection
        Field prudentFlagField = ResilientFileOutputStream.class.getDeclaredField("prudent");
        prudentFlagField.setAccessible(true);
        boolean prudentFlag = (Boolean) prudentFlagField.get(rfosPrudent);
        assertTrue("ResilientFileOutputStream should report prudent = true", prudentFlag);

        prudentAppender.stop();

        // -----------------------------------------------------------------
        // 3. Create a second FileAppender with prudent = false (default) and
        //    verify that it does NOT use ResilientFileOutputStream.
        // -----------------------------------------------------------------
        FileAppender<Object> nonPrudentAppender = new FileAppender<>();
        nonPrudentAppender.setContext(new ContextUtil().getContext());
        nonPrudentAppender.setFile(tempFile.getAbsolutePath());
        // explicit false for clarity
        nonPrudentAppender.setPrudent(false);
        nonPrudentAppender.start();

        OutputStream osNonPrudent = (OutputStream) osField.get(nonPrudentAppender);
        assertFalse(
                "When prudent is false the output stream must NOT be a ResilientFileOutputStream",
                osNonPrudent instanceof ResilientFileOutputStream);

        nonPrudentAppender.stop();
    }
}
