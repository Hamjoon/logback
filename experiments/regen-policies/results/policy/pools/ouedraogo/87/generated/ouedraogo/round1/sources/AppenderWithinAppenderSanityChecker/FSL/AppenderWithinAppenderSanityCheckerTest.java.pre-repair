package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderWithinAppenderSanityCheckerTest {

    /**
     * A small test‑friendly subclass that records every call to {@code addWarn}.
     * The production class stores warnings in a {@code StatusManager} that is not
     * exposed, therefore we override the method to capture the messages.
     */
    private static class RecordingChecker extends AppenderWithinAppenderSanityChecker {
        final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }
    }

    /**
     * Helper that creates a generic {@link Model} with the given line number.
     */
    private Model modelAt(int line) {
        Model m = new Model();
        m.setLineNumber(line);
        return m;
    }

    /**
     * Helper that creates an {@link AppenderModel} with the given line number
     * and optional class name (used to simulate a SiftingAppender).
     */
    private AppenderModel appenderAt(int line, String className) {
        AppenderModel am = new AppenderModel();
        am.setLineNumber(line);
        if (className != null) {
            // {@code NamedComponentModel} (the superclass of AppenderModel) defines
            // {@code setClassName}.  The method is part of the public API of Logback,
            // therefore it is safe to use it here.
            am.setClassName(className);
        }
        return am;
    }

    @Test
    public void testCheckWithNullModelProducesNoWarnings() {
        RecordingChecker checker = new RecordingChecker();
        checker.check(null);
        assertTrue("No warnings should be recorded for a null model", checker.warnings.isEmpty());
    }

    @Test
    public void testCheckWithNoAppenderModelsProducesNoWarnings() {
        RecordingChecker checker = new RecordingChecker();

        Model root = modelAt(10);
        Model child = modelAt(20);
        root.addSubModel(child); // simple hierarchy without any AppenderModel

        checker.check(root);
        assertTrue("No warnings should be emitted when there are no AppenderModel instances", checker.warnings.isEmpty());
    }

    @Test
    public void testCheckWithSingleAppenderWithoutNestedAppenderProducesNoWarnings() {
        RecordingChecker checker = new RecordingChecker();

        Model root = modelAt(1);
        AppenderModel appender = appenderAt(2, null);
        root.addSubModel(appender); // only one appender, no nesting

        checker.check(root);
        assertTrue("A solitary appender must not trigger a nested‑appender warning", checker.warnings.isEmpty());
    }

    @Test
    public void testCheckDetectsNestedAppenderAndEmitsWarnings() {
        RecordingChecker checker = new RecordingChecker();

        // Build the model tree:
        // root (line 100)
        // └─ outerAppender (line 101)
        //    └─ innerAppender (line 102)
        Model root = modelAt(100);
        AppenderModel outerAppender = appenderAt(101, null);
        AppenderModel innerAppender = appenderAt(102, null);

        outerAppender.addSubModel(innerAppender);
        root.addSubModel(outerAppender);

        checker.check(root);

        // Expected: first a generic warning, then a specific line‑number warning.
        assertEquals("Two warning messages should be recorded (generic + specific)", 2, checker.warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, checker.warnings.get(0));

        String expectedDetail = "Appender at line 101 contains a nested appender at line 102";
        assertEquals(expectedDetail, checker.warnings.get(1));
    }

    @Test
    public void testCheckFiltersOutSiftingAppender() {
        RecordingChecker checker = new RecordingChecker();

        // outer appender is a normal one, inner appender pretends to be a SiftingAppender.
        Model root = modelAt(200);
        AppenderModel outerAppender = appenderAt(201, null);
        AppenderModel siftingAppender = appenderAt(202, "ch.qos.logback.core.sift.SiftingAppender");

        outerAppender.addSubModel(siftingAppender);
        root.addSubModel(outerAppender);

        checker.check(root);

        // Because the nested appender is a SiftingAppender, the pair must be filtered out,
        // resulting in no warnings at all.
        assertTrue("Warnings must be suppressed for nested SiftingAppender instances", checker.warnings.isEmpty());
    }

    @Test
    public void testCheckMultipleNestedAppendersAllReportedExceptSifting() {
        RecordingChecker checker = new RecordingChecker();

        // Build a more complex tree:
        // root
        // ├─ appA (line 301)
        // │  └─ appB (line 302)          // normal nested
        // └─ appC (line 303)
        //    └─ siftingApp (line 304)    // should be ignored
        Model root = modelAt(300);

        AppenderModel appA = appenderAt(301, null);
        AppenderModel appB = appenderAt(302, null);
        appA.addSubModel(appB);

        AppenderModel appC = appenderAt(303, null);
        AppenderModel siftingApp = appenderAt(304, "MySiftingAppender");
        appC.addSubModel(siftingApp);

        root.addSubModel(appA);
        root.addSubModel(appC);

        checker.check(root);

        // Expected warnings:
        // 1) generic warning
        // 2) detail for appA/appB pair
        // No warning for the sifting pair.
        assertEquals("Three warnings expected: generic + one detail", 2, checker.warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, checker.warnings.get(0));
        assertEquals("Appender at line 301 contains a nested appender at line 302", checker.warnings.get(1));
    }
}
