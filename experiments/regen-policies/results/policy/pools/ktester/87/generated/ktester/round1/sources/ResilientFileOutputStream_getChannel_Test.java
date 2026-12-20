package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_getChannel_Test {

    @TempDir
    static Path // JUnit creates a temporary directory for the whole test class
    sharedTempDir;

    // file used by each test
    private File testFile;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // create a fresh temporary file for every test method
        Path filePath = Files.createTempFile(sharedTempDir, "rfos-test-", ".log");
        testFile = filePath.toFile();
    }

    @AfterEach
    void teardownAfterEach() {
        // delete the file if it still exists – JUnit’s @TempDir will also clean it up,
        // but explicit deletion makes the intent clear.
        if (testFile != null && testFile.exists()) {
            testFile.delete();
        }
    }

    /* --------------------------------------------------------------
     * Helper methods for reflection
     * -------------------------------------------------------------- */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static void setSuperclassField(Object target, Class<?> superClass, String fieldName, Object value) throws Exception {
        Field f = superClass.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * When the underlying output stream is active, {@code getChannel()} must return a
     * non‑null {@link FileChannel} that is open.
     */
    @Test
    void getChannelReturnsOpenChannelWhenStreamIsOpen() throws IOException {
        // given: a newly created ResilientFileOutputStream
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile, false, 1024L);
        // when: the channel is requested
        FileChannel channel = rfos.getChannel();
        // then: a non‑null, open channel is returned
        assertNotNull(channel, "Channel should not be null while the stream is open");
        assertTrue(channel.isOpen(), "Channel should be open while the stream is open");
        // cleanup
        // close the channel explicitly
        channel.close();
        // close the ResilientFileOutputStream (if close() is implemented)
        rfos.close();
    }

    /**
     * After the stream has been closed, {@code getChannel()} must return {@code null}
     * because the internal {@code os} field is cleared.
     */
    @Test
    void getChannelReturnsNullAfterClose() throws IOException {
        // given: a ResilientFileOutputStream that is subsequently closed
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile, false, 1024L);
        // this should set the internal 'os' reference to null
        rfos.close();
        // when: the channel is requested
        FileChannel channel = rfos.getChannel();
        // then: null is returned
        assertNull(channel, "Channel should be null after the stream has been closed");
    }

    /**
     * Directly setting the internal {@code os} field to {@code null} (which is possible
     * because the test resides in the same package) also results in {@code null}
     * being returned from {@code getChannel()}.
     */
    @Test
    void getChannelReturnsNullWhenOsFieldIsManuallyCleared() throws IOException, NoSuchFieldException, IllegalAccessException {
        // given: a ResilientFileOutputStream with a valid channel
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile, false, 1024L);
        assertNotNull(rfos.getChannel(), "Pre‑condition: channel must be non‑null before clearing 'os'");
        // when: we clear the protected 'os' field via reflection (simulating the internal state after a failure)
        java.lang.reflect.Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        osField.set(rfos, null);
        // then: getChannel() returns null
        assertNull(rfos.getChannel(), "Channel should be null after the internal 'os' field is cleared");
    }

    /**
     * Scenario 1 – the protected {@code os} field is {@code null}.
     * The method should return {@code null} without throwing.
     */
    @Test
    void getChannelReturnsNullWhenOsIsNull() throws Exception {
        // given: a freshly created instance (os is non‑null)
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile, false, 1024L);
        // when: we force the protected 'os' field to null via reflection
        setSuperclassField(rfos, ResilientOutputStreamBase.class, "os", null);
        // then: getChannel() must return null
        assertNull(rfos.getChannel(), "Channel should be null when internal 'os' is null");
    }

    /**
     * Scenario 2 (alternative) – using a Mockito mock for {@code FileOutputStream}
     * to verify that {@code getChannel()} really delegates to {@code fos.getChannel()}.
     */
    @Test
    void getChannelDelegatesToFosWhenFosIsMocked(@Mock FileOutputStream mockFos, @Mock FileChannel mockChannel) throws Exception {
        // given: a real instance, then replace its private 'fos' with a mock
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile, false, 1024L);
        when(mockFos.getChannel()).thenReturn(mockChannel);
        // inject the mock
        setField(rfos, "fos", mockFos);
        // when: getChannel() is called
        FileChannel returned = rfos.getChannel();
        // then: the returned channel is exactly the mock we configured
        assertSame(mockChannel, returned, "getChannel() should return the channel provided by the mocked fos");
        // verify that fos.getChannel() was indeed invoked
        verify(mockFos, times(1)).getChannel();
    }

    /**
     * Scenario 3 – {@code os} is non‑null but {@code fos} is {@code null}.
     * This inconsistent internal state leads to a {@link NullPointerException}.
     */
    @Test
    void getChannelThrowsNPEWhenFosIsNull() throws Exception {
        // given: a normal instance (both fields non‑null)
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile, false, 1024L);
        // when: we nullify the private 'fos' field via reflection
        setField(rfos, "fos", null);
        // then: calling getChannel() should throw NPE
        assertThrows(NullPointerException.class, rfos::getChannel, "When 'fos' is null, getChannel() should throw NullPointerException");
    }
}
