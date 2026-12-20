package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_setFile_Test {

    private RollingFileAppender<Object> rfa;
    private ContextBase context;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    @Mock
    private RollingPolicy mockRollingPolicy;

    /**
     * URL used in the “more‑info” error message.
     */
    static final String RFA_LATE_FILE_URL = "http://logback.qos.ch/manual/appenders.html#RollingFileAppender";

    /**
     * Simple holder for the two boolean flags used in the parameterized test.
     */
    private static class PolicyCombination {

        private final boolean triggeringPolicySet;
        private final boolean rollingPolicySet;

        PolicyCombination(boolean triggeringPolicySet, boolean rollingPolicySet) {
            this.triggeringPolicySet = triggeringPolicySet;
            this.rollingPolicySet = rollingPolicySet;
        }

        boolean triggeringPolicySet() {
            return triggeringPolicySet;
        }

        boolean rollingPolicySet() {
            return rollingPolicySet;
        }

        @Override
        public String toString() {
            return "triggeringPolicy=" + triggeringPolicySet + ", rollingPolicy=" + rollingPolicySet;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        rfa = new RollingFileAppender<>();
        context = new ContextBase();
        rfa.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        rfa.stop();
    }

    /**
     * Helper that returns the error messages currently stored in the
     * {@link StatusManager} of the test {@link ContextBase}.
     */
    private List<String> getErrorMessages() {
        StatusManager sm = context.getStatusManager();
        return sm.getCopyOfStatusList()
                .stream()
                .filter(s -> s.getLevel() == Status.ERROR)
                .map(Status::getMessage)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves the private static {@code RFA_LATE_FILE_URL} constant via reflection.
     */
    private static String getLateFileUrl() {
        try {
            Field f = RollingFileAppender.class.getDeclaredField("RFA_LATE_FILE_URL");
            f.setAccessible(true);
            return (String) f.get(null);
        } catch (Exception e) {
            throw new AssertionError("Unable to access RFA_LATE_FILE_URL via reflection", e);
        }
    }

    /**
     * Provides combinations of policies that are already set before calling {@code setFile}.
     * The boolean pair represents (triggeringPolicySet, rollingPolicySet).
     */
    private static Stream<PolicyCombination> policyCombinations() {
        return Stream.of(
                new PolicyCombination(true, false),
                new PolicyCombination(false, true),
                new PolicyCombination(true, true)
        );
    }

    @Test
    @DisplayName("setFile with non‑null value and a TriggeringPolicy already set should log an error")
    void setFileFailsWhenTriggeringPolicyPresent() {
        // GIVEN
        rfa.setTriggeringPolicy(mockTriggeringPolicy);
        // WHEN
        rfa.setFile("someFile.log");
        // THEN
        List<String> errors = getErrorMessages();
        assertFalse(errors.isEmpty(), "Expected at least one error status");
        assertTrue(errors.stream()
                .anyMatch(m -> m.contains("File property must be set before any triggeringPolicy or rollingPolicy properties")),
                "Error message should mention the illegal late file setting");
    }

    @Test
    @DisplayName("setFile with non‑null value and a RollingPolicy already set should log an error")
    void setFileFailsWhenRollingPolicyPresent() {
        // GIVEN
        rfa.setRollingPolicy(mockRollingPolicy);
        // WHEN
        rfa.setFile("anotherFile.log");
        // THEN
        List<String> errors = getErrorMessages();
        assertFalse(errors.isEmpty(), "Expected at least one error status");
        assertTrue(errors.stream()
                .anyMatch(m -> m.contains("File property must be set before any triggeringPolicy or rollingPolicy properties")),
                "Error message should mention the illegal late file setting");
    }

    @Test
    @DisplayName("setFile with non‑null value when no policies are set should not log an error")
    void setFileSucceedsWhenNoPolicies() {
        // WHEN
        rfa.setFile("validFile.log");
        // THEN
        List<String> errors = getErrorMessages();
        assertTrue(errors.isEmpty(), "No error should be logged when policies are absent");
    }

    @Test
    @DisplayName("setFile with null value is allowed even if policies are present")
    void setFileAcceptsNullWhenPoliciesPresent() {
        // GIVEN
        rfa.setTriggeringPolicy(mockTriggeringPolicy);
        rfa.setRollingPolicy(mockRollingPolicy);
        // WHEN
        rfa.setFile(null);
        // THEN
        List<String> errors = getErrorMessages();
        assertTrue(errors.isEmpty(), "Null file should not generate an error even with policies set");
    }

    @ParameterizedTest(name = "setFile non‑null with policies {0} should log two errors")
    @MethodSource("policyCombinations")
    void setFileNonNullWithPoliciesLogsTwoErrors(PolicyCombination combo) {
        // GIVEN – attach the requested policies
        if (combo.triggeringPolicySet()) {
            rfa.setTriggeringPolicy(mockTriggeringPolicy);
        }
        if (combo.rollingPolicySet()) {
            rfa.setRollingPolicy(mockRollingPolicy);
        }
        // WHEN – call setFile with a non‑null value
        String fileName = "app.log";
        rfa.setFile(fileName);
        // THEN – two error messages must be recorded
        List<String> errors = getErrorMessages();
        assertEquals(2, errors.size(), "Exactly two error messages should be logged when policies are already set");
        // 1️⃣ main error message
        assertTrue(errors.stream()
                .anyMatch(m -> m.contains("File property must be set before any triggeringPolicy or rollingPolicy properties")),
                "Main error message is missing");
        // 2️⃣ more‑info message (starts with MORE_INFO_PREFIX and contains the URL)
        String expectedUrl = getLateFileUrl();
        assertTrue(errors.stream()
                .anyMatch(m -> m.startsWith(CoreConstants.MORE_INFO_PREFIX) && m.contains(expectedUrl)),
                "More‑info error message is missing or malformed");
        // AND – the file name must still be delegated to the super class
        assertEquals(fileName, rfa.getFile(), "File name should be stored in the underlying FileAppender even when errors are logged");
    }

    @Test
    @DisplayName("setFile with non‑null and no policies should not log errors")
    void setFileNonNullWithoutPolicies_NoErrors() {
        // WHEN
        String fileName = "validFile.log";
        rfa.setFile(fileName);
        // THEN
        List<String> errors = getErrorMessages();
        assertTrue(errors.isEmpty(), "No error should be logged when no policies are present");
        assertEquals(fileName, rfa.getFile(), "File name must be stored correctly");
    }

    @Test
    @DisplayName("setFile with null should never log errors, regardless of policies")
    void setFileNullAlways_NoErrors() {
        // GIVEN – attach both policies to maximise the guard condition
        rfa.setTriggeringPolicy(mockTriggeringPolicy);
        rfa.setRollingPolicy(mockRollingPolicy);
        // WHEN
        rfa.setFile(null);
        // THEN
        List<String> errors = getErrorMessages();
        assertTrue(errors.isEmpty(), "Null file should never generate an error");
        assertNull(rfa.getFile(), "File name should be null after calling setFile(null)");
    }

    @Test
    @DisplayName("setFile delegation – getFile reflects the value supplied")
    void setFileDelegatesToSuper_getFileReflectsValue() {
        // non‑null case
        String nonNull = "app.log";
        rfa.setFile(nonNull);
        assertEquals(nonNull, rfa.getFile(), "getFile() must return the non‑null name after setFile");
        // null case
        rfa.setFile(null);
        assertNull(rfa.getFile(), "getFile() must return null after setFile(null)");
    }

    @Test
    @DisplayName("Multiple invocations: first without policies, then after adding a policy")
    void setFileMultipleInvocationsWithPolicyChange() {
        // 1️⃣ First call – no policies attached
        String first = "first.log";
        rfa.setFile(first);
        assertTrue(getErrorMessages().isEmpty(), "First call should not produce errors");
        assertEquals(first, rfa.getFile(), "First file name should be stored");
        // 2️⃣ Attach a rolling policy
        rfa.setRollingPolicy(mockRollingPolicy);
        // 3️⃣ Second call – now a policy is present, non‑null file
        String second = "second.log";
        rfa.setFile(second);
        // Verify that exactly two new error messages appear (total = 2)
        List<String> errors = getErrorMessages();
        assertEquals(2, errors.size(), "Second call should add two error messages due to existing policy");
        // Verify file name is still updated
        assertEquals(second, rfa.getFile(), "File name must be updated even when errors are logged");
    }
}