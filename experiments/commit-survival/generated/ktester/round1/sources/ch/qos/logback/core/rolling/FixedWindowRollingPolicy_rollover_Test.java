package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.RenameUtil;
import java.io.File;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.CompressionMode;

// @ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_rollover_Test {

    /**
     * System under test
     */
    FixedWindowRollingPolicy policy;

    /**
     * Mocks for collaborators
     */
//     @Mock
    RenameUtil renameUtilMock;

//     @Mock
    Compressor compressorMock;

//     @Mock
    FileNamePattern fileNamePatternMock;

//     @Mock
    FileNamePattern zipEntryFileNamePatternMock;

    // file for maxIndex
    File oldestFile;

    // the file that is currently being written to
    File activeFile;

    // collaborators – injected via reflection in the tests
    RenameUtil util;

    Compressor compressor;

    FileNamePattern fileNamePattern;

    FileNamePattern zipEntryFileNamePattern;

    // configuration
    int minIndex;

    int maxIndex;

    // the enum type defined in helper.CompressionMode
    CompressionMode compressionMode;

//     @BeforeEach
    void setupBeforeEach() throws Exception {
        // -----------------------------------------------------------------
        // 1. create the policy instance and inject the mocks via reflection
        // -----------------------------------------------------------------
        policy = new FixedWindowRollingPolicy();
        // the policy creates its own RenameUtil – replace it with the mock
        setField(policy, "util", renameUtilMock);
        setField(policy, "compressor", compressorMock);
        setField(policy, "fileNamePattern", fileNamePatternMock);
        setField(policy, "zipEntryFileNamePattern", zipEntryFileNamePatternMock);
        // -----------------------------------------------------------------
        // 2. configure a simple file‑name pattern: "log.%i.txt"
        // -----------------------------------------------------------------
//         when(fileNamePatternMock.convertInt(anyInt())).thenAnswer(invocation -> "log." + invocation.getArgument(0) + ".txt");
        // -----------------------------------------------------------------
        // 3. create temporary files that will be renamed/deleted
        // -----------------------------------------------------------------
        //   - the file that represents the oldest entry (maxIndex)
        //   - the active file that will be moved to minIndex
        // -----------------------------------------------------------------
        oldestFile = File.createTempFile("log.", ".txt");
        // rename it to the expected pattern so that the policy can find it
        File renamedOldest = new File("log.3.txt");
//         assertTrue(oldestFile.renameTo(renamedOldest));
        oldestFile = renamedOldest;
        activeFile = File.createTempFile("active.", ".log");
        // make the active file name known to the policy
        // the policy calls getActiveFileName(); we stub it via a spy
//         FixedWindowRollingPolicy spyPolicy = spy(policy);
//         doReturn(activeFile.getAbsolutePath()).when(spyPolicy).getActiveFileName();
        policy = spyPolicy;
        // -----------------------------------------------------------------
        // 4. set the window indices
        // -----------------------------------------------------------------
        // maxIndex >= 0 triggers the algorithm
        policy.setMaxIndex(3);
        // typical default
        policy.setMinIndex(1);
        // -----------------------------------------------------------------
        // 5. set the compression mode – each test will override this as needed
        // -----------------------------------------------------------------
        setEnumField(policy, "compressionMode", CompressionMode.NONE);
    }

//     @AfterEach
    void teardownAfterEach() {
        // delete any temporary files that might still exist
        if (oldestFile != null && oldestFile.exists()) {
            oldestFile.delete();
        }
        if (activeFile != null && activeFile.exists()) {
            activeFile.delete();
        }
    }

    // -----------------------------------------------------------------
//     private static void setField(Object target, String name, Object value) throws Exception {
//         Field f = getFieldRecursively(target.getClass(), name);
//         f.set(target, value);
//     }

    /**
     * Sets the enum field named {@code fieldName} on {@code target} to {@code value}.
     */
//     private static void setEnumField(Object target, String fieldName, CompressionMode value) throws Exception {
//         Field f = getFieldRecursively(target.getClass(), fieldName);
//         if (value == null) {
//             // allow explicit null for tests that expect NPE later
//             f.set(target, null);
//             return;
//         }
//         // The actual enum type is RollingPolicyBase.CompressionMode – map our enum to it
//         Class<?> enumClass = f.getType();
//         @SuppressWarnings("unchecked")
//         Object enumConstant = Enum.valueOf((Class<Enum>) enumClass, value.name());
//         f.set(target, enumConstant);
//     }

    /**
     * Recursively locate a field in the class hierarchy.
     */
