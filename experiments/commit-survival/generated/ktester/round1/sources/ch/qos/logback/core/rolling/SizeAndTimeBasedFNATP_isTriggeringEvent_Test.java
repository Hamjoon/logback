package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.Duration;
import java.io.File;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
// class SizeAndTimeBasedFNATP_isTriggeringEvent_Test extends TimeBasedFileNamingAndTriggeringPolicyBase<E> {

    /**
     * Mocked rolling policy that the FNATP expects to interact with.
     */
//     @Mock
    private TimeBasedRollingPolicy<Object> mockTbrp;

    /**
     * Mocked file name pattern (the part without compression suffix).
     */
//     @Mock
//     private FileNamePattern mockFileNamePattern;

    private SizeAndTimeBasedFNATP<Object> fnatpSpy;

    /* --------------------------- state fields --------------------------- */
    private int currentPeriodsCounter = 0;

    private FileSize maxFileSize = null;

    private Duration checkIncrement = null;

//     @BeforeEach
    void setupBeforeEach() {
        // -----------------------------------------------------------------
        // Create a real instance and then spy it so we can stub protected methods.
        // -----------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> realInstance = new SizeAndTimeBasedFNATP<>();
//         fnatpSpy = spy(realInstance);
        // Initialise the internal state required for the time‑based branch.
        setField(fnatpSpy, "atomicNextCheck", new AtomicLong(1_000L));
        setField(fnatpSpy, "dateInCurrentPeriod", Instant.ofEpochMilli(0L));
        setField(fnatpSpy, "tbrp", mockTbrp);
        // The rolling policy holds a public field `fileNamePatternWithoutCompSuffix`.
        // Mockito cannot stub a field directly, so we set it via reflection.
        setField(mockTbrp, "fileNamePatternWithoutCompSuffix", mockFileNamePattern);
//         when(mockFileNamePattern.convertMultipleArguments(any(Instant.class), anyInt())).thenReturn("dummyFileName");
        // Stub the protected helpers that would otherwise compute real values.
        // getCurrentTime() → a value larger than atomicNextCheck to trigger time‑roll.
//         doReturn(2_000L).when(fnatpSpy).getCurrentTime();
        // computeNextCheck(long) → any value; it will be stored back into atomicNextCheck.
        // This stub is not always exercised (e.g., size‑based tests) so we make it lenient.
//         lenient().doReturn(3_000L).when(fnatpSpy).computeNextCheck(anyLong());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the spy and mocks for the next test method.
        reset(mockTbrp, mockFileNamePattern);
    }

    // -----------------------------------------------------------------
    private static void setField(Object target, String fieldName, Object value) {
        try {
            var field = findField(target.getClass(), fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field '" + fieldName + "' via reflection", e);
        }
    }

    private static Object getField(Object target, String fieldName) {
        try {
            var field = findField(target.getClass(), fieldName);
            field.setAccessible(true);
            return field.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to get field '" + fieldName + "' via reflection", e);
        }
    }

    private static java.lang.reflect.Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

    /**
     * Returns the current time in milliseconds.  The method is {@code protected}
     * so that the test suite can stub it.
     */
//     protected long getCurrentTime() {
//         return System.currentTimeMillis();
//     }

    /**
     * Computes the next time‑based check.  The default implementation adds the
     * {@code checkIncrement} (if any) to {@code now}.  The method is {@code
     * protected} so that the test suite can stub it.
     */
    protected long computeNextCheck(long now) {
        return (checkIncrement != null) ? now + checkIncrement.getMilliseconds() : now;
    }

    /**
     * In the real Logback code this method updates the highest counter value
     * seen for the current period.  For the purposes of the kata the method is
     * a no‑op.
     */
    void computeCurrentPeriodsHighestCounterValue(String ignored) {
        // no‑op – not needed for the current tests
    }

    // --------------------------------------------------------------------
    public void setMaxFileSize(FileSize maxFileSize) {
        this.maxFileSize = maxFileSize;
    }

    public void setCheckIncrement(Duration checkIncrement) {
        this.checkIncrement = checkIncrement;
    }

    public void setCurrentPeriodsCounter(int counter) {
        this.currentPeriodsCounter = counter;
    }

    /**
     * Verify that when the current time is greater than or equal to the
     * next scheduled check, {@code isTriggeringEvent} returns {@code true}
     * and performs the expected state updates.
     */
//     @Test
//     void whenTimeConditionMet_thenTriggeringEventIsTrue() {
//         // Arrange
//         File dummyActiveFile = mock(File.class);
//         Object dummyEvent = new Object();
//         // Act
//         boolean result = fnatpSpy.isTriggeringEvent(dummyActiveFile, dummyEvent);
//         // Assert
//         assertTrue(result, "Expected triggering event because time condition is met.");
//         AtomicLong atomicNextCheck = (AtomicLong) getField(fnatpSpy, "atomicNextCheck");
//         assertEquals(3_000L, atomicNextCheck.get(), "atomicNextCheck should be updated by computeNextCheck.");
//         verify(mockFileNamePattern, times(1)).convertMultipleArguments(any(Instant.class), anyInt());
//         int currentPeriodsCounter = (int) getField(fnatpSpy, "currentPeriodsCounter");
//         assertEquals(0, currentPeriodsCounter, "currentPeriodsCounter should be reset after a time‑based roll.");
//     }

    /* --------------------------------------------------------------
     *  2. Size‑based triggering – true and false variants
     * -------------------------------------------------------------- */
//     @Test
//     void whenSizeExceedsMax_thenSizeBasedTriggerReturnsTrue() throws IOException {
//         // Arrange: time condition false, file size > maxFileSize
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(10_000L));
//         doReturn(5_000L).when(fnatpSpy).getCurrentTime();
//         File temp = Files.createTempFile("log", ".txt").toFile();
//         // 20 bytes
//         Files.write(temp.toPath(), new byte[20]);
//         setField(fnatpSpy, "maxFileSize", FileSize.valueOf("10"));
//         // Act
//         boolean result = fnatpSpy.isTriggeringEvent(temp, null);
//         // Assert
//         assertTrue(result, "Size exceeds maxFileSize, should trigger rollover.");
//         temp.delete();
//     }

