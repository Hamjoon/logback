package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedFNATP_setMaxFileSize_Test {

    /**
     * The object under test.
     */
    private SizeAndTimeBasedFNATP<Object> fnatp;

    @BeforeEach
    void setupBeforeEach() {
        // Use the EMBEDDED usage which is the most common in production code.
        fnatp = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.EMBEDDED);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        fnatp = null;
    }

    private static Stream<Arguments> provideTypicalAndZeroSizes() {
        return Stream.of(// typical positive size
        Arguments.of(FileSize.valueOf("10MB"), FileSize.valueOf("10MB")), // edge case – zero bytes (FileSize accepts “0” but not “0B”)
        Arguments.of(FileSize.valueOf("0"), FileSize.valueOf("0")));
    }

    @Test
    void setMaxFileSize_assignsProvidedFileSize() {
        // given
        // 1 KB
        FileSize expected = new FileSize(1024L);
        // when
        fnatp.setMaxFileSize(expected);
        // then
        assertSame(expected, fnatp.maxFileSize, "The maxFileSize field should reference the FileSize instance supplied to setMaxFileSize");
    }

    @Test
    void setMaxFileSize_allowsNullValue() {
        // given
        // set a non‑null first
        fnatp.setMaxFileSize(new FileSize(2048L));
        // when
        fnatp.setMaxFileSize(null);
        // then
        assertNull(fnatp.maxFileSize, "The maxFileSize field should be null after calling setMaxFileSize(null)");
    }

    @ParameterizedTest(name = "[{index}] setMaxFileSize({0}) → expect {1}")
    @MethodSource("provideTypicalAndZeroSizes")
    void setMaxFileSize_variousValues(FileSize input, FileSize expected) {
        // when
        fnatp.setMaxFileSize(input);
        // then
        assertEquals(expected, fnatp.maxFileSize, "The internal maxFileSize should match the value passed to setMaxFileSize");
    }

    @Test
    void setMaxFileSize_largeSizeBoundary() {
        // given
        FileSize large = FileSize.valueOf("2GB");
        // when
        fnatp.setMaxFileSize(large);
        // then
        assertEquals(large, fnatp.maxFileSize, "A very large file size should be stored without overflow or truncation");
    }

    @Test
    void setMaxFileSize_caseInsensitiveUnit() {
        // given – lower‑case unit
        FileSize input = FileSize.valueOf("5kb");
        FileSize expected = FileSize.valueOf("5KB");
        // when
        fnatp.setMaxFileSize(input);
        // then
        assertEquals(expected, fnatp.maxFileSize, "FileSize parser should treat unit symbols case‑insensitively");
    }

    @Test
    void setMaxFileSize_successiveCallsOverwritePrevious() {
        // first call
        fnatp.setMaxFileSize(FileSize.valueOf("1MB"));
        assertEquals(FileSize.valueOf("1MB"), fnatp.maxFileSize, "First assignment should be stored");
        // second call – should overwrite
        fnatp.setMaxFileSize(FileSize.valueOf("5MB"));
        assertEquals(FileSize.valueOf("5MB"), fnatp.maxFileSize, "Second assignment should replace the first one");
    }

    @Test
    void setMaxFileSize_immutableAfterStart() throws Exception {
        // initial configuration before start
        FileSize initial = FileSize.valueOf("50MB");
        fnatp.setMaxFileSize(initial);
        // Simulate that the policy has been started.
        // The concrete start() implementation may need a proper context;
        // to keep the test lightweight we set the protected 'started' flag via reflection.
        Field startedField = fnatp.getClass().getSuperclass().getDeclaredField(// LifeCycleBase defines a protected boolean started
        "started");
        startedField.setAccessible(true);
        startedField.setBoolean(fnatp, true);
        // Attempt to change the size after start
        fnatp.setMaxFileSize(FileSize.valueOf("75MB"));
        // Verify that the value has not changed
        assertEquals(initial, fnatp.maxFileSize, "After the policy has been started, setMaxFileSize must be ignored");
    }

    @Test
    void setMaxFileSize_nullClearsPreviousValue() {
        fnatp.setMaxFileSize(FileSize.valueOf("1MB"));
        assertNotNull(fnatp.maxFileSize, "Pre‑condition: maxFileSize should be non‑null");
        fnatp.setMaxFileSize(null);
        assertNull(fnatp.maxFileSize, "Passing null should clear the previously configured maxFileSize");
    }
}