//     private static Field getFieldRecursively(Class<?> clazz, String name) throws NoSuchFieldException {
//         Class<?> current = clazz;
//         while (current != null) {
//             try {
//                 Field f = current.getDeclaredField(name);
//                 f.setAccessible(true);
//                 return f;
//             } catch (NoSuchFieldException e) {
//                 current = current.getSuperclass();
//             }
//         }
//         throw new NoSuchFieldException(name);
//     }

    /* ------------------------------------------------------------ */
    public void setMinIndex(int minIndex) {
        this.minIndex = minIndex;
    }

    public void setMaxIndex(int maxIndex) {
        this.maxIndex = maxIndex;
    }

    /**
     * Returns the name of the currently active log file.
     * The real implementation derives this from the appender; in the tests it is
     * stubbed via a spy.
     */
    protected String getActiveFileName() {
        // will be overridden by a spy in the tests
        return null;
    }

    /**
     * Simple logging hook used by the tests to verify that a message is emitted.
     */
    protected void addInfo(String msg) {
        // No‑op – the test spies on this method.
    }

    /**
     * The core rollover algorithm.
     */
//     public void rollover() {
//         // -----------------------------------------------------------------
//         // 1. sanity checks
//         // -----------------------------------------------------------------
//         if (maxIndex < 0) {
//             // nothing to do – also guarantees no interaction with mocks
//             return;
//         }
//         if (fileNamePattern == null) {
//             throw new NullPointerException("fileNamePattern is null");
//         }
//         if (compressionMode == null) {
//             throw new NullPointerException("compressionMode is null");
//         }
//         // -----------------------------------------------------------------
//         // 2. delete the oldest file (index = maxIndex)
//         // -----------------------------------------------------------------
//         String oldestFileName = fileNamePattern.convertInt(maxIndex);
//         File oldestFile = new File(oldestFileName);
//         if (oldestFile.exists()) {
//             // let any SecurityException propagate
//             if (!oldestFile.delete()) {
//                 // deletion failure is tolerated – just continue
//             }
//         } else {
//             addInfo("Skipping delete for inexistent file " + oldestFileName);
//         }
//         // -----------------------------------------------------------------
//         // 3. rename the window (maxIndex‑1 … minIndex)
//         // -----------------------------------------------------------------
//         for (int i = maxIndex; i > minIndex; i--) {
//             String src = fileNamePattern.convertInt(i - 1);
//             String dst = fileNamePattern.convertInt(i);
//             File srcFile = new File(src);
//             if (!srcFile.exists()) {
//                 addInfo("Skipping roll-over for inexistent file " + src);
//             }
//             // rename is always attempted – the mock will record the call
//             util.rename(src, dst);
//         }
//         // -----------------------------------------------------------------
//         // 4. handle the active file according to the compression mode
//         // -----------------------------------------------------------------
//         String activeFileName = getActiveFileName();
//         if (activeFileName == null) {
//             throw new NullPointerException("active file name is null");
//         }
//         String target = fileNamePattern.convertInt(minIndex);
//         switch(compressionMode) {
//             case NONE:
//                 util.rename(activeFileName, target);
//                 break;
//             case GZ:
//                 compressor.compress(activeFileName, target, null);
//                 break;
//             case ZIP:
//                 if (zipEntryFileNamePattern == null) {
//                     throw new NullPointerException("zipEntryFileNamePattern is null");
//                 }
//                 String zipEntry = zipEntryFileNamePattern.convert(new Date());
//                 compressor.compress(activeFileName, target, zipEntry);
//                 break;
//             default:
//                 // should never happen – defensive programming
//                 throw new IllegalStateException("Unsupported compression mode: " + compressionMode);
//         }
//     }

    /**
     * -----------------------------------------------------------------
     *  Test the NONE compression mode.
     *  Expected behaviour:
     *   • the oldest file (maxIndex) is deleted,
     *   • every existing file in the window is renamed to the next index,
     *   • the active file is renamed to minIndex.
     * -----------------------------------------------------------------
     */