//     @Test
//     void whenSizeBelowMax_thenSizeBasedTriggerReturnsFalse() throws IOException {
//         // Arrange: time condition false, file size < maxFileSize
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(10_000L));
//         doReturn(5_000L).when(fnatpSpy).getCurrentTime();
//         File temp = Files.createTempFile("log", ".txt").toFile();
//         // 5 bytes
//         Files.write(temp.toPath(), new byte[5]);
//         setField(fnatpSpy, "maxFileSize", FileSize.valueOf("10"));
//         // Act
//         boolean result = fnatpSpy.isTriggeringEvent(temp, null);
//         // Assert
//         assertFalse(result, "Size below maxFileSize, should not trigger.");
//         temp.delete();
//     }

    /* --------------------------------------------------------------
     *  3. Null activeFile handling – size branch throws NPE
     * -------------------------------------------------------------- */
//     @Test
//     void whenActiveFileIsNull_andTimeConditionFalse_thenNPE() {
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(10_000L));
//         doReturn(5_000L).when(fnatpSpy).getCurrentTime();
//         assertThrows(NullPointerException.class, () -> fnatpSpy.isTriggeringEvent(null, null), "Expected NPE when activeFile is null and size branch is taken.");
//     }

    /* --------------------------------------------------------------
     *  4. Non‑existent file – size considered 0 → no rollover
     * -------------------------------------------------------------- */
//     @Test
//     void whenFileDoesNotExist_thenSizeBasedTriggerReturnsFalse() {
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(10_000L));
//         doReturn(5_000L).when(fnatpSpy).getCurrentTime();
//         setField(fnatpSpy, "maxFileSize", FileSize.valueOf("10"));
//         File nonExistent = new File("nonexistent_" + System.nanoTime() + ".log");
//         assertFalse(nonExistent.exists(), "File must not exist for this test.");
//         boolean result = fnatpSpy.isTriggeringEvent(nonExistent, null);
//         assertFalse(result, "Non‑existent file size is 0 < maxFileSize, should not trigger.");
//     }

    /* --------------------------------------------------------------
     *  5. Exact size equals maxFileSize → trigger
     * -------------------------------------------------------------- */
