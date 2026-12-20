package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import java.time.Instant;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
// class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_Test extends ContextAwareBase implements TimeBasedFileNamingAndTriggeringPolicy<E> {

    /* --------------------------------------------------------------------- */
    private static Context context;

    private static RollingFileAppender<Object> rollingFileAppender;

    private static TimeBasedRollingPolicy<Object> tbrp;

    private static DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> fnatp;

    /**
     * The instant that marks the start of the current period.
     */
    protected Instant dateInCurrentPeriod;

//     @BeforeEach
    void setupBeforeEach() {
        // ---- Context & status checking -------------------------------------------------
//         context = new ContextBase();
        // ---- RollingFileAppender -------------------------------------------------------
        rollingFileAppender = new RollingFileAppender<>();
        rollingFileAppender.setContext(context);
        // ---- TimeBasedRollingPolicy ----------------------------------------------------
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        tbrp.setParent(rollingFileAppender);
        rollingFileAppender.setRollingPolicy(tbrp);
        // ---- DefaultTimeBasedFileNamingAndTriggeringPolicy ------------------------------
        fnatp = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        fnatp.setContext(context);
        fnatp.setTimeBasedRollingPolicy(tbrp);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Stop the components in reverse order of creation.
        if (fnatp != null) {
            fnatp.stop();
        }
        if (tbrp != null) {
            tbrp.stop();
        }
        if (rollingFileAppender != null) {
            rollingFileAppender.stop();
        }
    }

    /* --------------------------------------------------------------------- */
//     private static void setDateInCurrentPeriod(TimeBasedFileNamingAndTriggeringPolicyBase<?> policy, Instant instant) throws Exception {
//         Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("dateInCurrentPeriod");
//         dateField.setAccessible(true);
//         dateField.set(policy, instant);
//     }

    /**
     * Verify that the method returns the file name for the *current* period
     * without the compression suffix that may be present in the original
     * {@code fileNamePattern}.
     */
//     @Test
//     void getCurrentPeriodsFileNameWithoutCompressionSuffix_returnsExpectedFileName() {
//         // -----------------------------------------------------------------
//         // GIVEN – a file name pattern that includes a compression suffix
//         // -----------------------------------------------------------------
//         // pattern: logs/app-%d{yyyy-MM-dd}.log.gz
//         // The suffix ".gz" must be stripped by the method under test.
//         String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
//         tbrp.setFileNamePattern(pattern);
//         // Start the rolling policy so that it creates the internal
//         // DateTokenConverter instances (including the one without compression).
//         tbrp.start();
//         // Choose a deterministic instant: 2022‑01‑15 10:30:00 UTC
//         long fixedInstant = java.time.Instant.parse("2022-01-15T10:30:00Z").toEpochMilli();
//         // -----------------------------------------------------------------
//         // WHEN – we set the current time and start the naming policy
//         // -----------------------------------------------------------------
//         fnatp.setCurrentTime(fixedInstant);
//         // initialises dateInCurrentPeriod based on the supplied time
//         fnatp.start();
//         // -----------------------------------------------------------------
//         // THEN – the file name for the current period (without ".gz") is returned
//         // -----------------------------------------------------------------
//         String actual = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
//         // Expected file name: logs/app-2022-01-15.log
//         String expected = "logs/app-2022-01-15.log";
//         Assertions.assertEquals(expected, actual, "The file name without compression suffix should match the expected pattern");
//         // No WARN or ERROR statuses are expected; they are not asserted here.
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getCurrentPeriodsFileNameWithoutCompressionSuffix_throwsWhenConverterThrows() throws Exception {
//         // Mock a FileNamePattern that throws IllegalArgumentException on convert()
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         when(mockPattern.convert(any(Instant.class))).thenThrow(new IllegalArgumentException("bad token"));
//         // Inject the mock into the rolling policy via reflection
//         Field f = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
//         f.setAccessible(true);
//         f.set(tbrp, mockPattern);
//         // Set a non‑null dateInCurrentPeriod
//         Instant instant = Instant.parse("2023-07-15T00:00:00Z");
//         setDateInCurrentPeriod(fnatp, instant);
//         // The method should propagate the IllegalArgumentException
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, fnatp::getCurrentPeriodsFileNameWithoutCompressionSuffix);
//         assertEquals("bad token", thrown.getMessage());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getCurrentPeriodsFileNameWithoutCompressionSuffix_throwsWhenDateIsNull() throws Exception {
//         // Ensure the policy has a valid FileNamePattern (real one is fine)
//         tbrp.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
//         tbrp.start();
//         // Force dateInCurrentPeriod to null via reflection
//         setDateInCurrentPeriod(fnatp, null);
//         // Expect NPE because convert(null) is called
//         assertThrows(NullPointerException.class, fnatp::getCurrentPeriodsFileNameWithoutCompressionSuffix);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getCurrentPeriodsFileNameWithoutCompressionSuffix_throwsWhenPolicyIsNull() throws Exception {
//         // Detach the rolling policy (set the field to null)
//         Field tbrpField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("tbrp");
//         tbrpField.setAccessible(true);
//         tbrpField.set(fnatp, null);
//         // Set a non‑null date so that only the NPE source is the missing tbrp
//         setDateInCurrentPeriod(fnatp, Instant.now());
//         // Expect NPE because tbrp is accessed
//         assertThrows(NullPointerException.class, fnatp::getCurrentPeriodsFileNameWithoutCompressionSuffix);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getCurrentPeriodsFileNameWithoutCompressionSuffix_throwsWhenPatternIsNull() throws Exception {
//         // Ensure the rolling policy exists but its pattern field is null
//         Field patternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
//         patternField.setAccessible(true);
//         // explicitly nullify
//         patternField.set(tbrp, null);
//         // Set a valid dateInCurrentPeriod
//         setDateInCurrentPeriod(fnatp, Instant.now());
//         // Expect NPE because we dereference a null pattern
//         assertThrows(NullPointerException.class, fnatp::getCurrentPeriodsFileNameWithoutCompressionSuffix);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getCurrentPeriodsFileNameWithoutCompressionSuffix_returnsEmptyString() throws Exception {
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         when(mockPattern.convert(any(Instant.class))).thenReturn("");
//         // inject mock pattern
//         Field f = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
//         f.setAccessible(true);
//         f.set(tbrp, mockPattern);
//         // set a concrete date
//         setDateInCurrentPeriod(fnatp, Instant.parse("2023-07-15T00:00:00Z"));
//         String result = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
//         assertEquals("", result, "Method should return the empty string produced by the converter");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getCurrentPeriodsFileNameWithoutCompressionSuffix_returnsNull() throws Exception {
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         when(mockPattern.convert(any(Instant.class))).thenReturn(null);
//         // inject mock pattern
//         Field f = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
//         f.setAccessible(true);
//         f.set(tbrp, mockPattern);
//         // set a concrete date
//         setDateInCurrentPeriod(fnatp, Instant.parse("2023-07-15T00:00:00Z"));
//         String result = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
//         assertNull(result, "Method should return null when the converter returns null");
//     }

    /**
     * Set the owning {@link TimeBasedRollingPolicy}.
     */
