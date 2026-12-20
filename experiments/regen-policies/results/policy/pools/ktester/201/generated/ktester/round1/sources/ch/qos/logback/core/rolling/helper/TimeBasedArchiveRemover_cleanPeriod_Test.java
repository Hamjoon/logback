import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_cleanPeriod_Test {

    /**
     * Temporary directory supplied by JUnit – it is automatically cleaned after the test.
     */
    @TempDir
    Path tempRoot;

    /**
     * The remover instance under test.
     */
//     TimeBasedArchiveRemover remover;

    /**
     * Files that the overridden {@code getFilesInPeriod} will return.
     */
    List<File> filesReturnedByStub = new ArrayList<>();

    /**
     * Captured directory that {@code removeFolderIfEmpty} tried to delete.
     */
    File dirRemovedByStub;

//     class CountingRemover extends TimeBasedArchiveRemover {

        int deleteCalls = 0;

//         CountingRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

//         @Override
//         protected File[] getFilesInPeriod(Instant instant) {
//             return new File[] { tempRoot.resolve("single.txt").toFile() };
//         }

//         @Override
//         protected boolean checkAndDeleteFile(File f) {
//             deleteCalls++;
//             // Perform real deletion so that the file disappears.
//             return f.delete();
//         }

//         @Override
//         protected void removeFolderIfEmpty(File dir) {
//             // capture for verification
//             dirRemovedByStub = dir;
//             super.removeFolderIfEmpty(dir);
//         }
    }

//     class NullParentRemover extends TimeBasedArchiveRemover {

//         NullParentRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

//         @Override
//         protected File[] getFilesInPeriod(Instant instant) {
//             return new File[] { tempRoot.resolve("a.txt").toFile() };
//         }

//         @Override
//         protected File getParentDir(File file) {
//             // Simulate a file without a parent.
//             return null;
//         }

//         @Override
//         protected void removeFolderIfEmpty(File dir) {
//             // should never be set
//             dirRemovedByStub = dir;
//             super.removeFolderIfEmpty(dir);
//         }
    }

//     class PartialDeleteRemover extends TimeBasedArchiveRemover {

        int callIndex = 0;

//         PartialDeleteRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

//         @Override
//         protected File[] getFilesInPeriod(Instant instant) {
//             // Return two files.
//             return new File[] { tempRoot.resolve("first.txt").toFile(), tempRoot.resolve("second.txt").toFile() };
//         }

//         @Override
//         protected boolean checkAndDeleteFile(File f) {
//             // First call returns false, second returns true.
//             boolean result = ((callIndex++) == 1) && f.delete();
//             // If result is false we still delete the file manually to keep the
//             // test environment tidy.
//             if (!result) {
//                 f.delete();
//             }
//             return result;
//         }

//         @Override
//         protected void removeFolderIfEmpty(File dir) {
//             dirRemovedByStub = dir;
//             super.removeFolderIfEmpty(dir);
//         }
    }

//     class NullEntryRemover extends TimeBasedArchiveRemover {

//         NullEntryRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

//         @Override
//         protected File[] getFilesInPeriod(Instant instant) {
//             return new File[] { null, tempRoot.resolve("valid.txt").toFile() };
//         }

//         @Override
//         protected void removeFolderIfEmpty(File dir) {
//             // No need to capture – we expect the method to fail before this point.
//             super.removeFolderIfEmpty(dir);
//         }
    }

//     class NullArrayRemover extends TimeBasedArchiveRemover {

//         NullArrayRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

//         @Override
//         protected File[] getFilesInPeriod(Instant instant) {
//             // simulate broken contract
//             return null;
//         }

//         @Override
//         protected void removeFolderIfEmpty(File dir) {
//             super.removeFolderIfEmpty(dir);
//         }
    }

//     class CountingRemover extends TimeBasedArchiveRemover {

        int deleteCalls = 0;

        CountingRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            return new File[] { tempRoot.resolve("single.txt").toFile() };
        }

        @Override
        protected boolean checkAndDeleteFile(File f) {
            deleteCalls++;
            // Perform real deletion so that the file disappears.
            return f.delete();
        }

        @Override
        protected void removeFolderIfEmpty(File dir) {
            // capture for verification
            dirRemovedByStub = dir;
            super.removeFolderIfEmpty(dir);
        }
    }

