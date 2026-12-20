package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AppenderWithinAppenderSanityChecker}.
 * <p>
 * The tests create real {@link Model}/{@link AppenderModel} instances and
 * verify that the sanity checker adds the expected warning messages via
 * {@link ContextAwareBase#addWarn(String)}.
 */
public class AppenderWithinAppenderSanityCheckerTest {

    /**
     * Helper subclass that records every warning message passed to {@code addWarn}.
     */
    private static class RecordingChecker extends AppenderWithinAppenderSanityChecker {
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
            // still call super to keep any internal bookkeeping (if any)
            super.addWarn(msg);
        }

        public List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * Simple subclass of {@link AppenderModel} that pretends to be a SiftingAppender
     * by returning a class name containing the word “SiftingAppender”.
     */
    private static class FakeSiftingAppenderModel extends AppenderModel {
        @Override
        public String getClassName() {
            return "MySiftingAppender";
        }
    }

    @Test
    public void testCheckWithNullModelDoesNotWarn() {
        RecordingChecker checker = new RecordingChecker();
        checker.check(null);
        assertTrue("No warnings should be emitted for a null model", checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheckWithNoAppenderModelsDoesNotWarn() {
        RecordingChecker checker = new RecordingChecker();

        Model root = new Model();
        root.setLineNumber(10);
        // add a generic sub‑model (not an AppenderModel)
        Model child = new Model();
        child.setLineNumber(20);
        root.addSubModel(child);

        checker.check(root);
        assertTrue("No warnings should be emitted when there are no AppenderModel instances", checker.getWarnings().isEmpty());
    }

    @Test
    public void testNestedAppenderProducesWarning() {
        RecordingChecker checker = new RecordingChecker();

        // Build model hierarchy:
        // root
        // └─ outerAppender (line 100)
        //    └─ innerAppender (line 200)
        Model root = new Model();
        root.setLineNumber(1);

        AppenderModel outerAppender = new AppenderModel();
        outerAppender.setLineNumber(100);
        outerAppender.setTag("appender"); // tag is not used but mirrors real config

        AppenderModel innerAppender = new AppenderModel();
        innerAppender.setLineNumber(200);
        innerAppender.setTag("appender");

        outerAppender.addSubModel(innerAppender);
        root.addSubModel(outerAppender);

        checker.check(root);

        List<String> warnings = checker.getWarnings();
        assertEquals("Two warnings are expected (generic + specific)", 2, warnings.size());
        assertEquals("First warning should be the generic nested‑appenders warning",
                AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));
        assertEquals("Second warning must contain the correct line numbers",
                "Appender at line 100 contains a nested appender at line 200", warnings.get(1));
    }

    @Test
    public void testNestedAppenderInsideSiftingAppenderIsFilteredOut() {
        RecordingChecker checker = new RecordingChecker();

        // root
        // └─ siftingAppender (line 10) – should be filtered
        //    └─ innerAppender (line 20)
        Model root = new Model();
        root.setLineNumber(1);

        FakeSiftingAppenderModel siftingAppender = new FakeSiftingAppenderModel();
        siftingAppender.setLineNumber(10);
        siftingAppender.setTag("appender");

        AppenderModel innerAppender = new AppenderModel();
        innerAppender.setLineNumber(20);
        innerAppender.setTag("appender");

        siftingAppender.addSubModel(innerAppender);
        root.addSubModel(siftingAppender);

        checker.check(root);

        assertTrue("No warnings should be emitted when the outer appender is a SiftingAppender",
                checker.getWarnings().isEmpty());
    }

    @Test
    public void testMultipleNestedAppendersAllReported() {
        RecordingChecker checker = new RecordingChecker();

        // root
        // ├─ outer1 (line 30)
        // │   └─ inner1 (line 31)
        // └─ outer2 (line 40)
        //     └─ inner2 (line 41)
        Model root = new Model();
        root.setLineNumber(1);

        AppenderModel outer1 = new AppenderModel();
        outer1.setLineNumber(30);
        outer1.setTag("appender");

        AppenderModel inner1 = new AppenderModel();
        inner1.setLineNumber(31);
        inner1.setTag("appender");
        outer1.addSubModel(inner1);

        AppenderModel outer2 = new AppenderModel();
        outer2.setLineNumber(40);
        outer2.setTag("appender");

        AppenderModel inner2 = new AppenderModel();
        inner2.setLineNumber(41);
        inner2.setTag("appender");
        outer2.addSubModel(inner2);

        root.addSubModel(outer1);
        root.addSubModel(outer2);

        checker.check(root);

        List<String> warnings = checker.getWarnings();
        // Expect generic warning + two specific warnings (order may follow discovery order)
        assertEquals("Three warnings expected (generic + two specifics)", 3, warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));

        // The remaining warnings should contain the correct line numbers, order not guaranteed.
        List<String> specific = warnings.subList(1, 3);
        assertTrue("Specific warning for outer1/inner1 missing",
                specific.contains("Appender at line 30 contains a nested appender at line 31"));
        assertTrue("Specific warning for outer2/inner2 missing",
                specific.contains("Appender at line 40 contains a nested appender at line 41"));
    }
}
