package ch.qos.logback.core;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileAppender_setBufferSize_Test {

    private FileAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to clean up any
        // internal resources (e.g., file handles) that might have been opened
        // by other tests in the suite.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the buffer sizes used by {@link #setBufferSize_updatesFieldAndLogsInfo(FileSize)}.
     * The first case mirrors the default buffer size (8192 bytes); the second case checks the
     * edge condition of a zero‑length buffer.
     */
    private static Stream<Arguments> bufferSizeProvider() {
        return Stream.of(// typical positive size
        Arguments.of(new FileSize(8192L)), // edge case: zero size
        Arguments.of(new FileSize(0L)));
    }

    @Test
    void setBufferSize_updatesInternalBufferSizeField() throws Exception {
        // GIVEN
        long expectedSize = 16_384L;
        FileSize fileSize = new FileSize(expectedSize);
        // WHEN
        appender.setBufferSize(fileSize);
        // THEN
        // The field is declared directly in FileAppender, so we reflect on that class.
        Field bufferSizeField = FileAppender.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        Object actual = bufferSizeField.get(appender);
        assertNotNull(actual, "bufferSize field should not be null after setBufferSize");
        assertTrue(actual instanceof FileSize, "bufferSize field should be of type FileSize");
        assertSame(fileSize, actual, "bufferSize field should reference the same FileSize instance passed to setBufferSize");
    }

    @Test
    void setBufferSize_logsInfoMessage() {
        // GIVEN
        // We create a spy of the appender to capture the protected addInfo call.
        FileAppender<String> spyAppender = spy(new FileAppender<>());
        FileSize size = new FileSize(1024L);
        String expectedMessagePart = "Setting bufferSize to [" + size.toString() + "]";
        // WHEN
        spyAppender.setBufferSize(size);
        // THEN
        // Verify that the protected addInfo method was called with a message containing
        // the expected text. Since addInfo is protected we use Mockito's verify on the spy.
        verify(spyAppender, times(1)).addInfo(argThat(msg -> msg != null && msg.contains(expectedMessagePart)));
    }

    /**
     * Parameterized test covering the typical (positive) and edge‑case (zero) buffer sizes.
     *
     * <p>For each input we verify that:</p>
     * <ul>
     *   <li>the {@code bufferSize} field references the same {@link FileSize} instance passed in;</li>
     *   <li>the informational log message contains the expected text.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => size={0}")
    @MethodSource("bufferSizeProvider")
    void setBufferSize_updatesFieldAndLogsInfo(FileSize size) throws Exception {
        // GIVEN – a spy to capture the protected addInfo call
        FileAppender<String> spyAppender = spy(new FileAppender<>());
        String expectedMessagePart = "Setting bufferSize to [" + size.toString() + "]";
        // WHEN
        spyAppender.setBufferSize(size);
        // THEN – verify the protected field via reflection
        Field bufferSizeField = FileAppender.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        Object actual = bufferSizeField.get(spyAppender);
        assertNotNull(actual, "bufferSize field should not be null after setBufferSize");
        assertTrue(actual instanceof FileSize, "bufferSize field should be of type FileSize");
        assertSame(size, actual, "bufferSize field should reference the same FileSize instance passed to setBufferSize");
        // THEN – verify that addInfo was called with the expected message fragment
        verify(spyAppender, times(1)).addInfo(argThat(msg -> msg != null && msg.contains(expectedMessagePart)));
    }

    /**
     * Verifies that passing {@code null} to {@code setBufferSize} results in a
     * {@link NullPointerException}. The NPE originates from the call to
     * {@code bufferSize.toString()} inside the method implementation.
     */
    @Test
    void setBufferSize_null_throwsNullPointerException() {
        // GIVEN
        FileSize nullSize = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.setBufferSize(nullSize), "Calling setBufferSize(null) should throw NullPointerException");
    }
}