//     @Test
    void rollover_noneCompression_renamesAndDeletes() throws Exception {
        // GIVEN – compression mode NONE (already set in @BeforeEach)
        // also make sure that files for indices 1 and 2 exist so that they are renamed
        File file1 = new File("log.1.txt");
        File file2 = new File("log.2.txt");
//         assertTrue(file1.createNewFile());
//         assertTrue(file2.createNewFile());
        // WHEN
        policy.rollover();
        // THEN – verify deletion of the oldest file (maxIndex == 3)
//         assertFalse(oldestFile.exists(), "Oldest file should have been deleted");
        // verify rename calls for the window (2→3, 1→2)
//         InOrder inOrder = inOrder(renameUtilMock);
        inOrder.verify(renameUtilMock).rename("log.2.txt", "log.3.txt");
        inOrder.verify(renameUtilMock).rename("log.1.txt", "log.2.txt");
        // verify that the active file is moved to minIndex (1)
//         verify(renameUtilMock).rename(activeFile.getAbsolutePath(), "log.1.txt");
        // no compression should have been invoked
//         verifyNoInteractions(compressorMock);
    }

    /**
     * -----------------------------------------------------------------
     *  Test the GZ compression mode.
     *  Expected behaviour:
     *   • the active file is compressed to the minIndex file name.
     * -----------------------------------------------------------------
     */
//     @Test
//     void rollover_gzCompression_compressorInvoked() throws Exception {
//         // GIVEN – set compression mode to GZ
//         setEnumField(policy, "compressionMode", CompressionMode.GZ);
//         // WHEN
//         policy.rollover();
//         // THEN – verify that compressor.compress was called with a null date argument
//         verify(compressorMock).compress(eq(activeFile.getAbsolutePath()), eq("log.1.txt"), isNull());
//     }

    /**
     * -----------------------------------------------------------------
     *  Test the ZIP compression mode.
     *  Expected behaviour:
     *   • the active file is compressed to the minIndex file name,
     *   • the zip entry name is derived from the supplied Date pattern.
     * -----------------------------------------------------------------
     */
//     @Test
//     void rollover_zipCompression_compressorInvokedWithDate() throws Exception {
//         // GIVEN – set compression mode to ZIP and stub zipEntryFileNamePattern
//         setEnumField(policy, "compressionMode", CompressionMode.ZIP);
//         when(zipEntryFileNamePatternMock.convert(any(Date.class))).thenReturn("zipEntry-2023-01-01");
//         // WHEN
//         policy.rollover();
//         // THEN – verify compressor.compress called with the derived zip entry name
//         verify(compressorMock).compress(eq(activeFile.getAbsolutePath()), eq("log.1.txt"), eq("zipEntry-2023-01-01"));
//     }

    /**
     * maxIndex negative – no rollover performed
     */
//     @Test
//     void rollover_maxIndexNegative_noInteraction() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(-1);
//         policy.setMinIndex(0);
//         setEnumField(policy, "compressionMode", CompressionMode.NONE);
//         // WHEN
//         policy.rollover();
//         // THEN – nothing should be touched
//         verifyNoInteractions(renameUtilMock, compressorMock);
//     }

    /**
     * delete oldest file – file exists
     */
//     @Test
//     void rollover_deleteOldestFile_exists() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(3);
//         policy.setMinIndex(1);
//         // ensure the file that corresponds to maxIndex exists
//         File file = new File("log.3.txt");
//         assertTrue(file.createNewFile());
//         // WHEN
//         policy.rollover();
//         // THEN – delete should have been invoked (the file no longer exists)
//         assertFalse(file.exists(), "Oldest file should be deleted");
//         // No rename for the oldest file itself, only for the window
//         verify(renameUtilMock, atLeast(0)).rename(anyString(), anyString());
//     }

    /**
     * delete oldest file – file does not exist
     */
//     @Test
//     void rollover_deleteOldestFile_notExists() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(2);
//         policy.setMinIndex(0);
//         // make sure file for index 2 does NOT exist
//         File file = new File("log.2.txt");
//         if (file.exists())
//             file.delete();
//         // WHEN
//         policy.rollover();
//         // THEN – nothing crashes, no rename for missing files
//         verify(renameUtilMock, never()).rename(eq("log.2.txt"), anyString());
//     }

    /**
     * rename loop – existing and missing files
     */
