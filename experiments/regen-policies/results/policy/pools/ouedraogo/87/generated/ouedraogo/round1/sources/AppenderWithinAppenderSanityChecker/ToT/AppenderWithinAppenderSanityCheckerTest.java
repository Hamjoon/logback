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
     * A concrete subclass of {@link AppenderWithinAppenderSanityChecker} that
     * captures calls to {@code addWarn(String)} so that the test can assert on
     * the emitted warnings without needing a real {@link ch.qos.logback.core.Context}
     * or {@link ch.qos.logback.core.status.StatusManager}.
     */
    private static class TestableChecker extends AppenderWithinAppenderSanityChecker {
        final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }
    }

    /**
     * A small concrete {@link AppenderModel} that allows us to control the
     * value returned by {@code getClassName()}.  The real {@code AppenderModel}
     * gets its class name from the XML configuration; for the purpose of the
     * tests we only need a deterministic value.
     */
    private static class SimpleAppenderModel extends AppenderModel {
        private final String className;

        SimpleAppenderModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    @Test
    public void testCheckWithNullModelDoesNotWarn() {
        TestableChecker checker = new TestableChecker();
        checker.check(null);
        assertTrue("No warnings should be emitted for a null model", checker.warnings.isEmpty());
    }

    @Test
    public void testCheckWithNoAppenderModelsDoesNotWarn() {
        TestableChecker checker = new TestableChecker();
        Model generic = new Model();          // a plain Model, not an AppenderModel
        generic.setLineNumber(5);
        checker.check(generic);
        assertTrue("No warnings should be emitted when there are no appender models", checker.warnings.isEmpty());
    }

    @Test
    public void testCheckWithSingleAppenderNoNestedDoesNotWarn() {
        TestableChecker checker = new TestableChecker();
        SimpleAppenderModel appender = new SimpleAppenderModel("ch.qos.logback.core.ConsoleAppender");
        appender.setLineNumber(10);
        checker.check(appender);
        assertTrue("A solitary appender must not trigger a warning", checker.warnings.isEmpty());
    }

    @Test
    public void testCheckDetectsDirectNestedAppender() {
        TestableChecker checker = new TestableChecker();

        // parent appender (line 10)
        SimpleAppenderModel parent = new SimpleAppenderModel("ch.qos.logback.core.ConsoleAppender");
        parent.setLineNumber(10);

        // nested child appender (line 20)
        SimpleAppenderModel child = new SimpleAppenderModel("ch.qos.logback.core.FileAppender");
        child.setLineNumber(20);

        // build the model tree
        parent.addSubModel(child);

        checker.check(parent);

        // Expect two warnings:
        // 1) the generic warning about nested appenders
        // 2) a line‑specific warning describing the nesting
        assertEquals("Exactly two warnings should be emitted", 2, checker.warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, checker.warnings.get(0));
        assertTrue("Line specific warning must contain both line numbers",
                checker.warnings.get(1).contains("line 10") && checker.warnings.get(1).contains("line 20"));
    }

    @Test
    public void testCheckFiltersOutSiftingAppender() {
        TestableChecker checker = new TestableChecker();

        // parent appender (non‑sifting)
        SimpleAppenderModel parent = new SimpleAppenderModel("ch.qos.logback.core.ConsoleAppender");
        parent.setLineNumber(30);

        // nested sifting appender – its class name contains "SiftingAppender"
        SimpleAppenderModel sifting = new SimpleAppenderModel("ch.qos.logback.core.sift.SiftingAppender");
        sifting.setLineNumber(40);

        parent.addSubModel(sifting);

        checker.check(parent);

        // No warnings should be emitted because the nested appender is a SiftingAppender
        assertTrue("SiftingAppender should be filtered out and produce no warnings", checker.warnings.isEmpty());
    }

    @Test
    public void testCheckWithMultipleNestedAppendersProducesMultipleWarnings() {
        TestableChecker checker = new TestableChecker();

        // root appender (line 1)
        SimpleAppenderModel root = new SimpleAppenderModel("ch.qos.logback.core.ConsoleAppender");
        root.setLineNumber(1);

        // first level child (line 2)
        SimpleAppenderModel child1 = new SimpleAppenderModel("ch.qos.logback.core.FileAppender");
        child1.setLineNumber(2);

        // second level child (line 3)
        SimpleAppenderModel child2 = new SimpleAppenderModel("ch.qos.logback.core.RollingFileAppender");
        child2.setLineNumber(3);

        // Build the hierarchy: root -> child1 -> child2
        child1.addSubModel(child2);
        root.addSubModel(child1);

        checker.check(root);

        // Expected warnings:
        // generic warning + 3 specific pair warnings:
        // (root, child1), (root, child2), (child1, child2)
        assertEquals("Four warnings expected (generic + three specific)", 4, checker.warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, checker.warnings.get(0));

        // Verify each specific warning mentions the correct pair of line numbers
        assertTrue(checker.warnings.get(1).contains("line 1") && checker.warnings.get(1).contains("line 2"));
        assertTrue(checker.warnings.get(2).contains("line 1") && checker.warnings.get(2).contains("line 3"));
        assertTrue(checker.warnings.get(3).contains("line 2") && checker.warnings.get(3).contains("line 3"));
    }

    @Test
    public void testIsSiftingAppenderReflection() throws Exception {
        // Use reflection to access the private method isSiftingAppender
        Method method = AppenderWithinAppenderSanityChecker.class
                .getDeclaredMethod("isSiftingAppender", Model.class);
        method.setAccessible(true);

        AppenderWithinAppenderSanityChecker checker = new AppenderWithinAppenderSanityChecker();

        // Non‑sifting appender
        SimpleAppenderModel normal = new SimpleAppenderModel("ch.qos.logback.core.ConsoleAppender");
        boolean resultNormal = (boolean) method.invoke(checker, normal);
        assertFalse("Appender whose class name does not contain 'SiftingAppender' must return false", resultNormal);

        // Sifting appender
        SimpleAppenderModel sifting = new SimpleAppenderModel("my.package.SiftingAppender");
        boolean resultSifting = (boolean) method.invoke(checker, sifting);
        assertTrue("Appender whose class name contains 'SiftingAppender' must return true", resultSifting);

        // Model that is not an AppenderModel
        Model generic = new Model();
        boolean resultGeneric = (boolean) method.invoke(checker, generic);
        assertFalse("A non‑AppenderModel must return false", resultGeneric);
    }
}
