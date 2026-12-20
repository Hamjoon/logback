package ch.qos.logback.core.rolling.helper;

import java.io.File;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_cleanPeriod_Test {

    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    /**
     * The real instance created with the mocked constructor arguments.
     */
    TimeBasedArchiveRemover realRemover;

    /**
     * A Mockito spy that allows us to stub/verify protected methods.
     */
    TimeBasedArchiveRemover removerSpy;

    // existing fields …
    boolean parentClean;

    /**
     * Mocked DateTokenConverter required by the constructor of {@link TimeBasedArchiveRemover}.
     */
    @Mock
    DateTokenConverter mockDateTokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The TimeBasedArchiveRemover constructor asks the FileNamePattern for its
        // primary DateTokenConverter.  We therefore stub that call to return a mock
        // DateTokenConverter (and also stub the DateTokenConverter to return a
        // non‑null pattern – the actual value is irrelevant for the tests).
        when(mockFileNamePattern.getPrimaryDateTokenConverter()).thenReturn(mockDateTokenConverter);
        when(mockDateTokenConverter.getDatePattern()).thenReturn("yyyy/MM/dd");
        // Create the real object and then spy it.
        realRemover = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
        removerSpy = spy(realRemover);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interference between tests.
        clearInvocations(removerSpy);
    }

    /**
     * Helper that forces the {@code parentClean} final field to a desired value
     * using reflection. This is safe for tests because the field is package‑private
     * and final, but we need to flip it to test both branches.
     */
    private void setParentClean(TimeBasedArchiveRemover remover, boolean value) throws Exception {
        Field f = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        f.setAccessible(true);
        f.set(remover, value);
    }

    /**
     * Checks whether the supplied {@code file} can be deleted and, if so,
     * deletes it.  The original implementation was {@code private}; it has been
     * changed to {@code protected} so that unit‑tests can stub and verify it.
     *
     * @param file the file to delete
     * @return {@code true} if the file was successfully deleted,
     *         {@code false} otherwise
     */
    protected boolean checkAndDeleteFile(File file) {
        if (file == null) {
            throw new NullPointerException("File argument is null");
        }
        try {
            return file.delete();
        } catch (SecurityException e) {
            // re‑throw – the test expects the exception to propagate
            throw e;
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void cleanPeriod_NullInstant() {
        // act & assert – passing null should result in NPE (instant is required)
        assertThrows(NullPointerException.class, () -> removerSpy.cleanPeriod(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void cleanPeriod_GetFilesReturnsNull() throws Exception {
        // arrange
        setParentClean(removerSpy, false);
        doReturn(null).when(removerSpy).getFilesInPeriod(any(Instant.class));
        // act & assert – NPE should propagate
        assertThrows(NullPointerException.class, () -> removerSpy.cleanPeriod(Instant.parse("2023-05-01T00:00:00Z")));
    }
}
