package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderWithinAppenderSanityCheckerTest {

    /**
     * Helper subclass that captures warnings emitted via {@code addWarn(String)}.
     */
    private static class TestChecker extends AppenderWithinAppenderSanityChecker {
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * Helper subclass of {@link AppenderModel} that allows us to control the
     * value returned by {@code getClassName()} – the only property inspected by the
     * checker to decide whether an appender is a “SiftingAppender”.
     */
    private static class TestAppenderModel extends AppenderModel {
        private final String className;

        TestAppenderModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    /*** 1. Public method list (for documentation) ***/
    // public static String NESTED_APPENDERS_WARNING
    // public void check(Model model)

    /*** 2. Basic functional tests ***/

    @Test
    public void testCheck_NullModel_NoWarnings() {
        TestChecker checker = new TestChecker();
        checker.check(null);
        assertTrue("No warnings should be emitted for a null model", checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_ModelWithoutAppender_NoWarnings() {
        TestChecker checker = new TestChecker();

        Model root = new Model();
        root.setLineNumber(1);

        // add a generic (non‑appender) sub‑model
        Model child = new Model();
        child.setLineNumber(2);
        root.addSubModel(child);

        checker.check(root);
        assertTrue("No warnings should be emitted when there are no AppenderModel instances",
                checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_NestedAppender_NonSifting_WarningsGenerated() {
        TestChecker checker = new TestChecker();

        // root model
        Model root = new Model();

        // parent appender (line 10)
        TestAppenderModel parent = new TestAppenderModel("MyAppender");
        parent.setLineNumber(10);

        // nested child appender (line 20)
        TestAppenderModel child = new TestAppenderModel("MyAppender");
        child.setLineNumber(20);

        parent.addSubModel(child);
        root.addSubModel(parent);

        checker.check(root);

        List<String> warnings = checker.getWarnings();
        assertEquals("Two warnings are expected (generic + specific)", 2, warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));
        assertTrue("Specific warning must contain both line numbers",
                warnings.get(1).contains("line 10") && warnings.get(1).contains("line 20"));
    }

    @Test
    public void testCheck_NestedAppender_SiftingAppender_IsFilteredOut() {
        TestChecker checker = new TestChecker();

        Model root = new Model();

        // parent is a sifting appender (class name contains “SiftingAppender”)
        TestAppenderModel siftingParent = new TestAppenderModel("MySiftingAppender");
        siftingParent.setLineNumber(30);

        // nested child (any class name)
        TestAppenderModel child = new TestAppenderModel("MyAppender");
        child.setLineNumber(40);

        siftingParent.addSubModel(child);
        root.addSubModel(siftingParent);

        checker.check(root);

        assertTrue("Warnings must be filtered out for sifting appenders", checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_AppenderWithNullClassName_IsNotFiltered() {
        TestChecker checker = new TestChecker();

        Model root = new Model();

        // parent appender with null class name (default AppenderModel behaviour)
        AppenderModel parent = new AppenderModel(); // className will be null
        parent.setLineNumber(50);

        // child appender
        TestAppenderModel child = new TestAppenderModel("OtherAppender");
        child.setLineNumber(60);

        parent.addSubModel(child);
        root.addSubModel(parent);

        checker.check(root);

        List<String> warnings = checker.getWarnings();
        assertEquals("Two warnings should be emitted when parent className is null", 2, warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));
        assertTrue(warnings.get(1).contains("line 50") && warnings.get(1).contains("line 60"));
    }

    @Test
    public void testCheck_MultipleNestedPairs_MixedFiltering() {
        TestChecker checker = new TestChecker();

        Model root = new Model();

        // First parent – non‑sifting, two children
        TestAppenderModel parent1 = new TestAppenderModel("AppenderA");
        parent1.setLineNumber(70);
        TestAppenderModel child1a = new TestAppenderModel("AppenderB");
        child1a.setLineNumber(71);
        TestAppenderModel child1b = new TestAppenderModel("AppenderC");
        child1b.setLineNumber(72);
        parent1.addSubModel(child1a);
        parent1.addSubModel(child1b);

        // Second parent – sifting, one child (should be ignored)
        TestAppenderModel parent2 = new TestAppenderModel("MySiftingAppender");
        parent2.setLineNumber(80);
        TestAppenderModel child2 = new TestAppenderModel("AppenderD");
        child2.setLineNumber(81);
        parent2.addSubModel(child2);

        root.addSubModel(parent1);
        root.addSubModel(parent2);

        checker.check(root);

        List<String> warnings = checker.getWarnings();
        // Expected: generic warning + two specific warnings for the non‑sifting parent
        assertEquals("Three warnings expected (generic + two specifics)", 3, warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));

        // Verify that the specific warnings reference the correct line numbers
        assertTrue(warnings.get(1).contains("line 70") && warnings.get(1).contains("line 71"));
        assertTrue(warnings.get(2).contains("line 70") && warnings.get(2).contains("line 72"));
    }
}
