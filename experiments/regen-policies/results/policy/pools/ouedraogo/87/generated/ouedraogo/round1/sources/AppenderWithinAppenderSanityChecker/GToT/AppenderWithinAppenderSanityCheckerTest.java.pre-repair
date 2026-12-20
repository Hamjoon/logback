package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderWithinAppenderSanityCheckerTest {

    /**
     * A small concrete subclass of {@link AppenderWithinAppenderSanityChecker}
     * that captures warning messages emitted via {@code addWarn(String)}.
     */
    private static class TestableChecker extends AppenderWithinAppenderSanityChecker {
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
            // still delegate to the original implementation so that any internal
            // bookkeeping performed by ContextAwareBase is preserved.
            super.addWarn(msg);
        }

        public List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * A concrete {@link AppenderModel} whose {@code getClassName()} returns a
     * value containing “SiftingAppender”. This allows us to test the
     * {@code isSiftingAppender} filter without using reflection or mocks.
     */
    private static class SiftingAppenderModel extends AppenderModel {
        @Override
        public String getClassName() {
            return "com.example.SiftingAppender";
        }
    }

    /** Helper to create a simple {@link Model} with a given line number. */
    private Model createModel(int lineNumber) {
        Model m = new Model();
        m.setLineNumber(lineNumber);
        return m;
    }

    /** Helper to create a simple {@link AppenderModel} with a given line number. */
    private AppenderModel createAppender(int lineNumber) {
        AppenderModel a = new AppenderModel();
        a.setLineNumber(lineNumber);
        return a;
    }

    @Test
    public void testCheck_NullModel_NoWarnings() {
        TestableChecker checker = new TestableChecker();
        checker.check(null);
        assertTrue("No warnings should be emitted for a null model", checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_ModelWithoutAppender_NoWarnings() {
        TestableChecker checker = new TestableChecker();

        Model root = createModel(0);
        // Add a generic sub‑model (not an AppenderModel)
        Model child = createModel(1);
        root.addSubModel(child);

        checker.check(root);
        assertTrue("No warnings should be emitted when there are no AppenderModel instances",
                checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_SingleAppender_NoNested_NoWarnings() {
        TestableChecker checker = new TestableChecker();

        Model root = createModel(0);
        AppenderModel appender = createAppender(10);
        root.addSubModel(appender);

        checker.check(root);
        assertTrue("A single, non‑nested appender should not trigger warnings",
                checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_NestedAppender_ProducesWarnings() {
        TestableChecker checker = new TestableChecker();

        Model root = createModel(0);
        AppenderModel outer = createAppender(5);
        AppenderModel inner = createAppender(12);

        // Build the hierarchy: root -> outer -> inner
        outer.addSubModel(inner);
        root.addSubModel(outer);

        checker.check(root);
        List<String> warnings = checker.getWarnings();

        // Expect the generic nested‑appender warning and the detailed line‑number warning
        assertEquals("Two warnings should be emitted (generic + detailed)", 2, warnings.size());
        assertTrue("First warning must be the generic nested‑appenders warning",
                warnings.get(0).contains(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING));
        assertTrue("Second warning must contain the line numbers of both appenders",
                warnings.get(1).contains("Appender at line 5") && warnings.get(1).contains("nested appender at line 12"));
    }

    @Test
    public void testCheck_NestedAppender_OuterIsSifting_NoWarnings() {
        TestableChecker checker = new TestableChecker();

        Model root = createModel(0);
        // Outer appender pretends to be a SiftingAppender
        SiftingAppenderModel outerSifting = new SiftingAppenderModel();
        outerSifting.setLineNumber(3);
        // Inner is a regular appender
        AppenderModel inner = createAppender(8);

        outerSifting.addSubModel(inner);
        root.addSubModel(outerSifting);

        checker.check(root);
        assertTrue("When the outer appender is a SiftingAppender, nested warnings must be suppressed",
                checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_MultipleNestedAppenders_MixedScenarios() {
        TestableChecker checker = new TestableChecker();

        Model root = createModel(0);

        // First pair: regular outer / regular inner  -> should warn
        AppenderModel outer1 = createAppender(2);
        AppenderModel inner1 = createAppender(4);
        outer1.addSubModel(inner1);
        root.addSubModel(outer1);

        // Second pair: outer is a SiftingAppender -> should be filtered out
        SiftingAppenderModel outer2 = new SiftingAppenderModel();
        outer2.setLineNumber(6);
        AppenderModel inner2 = createAppender(7);
        outer2.addSubModel(inner2);
        root.addSubModel(outer2);

        // Third pair: regular outer / regular inner  -> should warn
        AppenderModel outer3 = createAppender(9);
        AppenderModel inner3 = createAppender(11);
        outer3.addSubModel(inner3);
        root.addSubModel(outer3);

        checker.check(root);
        List<String> warnings = checker.getWarnings();

        // Two nested pairs survive the filter, therefore we expect 4 warnings:
        // generic warning repeated for each surviving pair + two detailed messages.
        assertEquals("Four warnings expected (2 generic + 2 detailed)", 4, warnings.size());

        // Verify that the generic warning appears twice
        long genericCount = warnings.stream()
                .filter(w -> w.contains(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING))
                .count();
        assertEquals("Generic warning should appear twice", 2, genericCount);

        // Verify detailed messages reference the correct line numbers
        assertTrue("First detailed warning must reference lines 2 and 4",
                warnings.stream().anyMatch(w -> w.contains("Appender at line 2") && w.contains("nested appender at line 4")));
        assertTrue("Second detailed warning must reference lines 9 and 11",
                warnings.stream().anyMatch(w -> w.contains("Appender at line 9") && w.contains("nested appender at line 11")));
    }
}
