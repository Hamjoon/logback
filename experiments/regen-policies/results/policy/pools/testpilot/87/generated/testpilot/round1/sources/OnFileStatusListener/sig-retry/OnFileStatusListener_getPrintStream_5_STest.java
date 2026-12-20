package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

public class OnFileStatusListener_getPrintStream_5_STest {

    @Test
    public void testGetPrintStream() throws Exception {
        // create a temporary file that the listener will write to
        Path tempPath = Files.createTempFile("OnFileStatusListenerTest", ".log");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();

        // instantiate the listener
        OnFileStatusListener listener = new OnFileStatusListener();

        // the current Logback version does not expose a public setFile(String) method.
        // Instead, set the private 'file' field via reflection.
        Field fileField = OnFileStatusListener.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(listener, tempFile);

        // obtain the protected getPrintStream() method via reflection
        Method getPrintStreamMethod = OnFileStatusListener.class
                .getDeclaredMethod("getPrintStream");
        getPrintStreamMethod.setAccessible(true);

        // first invocation – should create and return a non‑null PrintStream
        PrintStream ps1 = (PrintStream) getPrintStreamMethod.invoke(listener);
        assertNotNull("First call to getPrintStream() returned null", ps1);

        // write a test line and flush so that data is persisted
        String testLine = "JUnit‑Test‑Message";
        ps1.println(testLine);
        ps1.flush();

        // verify that the content was actually written to the file
        String fileContent = new String(Files.readAllBytes(tempPath));
        assertTrue("File does not contain the expected message",
                fileContent.contains(testLine));

        // second invocation – should return the same PrintStream instance
        PrintStream ps2 = (PrintStream) getPrintStreamMethod.invoke(listener);
        assertSame("Subsequent call to getPrintStream() did not return the same instance",
                ps1, ps2);

        // clean up
        ps1.close();
        Files.deleteIfExists(tempPath);
    }
}
