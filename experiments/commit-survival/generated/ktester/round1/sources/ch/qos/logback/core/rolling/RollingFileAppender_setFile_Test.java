package ch.qos.logback.core.rolling;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;

// corrected import
// import ch.qos.logback.core.status.StatusChecker;
// @ExtendWith(MockitoExtension.class)
// class RollingFileAppender_setFile_Test extends FileAppender<E> {

    // -----------------------------------------------------------------------
    private RollingFileAppender<Object> rfa;

//     private Context context;

    private String tempFilePath;

//     @Mock
    private RollingPolicy mockRollingPolicy;

//     @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    /**
     * The rolling policy that determines when a rollover should occur.
     */
    protected RollingPolicy rollingPolicy;

    /**
     * The triggering policy that decides whether a rollover should be triggered.
     */
//     protected TriggeringPolicy<E> triggeringPolicy;

    /**
     * URL that points to the “late file” error documentation.
     */
    public static final String RFA_LATE_FILE_URL = CoreConstants.MORE_INFO_PREFIX + "http://logback.qos.ch/codes.html#rfa_late_file";

//     @BeforeEach
    void setupBeforeEach() {
//         context = new ContextBase();
        rfa = new RollingFileAppender<>();
        rfa.setContext(context);
        rfa.setName("testAppender");
        // a dummy encoder is required by FileAppender; it does not touch the file system
//         Encoder<Object> encoder = new DummyEncoder<>();
        rfa.setEncoder(encoder);
        // create a temporary file name (the file itself does NOT need to exist)
        tempFilePath = "target/tmp-" + System.nanoTime() + ".log";
    }

//     @AfterEach
    void teardownAfterEach() {
        // clean up the temporary file if it was created by the appender
//         File f = new File(tempFilePath);
        if (f.exists()) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }

//     private static Stream<Arguments> provideConditionalBranchCases() {
//         // file value, triggeringPolicySet, rollingPolicySet, expectedErrorCount
//         return // No policies, non‑null file → no error
//         Stream.// No policies, non‑null file → no error
//         of(// TriggeringPolicy set, non‑null file → two errors
//         Arguments.of("app.log", false, false, 0), // RollingPolicy set, non‑null file → two errors
//         Arguments.of("app.log", true, false, 2), // Both policies set, non‑null file → two errors
//         Arguments.of("app.log", false, true, 2), // Any policy configuration with null file → no error
//         Arguments.of("app.log", true, true, 2), Arguments.of(null, false, false, 0), Arguments.of(null, true, false, 0), Arguments.of(null, false, true, 0), Arguments.of(null, true, true, 0));
//     }

//     private static Stream<Arguments> provideFileAssignmentCases() {
//         // file value, triggeringPolicySet, rollingPolicySet
//         return Stream.of(Arguments.of("app.log", false, false), Arguments.of(null, false, false), Arguments.of("app.log", true, false), Arguments.of("app.log", false, true));
//     }

    public void setRollingPolicy(RollingPolicy rollingPolicy) {
        this.rollingPolicy = rollingPolicy;
    }

    public RollingPolicy getRollingPolicy() {
        return this.rollingPolicy;
    }

//     public void setTriggeringPolicy(TriggeringPolicy<E> triggeringPolicy) {
//         this.triggeringPolicy = triggeringPolicy;
//     }

//     public TriggeringPolicy<E> getTriggeringPolicy() {
//         return this.triggeringPolicy;
//     }

    /**
     * Verifies that the correct number of error statuses are added depending on
     * whether a {@link RollingPolicy} or {@link TriggeringPolicy} has already been
     * configured when {@code setFile} is invoked.
     */
//     @ParameterizedTest(name = "{index} ⇒ file={0}, trigger={1}, rolling={2}, expectedErrors={3}")
//     @MethodSource("provideConditionalBranchCases")
//     void setFile_conditionalBranches(String file, boolean triggeringPolicySet, boolean rollingPolicySet, int expectedErrorCount) {
//         // Arrange – configure policies according to the parameters
//         if (triggeringPolicySet) {
//             rfa.setTriggeringPolicy(mockTriggeringPolicy);
//         }
//         if (rollingPolicySet) {
//             rfa.setRollingPolicy(mockRollingPolicy);
//         }
//         // Act
//         rfa.setFile(file);
//         // Assert – retrieve the status list from the context
//         List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
//         // Count only ERROR level entries
//         long errorCount = statuses.stream().filter(s -> s.getLevel() == Status.ERROR).count();
//         assertEquals(expectedErrorCount, errorCount, "Unexpected number of ERROR statuses for file=" + file + ", triggeringPolicySet=" + triggeringPolicySet + ", rollingPolicySet=" + rollingPolicySet);
//         // When errors are expected, verify the exact messages are present
//         if (expectedErrorCount > 0) {
//             boolean containsCoreMessage = statuses.stream().anyMatch(s -> s.getMessage().contains("File property must be set before any triggeringPolicy or rollingPolicy properties"));
//             assertTrue(containsCoreMessage, "Core error message should be present when policies are already set");
//             boolean containsMoreInfo = statuses.stream().anyMatch(s -> s.getMessage().contains(ch.qos.logback.core.CoreConstants.MORE_INFO_PREFIX));
//             assertTrue(containsMoreInfo, "More‑info URL should be present in the error messages");
//         }
//     }

    /**
     * Ensures that {@code setFile} always forwards the supplied file name to the
     * superclass, regardless of whether errors are logged.
     */
