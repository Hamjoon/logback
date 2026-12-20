package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.layout.EchoLayout;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;

/**
 * Tests the protected {@code writeOut(E)} method of {@link FileAppender}.
 * The test covers both the non‑prudent and prudent execution paths.
 */
public class FileAppender_writeOut_14_SBTest {

    @Test
    public void testWriteOut() throws Exception {
        // -----------------------------------------------------------------
        // Common test data
        // -----------------------------------------------------------------
        final String message1 = "non‑prudent‑message";
        final String message2 = "prudent‑message";

        // -----------------------------------------------------------------
        // 1) Non‑prudent mode – the method should delegate to the superclass
        //    implementation which writes directly to the file.
        // -----------------------------------------------------------------
        File tempFile1 = File.createTempFile("logback-test-nonprudent", ".log");
        tempFile1.deleteOnExit();

        ContextBase context1 = new ContextBase();

        FileAppender<String> appender1 = new FileAppender<>();
        appender1.setContext(context1);
        appender1.setFile(tempFile1.getAbsolutePath());
        appender1.setPrudent(false);               // non‑prudent
        appender1.setAppend(false);                // start with a clean file

        // simple layout that writes the raw message followed by a newline
        EchoLayout<String> layout1 = new EchoLayout<>();
        layout1.setContext(context1);
        layout1.start();
        appender1.setLayout(layout1);

        appender1.start();

        // invoke the protected writeOut(E) via reflection
        Method writeOutMethod = FileAppender.class.getDeclaredMethod("writeOut", Object.class);
        writeOutMethod.setAccessible(true);
        writeOutMethod.invoke(appender1, message1);

        appender1.stop();

        // verify that the message was written to the file
        String fileContent1 = new String(Files.readAllBytes(tempFile1.toPath()));
        assertTrue("File should contain the non‑prudent message", fileContent1.contains(message1));

        // -----------------------------------------------------------------
        // 2) Prudent mode – the method should call safeWriteOut(event)
        //    which uses ResilientFileOutputStream.
        // -----------------------------------------------------------------
        File tempFile2 = File.createTempFile("logback-test-prudent", ".log");
        tempFile2.deleteOnExit();

        ContextBase context2 = new ContextBase();

        FileAppender<String> appender2 = new FileAppender<>();
        appender2.setContext(context2);
        appender2.setFile(tempFile2.getAbsolutePath());
        appender2.setPrudent(true);                // prudent mode
        appender2.setAppend(true);                 // file must exist for prudent mode

        // reuse a simple layout
        EchoLayout<String> layout2 = new EchoLayout<>();
        layout2.setContext(context2);
        layout2.start();
        appender2.setLayout(layout2);

        appender2.start();

        // invoke writeOut(E) again via reflection
        writeOutMethod.invoke(appender2, message2);

        appender2.stop();

        // verify that the prudent message was written
        String fileContent2 = new String(Files.readAllBytes(tempFile2.toPath()));
        assertTrue("File should contain the prudent message", fileContent2.contains(message2));
    }
}