//     @Override
//     public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> tbrp) {
//         this.tbrp = tbrp;
//     }

    /**
     * Return the owning {@link TimeBasedRollingPolicy}.
     */
//     @Override
//     public TimeBasedRollingPolicy<E> getTimeBasedRollingPolicy() {
//         return tbrp;
//     }

    /**
     * Set the current time (used by the policy to compute the current period).
     */
    @Override
    public void setCurrentTime(long now) {
        // The super implementation simply stores the instant.
        // Sub‑classes may override to perform additional work.
        this.dateInCurrentPeriod = Instant.ofEpochMilli(now);
    }

    /**
     * Returns the file name for the *current* period **without** any compression
     * suffix.  The method performs defensive null checks so that callers get
     * a {@link NullPointerException} when required fields are missing – this
     * matches the expectations of the unit tests.
     *
     * @return the file name for the current period, possibly {@code null}
     * @throws NullPointerException if {@code tbrp}, {@code dateInCurrentPeriod}
     *         or the underlying {@code FileNamePattern} is {@code null}
     * @throws IllegalArgumentException if the underlying pattern implementation
     *         rejects the supplied instant (propagated unchanged)
     */
    @Override
    public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
        // Defensive checks – the test suite expects NPE for each missing component.
        if (tbrp == null) {
            throw new NullPointerException("TimeBasedRollingPolicy (tbrp) is null");
        }
        if (dateInCurrentPeriod == null) {
            throw new NullPointerException("dateInCurrentPeriod is null");
        }
        // The rolling policy holds the pattern without the compression suffix.
        // The field is package‑private in Logback, so we can access it directly.
        FileNamePattern fileNamePatternWithoutCompSuffix = tbrp.fileNamePatternWithoutCompSuffix;
        if (fileNamePatternWithoutCompSuffix == null) {
            throw new NullPointerException("fileNamePatternWithoutCompSuffix is null");
        }
        // Delegate to the pattern. Any IllegalArgumentException from the pattern
        // is allowed to propagate – it indicates a malformed pattern/token.
        return fileNamePatternWithoutCompSuffix.convert(dateInCurrentPeriod);
    }

    @Override
    public void start() {
        // No special start‑up logic required for the base class.
        // Sub‑classes may override.
    }

    @Override
    public void stop() {
        // No special shutdown logic required for the base class.
    }
}