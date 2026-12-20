package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderWithinAppenderSanityCheckerTest {

    /**
     * Test subclass that captures warnings instead of sending them to a real StatusManager.
     */
    private static class CapturingChecker extends AppenderWithinAppenderSanityChecker {
        final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        // Helper to make the test more readable
        List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * Variant that pretends the outer appender is a SiftingAppender
     * (used to verify that such nested pairs are filtered out).
     */
    private static class SiftingAwareChecker extends CapturingChecker {
        private final Model siftingModel;

        SiftingAwareChecker(Model siftingModel) {
            this.siftingModel = siftingModel;
        }

        @Override
        protected boolean isSiftingAppender(Model first) {
            // Treat the supplied model as a SiftingAppender, everything else as non‑sifting.
            return first == siftingModel;
        }
    }

    @Test
    public void testNoNestedAppendersProducesNoWarnings() {
        // Build a model tree with a single appender and no children.
        Model root = new Model();
        root.setLineNumber(1);

        AppenderModel appender = new AppenderModel();
        appender.setLineNumber(10);
        root.addSubModel(appender);

        CapturingChecker checker = new CapturingChecker();
        checker.check(root);

        // No warnings should have been emitted.
        assertTrue("Expected no warnings when there are no nested appenders", checker.getWarnings().isEmpty());
    }

    @Test
    public void testNestedAppendersEmitWarning() {
        // Build a model tree where an appender contains another appender.
        Model root = new Model();
        root.setLineNumber(1);

        AppenderModel outer = new AppenderModel();
        outer.setLineNumber(10);
        root.addSubModel(outer);

        AppenderModel inner = new AppenderModel();
        inner.setLineNumber(20);
        outer.addSubModel(inner); // nested appender

        CapturingChecker checker = new CapturingChecker();
        checker.check(root);

        List<String> warnings = checker.getWarnings();
        assertEquals("Two warnings expected: the generic warning and the specific line message", 2, warnings.size());

        // First warning is the generic message about nested appenders.
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));

        // Second warning contains the line numbers of the outer and inner appenders.
        String expectedDetail = "Appender at line 10 contains a nested appender at line 20";
        assertEquals(expectedDetail, warnings.get(1));
    }

    @Test
    public void testNestedAppendersInsideSiftingAppenderAreFilteredOut() {
        // Build the same nested structure as before.
        Model root = new Model();
        root.setLineNumber(1);

        AppenderModel outer = new AppenderModel();
        outer.setLineNumber(10);
        root.addSubModel(outer);

        AppenderModel inner = new AppenderModel();
        inner.setLineNumber(20);
        outer.addSubModel(inner); // nested appender

        // Use a checker that treats 'outer' as a SiftingAppender.
        SiftingAwareChecker checker = new SiftingAwareChecker(outer);
        checker.check(root);

        // Because the outer is considered a sifting appender, the nested pair should be filtered out,
        // resulting in no warnings at all.
        assertTrue("No warnings should be emitted when the outer appender is a SiftingAppender",
                checker.getWarnings().isEmpty());
    }

    @Test
    public void testNullModelDoesNotThrowAndProducesNoWarnings() {
        CapturingChecker checker = new CapturingChecker();
        // Passing null should be a no‑op.
        checker.check(null);
        assertTrue("No warnings should be emitted for a null model", checker.getWarnings().isEmpty());
    }

    @Test
    public void testMultipleNestedAppendersProduceMultipleDetailWarnings() {
        // Build a model with two separate nested appender pairs.
        Model root = new Model();
        root.setLineNumber(1);

        // First pair
        AppenderModel outer1 = new AppenderModel();
        outer1.setLineNumber(10);
        root.addSubModel(outer1);
        AppenderModel inner1 = new AppenderModel();
        inner1.setLineNumber(11);
        outer1.addSubModel(inner1);

        // Second pair (different branch)
        AppenderModel outer2 = new AppenderModel();
        outer2.setLineNumber(20);
        root.addSubModel(outer2);
        AppenderModel inner2 = new AppenderModel();
        inner2.setLineNumber(21);
        outer2.addSubModel(inner2);

        CapturingChecker checker = new CapturingChecker();
        checker.check(root);

        List<String> warnings = checker.getWarnings();
        // One generic warning + two detail warnings = 3
        assertEquals(3, warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));
        assertEquals("Appender at line 10 contains a nested appender at line 11", warnings.get(1));
        assertEquals("Appender at line 20 contains a nested appender at line 21", warnings.get(2));
    }
}