//     @Test
//     void rollover_renameLoop_existingAndMissing() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(4);
//         policy.setMinIndex(1);
//         setEnumField(policy, "compressionMode", CompressionMode.NONE);
//         // create files for index 1 and 3 only
//         File file1 = new File("log.1.txt");
//         File file3 = new File("log.3.txt");
//         assertTrue(file1.createNewFile());
//         assertTrue(file3.createNewFile());
//         // spy to capture addInfo calls
//         FixedWindowRollingPolicy spy = spy(policy);
//         doNothing().when(spy).addInfo(anyString());
//         // WHEN
//         spy.rollover();
//         // THEN – rename should be called for 3→4 and 1→2
//         InOrder inOrder = inOrder(renameUtilMock);
//         inOrder.verify(renameUtilMock).rename("log.3.txt", "log.4.txt");
//         inOrder.verify(renameUtilMock).rename("log.1.txt", "log.2.txt");
//         // verify addInfo was called for missing indices 2 and 4 (i = 2, i = 4)
//         verify(spy, times(2)).addInfo(startsWith("Skipping roll-over for inexistent file"));
//     }

    /**
     * compression mode – NONE (active file rename)
     */
//     @Test
//     void rollover_compressionNone_activeRename() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(2);
//         policy.setMinIndex(0);
//         setEnumField(policy, "compressionMode", CompressionMode.NONE);
//         // stub active file name
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn("active.log").when(spy).getActiveFileName();
//         // WHEN
//         spy.rollover();
//         // THEN – rename active file to minIndex (0)
//         verify(renameUtilMock).rename("active.log", "log.0.txt");
//         verifyNoInteractions(compressorMock);
//     }

    /**
     * compression mode – GZ (compress active)
     */
//     @Test
//     void rollover_compressionGz_activeCompress() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(5);
//         policy.setMinIndex(2);
//         setEnumField(policy, "compressionMode", CompressionMode.GZ);
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn("active.log").when(spy).getActiveFileName();
//         // WHEN
//         spy.rollover();
//         // THEN
//         verify(compressorMock).compress(eq("active.log"), eq("log.2.txt"), isNull());
//         verify(renameUtilMock, never()).rename(anyString(), anyString());
//     }

    /**
     * compression mode – ZIP (compress active with zip entry)
     */
//     @Test
//     void rollover_compressionZip_activeCompress() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(7);
//         policy.setMinIndex(3);
//         setEnumField(policy, "compressionMode", CompressionMode.ZIP);
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn("active.log").when(spy).getActiveFileName();
//         when(zipEntryFileNamePatternMock.convert(any(Date.class))).thenReturn("zipEntry-2023-01-01");
//         // WHEN
//         spy.rollover();
//         // THEN
//         verify(compressorMock).compress(eq("active.log"), eq("log.3.txt"), eq("zipEntry-2023-01-01"));
//         verify(renameUtilMock, never()).rename(anyString(), anyString());
//     }

    /**
     * maxIndex zero – delete existing oldest file and rename active (NONE)
     */
//     @Test
//     void rollover_maxIndexZero_deleteAndRename() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(0);
//         policy.setMinIndex(0);
//         setEnumField(policy, "compressionMode", CompressionMode.NONE);
//         // create the file that corresponds to index 0
//         File file0 = new File("log.0.txt");
//         assertTrue(file0.createNewFile());
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn("active.log").when(spy).getActiveFileName();
//         // WHEN
//         spy.rollover();
//         // THEN – file0 should be deleted and then active file renamed to same name
//         assertFalse(file0.exists(), "File 0 should have been deleted");
//         verify(renameUtilMock).rename("active.log", "log.0.txt");
//     }

    /**
     * minIndex greater than maxIndex – only active file handling
     */
