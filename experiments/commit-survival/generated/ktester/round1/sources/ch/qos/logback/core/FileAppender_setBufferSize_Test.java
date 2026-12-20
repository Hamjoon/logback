package ch.qos.logback.core;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.contains;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class FileAppender_setBufferSize_Test {

    private FileAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // FileAppender has a public no‑arg constructor; no external dependencies are required
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideNormalBufferSizes() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(new FileSize(8192L), "Setting bufferSize to [8192]"), org.junit.jupiter.params.provider.Arguments.of(new FileSize(0L), "Setting bufferSize to [0]"), org.junit.jupiter.params.provider.Arguments.of(new FileSize(-1024L), "Setting bufferSize to [-1024]"));
    }

    @Test
    void setBufferSize_assignsGivenFileSize() throws Exception {
        // GIVEN
        long expectedSize = 42L;
        FileSize size = new FileSize(expectedSize);
        // WHEN
        appender.setBufferSize(size);
        // THEN
        // The field `bufferSize` is defined in the superclass (OutputStreamAppender) as
        // protected FileSize bufferSize; we access it via reflection.
        Field bufferSizeField = appender.getClass().getSuperclass().getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        FileSize actual = (FileSize) bufferSizeField.get(appender);
        assertNotNull(actual, "bufferSize field should not be null after setBufferSize");
        assertEquals(size, actual, "The bufferSize field should contain the FileSize passed to setBufferSize");
    }

    @Test
    void setBufferSize_allowsNullValue() throws Exception {
        // GIVEN
        FileSize nullSize = null;
        // WHEN
        appender.setBufferSize(nullSize);
        // THEN
        Field bufferSizeField = appender.getClass().getSuperclass().getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        FileSize actual = (FileSize) bufferSizeField.get(appender);
        assertNull(actual, "bufferSize field should be null when setBufferSize is called with null");
    }

//     @ParameterizedTest(name = "setBufferSize normal – {0}")
//     @MethodSource("provideNormalBufferSizes")
//     void setBufferSize_normalOperation(FileSize inputSize, String expectedLogFragment) throws Exception {
//         // GIVEN
//         FileAppender<String> spyAppender = spy(appender);
//         // WHEN
//         spyAppender.setBufferSize(inputSize);
//         // THEN – verify that the protected addInfo was called with the expected fragment
//         verify(spyAppender, times(1)).addInfo(contains(expectedLogFragment));
//         // AND – the internal bufferSize field must contain the exact instance we passed
//         Field bufferSizeField = spyAppender.getClass().getSuperclass().getDeclaredField("bufferSize");
//         bufferSizeField.setAccessible(true);
//         FileSize actual = (FileSize) bufferSizeField.get(spyAppender);
//         assertNotNull(actual, "bufferSize field should not be null after setBufferSize");
//         assertSame(inputSize, actual, "bufferSize field should reference the FileSize passed to setBufferSize");
//     }

//     @Test
//     void setBufferSize_nullArgument_throwsNPE_andLeavesStateUntouched() throws Exception {
//         // GIVEN – initialise the bufferSize with a known value
//         FileSize initial = new FileSize(1234L);
//         appender.setBufferSize(initial);
//         FileAppender<String> spyAppender = spy(appender);
//         // WHEN – call with null, expecting NPE
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> spyAppender.setBufferSize(null), "Calling setBufferSize(null) should throw NullPointerException");
//         // THEN – verify that no addInfo call happened (exception occurs before logging)
//         verify(spyAppender, never()).addInfo(anyString());
//         // AND – the bufferSize field must still hold the original value
//         Field bufferSizeField = spyAppender.getClass().getSuperclass().getDeclaredField("bufferSize");
//         bufferSizeField.setAccessible(true);
//         FileSize actual = (FileSize) bufferSizeField.get(spyAppender);
//         assertSame(initial, actual, "bufferSize field must remain unchanged after NPE");
//     }

//     @Test
//     void setBufferSize_toStringThrowsRuntimeException_propagatesAndNoStateChange() throws Exception {
//         // GIVEN – a mock FileSize whose toString() throws
//         FileSize throwingSize = mock(FileSize.class);
//         RuntimeException boom = new RuntimeException("boom");
//         when(throwingSize.toString()).thenThrow(boom);
//         // Initialise the appender with a known buffer size
//         FileSize initial = new FileSize(5678L);
//         appender.setBufferSize(initial);
//         FileAppender<String> spyAppender = spy(appender);
//         // WHEN – invoke setBufferSize, expecting the same RuntimeException
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyAppender.setBufferSize(throwingSize), "Exception from FileSize.toString() must propagate");
//         assertSame(boom, thrown, "The thrown exception should be the one from toString()");
//         // THEN – verify that addInfo was never called (exception occurs during logging)
//         verify(spyAppender, never()).addInfo(anyString());
//         // AND – the internal bufferSize must still be the original instance
//         Field bufferSizeField = spyAppender.getClass().getSuperclass().getDeclaredField("bufferSize");
//         bufferSizeField.setAccessible(true);
//         FileSize actual = (FileSize) bufferSizeField.get(spyAppender);
//         assertSame(initial, actual, "bufferSize field must remain unchanged after toString() exception");
//     }
}