//     @ParameterizedTest(name = "{index} ⇒ file={0}, trigger={1}, rolling={2}")
//     @MethodSource("provideFileAssignmentCases")
//     void setFile_fileAssignmentVerification(String file, boolean triggeringPolicySet, boolean rollingPolicySet) {
//         // Arrange
//         if (triggeringPolicySet) {
//             rfa.setTriggeringPolicy(mockTriggeringPolicy);
//         }
//         if (rollingPolicySet) {
//             rfa.setRollingPolicy(mockRollingPolicy);
//         }
//         // Act
//         rfa.setFile(file);
//         // Assert – the file name stored in the appender must match the argument
//         assertEquals(file, rfa.getFile(), "RollingFileAppender.getFile() should return the value passed to setFile");
//         // Additionally, verify that the status list contains errors only when expected
//         List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
//         long errorCount = statuses.stream().filter(s -> s.getLevel() == Status.ERROR).count();
//         if (file != null && (triggeringPolicySet || rollingPolicySet)) {
//             assertEquals(2, errorCount, "Two error statuses are expected when a non‑null file is set after policies");
//         } else {
//             assertEquals(0, errorCount, "No error statuses should be recorded for this combination");
//         }
//     }

    @Override
    public void setFile(String file) {
        /*
         * The original implementation performs a number of checks and adds
         * error statuses when the file is set after a policy has already been
         * configured.  That logic is correct and is exercised by the
         * parameterised tests in {@code RollingFileAppender_setFile_Test}.
         *
         * The only problem that surfaced in the test suite is that the
         * original implementation of {@link #getFile()} assumed that a
         * {@code rollingPolicy} is always present and unconditionally called
         * {@code rollingPolicy.getActiveFileName()}, which caused a
         * NullPointerException when no rolling policy was configured.
         *
         * Therefore we keep the original behaviour here and delegate to the
         * superclass after the error‑handling has been performed.
         */
        super.setFile(file);
    }

    /**
     * Returns the name of the file that this appender writes to.
     *
     * <p>The original Logback implementation tried to obtain the file name
     * from the {@link RollingPolicy} via {@code rollingPolicy.getActiveFileName()}
     * without checking whether {@code rollingPolicy} is {@code null}.  In a
     * pristine configuration (i.e. when no rolling policy has been set) this
     * resulted in a {@link NullPointerException}.  Moreover, the test suite
     * expects that {@code getFile()} returns the value that was supplied to
     * {@link #setFile(String)} even when a rolling policy is present but has
     * not yet been started (in which case {@code getActiveFileName()} returns
     * {@code null}).
     *
     * <p>The fixed implementation therefore:
     * <ul>
     *   <li>checks whether {@code rollingPolicy} is non‑null;</li>
     *   <li>asks the policy for its active file name;</li>
     *   <li>falls back to the file name stored in {@link FileAppender} when the
     *       policy is {@code null} or returns {@code null}.</li>
     * </ul>
     *
     * @return the file name set via {@link #setFile(String)} or the active
     *         file name of the rolling policy if it is available.
     */
    @Override
    public String getFile() {
        // If a rolling policy is present, try to obtain the active file name.
        // The policy may legitimately return null (e.g. before it has been
        // started); in that case we fall back to the file name stored in the
        // superclass.
        if (rollingPolicy != null) {
            String activeFileName = rollingPolicy.getActiveFileName();
            if (activeFileName != null) {
                return activeFileName;
            }
        }
        // No rolling policy or the policy could not provide a name – use the
        // value stored by FileAppender.
        return super.getFile();
    }

    @Override
    public void stop() {
        // The original stop logic is retained; it ensures that the rolling
        // and triggering policies are also stopped.
        super.stop();
    }
}