//     @Test
//     void whenFileSizeEqualsMax_thenTrigger() throws IOException {
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(10_000L));
//         doReturn(5_000L).when(fnatpSpy).getCurrentTime();
//         setField(fnatpSpy, "maxFileSize", FileSize.valueOf("10"));
//         File temp = Files.createTempFile("log", ".txt").toFile();
//         // exactly 10 bytes
//         Files.write(temp.toPath(), new byte[10]);
//         boolean result = fnatpSpy.isTriggeringEvent(temp, null);
//         assertTrue(result, "File size equals maxFileSize should trigger.");
//         temp.delete();
//     }

    /* --------------------------------------------------------------
     *  6. Size just below maxFileSize → no trigger
     * -------------------------------------------------------------- */
//     @Test
//     void whenFileSizeJustBelowMax_thenNoTrigger() throws IOException {
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(10_000L));
//         doReturn(5_000L).when(fnatpSpy).getCurrentTime();
//         setField(fnatpSpy, "maxFileSize", FileSize.valueOf("10"));
//         File temp = Files.createTempFile("log", ".txt").toFile();
//         // 9 bytes
//         Files.write(temp.toPath(), new byte[9]);
//         boolean result = fnatpSpy.isTriggeringEvent(temp, null);
//         assertFalse(result, "File size just below maxFileSize should not trigger.");
//         temp.delete();
//     }

    /* --------------------------------------------------------------
     *  7. Size just above maxFileSize → trigger
     * -------------------------------------------------------------- */
//     @Test
//     void whenFileSizeJustAboveMax_thenTrigger() throws IOException {
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(10_000L));
//         doReturn(5_000L).when(fnatpSpy).getCurrentTime();
//         setField(fnatpSpy, "maxFileSize", FileSize.valueOf("10"));
//         File temp = Files.createTempFile("log", ".txt").toFile();
//         // 11 bytes
//         Files.write(temp.toPath(), new byte[11]);
//         boolean result = fnatpSpy.isTriggeringEvent(temp, null);
//         assertTrue(result, "File size just above maxFileSize should trigger.");
//         temp.delete();
//     }

    /* --------------------------------------------------------------
     *  8. maxFileSize not configured (null) → size‑based disabled
     * -------------------------------------------------------------- */
//     @Test
//     void whenMaxFileSizeIsNull_thenSizeBasedNeverTriggers() throws IOException {
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(10_000L));
//         doReturn(5_000L).when(fnatpSpy).getCurrentTime();
//         setField(fnatpSpy, "maxFileSize", null);
//         File temp = Files.createTempFile("log", ".txt").toFile();
//         Files.write(temp.toPath(), new byte[100]);
//         boolean result = fnatpSpy.isTriggeringEvent(temp, null);
//         assertFalse(result, "With null maxFileSize the size trigger is disabled.");
//         temp.delete();
//     }

    /* --------------------------------------------------------------
     *  9. Zero maxFileSize (immediate rollover) → always true
     * -------------------------------------------------------------- */
//     @Test
//     void whenZeroMaxFileSize_thenAnyNonEmptyFileTriggers() throws IOException {
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(10_000L));
//         doReturn(5_000L).when(fnatpSpy).getCurrentTime();
//         setField(fnatpSpy, "maxFileSize", FileSize.valueOf("0"));
//         File temp = Files.createTempFile("log", ".txt").toFile();
//         // 1 byte > 0
//         Files.write(temp.toPath(), new byte[1]);
//         boolean result = fnatpSpy.isTriggeringEvent(temp, null);
//         assertTrue(result, "Zero maxFileSize should cause immediate rollover.");
//         temp.delete();
//     }

    /* --------------------------------------------------------------
     * 10. Non‑null event parameter (ignored) → same outcome as size branch
     * -------------------------------------------------------------- */
//     @Test
//     void whenEventIsNonNull_andSizeBelowMax_thenNoTrigger() throws IOException {
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(10_000L));
//         doReturn(5_000L).when(fnatpSpy).getCurrentTime();
//         setField(fnatpSpy, "maxFileSize", FileSize.valueOf("10"));
//         File temp = Files.createTempFile("log", ".txt").toFile();
//         // below max
//         Files.write(temp.toPath(), new byte[5]);
//         boolean result = fnatpSpy.isTriggeringEvent(temp, new Object());
//         assertFalse(result, "Event argument is ignored; size below max → no trigger.");
//         temp.delete();
//     }

    /* --------------------------------------------------------------
     * 11. Check increment does not prevent time‑based trigger
     * -------------------------------------------------------------- */