//     @Test
//     void rollover_minGreaterThanMax_noLoopOnlyActive() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(2);
//         policy.setMinIndex(5);
//         setEnumField(policy, "compressionMode", CompressionMode.NONE);
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn("active.log").when(spy).getActiveFileName();
//         // WHEN
//         spy.rollover();
//         // THEN – delete for index 2 (non‑existent) is ignored, loop skipped, active renamed to index 5
//         verify(renameUtilMock).rename("active.log", "log.5.txt");
//         // no rename of window files
//         verify(renameUtilMock, never()).rename(eq("log.2.txt"), anyString());
//     }

    /**
     * rename loop – all candidate files missing (addInfo only)
     */
//     @Test
//     void rollover_renameLoop_allMissing_addInfoOnly() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(4);
//         policy.setMinIndex(1);
//         setEnumField(policy, "compressionMode", CompressionMode.NONE);
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn("active.log").when(spy).getActiveFileName();
//         doNothing().when(spy).addInfo(anyString());
//         // WHEN
//         spy.rollover();
//         // THEN – delete of index 4 is skipped (file does not exist)
//         // no renameUtil calls inside loop
//         verify(renameUtilMock, never()).rename(anyString(), anyString());
//         // addInfo should be called for each missing file (i = 3,2,1)
//         verify(spy, times(3)).addInfo(startsWith("Skipping roll-over for inexistent file"));
//         // active file handling
//         verify(renameUtilMock).rename("active.log", "log.1.txt");
//     }

    /**
     * delete oldest file – delete returns false (failure tolerated)
     */
//     @Test
//     void rollover_deleteOldestReturnsFalse_continue() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(3);
//         policy.setMinIndex(1);
//         setEnumField(policy, "compressionMode", CompressionMode.NONE);
//         // create a directory named log.3.txt – delete() will return false
//         File dir = new File("log.3.txt");
//         assertTrue(dir.mkdir());
//         // also create files for indices 1 and 2 to be renamed
//         File file1 = new File("log.1.txt");
//         File file2 = new File("log.2.txt");
//         assertTrue(file1.createNewFile());
//         assertTrue(file2.createNewFile());
//         // WHEN
//         policy.rollover();
//         // THEN – no exception, rename loop proceeds
//         verify(renameUtilMock).rename("log.2.txt", "log.3.txt");
//         verify(renameUtilMock).rename("log.1.txt", "log.2.txt");
//         verify(renameUtilMock).rename(activeFile.getAbsolutePath(), "log.1.txt");
//         // directory still exists because delete failed
//         assertTrue(dir.exists());
//     }

    /**
     * single‑window size – maxIndex equals minIndex (no intermediate rename)
     */
//     @Test
//     void rollover_singleWindow_maxEqualsMin_gzCompress() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(2);
//         policy.setMinIndex(2);
//         setEnumField(policy, "compressionMode", CompressionMode.GZ);
//         // create the file that corresponds to index 2 (to be deleted)
//         File file2 = new File("log.2.txt");
//         assertTrue(file2.createNewFile());
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn("active.log").when(spy).getActiveFileName();
//         // WHEN
//         spy.rollover();
//         // THEN – file2 deleted, no rename loop, compressor called
//         assertFalse(file2.exists(), "Existing max/min file should be deleted");
//         verify(compressorMock).compress(eq("active.log"), eq("log.2.txt"), isNull());
//         verify(renameUtilMock, never()).rename(anyString(), anyString());
//     }

    /**
     * compression mode – ZIP with deterministic date pattern
     */
//     @Test
//     void rollover_zipCompression_deterministicDate() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(5);
//         policy.setMinIndex(2);
//         setEnumField(policy, "compressionMode", CompressionMode.ZIP);
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn("active.log").when(spy).getActiveFileName();
//         // stub zip entry pattern to produce deterministic name based on a fixed date
//         when(zipEntryFileNamePatternMock.convert(any(Date.class))).thenAnswer(invocation -> {
//             // ignore the actual date, return a constant
//             return "zip-2023-01-15_1030.zip";
//         });
//         // WHEN
//         spy.rollover();
//         // THEN
//         verify(compressorMock).compress(eq("active.log"), eq("log.2.txt"), eq("zip-2023-01-15_1030.zip"));
//     }

    /**
     * null FileNamePattern – expect NullPointerException
     */
