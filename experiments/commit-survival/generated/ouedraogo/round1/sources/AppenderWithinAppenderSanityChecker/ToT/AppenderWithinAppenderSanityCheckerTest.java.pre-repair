package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderWithinAppenderSanityCheckerTest {

    /**
     * A tiny concrete subclass that captures all calls to {@code addWarn(String)}.
     * This allows us to assert on the warning messages produced by the checker.
     */
    private static class TestableChecker extends AppenderWithinAppenderSanityChecker {
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
            super.addWarn(msg);
        }

        public List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * Helper that creates an {@link AppenderModel} with the requested line number
     * and (optionally) a class name.  The {@code className} field is private in the
     * library, so we set it via reflection – this is permitted because we are not
     * altering library behaviour, merely preparing the test fixture.
     */
    private static AppenderModel createAppenderModel(int lineNumber, String className) {
        AppenderModel am = new AppenderModel();
        am.setLineNumber(lineNumber);
        if (className != null) {
            try {
                Field f = AppenderModel.class.getDeclaredField("className");
                f.setAccessible(true);
                f.set(am, className);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException("Unable to set className via reflection", e);
            }
        }
        return am;
    }

    /**
     * Helper that creates a generic {@link Model} with the requested line number.
     */
    private static Model createModel(int lineNumber) {
        Model m = new Model();
        m.setLineNumber(lineNumber);
        return m;
    }

    @Test
    public void testCheck_nullModel_noWarnings() {
        TestableChecker checker = new TestableChecker();
        checker.check(null);
        assertTrue("No warnings expected for null model", checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_singleAppender_noNestedWarnings() {
        TestableChecker checker = new TestableChecker();

        // root model
        Model root = createModel(10);
        // a single appender (no children)
        AppenderModel appender = createAppenderModel(11, "ch.qos.logback.core.ConsoleAppender");
        root.addSubModel(appender);

        checker.check(root);
        assertTrue("No warnings expected when there is only one appender", checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_nestedAppender_nonSifting_emitsWarnings() {
        TestableChecker checker = new TestableChecker();

        // root model
        Model root = createModel(20);
        // parent appender
        AppenderModel parent = createAppenderModel(21, "ch.qos.logback.core.FileAppender");
        // child (nested) appender
        AppenderModel child = createAppenderModel(22, "ch.qos.logback.core.ConsoleAppender");

        // build hierarchy: parent contains child
        parent.addSubModel(child);
        root.addSubModel(parent);

        checker.check(root);
        List<String> warnings = checker.getWarnings();

        // Expect two warnings: the generic warning and the detailed line‑number warning
        assertEquals("Exactly two warnings should be produced", 2, warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));
        assertTrue("Detailed warning should contain both line numbers",
                warnings.get(1).contains("line 21") && warnings.get(1).contains("line 22"));
    }

    @Test
    public void testCheck_nestedAppender_parentIsSifting_noWarnings() {
        TestableChecker checker = new TestableChecker();

        Model root = createModel(30);
        // parent is a SiftingAppender – should be filtered out
        AppenderModel parent = createAppenderModel(31, "ch.qos.logback.core.sift.SiftingAppender");
        // child is a regular appender
        AppenderModel child = createAppenderModel(32, "ch.qos.logback.core.ConsoleAppender");

        parent.addSubModel(child);
        root.addSubModel(parent);

        checker.check(root);
        assertTrue("No warnings expected when the parent is a SiftingAppender", checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_nestedAppender_childIsSifting_warningStillEmitted() {
        TestableChecker checker = new TestableChecker();

        Model root = createModel(40);
        // parent is a regular appender
        AppenderModel parent = createAppenderModel(41, "ch.qos.logback.core.FileAppender");
        // child is a SiftingAppender – the filter looks only at the parent, so warning expected
        AppenderModel child = createAppenderModel(42, "ch.qos.logback.core.sift.SiftingAppender");

        parent.addSubModel(child);
        root.addSubModel(parent);

        checker.check(root);
        List<String> warnings = checker.getWarnings();

        assertEquals("Two warnings expected (generic + detailed) even when child is a SiftingAppender", 2, warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));
        assertTrue("Detailed warning must mention both line numbers",
                warnings.get(1).contains("line 41") && warnings.get(1).contains("line 42"));
    }

    @Test
    public void testDeepFindAllModelsOfType_collectsAllAppenderModels() {
        TestableChecker checker = new TestableChecker();

        // Build a model tree with three appender models at different depths
        Model root = createModel(100);
        AppenderModel a1 = createAppenderModel(101, "AppenderOne");
        AppenderModel a2 = createAppenderModel(102, "AppenderTwo");
        AppenderModel a3 = createAppenderModel(103, "AppenderThree");
        Model intermediate = createModel(104);

        intermediate.addSubModel(a2); // depth 2
        a1.addSubModel(intermediate);  // depth 1
        root.addSubModel(a1);          // root level
        root.addSubModel(a3);          // another root level appender

        List<Model> collected = new ArrayList<>();
        checker.deepFindAllModelsOfType(AppenderModel.class, collected, root);

        // Verify that all three appender models are collected
        assertEquals("Should find three AppenderModel instances", 3, collected.size());
        assertTrue(collected.contains(a1));
        assertTrue(collected.contains(a2));
        assertTrue(collected.contains(a3));
    }

    @Test
    public void testDeepFindNestedSubModelsOfType_detectsNestedPairs() {
        TestableChecker checker = new TestableChecker();

        // Build hierarchy: parent -> child (both AppenderModel)
        Model root = createModel(200);
        AppenderModel parent = createAppenderModel(201, "ParentAppender");
        AppenderModel child = createAppenderModel(202, "ChildAppender");
        parent.addSubModel(child);
        root.addSubModel(parent);

        // First collect all appender models
        List<Model> appenderModels = new ArrayList<>();
        checker.deepFindAllModelsOfType(AppenderModel.class, appenderModels, root);

        // Then find nested pairs
        List<Pair<Model, Model>> nestedPairs = checker.deepFindNestedSubModelsOfType(AppenderModel.class, appenderModels);

        assertEquals("Exactly one nested pair should be found", 1, nestedPairs.size());
        Pair<Model, Model> pair = nestedPairs.get(0);
        assertEquals("First element of pair should be the parent", parent, pair.first);
        assertEquals("Second element of pair should be the child", child, pair.second);
    }
}