//     class NullParentRemover extends TimeBasedArchiveRemover {

        NullParentRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            return new File[] { tempRoot.resolve("a.txt").toFile() };
        }

        @Override
        protected File getParentDir(File file) {
            // Simulate a file without a parent.
            return null;
        }

        @Override
        protected void removeFolderIfEmpty(File dir) {
            // should never be set
            dirRemovedByStub = dir;
            super.removeFolderIfEmpty(dir);
        }
    }

//     class PartialDeleteRemover extends TimeBasedArchiveRemover {

        int callIndex = 0;

        PartialDeleteRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            // Return two files.
            return new File[] { tempRoot.resolve("first.txt").toFile(), tempRoot.resolve("second.txt").toFile() };
        }

        @Override
        protected boolean checkAndDeleteFile(File f) {
            // First call returns false, second returns true.
            boolean result = ((callIndex++) == 1) && f.delete();
            // If result is false we still delete the file manually to keep the
            // test environment tidy.
            if (!result) {
                f.delete();
            }
            return result;
        }

        @Override
        protected void removeFolderIfEmpty(File dir) {
            dirRemovedByStub = dir;
            super.removeFolderIfEmpty(dir);
        }
    }

//     class NullEntryRemover extends TimeBasedArchiveRemover {

        NullEntryRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            return new File[] { null, tempRoot.resolve("valid.txt").toFile() };
        }

        @Override
        protected void removeFolderIfEmpty(File dir) {
            // No need to capture – we expect a failure before this point.
            super.removeFolderIfEmpty(dir);
        }
    }

//     class NullArrayRemover extends TimeBasedArchiveRemover {

        NullArrayRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            // simulate broken contract
            return null;
        }

        @Override
        protected void removeFolderIfEmpty(File dir) {
            super.removeFolderIfEmpty(dir);
        }
    }

//     class CountingRemover extends TimeBasedArchiveRemover {

        int deleteCalls = 0;

        CountingRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            return new File[] { tempRoot.resolve("single.txt").toFile() };
        }

        @Override
        protected boolean checkAndDeleteFile(File f) {
            deleteCalls++;
            // Perform real deletion so that the file disappears.
            return f.delete();
        }

        @Override
        protected void removeFolderIfEmpty(File dir) {
            // capture for verification
            dirRemovedByStub = dir;
            super.removeFolderIfEmpty(dir);
        }
    }

//     class NullParentRemover extends TimeBasedArchiveRemover {

        NullParentRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            return new File[] { tempRoot.resolve("a.txt").toFile() };
        }

        @Override
        protected File getParentDir(File file) {
            // Simulate a file without a parent.
            return null;
        }

        @Override
        protected void removeFolderIfEmpty(File dir) {
            // should never be set
            dirRemovedByStub = dir;
            super.removeFolderIfEmpty(dir);
        }
    }

//     class PartialDeleteRemover extends TimeBasedArchiveRemover {

        int callIndex = 0;

        PartialDeleteRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            // Return two files.
            return new File[] { tempRoot.resolve("first.txt").toFile(), tempRoot.resolve("second.txt").toFile() };
        }

        @Override
        protected boolean checkAndDeleteFile(File f) {
            // First call returns false, second returns true.
            boolean result = ((callIndex++) == 1) && f.delete();
            // If result is false we still delete the file manually to keep the
            // test environment tidy.
            if (!result) {
                f.delete();
            }
            return result;
        }

        @Override
        protected void removeFolderIfEmpty(File dir) {
            dirRemovedByStub = dir;
            super.removeFolderIfEmpty(dir);
        }
    }

//     class NullEntryRemover extends TimeBasedArchiveRemover {

        NullEntryRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            return new File[] { null, tempRoot.resolve("valid.txt").toFile() };
        }

        @Override
        protected void removeFolderIfEmpty(File dir) {
            // No need to capture – we expect the method to fail before this point.
            super.removeFolderIfEmpty(dir);
        }
    }