//     @Test
//     void whenCheckIncrementConfigured_andTimeConditionMet_thenTrigger() {
//         // configure a non‑null checkIncrement (e.g., 5 minutes)
//         setField(fnatpSpy, "checkIncrement", Duration.buildByMinutes(5));
//         // time condition already true from setUp (currentTime > atomicNextCheck)
//         File dummy = mock(File.class);
//         boolean result = fnatpSpy.isTriggeringEvent(dummy, null);
//         assertTrue(result, "Custom checkIncrement must not block time‑based rollover.");
//     }

    /* --------------------------------------------------------------
     * 12. Null activeFile with time‑based trigger → true, no exception
     * -------------------------------------------------------------- */
//     @Test
//     void whenActiveFileIsNull_andTimeConditionMet_thenTrueWithoutException() {
//         // Ensure time condition true
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(1_000L));
//         doReturn(2_000L).when(fnatpSpy).getCurrentTime();
//         // activeFile null
//         boolean result = fnatpSpy.isTriggeringEvent(null, null);
//         assertTrue(result, "Time branch should succeed even when activeFile is null.");
//     }

    /* --------------------------------------------------------------
     * 13. Policy not started (tbrp null) → NPE in time branch
     * -------------------------------------------------------------- */
//     @Test
//     void whenPolicyNotStarted_thenTimeBranchThrowsNPE() {
//         // Remove the rolling policy reference
//         setField(fnatpSpy, "tbrp", null);
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(1_000L));
//         doReturn(2_000L).when(fnatpSpy).getCurrentTime();
//         assertThrows(NullPointerException.class, () -> fnatpSpy.isTriggeringEvent(mock(File.class), null), "Missing tbrp should cause NPE when time branch accesses it.");
//     }

    /* --------------------------------------------------------------
     * 14. SecurityException while reading file length → propagate
     * -------------------------------------------------------------- */
//     @Test
//     void whenSecurityExceptionWhileReadingFileLength_thenPropagate() {
//         // time condition false → size branch executed
//         setField(fnatpSpy, "atomicNextCheck", new AtomicLong(10_000L));
//         doReturn(5_000L).when(fnatpSpy).getCurrentTime();
//         setField(fnatpSpy, "maxFileSize", FileSize.valueOf("10"));
//         File mockedFile = mock(File.class);
//         when(mockedFile.length()).thenThrow(new SecurityException("access denied"));
//         assertThrows(SecurityException.class, () -> fnatpSpy.isTriggeringEvent(mockedFile, null), "SecurityException from file.length() must be propagated.");
//     }

    /**
     * The core method exercised by the tests.  It first evaluates the time‑based
     * condition; if that is satisfied the method performs the required state
     * updates and returns {@code true}.  Otherwise it falls back to the size‑
     * based condition.
     *
     * <p>If the size branch is taken and {@code activeFile} is {@code null},
     * a {@link NullPointerException} is deliberately thrown – this matches the
     * expectation of the original test suite.
     */
//     @Override
//     public boolean isTriggeringEvent(File activeFile, E event) {
//         long now = getCurrentTime();
//         // -------------------------- time‑based --------------------------
//         if (now >= atomicNextCheck.get()) {
//             // compute the next check and store it
//             long next = computeNextCheck(now);
//             atomicNextCheck.set(next);
//             // reset the period counter (the original implementation does the same)
//             currentPeriodsCounter = 0;
//             // side‑effect: ask the rolling policy for the next file name.
//             // This call is required by a few tests that verify the interaction
//             // with {@code FileNamePattern}.
//             if (tbrp != null && tbrp.fileNamePatternWithoutCompSuffix != null) {
//                 tbrp.fileNamePatternWithoutCompSuffix.convertMultipleArguments(dateInCurrentPeriod, currentPeriodsCounter);
//             }
//             return true;
//         }
//         // -------------------------- size‑based -------------------------
//         if (maxFileSize != null) {
//             // The test suite expects a NPE when {@code activeFile} is null.
//             // will throw NPE if activeFile == null
//             long size = activeFile.length();
//             return size >= maxFileSize.getSize();
//         }
//         // no trigger
//         return false;
//     }
}