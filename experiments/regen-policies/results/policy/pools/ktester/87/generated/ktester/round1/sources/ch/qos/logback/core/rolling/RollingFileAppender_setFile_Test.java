package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.File;
import java.util.stream.Stream;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
// import ch.qos.logback.core.status.StatusChecker;
import ch.qos.logback.core.rolling.helper.CompressionMode;

// corrected import
@ExtendWith(MockitoExtension.class)
// allow non‑static @MethodSource
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RollingFileAppender_setFile_Test {

    /**
     * Shared context for all tests
     */
    private static Context context;

    /**
     * Appender under test
     */
    private RollingFileAppender<Object> appender;

    /**
     * A mock triggering policy – its behaviour is irrelevant for the setFile logic
     */
//     @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    /**
     * Mocked rolling policy – minimal implementation sufficient for the tests
     */
//     private static RollingPolicy mockRollingPolicy = new RollingPolicy() {

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

//         @Override
//         public File getActiveFile() {
//             return null;
//         }

        @Override
        public void rollover() {
        }
    };

    /**
     * Parameter holder for the matrix driven tests.
     */
    private static class SetFileParams {

        final String file;

        final TriggeringPolicy<Object> tp;

        final RollingPolicy rp;

        final boolean expectError;

        final String description;

        SetFileParams(String file, TriggeringPolicy<Object> tp, RollingPolicy rp, boolean expectError, String description) {
            this.file = file;
            this.tp = tp;
            this.rp = rp;
            this.expectError = expectError;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Minimal implementation of {@link RollingPolicy} that satisfies the
     * compilation requirements for the tests. All methods are essentially
     * no‑ops.
     */
    private static class MinimalRollingPolicy implements RollingPolicy {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

//         @Override
//         public File getActiveFile() {
//             return null;
//         }

        @Override
        public void rollover() {
            // no‑op
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // no‑op
        }

        @Override
        public CompressionMode getCompressionMode() {
            return CompressionMode.NONE;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a single Context instance is enough for the whole suite
        context = new ContextBase();
        // create a simple mock for TriggeringPolicy (no behaviour needed)
//         mockTriggeringPolicy = org.mockito.Mockito.mock(TriggeringPolicy.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new RollingFileAppender<>();
        appender.setContext(context);
        // a dummy encoder is required for the appender to be in a usable state
        appender.setEncoder(new DummyEncoder<>());
        // give the appender a name – some internal code uses it for status messages
        appender.setName("RFA-UT");
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure a clean state for the next test
        if (appender.isStarted()) {
            appender.stop();
        }
        // clear statuses so that each test starts with a clean slate
        context.getStatusManager().clear();
    }

    /**
     * Returns a {@link StatusChecker} bound to the shared {@link Context}.
     */
//     private StatusChecker statusChecker() {
//         return new StatusChecker(context);
//     }

    /**
     * Convenience method to assert that exactly one error with the expected
     *  message prefix has been recorded.
     */
//     private void assertSingleErrorWithMessage(String expectedFragment) {
//         StatusChecker checker = statusChecker();
//         Assertions.assertEquals(Status.ERROR, checker.getHighestLevel(0), "An error status must be present");
//         checker.assertContainsMatch(Status.ERROR, expectedFragment);
//     }

    /**
     * Supplies test data for the main behaviour matrix.
     */
//     private static Stream<SetFileParams> provideSetFileScenarios() {
//         return Stream.of(// non‑null file, no policies → no error
//         new SetFileParams("app.log", null, null, false, "non‑null file, no policies"), // non‑null file, only triggering policy → error
//         new SetFileParams("app.log", mockTriggeringPolicy, null, true, "non‑null file, triggering policy only"), // non‑null file, only rolling policy → error
//         new SetFileParams("app.log", null, mockRollingPolicy, true, "non‑null file, rolling policy only"), // non‑null file, both policies → error
//         new SetFileParams("app.log", mockTriggeringPolicy, mockRollingPolicy, true, "non‑null file, both policies"), // null file, both policies → no error (short‑circuit)
//         new SetFileParams(null, mockTriggeringPolicy, mockRollingPolicy, false, "null file, both policies"));
//     }

    /**
     * When no triggering/rolling policy is configured, a non‑null file name
     * must be accepted without generating an error.
     */
//     @Test
//     void setFile_withoutPolicies_acceptsFile() {
//         // Act
//         appender.setFile("target/test.log");
//         // Assert – the file name is stored (delegated to FileAppender)
//         Assertions.assertEquals("target/test.log", appender.getFile(), "The file name should be stored when no policies are present");
//         // No error status must have been added
//         StatusChecker checker = new StatusChecker(context);
//         Assertions.assertEquals(Status.INFO, checker.getHighestLevel(0), "No error status should be recorded");
//     }

    /**
     * When a triggering policy is already set, calling setFile with a non‑null
     * value must log an error (two messages: the description and the “more info”
     * URL). The file name is still delegated to the superclass.
     */
//     @Test
//     void setFile_withTriggeringPolicy_andNonNullFile_logsError() {
//         // Arrange – attach a triggering policy before calling setFile
//         appender.setTriggeringPolicy(mockTriggeringPolicy);
//         // Act
//         appender.setFile("target/illegal.log");
//         // Assert – the file name is still stored
//         Assertions.assertEquals("target/illegal.log", appender.getFile(), "Even after the error, the file name should be passed to the superclass");
//         // Verify that an error status has been recorded
//         StatusChecker checker = new StatusChecker(context);
//         Assertions.assertEquals(Status.ERROR, checker.getHighestLevel(0), "An error status must be present when file is set after a policy");
//         // The error message must contain the expected text
//         checker.assertContainsMatch(Status.ERROR, "File property must be set before any triggeringPolicy or rollingPolicy");
//     }

    /**
     * When a rolling policy is already set, calling setFile with a non‑null
     * value must also log an error.
     */
//     @Test
//     void setFile_withRollingPolicy_andNonNullFile_logsError() {
//         // Arrange – attach a dummy rolling policy
//         appender.setRollingPolicy(new MinimalRollingPolicy());
//         // Act
//         appender.setFile("target/illegal2.log");
//         // Assert – error status is recorded
//         StatusChecker checker = new StatusChecker(context);
//         Assertions.assertEquals(Status.ERROR, checker.getHighestLevel(0), "Error status must be present when file is set after a rolling policy");
//         checker.assertContainsMatch(Status.ERROR, "File property must be set before any triggeringPolicy or rollingPolicy");
//     }

    /**
     * Setting a {@code null} file name must never produce an error, even if
     * policies have already been configured.
     */
//     @Test
//     void setFile_withPolicies_andNullFile_isSilent() {
//         // Arrange – both policies are present
//         appender.setTriggeringPolicy(mockTriggeringPolicy);
//         appender.setRollingPolicy(new MinimalRollingPolicy());
//         // Act – null file name
//         appender.setFile(null);
//         // Assert – no error status should have been added
//         StatusChecker checker = new StatusChecker(context);
//         Assertions.assertEquals(Status.INFO, checker.getHighestLevel(0), "No error should be logged when file is set to null, even with policies");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideSetFileScenarios")
//     void setFile_behaviourMatrix(SetFileParams p) {
//         // arrange: attach policies as requested
//         if (p.tp != null) {
//             appender.setTriggeringPolicy(p.tp);
//         }
//         if (p.rp != null) {
//             appender.setRollingPolicy(p.rp);
//         }
//         // act
//         appender.setFile(p.file);
//         // assert: file name must be stored irrespective of error condition
//         Assertions.assertEquals(p.file, appender.getFile(), "The file name should be stored even when an error is logged");
//         // assert: error status presence
//         StatusChecker checker = statusChecker();
//         if (p.expectError) {
//             Assertions.assertEquals(Status.ERROR, checker.getHighestLevel(0), "An error status must be recorded");
//             checker.assertContainsMatch(Status.ERROR, "File property must be set before any triggeringPolicy or rollingPolicy");
//             // also verify that the MORE_INFO_PREFIX message is present
//             String expectedUrl = CoreConstants.MORE_INFO_PREFIX + "http://logback.qos.ch/codes.html#rfa_late_file";
//             checker.assertContainsMatch(Status.ERROR, expectedUrl);
//         } else {
//             Assertions.assertEquals(Status.INFO, checker.getHighestLevel(0), "No error status should be recorded");
//         }
//     }

    @Test
    void setFile_assignsFileWhenNoPolicies() {
        // act
        appender.setFile("/tmp/rolling.log");
        // assert
        Assertions.assertEquals("/tmp/rolling.log", appender.getFile(), "Getter must reflect the file name set via setFile");
        Assertions.assertEquals(Status.INFO, statusChecker().getHighestLevel(0), "No error should be logged when policies are absent");
    }

    @Test
    void setFile_assignsNullWhenNoPolicies() {
        // act
        appender.setFile(null);
        // assert
        Assertions.assertNull(appender.getFile(), "Getter must return null after setFile(null)");
        Assertions.assertEquals(Status.INFO, statusChecker().getHighestLevel(0), "No error should be logged for a null file");
    }

    /**
     * The following tests describe the expected behaviour when the
     * {@code super.setFile(..)} implementation throws an exception.
     *
     * <p>Mocking the superclass method requires a byte‑code manipulation
     * framework (e.g. PowerMock) which is not part of the standard Mockito
     * toolbox. Therefore these tests are marked {@code @Disabled} to keep the
     * suite compile‑time safe while still documenting the intended contract.
     */
    @Disabled("Requires PowerMock or similar to mock super.setFile")
    @Test
    void setFile_propagatesExceptionFromSuper_whenNoPolicies() {
        // This test would:
        // 1. Spy on RollingFileAppender.
        // 2. Stub the call to FileAppender.setFile to throw RuntimeException.
        // 3. Verify that the exception propagates and no error status is added.
    }

    @Disabled("Requires PowerMock or similar to mock super.setFile")
    @Test
    void setFile_propagatesExceptionFromSuper_whenNullFileAndPolicyPresent() {
        // This test would verify that when file == null (guard short‑circuits)
        // the exception from super.setFile is still propagated without the
        // two error messages being logged.
    }

    @Disabled("Requires PowerMock or similar to mock super.setFile")
    @Test
    void setFile_logsErrorThenPropagatesExceptionFromSuper() {
        // This test would:
        // 1. Configure a triggering policy.
        // 2. Stub super.setFile to throw IOException.
        // 3. Call setFile("app.log").
        // 4. Assert that two error messages are present *and* the IOException
        //    is re‑thrown to the caller.
    }
}