//     class NullArrayRemover extends TimeBasedArchiveRemover {

        NullArrayRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            // simulate broken contract
            return null;
        }

        @Override
        protected void removeFolderIfEmpty(File dir) {
            super.removeFolderIfEmpty(dir);
        }
    }

    // simulate broken contract
    @BeforeEach
    void setupBeforeEach() throws Exception {
        // 1️⃣  Create a minimal, mock‑able Context – the real implementation is not
        // needed for the behaviour we are testing.
//         Context mockContext = Mockito.mock(Context.class);
        // 2️⃣  Build a FileNamePattern – the pattern itself is irrelevant because
        // we will stub {@code getFilesInPeriod}.  The constructor needs a
        // Context, which we have mocked above.
//         FileNamePattern fileNamePattern = new FileNamePattern("dummyPattern", mockContext);
        // 3️⃣  Build a RollingCalendar – again the concrete behaviour is not used
        // by {@code cleanPeriod}, so a simple instance is sufficient.
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // 4️⃣  Create an anonymous subclass that overrides the two extension
        // points used by {@code cleanPeriod}:
        // * {@code getFilesInPeriod} – to supply our controlled file set.
        // * {@code removeFolderIfEmpty} – to capture the directory that would
        //   be removed (the real implementation would attempt to delete it).
//         remover = new TimeBasedArchiveRemover(fileNamePattern, rc) {

//             @Override
            protected File[] getFilesInPeriod(Instant instant) {
                // Return the files we have prepared for the test.
                return filesReturnedByStub.toArray(new File[0]);
            }

//             @Override
            protected void removeFolderIfEmpty(File dir) {
                // Capture the argument for verification and then delegate to the
                // original implementation (which safely does nothing if the dir
                // is not empty).
                dirRemovedByStub = dir;
//                 super.removeFolderIfEmpty(dir);
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mutable state so that each test starts with a clean slate.
        filesReturnedByStub.clear();
        dirRemovedByStub = null;
    }

    /**
     * Utility: set the private {@code parentClean} flag via reflection.
     */
//     private void setParentClean(TimeBasedArchiveRemover target, boolean value) throws Exception {
//         Field f = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
//         f.setAccessible(true);
//         f.setBoolean(target, value);
//     }

    /**
     * Verify that {@code cleanPeriod} deletes the files that belong to the
     * supplied period and does **not** attempt parent‑directory cleanup when
     * {@code parentClean} is {@code false}.
     */
//     @Test
//     void cleanPeriod_deletesFiles_withoutParentCleaning() throws Exception {
//         // Arrange – create a temporary file inside the temp root.
//         Path parentDir = tempRoot.resolve("parent");
//         Files.createDirectories(parentDir);
//         Path filePath = parentDir.resolve("log-2023-01-01.txt");
//         Files.createFile(filePath);
//         File file = filePath.toFile();
//         // The remover will return this single file.
//         filesReturnedByStub.add(file);
//         // Ensure the private flag {@code parentClean} is false.
//         Field parentCleanField = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
//         parentCleanField.setAccessible(true);
//         parentCleanField.setBoolean(remover, false);
//         // Act
//         remover.cleanPeriod(Instant.now());
//         // Assert – the file must have been deleted and the parent directory
//         // must still exist.
//         Assertions.assertFalse(file.exists(), "The file should have been deleted by cleanPeriod");
//         Assertions.assertTrue(parentDir.toFile().exists(), "Parent directory must remain because parentClean is false");
//         Assertions.assertNull(dirRemovedByStub, "removeFolderIfEmpty must not have been invoked");
//     }

    /**
     * Verify that when {@code parentClean} is {@code true} and the files are
     * removed, the parent directory is also removed (if it becomes empty).
     */
//     @Test
//     void cleanPeriod_deletesFiles_andParentDirectory_whenParentClean() throws Exception {
//         // Arrange – create a temporary file inside a temporary parent.
//         Path parentDir = tempRoot.resolve("parent");
//         Files.createDirectories(parentDir);
//         Path filePath = parentDir.resolve("log-2023-01-01.txt");
//         Files.createFile(filePath);
//         File file = filePath.toFile();
//         // The remover will return this single file.
//         filesReturnedByStub.add(file);
//         // Force the private flag {@code parentClean} to true.
//         Field parentCleanField = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
//         parentCleanField.setAccessible(true);
//         parentCleanField.setBoolean(remover, true);
//         // Act
//         remover.cleanPeriod(Instant.now());
//         // Assert – file must be gone, parent directory must be removed,
//         // and the captured argument must be the original parent.
//         Assertions.assertFalse(file.exists(), "The file should have been deleted");
//         Assertions.assertFalse(parentDir.toFile().exists(), "Parent directory should have been removed because parentClean is true");
//         Assertions.assertNotNull(dirRemovedByStub, "removeFolderIfEmpty should have been invoked");
//         Assertions.assertEquals(parentDir.toFile(), dirRemovedByStub, "removeFolderIfEmpty should have been called with the file's parent directory");
//     }

    /**
     * Parent cleaning enabled – matching files present.
     * Expect checkAndDeleteFile to be invoked for each file and a single
     * parent‑directory cleanup.
     */
    @Test
    void cleanPeriod_parentCleaningEnabled_multipleFiles() throws Exception {
        // Create three files in the same parent directory.
        Path parentDir = tempRoot.resolve("p1");
        Files.createDirectories(parentDir);
        for (int i = 0; i < 3; i++) {
            Path p = parentDir.resolve("log-2023-01-0" + (i + 1) + ".txt");
            Files.createFile(p);
            filesReturnedByStub.add(p.toFile());
        }
        setParentClean(remover, true);
        remover.cleanPeriod(Instant.now());
        // All files must be gone.
        for (File f : filesReturnedByStub) {
            Assertions.assertFalse(f.exists(), "File " + f.getName() + " should have been deleted");
        }
        // Parent directory should be removed because it becomes empty.
        Assertions.assertFalse(parentDir.toFile().exists(), "Parent directory must be removed");
        Assertions.assertNotNull(dirRemovedByStub, "removeFolderIfEmpty must have been called");
        Assertions.assertEquals(parentDir.toFile(), dirRemovedByStub, "removeFolderIfEmpty should receive the correct parent directory");
    }

    /**
     * Parent cleaning enabled – no matching files.
     * No file deletion and no parent‑directory cleanup should happen.
     */
    @Test
    void cleanPeriod_parentCleaningEnabled_noFiles() throws Exception {
        // No files added to the stub list → empty array.
        setParentClean(remover, true);
        remover.cleanPeriod(Instant.now());
        Assertions.assertNull(dirRemovedByStub, "removeFolderIfEmpty must not be invoked");
    }

    /**
     * Parent cleaning disabled – matching files present.
     * Files are deleted but no parent‑directory cleanup occurs.
     */
    @Test
    void cleanPeriod_parentCleaningDisabled_multipleFiles() throws Exception {
        Path parentDir = tempRoot.resolve("p2");
        Files.createDirectories(parentDir);
        for (int i = 0; i < 2; i++) {
            Path p = parentDir.resolve("log-" + i + ".txt");
            Files.createFile(p);
            filesReturnedByStub.add(p.toFile());
        }
        setParentClean(remover, false);
        remover.cleanPeriod(Instant.now());
        for (File f : filesReturnedByStub) {
            Assertions.assertFalse(f.exists(), "File " + f.getName() + " should have been deleted");
        }
        Assertions.assertTrue(parentDir.toFile().exists(), "Parent directory must stay because parentClean is false");
        Assertions.assertNull(dirRemovedByStub, "removeFolderIfEmpty must not be invoked");
    }

    /**
     * Parent cleaning disabled – no matching files.
     * The method should complete silently.
     */
    @Test
    void cleanPeriod_parentCleaningDisabled_noFiles() throws Exception {
        setParentClean(remover, false);
        remover.cleanPeriod(Instant.now());
        Assertions.assertNull(dirRemovedByStub, "removeFolderIfEmpty must not be invoked");
    }

    /**
     * Multiple files – verify iteration order does not affect outcome.
     * The order of the array is shuffled deliberately; the result must be the
     * same: all files deleted, parent directory removed once.
     */
    @Test
    void cleanPeriod_multipleFiles_orderIrrelevant() throws Exception {
        Path parentDir = tempRoot.resolve("p3");
        Files.createDirectories(parentDir);
        // Create files in reverse order to simulate a different iteration order.
        for (int i = 3; i >= 1; i--) {
            Path p = parentDir.resolve("log-" + i + ".txt");
            Files.createFile(p);
            filesReturnedByStub.add(p.toFile());
        }
        setParentClean(remover, true);
        remover.cleanPeriod(Instant.now());
        for (File f : filesReturnedByStub) {
            Assertions.assertFalse(f.exists(), "File " + f.getName() + " should have been deleted");
        }
        Assertions.assertFalse(parentDir.toFile().exists(), "Parent directory must be removed");
        Assertions.assertNotNull(dirRemovedByStub, "removeFolderIfEmpty must have been called");
        Assertions.assertEquals(parentDir.toFile(), dirRemovedByStub);
    }

    /**
     * Null instant argument – the method should throw {@link NullPointerException}
     * because the argument is immediately forwarded to {@code getFilesInPeriod}.
     */
    @Test
    void cleanPeriod_nullInstant_throwsNPE() {
        Assertions.assertThrows(NullPointerException.class, () -> remover.cleanPeriod(null));
    }

    /**
     * Single file – parent cleaning enabled.
     * Verify that {@code checkAndDeleteFile} is called exactly once and that
     * {@code removeFolderIfEmpty} is invoked once with the correct directory.
     */
//     @Test
//     void cleanPeriod_singleFile_parentCleaningEnabled() throws Exception {
//         // Subclass that counts invocations of checkAndDeleteFile.
//         class CountingRemover extends TimeBasedArchiveRemover {
// 
//             int deleteCalls = 0;
// 
//             CountingRemover(FileNamePattern fnp, RollingCalendar rc) {
//                 super(fnp, rc);
//             }
// 
//             @Override
//             protected File[] getFilesInPeriod(Instant instant) {
//                 return new File[] { tempRoot.resolve("single.txt").toFile() };
//             }
// 
//             @Override
//             protected boolean checkAndDeleteFile(File f) {
//                 deleteCalls++;
//                 // Perform real deletion so that the file disappears.
//                 return f.delete();
//             }
// 
//             @Override
//             protected void removeFolderIfEmpty(File dir) {
//                 // capture for verification
//                 dirRemovedByStub = dir;
//                 super.removeFolderIfEmpty(dir);
//             }
//         }
//         Context mockContext = Mockito.mock(Context.class);
//         FileNamePattern fnp = new FileNamePattern("dummy", mockContext);
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
//         CountingRemover cr = new CountingRemover(fnp, rc);
//         setParentClean(cr, true);
//         // Create the single file.
//         Path filePath = tempRoot.resolve("single.txt");
//         Files.createFile(filePath);
//         File file = filePath.toFile();
//         cr.cleanPeriod(Instant.now());
//         Assertions.assertEquals(1, cr.deleteCalls, "checkAndDeleteFile must be called exactly once");
//         Assertions.assertFalse(file.exists(), "The single file must have been deleted");
//         Assertions.assertNotNull(dirRemovedByStub, "removeFolderIfEmpty must have been called");
//         Assertions.assertEquals(tempRoot.toFile(), dirRemovedByStub, "Parent directory should be the temporary root");
//     }

    /**
     * Parent directory resolution returns {@code null}.
     * Even though {@code parentClean} is true, {@code removeFolderIfEmpty}
     * must not be invoked.
     */
//     @Test
//     void cleanPeriod_parentDirResolutionReturnsNull() throws Exception {
//         class NullParentRemover extends TimeBasedArchiveRemover {
// 
//             NullParentRemover(FileNamePattern fnp, RollingCalendar rc) {
//                 super(fnp, rc);
//             }
// 
//             @Override
//             protected File[] getFilesInPeriod(Instant instant) {
//                 return new File[] { tempRoot.resolve("a.txt").toFile() };
//             }
// 
//             @Override
//             protected File getParentDir(File file) {
//                 // Simulate a file without a parent.
//                 return null;
//             }
// 
//             @Override
//             protected void removeFolderIfEmpty(File dir) {
//                 // should never be set
//                 dirRemovedByStub = dir;
//                 super.removeFolderIfEmpty(dir);
//             }
//         }
//         Context mockContext = Mockito.mock(Context.class);
//         FileNamePattern fnp = new FileNamePattern("dummy", mockContext);
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
//         NullParentRemover cr = new NullParentRemover(fnp, rc);
//         setParentClean(cr, true);
//         // Create the file that will be returned.
//         Path p = tempRoot.resolve("a.txt");
//         Files.createFile(p);
//         File f = p.toFile();
//         cr.cleanPeriod(Instant.now());
//         Assertions.assertFalse(f.exists(), "File must be deleted even if parent is null");
//         Assertions.assertNull(dirRemovedByStub, "removeFolderIfEmpty must NOT be invoked when parent dir is null");
//     }

    /**
     * {@code checkAndDeleteFile} returns {@code false} for some files.
     * The method must still continue processing remaining files and still
     * perform the parent‑directory cleanup.
     */
//     @Test
//     void cleanPeriod_checkAndDeleteFileReturnsFalseForSomeFiles() throws Exception {
//         class PartialDeleteRemover extends TimeBasedArchiveRemover {
// 
//             int callIndex = 0;
// 
//             PartialDeleteRemover(FileNamePattern fnp, RollingCalendar rc) {
//                 super(fnp, rc);
//             }
// 
//             @Override
//             protected File[] getFilesInPeriod(Instant instant) {
//                 // Return two files.
//                 return new File[] { tempRoot.resolve("first.txt").toFile(), tempRoot.resolve("second.txt").toFile() };
//             }
// 
//             @Override
//             protected boolean checkAndDeleteFile(File f) {
//                 // First call returns false, second returns true.
//                 boolean result = ((callIndex++) == 1) && f.delete();
//                 // If result is false we still delete the file manually to keep the
//                 // test environment tidy.
//                 if (!result) {
//                     f.delete();
//                 }
//                 return result;
//             }
// 
//             @Override
//             protected void removeFolderIfEmpty(File dir) {
//                 dirRemovedByStub = dir;
//                 super.removeFolderIfEmpty(dir);
//             }
//         }
//         Context mockContext = Mockito.mock(Context.class);
//         FileNamePattern fnp = new FileNamePattern("dummy", mockContext);
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
//         PartialDeleteRemover cr = new PartialDeleteRemover(fnp, rc);
//         setParentClean(cr, true);
//         // Create the two files.
//         Files.createFile(tempRoot.resolve("first.txt"));
//         Files.createFile(tempRoot.resolve("second.txt"));
//         cr.cleanPeriod(Instant.now());
//         // Both files should be gone (the stub deletes them regardless of return value).
//         Assertions.assertFalse(tempRoot.resolve("first.txt").toFile().exists());
//         Assertions.assertFalse(tempRoot.resolve("second.txt").toFile().exists());
//         // Parent cleanup must have been attempted exactly once.
//         Assertions.assertNotNull(dirRemovedByStub);
//         Assertions.assertEquals(tempRoot.toFile(), dirRemovedByStub);
//     }

    /**
     * {@code getFilesInPeriod} returns an array containing {@code null} entries.
     * The contract of {@code cleanPeriod} does not guard against this, so a
     * {@link NullPointerException} is expected when the method attempts to
     * invoke {@code checkAndDeleteFile(null)}.
     */
    @Test
    void cleanPeriod_getFilesInPeriodContainsNull_throwsNPE() throws Exception {
        class NullEntryRemover extends TimeBasedArchiveRemover {

            NullEntryRemover(FileNamePattern fnp, RollingCalendar rc) {
                super(fnp, rc);
            }

            @Override
            protected File[] getFilesInPeriod(Instant instant) {
                return new File[] { null, tempRoot.resolve("valid.txt").toFile() };
            }

            @Override
            protected void removeFolderIfEmpty(File dir) {
                // No need to capture – we expect the method to fail before this point.
                super.removeFolderIfEmpty(dir);
            }
        }
        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern fnp = new FileNamePattern("dummy", mockContext);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        NullEntryRemover cr = new NullEntryRemover(fnp, rc);
        setParentClean(cr, true);
        // Create the valid file (it will never be processed because the NPE occurs first).
        Files.createFile(tempRoot.resolve("valid.txt"));
        Assertions.assertThrows(NullPointerException.class, () -> cr.cleanPeriod(Instant.now()));
    }

    /**
     * {@code getFilesInPeriod} returns {@code null}.
     * The method attempts to iterate over the result and therefore throws
     * {@link NullPointerException}.
     */
    @Test
    void cleanPeriod_getFilesInPeriodReturnsNull_throwsNPE() throws Exception {
        class NullArrayRemover extends TimeBasedArchiveRemover {

            NullArrayRemover(FileNamePattern fnp, RollingCalendar rc) {
                super(fnp, rc);
            }

            @Override
            protected File[] getFilesInPeriod(Instant instant) {
                // simulate broken contract
                return null;
            }

            @Override
            protected void removeFolderIfEmpty(File dir) {
                super.removeFolderIfEmpty(dir);
            }
        }
        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern fnp = new FileNamePattern("dummy", mockContext);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        NullArrayRemover cr = new NullArrayRemover(fnp, rc);
        setParentClean(cr, true);
        Assertions.assertThrows(NullPointerException.class, () -> cr.cleanPeriod(Instant.now()));
    }
}