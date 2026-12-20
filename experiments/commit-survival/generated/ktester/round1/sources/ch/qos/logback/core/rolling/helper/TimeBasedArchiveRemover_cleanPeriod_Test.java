package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.io.File;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_cleanPeriod_Test {

    /* --------------------------------------------------------------------- *
     * Helper subclass – allows us to control the behaviour of the protected *
     * methods that {@code cleanPeriod} relies on.                           *
     * --------------------------------------------------------------------- */
    static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {

        private final File[] filesToReturn;

        private final File parentDirToReturn;

        TestableTimeBasedArchiveRemover(FileNamePattern fileNamePattern, RollingCalendar rc, File[] filesToReturn, File parentDirToReturn) {
            super(fileNamePattern, rc);
            this.filesToReturn = filesToReturn;
            this.parentDirToReturn = parentDirToReturn;
        }

        // The original method in the superclass is not overridable (private/package‑private),
        // therefore we do not annotate it with @Override.
        protected boolean computeParentCleaningFlag(FileNamePattern fileNamePattern) {
            // The flag will be forced via reflection in the test setup.
            return super.computeParentCleaningFlag(fileNamePattern);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            return filesToReturn;
        }

        @Override
        File getParentDir(File file) {
            return parentDirToReturn;
        }

        @Override
        void removeFolderIfEmpty(File dir) {
            // No‑op – the test verifies that the method is invoked.
        }

        /**
         * The production class defines {@code checkAndDeleteFile(File)} as a
         * non‑public method (private or package‑private).  In order to verify
         * interactions with it via Mockito we expose a protected delegating
         * method that simply forwards the call using reflection.
         */
        protected void checkAndDeleteFile(File file) {
            try {
                Method m = TimeBasedArchiveRemover.class.getDeclaredMethod("checkAndDeleteFile", File.class);
                m.setAccessible(true);
                m.invoke(this, file);
            } catch (Exception e) {
                // Wrap any reflection exception in a RuntimeException to keep the
                // original contract of the method (which also throws RuntimeException).
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Utility to create a spy of {@link TestableTimeBasedArchiveRemover} with the
     *  desired {@code parentClean} flag.
     */
    private TestableTimeBasedArchiveRemover createRemover(boolean parentClean, File[] files, File parentDir) {
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        RollingCalendar mockCalendar = mock(RollingCalendar.class);
        TestableTimeBasedArchiveRemover remover = spy(new TestableTimeBasedArchiveRemover(mockPattern, mockCalendar, files, parentDir));
        // inject the parentClean flag via reflection
        try {
            Field f = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
            f.setAccessible(true);
            f.setBoolean(remover, parentClean);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return remover;
    }

    /* --------------------------------------------------------------------- *
     * Parameter provider for the “normal” scenarios (no exceptions).       *
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> normalScenarios() {
        File file1 = mock(File.class);
        File file2 = mock(File.class);
        File parent = mock(File.class);
        File nullParent = null;
        return Stream.of(// parentClean = true, files present (2 files)
        Arguments.of(true, new File[] { file1, file2 }, parent, 2, true, "parentClean true with multiple files"), // parentClean = true, no files
        Arguments.of(true, new File[0], parent, 0, false, "parentClean true with empty array"), // parentClean = false, files present (2 files)
        Arguments.of(false, new File[] { file1, file2 }, parent, 2, false, "parentClean false with multiple files"), // parentClean = false, no files
        Arguments.of(false, new File[0], parent, 0, false, "parentClean false with empty array"), // parentClean = true, single file
        Arguments.of(true, new File[] { file1 }, parent, 1, true, "parentClean true with single file"), // parentClean = false, single file
        Arguments.of(false, new File[] { file1 }, parent, 1, false, "parentClean false with single file"), // parentClean = true, parent directory null
        Arguments.of(true, new File[] { file1 }, nullParent, 1, false, "parentClean true with null parent dir"));
    }

    @Test
    void cleanPeriod_deletesFilesAndCleansParent_whenFilesExist() {
        // ----- arrange -------------------------------------------------------
        File mockFile1 = mock(File.class);
        File mockFile2 = mock(File.class);
        File mockParent = mock(File.class);
        File[] files = new File[] { mockFile1, mockFile2 };
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        RollingCalendar mockCalendar = mock(RollingCalendar.class);
        TestableTimeBasedArchiveRemover remover = spy(new TestableTimeBasedArchiveRemover(mockPattern, mockCalendar, files, mockParent));
        // force parentClean = true
        try {
            Field f = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
            f.setAccessible(true);
            f.setBoolean(remover, true);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // ----- act -----------------------------------------------------------
        remover.cleanPeriod(Instant.now());
        // ----- assert ---------------------------------------------------------
        verify(remover, times(1)).getFilesInPeriod(any());
        verify(remover, times(1)).getParentDir(mockFile1);
        verify(remover, times(1)).removeFolderIfEmpty(mockParent);
    }

    @Test
    void cleanPeriod_noFiles_noParentCleaning() {
        // ----- arrange -------------------------------------------------------
        File[] emptyFiles = new File[0];
        File mockParent = mock(File.class);
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        RollingCalendar mockCalendar = mock(RollingCalendar.class);
        TestableTimeBasedArchiveRemover remover = spy(new TestableTimeBasedArchiveRemover(mockPattern, mockCalendar, emptyFiles, mockParent));
        // force parentClean = true
        try {
            Field f = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
            f.setAccessible(true);
            f.setBoolean(remover, true);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // ----- act -----------------------------------------------------------
        remover.cleanPeriod(Instant.now());
        // ----- assert ---------------------------------------------------------
        verify(remover, times(1)).getFilesInPeriod(any());
        verify(remover, never()).getParentDir(any());
        verify(remover, never()).removeFolderIfEmpty(any());
    }

    @ParameterizedTest(name = "{5}")
    @MethodSource("normalScenarios")
    void cleanPeriod_normalBehaviour(boolean parentClean, File[] files, File parentDir, int expectedCheckAndDeleteInvocations, boolean expectParentCleaning, String description) {
        // arrange
        TestableTimeBasedArchiveRemover remover = createRemover(parentClean, files, parentDir);
        // act
        remover.cleanPeriod(Instant.now());
        // assert – verify getFilesInPeriod was always called once
        verify(remover, times(1)).getFilesInPeriod(any());
        // verify the delegated checkAndDeleteFile calls
        verify(remover, times(expectedCheckAndDeleteInvocations)).checkAndDeleteFile(any());
        if (expectParentCleaning) {
            // parent cleaning should be triggered exactly once with the first file's parent
            if (files.length > 0) {
                verify(remover, times(1)).getParentDir(files[0]);
                verify(remover, times(1)).removeFolderIfEmpty(parentDir);
            }
        } else {
            verify(remover, never()).getParentDir(any());
            verify(remover, never()).removeFolderIfEmpty(any());
        }
    }

    /* --------------------------------------------------------------------- *
     * Scenario: getFilesInPeriod returns null – should be treated as empty. *
     * --------------------------------------------------------------------- */
    @Test
    void cleanPeriod_getFilesInPeriodReturnsNull() {
        // arrange
        TestableTimeBasedArchiveRemover remover = createRemover(true, null, mock(File.class));
        // act / assert – no exception should be thrown
        assertDoesNotThrow(() -> remover.cleanPeriod(Instant.now()));
        // verify that no deletion or parent‑cleaning attempts were made
        verify(remover, times(1)).getFilesInPeriod(any());
        verify(remover, never()).checkAndDeleteFile(any());
        verify(remover, never()).getParentDir(any());
        verify(remover, never()).removeFolderIfEmpty(any());
    }

    /* --------------------------------------------------------------------- *
     * Scenario: array contains a null entry – expect NPE from checkAndDeleteFile. *
     * --------------------------------------------------------------------- */
    @Test
    void cleanPeriod_filesArrayContainsNull_throwsNPE() {
        // arrange
        File nullFile = null;
        File validFile = mock(File.class);
        TestableTimeBasedArchiveRemover remover = createRemover(true, new File[] { nullFile, validFile }, mock(File.class));
        // act / assert
        assertThrows(NullPointerException.class, () -> remover.cleanPeriod(Instant.now()));
    }

    /* --------------------------------------------------------------------- *
     * Scenario: null instant argument – expect NPE.                         *
     * --------------------------------------------------------------------- */
    @Test
    void cleanPeriod_nullInstant_throwsNPE() {
        TestableTimeBasedArchiveRemover remover = createRemover(true, new File[] { mock(File.class) }, mock(File.class));
        assertThrows(NullPointerException.class, () -> remover.cleanPeriod(null));
    }

    /* --------------------------------------------------------------------- *
     * Scenario: checkAndDeleteFile throws a RuntimeException – it must propagate. *
     * --------------------------------------------------------------------- */
    @Test
    void cleanPeriod_checkAndDeleteFileThrowsRuntimeException_propagates() {
        // arrange
        File file = mock(File.class);
        TestableTimeBasedArchiveRemover remover = createRemover(true, new File[] { file }, mock(File.class));
        // force the delegated method to throw
        doThrow(new SecurityException("access denied")).when(remover).checkAndDeleteFile(any());
        // act / assert
        SecurityException thrown = assertThrows(SecurityException.class, () -> remover.cleanPeriod(Instant.now()));
        assertEquals("access denied", thrown.getMessage());
        // parent cleaning must not be reached because the exception aborts the method
        verify(remover, never()).getParentDir(any());
        verify(remover, never()).removeFolderIfEmpty(any());
    }

    /* --------------------------------------------------------------------- *
     * Scenario: getParentDir throws a RuntimeException – it must propagate. *
     * --------------------------------------------------------------------- */
    @Test
    void cleanPeriod_getParentDirThrowsRuntimeException_propagates() {
        // arrange
        File file = mock(File.class);
        TestableTimeBasedArchiveRemover remover = createRemover(true, new File[] { file }, mock(File.class));
        // make checkAndDeleteFile succeed (default behaviour)
        doNothing().when(remover).checkAndDeleteFile(any());
        // force getParentDir to throw
        doThrow(new IllegalArgumentException("bad path")).when(remover).getParentDir(any());
        // act / assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> remover.cleanPeriod(Instant.now()));
        assertEquals("bad path", thrown.getMessage());
        // removeFolderIfEmpty must not be called
        verify(remover, never()).removeFolderIfEmpty(any());
    }

    /* --------------------------------------------------------------------- *
     * Scenario: removeFolderIfEmpty throws a RuntimeException – it must propagate. *
     * --------------------------------------------------------------------- */
    @Test
    void cleanPeriod_removeFolderIfEmptyThrowsRuntimeException_propagates() {
        // arrange
        File file = mock(File.class);
        File parent = mock(File.class);
        TestableTimeBasedArchiveRemover remover = createRemover(true, new File[] { file }, parent);
        // make checkAndDeleteFile succeed
        doNothing().when(remover).checkAndDeleteFile(any());
        // make removeFolderIfEmpty throw
        doThrow(new SecurityException("cannot delete dir")).when(remover).removeFolderIfEmpty(any());
        // act / assert
        SecurityException thrown = assertThrows(SecurityException.class, () -> remover.cleanPeriod(Instant.now()));
        assertEquals("cannot delete dir", thrown.getMessage());
    }

    /* --------------------------------------------------------------------- *
     * Scenario: removeFolderIfEmpty throws a RuntimeException – it must propagate. *
     * --------------------------------------------------------------------- */
    @Test
    void cleanPeriod_removeFolderIfEmptyThrowsRuntimeException_propagate() {
        // arrange
        File file = mock(File.class);
        File parent = mock(File.class);
        TestableTimeBasedArchiveRemover remover = createRemover(true, new File[] { file }, parent);
        // make checkAndDeleteFile succeed
        doNothing().when(remover).checkAndDeleteFile(any());
        // make removeFolderIfEmpty throw
        doThrow(new SecurityException("cannot delete dir")).when(remover).removeFolderIfEmpty(any());
        // act / assert
        SecurityException thrown = assertThrows(SecurityException.class, () -> remover.cleanPeriod(Instant.now()));
        assertEquals("cannot delete dir", thrown.getMessage());
    }
}
