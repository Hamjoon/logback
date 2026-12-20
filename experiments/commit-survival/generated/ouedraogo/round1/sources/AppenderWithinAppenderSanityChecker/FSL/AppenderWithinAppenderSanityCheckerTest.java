package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderWithinAppenderSanityCheckerTest {

    /**
     * A concrete subclass of {@link AppenderWithinAppenderSanityChecker}
     * that records every call to {@code addWarn}.  This allows the test
     * to verify which warning messages have been emitted without needing
     * a real {@code Context} or {@code StatusManager}.
     */
    private static class RecordingChecker extends AppenderWithinAppenderSanityChecker {
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * Helper that creates an {@link AppenderModel}, sets its line number
     * and, if possible, its class name (used by {@code isSiftingAppender}).
     */
    private static AppenderModel createAppender(int lineNumber, String className) {
        AppenderModel appender = new AppenderModel();
        appender.setLineNumber(lineNumber);

        if (className != null) {
            // The concrete Logback API provides a setter named setClassName.
            // It is not part of the public signatures listed in the kata,
            // therefore we use reflection to invoke it if it exists.
            try {
                Method setClassName = AppenderModel.class.getMethod("setClassName", String.class);
                setClassName.invoke(appender, className);
            } catch (Exception e) {
                // If the method does not exist we fall back to doing nothing.
                // The test that depends on a specific class name will simply
                // not be exercised in that situation.
            }
        }
        return appender;
    }

    /**
     * Constructs a generic {@link Model} that can contain sub‑models.
     */
    private static Model createParentModel(int lineNumber) {
        Model parent = new Model();
        parent.setLineNumber(lineNumber);
        return parent;
    }

    @Test
    public void testNoNestedAppender_NoWarnings() {
        // root model → one appender, no children
        Model root = createParentModel(1);
        AppenderModel app = createAppender(10, "ch.qos.logback.core.ConsoleAppender");
        root.addSubModel(app);

        RecordingChecker checker = new RecordingChecker();
        checker.check(root);

        assertTrue("No warnings should be emitted when there is no nesting", checker.getWarnings().isEmpty());
    }

    @Test
    public void testNestedAppender_WarnsCorrectly() {
        // root → appender A (line 10) → nested appender B (line 20)
        Model root = createParentModel(1);
        AppenderModel parent = createAppender(10, "ch.qos.logback.core.ConsoleAppender");
        AppenderModel child = createAppender(20, "ch.qos.logback.core.FileAppender");

        parent.addSubModel(child);
        root.addSubModel(parent);

        RecordingChecker checker = new RecordingChecker();
        checker.check(root);

        List<String> warnings = checker.getWarnings();
        assertEquals("Two warning messages are expected (generic + specific)", 2, warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));
        assertEquals("Appender at line 10 contains a nested appender at line 20", warnings.get(1));
    }

    @Test
    public void testNestedAppender_InsideSiftingAppender_IsFilteredOut() {
        // root → sifting appender (line 5) → nested child (line 6)
        Model root = createParentModel(1);
        AppenderModel siftingParent = createAppender(5, "ch.qos.logback.core.sift.SiftingAppender");
        AppenderModel child = createAppender(6, "ch.qos.logback.core.ConsoleAppender");

        siftingParent.addSubModel(child);
        root.addSubModel(siftingParent);

        RecordingChecker checker = new RecordingChecker();
        checker.check(root);

        assertTrue("Warnings must be suppressed for nested appenders inside a SiftingAppender", checker.getWarnings().isEmpty());
    }

    @Test
    public void testMultipleNestedAppenders_MixedFiltering() {
        // root contains two top‑level appenders:
        // 1️⃣ non‑sifting parent (line 10) with nested child (line 11)
        // 2️⃣ sifting parent (line 20) with nested child (line 21)
        Model root = createParentModel(1);

        AppenderModel nonSiftingParent = createAppender(10, "ch.qos.logback.core.ConsoleAppender");
        AppenderModel nestedInNonSifting = createAppender(11, "ch.qos.logback.core.FileAppender");
        nonSiftingParent.addSubModel(nestedInNonSifting);
        root.addSubModel(nonSiftingParent);

        AppenderModel siftingParent = createAppender(20, "ch.qos.logback.core.sift.SiftingAppender");
        AppenderModel nestedInSifting = createAppender(21, "ch.qos.logback.core.ConsoleAppender");
        siftingParent.addSubModel(nestedInSifting);
        root.addSubModel(siftingParent);

        RecordingChecker checker = new RecordingChecker();
        checker.check(root);

        List<String> warnings = checker.getWarnings();
        // Only the non‑sifting nesting should generate warnings.
        assertEquals("Exactly two warnings expected for the non‑sifting nesting", 2, warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));
        assertEquals("Appender at line 10 contains a nested appender at line 11", warnings.get(1));
    }

    @Test
    public void testNullModel_NoExceptionAndNoWarnings() {
        RecordingChecker checker = new RecordingChecker();
        // Passing null must be a no‑op.
        checker.check(null);
        assertTrue("No warnings should be emitted when the model is null", checker.getWarnings().isEmpty());
    }

    @Test
    public void testDeepNestedStructure_WarnsAllNonSiftingPairs() {
        // root → A (line 10) → B (line 11) → C (line 12)
        // All three are non‑sifting, therefore we expect two nested pairs:
        // (A,B) and (B,C)
        Model root = createParentModel(1);
        AppenderModel a = createAppender(10, "ch.qos.logback.core.ConsoleAppender");
        AppenderModel b = createAppender(11, "ch.qos.logback.core.FileAppender");
        AppenderModel c = createAppender(12, "ch.qos.logback.core.RollingFileAppender");

        b.addSubModel(c);
        a.addSubModel(b);
        root.addSubModel(a);

        RecordingChecker checker = new RecordingChecker();
        checker.check(root);

        List<String> warnings = checker.getWarnings();
        // Generic warning + two specific messages
        assertEquals(3, warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));
        assertEquals("Appender at line 10 contains a nested appender at line 11", warnings.get(1));
        assertEquals("Appender at line 11 contains a nested appender at line 12", warnings.get(2));
    }
}
