package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.lang.reflect.Constructor;

/**
 * Tests the {@link ResilientFileOutputStream#getFile()} method.
 */
public class ResilientFileOutputStream_getFile_2_SBTest {

    @Test
    public void testGetFile() {
        // create a temporary file that will be used for the stream
        File tempFile = null;
        try {
            tempFile = File.createTempFile("rfos-test", ".log");
            tempFile.deleteOnExit();
        } catch (Exception e) {
            fail("Unable to create temporary file: " + e);
        }

        // instantiate ResilientFileOutputStream via reflection – the concrete
        // constructor signature may vary between Logback versions, so we look
        // for any constructor whose first argument is a File.
        ResilientFileOutputStream rfos = null;
        try {
            Constructor<?>[] ctors = ResilientFileOutputStream.class.getDeclaredConstructors();
            for (Constructor<?> ctor : ctors) {
                Class<?>[] paramTypes = ctor.getParameterTypes();
                if (paramTypes.length > 0 && paramTypes[0] == File.class) {
                    Object[] args = new Object[paramTypes.length];
                    args[0] = tempFile;                     // the file we created
                    // fill the remaining parameters with sensible defaults
                    for (int i = 1; i < paramTypes.length; i++) {
                        Class<?> pt = paramTypes[i];
                        if (pt == boolean.class) {
                            args[i] = false;
                        } else if (pt == int.class) {
                            args[i] = 0;
                        } else {
                            args[i] = null; // fallback for any other reference type
                        }
                    }
                    ctor.setAccessible(true);
                    rfos = (ResilientFileOutputStream) ctor.newInstance(args);
                    break;
                }
            }
        } catch (Exception e) {
            fail("Failed to instantiate ResilientFileOutputStream via reflection: " + e);
        }

        assertNotNull("ResilientFileOutputStream instance should be created", rfos);

        // verify that getFile() returns the same File instance supplied to the constructor
        File returnedFile = rfos.getFile();
        assertEquals("The file returned by getFile() must be the one passed to the constructor",
                     tempFile, returnedFile);
        // a simple additional check using a Hamcrest matcher
        assertThat("Returned file path should end with the temporary file name",
                   returnedFile.getAbsolutePath(),
                   Matchers.endsWith(tempFile.getName()));

        // clean‑up
        try {
            rfos.close();
        } catch (Exception ignored) {
        }
    }
}