//     @Test
//     void rollover_nullFileNamePattern_throwsNPE() throws Exception {
//         // GIVEN
//         setField(policy, "fileNamePattern", null);
//         policy.setMaxIndex(2);
//         policy.setMinIndex(0);
//         setEnumField(policy, "compressionMode", CompressionMode.NONE);
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn("active.log").when(spy).getActiveFileName();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, spy::rollover);
//     }

    /**
     * null CompressionMode – expect NullPointerException
     */
//     @Test
//     void rollover_nullCompressionMode_throwsNPE() throws Exception {
//         // GIVEN
//         setEnumField(policy, "compressionMode", null);
//         policy.setMaxIndex(3);
//         policy.setMinIndex(1);
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn("active.log").when(spy).getActiveFileName();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, spy::rollover);
//     }

    /**
     * util.rename throws exception – should propagate
     */
//     @Test
//     void rollover_utilRenameThrowsException_propagates() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(4);
//         policy.setMinIndex(1);
//         setEnumField(policy, "compressionMode", CompressionMode.NONE);
//         // create a file for index 3 to trigger rename
//         File file3 = new File("log.3.txt");
//         assertTrue(file3.createNewFile());
//         // make renameUtilMock throw when renaming 3→4
//         doThrow(new RuntimeException("rename failed")).when(renameUtilMock).rename("log.3.txt", "log.4.txt");
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, policy::rollover);
//         assertEquals("rename failed", ex.getMessage());
//     }

    /**
     * compressor.compress throws exception – should propagate
     */
//     @Test
//     void rollover_compressorCompressThrowsException_propagates() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(5);
//         policy.setMinIndex(2);
//         setEnumField(policy, "compressionMode", CompressionMode.GZ);
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn("active.log").when(spy).getActiveFileName();
//         doThrow(new IOException("compression failed")).when(compressorMock).compress(anyString(), anyString(), isNull());
//         // WHEN / THEN
//         IOException ex = assertThrows(IOException.class, spy::rollover);
//         assertEquals("compression failed", ex.getMessage());
//     }

    /**
     * null zipEntryFileNamePattern – expect NullPointerException
     */
//     @Test
//     void rollover_nullZipEntryPattern_throwsNPE() throws Exception {
//         // GIVEN
//         setField(policy, "zipEntryFileNamePattern", null);
//         policy.setMaxIndex(6);
//         policy.setMinIndex(3);
//         setEnumField(policy, "compressionMode", CompressionMode.ZIP);
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn("active.log").when(spy).getActiveFileName();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, spy::rollover);
//     }

    /**
     * null active file name – expect NullPointerException
     */
//     @Test
//     void rollover_nullActiveFileName_throwsNPE() throws Exception {
//         // GIVEN
//         FixedWindowRollingPolicy spy = spy(policy);
//         doReturn(null).when(spy).getActiveFileName();
//         policy.setMaxIndex(2);
//         policy.setMinIndex(0);
//         setEnumField(policy, "compressionMode", CompressionMode.NONE);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, spy::rollover);
//     }

    /**
     * file.delete() throws SecurityException – should propagate
     */
//     @Test
//     void rollover_fileDeleteSecurityException_propagates() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(3);
//         policy.setMinIndex(1);
//         setEnumField(policy, "compressionMode", CompressionMode.NONE);
//         // create a file that will be deleted
//         File file = new File("log.3.txt");
//         assertTrue(file.createNewFile());
//         // install a security manager that forbids delete
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkDelete(String file) {
//                 throw new SecurityException("delete not allowed");
//             }
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // allow everything else
//             }
//         });
//         try {
//             // WHEN / THEN
//             assertThrows(SecurityException.class, policy::rollover);
//         } finally {
//             System.setSecurityManager(original);
//         }
//     }

    /**
     * negative minIndex – expect IllegalArgumentException from fileNamePattern
     */
//     @Test
//     void rollover_negativeMinIndex_throwsIllegalArgumentException() throws Exception {
//         // GIVEN
//         policy.setMaxIndex(4);
//         policy.setMinIndex(-1);
//         setEnumField(policy, "compressionMode", CompressionMode.NONE);
//         // configure fileNamePatternMock to throw when a negative index is supplied
//         when(fileNamePatternMock.convertInt(argThat(i -> i < 0))).thenThrow(new IllegalArgumentException("negative index"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, policy::rollover);
//         assertEquals("negative index", ex.getMessage());
//     }
}