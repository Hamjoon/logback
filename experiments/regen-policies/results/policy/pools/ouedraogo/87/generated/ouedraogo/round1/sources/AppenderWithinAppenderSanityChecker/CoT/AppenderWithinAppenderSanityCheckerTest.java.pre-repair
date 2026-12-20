package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderWithinAppenderSanityCheckerTest {

    /**
     * Helper subclass that captures warnings emitted by the
     * {@link AppenderWithinAppenderSanityChecker} instead of sending them to a
     * real {@link ch.qos.logback.core.status.StatusManager}.
     */
    private static class CaptureWarningsChecker extends AppenderWithinAppenderSanityChecker {
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        public List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * Minimal concrete {@link AppenderModel} that allows us to set the class
     * name that {@link AppenderWithinAppenderSanityChecker#isSiftingAppender}
     * inspects.
     */
    private static class SimpleAppenderModel extends AppenderModel {
        private final String className;

        SimpleAppenderModel(String className) {
            this.className = className;
        }

        // The real AppenderModel inherits this method from NamedComponentModel.
        @Override
        public String getClassName() {
            return className;
        }
    }

    /*** 1. Public API extraction ***/
    // The class under test exposes only one public method:
    //   void check(Model model)
    // plus the public static field NESTED_APPENDERS_WARNING.
    // (Inherited ContextAwareBase methods are not part of the sanity‑checker
    // contract and are exercised indirectly via the overridden addWarn.)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testCheck_NullModel_NoWarnings() {
        CaptureWarningsChecker checker = new CaptureWarningsChecker();
        checker.check(null);
        assertTrue("No warnings should be emitted for a null model", checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_SingleAppender_NoNested_NoWarnings() {
        CaptureWarningsChecker checker = new CaptureWarningsChecker();

        SimpleAppenderModel appender = new SimpleAppenderModel("ch.qos.logback.core.AppenderBase");
        appender.setLineNumber(10);

        checker.check(appender);
        assertTrue("No warnings should be emitted when there is no nested appender", checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_NestedNonSiftingAppender_EmitsWarnings() {
        CaptureWarningsChecker checker = new CaptureWarningsChecker();

        // parent appender (line 5)
        SimpleAppenderModel parent = new SimpleAppenderModel("ch.qos.logback.core.AppenderBase");
        parent.setLineNumber(5);

        // nested child appender (line 12)
        SimpleAppenderModel child = new SimpleAppenderModel("ch.qos.logback.core.AppenderBase");
        child.setLineNumber(12);

        // build the model hierarchy
        parent.addSubModel(child);

        checker.check(parent);

        List<String> warnings = checker.getWarnings();
        assertEquals("Two warnings are expected: the generic warning + the detailed one",
                2, warnings.size());

        // first warning must be the static constant message
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));

        // second warning must contain both line numbers
        String detailed = warnings.get(1);
        assertTrue("Detailed warning should contain parent line number",
                detailed.contains("line 5"));
        assertTrue("Detailed warning should contain child line number",
                detailed.contains("line 12"));
    }

    @Test
    public void testCheck_NestedSiftingAppender_IsFiltered_NoWarnings() {
        CaptureWarningsChecker checker = new CaptureWarningsChecker();

        // parent appender (line 3)
        SimpleAppenderModel parent = new SimpleAppenderModel("ch.qos.logback.core.AppenderBase");
        parent.setLineNumber(3);

        // nested sifting appender (class name contains "SiftingAppender")
        SimpleAppenderModel child = new SimpleAppenderModel("ch.qos.logback.core.sift.SiftingAppender");
        child.setLineNumber(8);

        parent.addSubModel(child);

        checker.check(parent);

        // Because the nested appender is a SiftingAppender, it must be filtered out,
        // resulting in **no** warnings at all.
        assertTrue("Warnings should be empty when only a sifting appender is nested",
                checker.getWarnings().isEmpty());
    }

    @Test
    public void testCheck_MixedNestedAppenders_OnlyNonSiftingWarned() {
        CaptureWarningsChecker checker = new CaptureWarningsChecker();

        // root appender (line 1)
        SimpleAppenderModel root = new SimpleAppenderModel("ch.qos.logback.core.AppenderBase");
        root.setLineNumber(1);

        // first child – regular appender (line 4)
        SimpleAppenderModel regular = new SimpleAppenderModel("ch.qos.logback.core.AppenderBase");
        regular.setLineNumber(4);

        // second child – sifting appender (line 7)
        SimpleAppenderModel sifting = new SimpleAppenderModel("ch.qos.logback.core.sift.SiftingAppender");
        sifting.setLineNumber(7);

        // build hierarchy: root -> regular, sifting
        root.addSubModel(regular);
        root.addSubModel(sifting);

        checker.check(root);

        List<String> warnings = checker.getWarnings();
        // Expected: generic warning + one detailed warning for the regular child
        assertEquals("Exactly two warnings should be emitted (generic + one detailed)", 2, warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));

        String detailed = warnings.get(1);
        assertTrue("Detailed warning must reference the regular child's line number",
                detailed.contains("line 4"));
        assertFalse("Detailed warning must NOT reference the sifting child's line number",
                detailed.contains("line 7"));
    }

    /*** 3. Edge‑case / exception handling tests ***/

    @Test
    public void testCheck_DeeplyNestedAppender_OnlyTopLevelParentReported() {
        CaptureWarningsChecker checker = new CaptureWarningsChecker();

        // level 0 (outermost) – regular appender
        SimpleAppenderModel outer = new SimpleAppenderModel("ch.qos.logback.core.AppenderBase");
        outer.setLineNumber(2);

        // level 1 – regular appender
        SimpleAppenderModel middle = new SimpleAppenderModel("ch.qos.logback.core.AppenderBase");
        middle.setLineNumber(5);

        // level 2 – regular appender (deeply nested)
        SimpleAppenderModel inner = new SimpleAppenderModel("ch.qos.logback.core.AppenderBase");
        inner.setLineNumber(9);

        // Build chain outer -> middle -> inner
        outer.addSubModel(middle);
        middle.addSubModel(inner);

        checker.check(outer);

        List<String> warnings = checker.getWarnings();
        // The algorithm reports each *parent‑child* nesting pair, therefore we expect
        // two detailed warnings: outer‑middle and middle‑inner, plus the generic warning.
        assertEquals("Three warnings expected (generic + two detailed pairs)", 3, warnings.size());

        // Verify both line‑pair messages are present
        String firstPair = warnings.get(1);
        String secondPair = warnings.get(2);
        assertTrue(firstPair.contains("line 2"));
        assertTrue(firstPair.contains("line 5"));
        assertTrue(secondPair.contains("line 5"));
        assertTrue(secondPair.contains("line 9"));
    }

    @Test
    public void testCheck_AppenderWithNullClassName_TreatedAsNonSifting() {
        CaptureWarningsChecker checker = new CaptureWarningsChecker();

        // parent with null class name (simulated by passing null to constructor)
        SimpleAppenderModel parent = new SimpleAppenderModel(null);
        parent.setLineNumber(11);

        // nested regular appender
        SimpleAppenderModel child = new SimpleAppenderModel("ch.qos.logback.core.AppenderBase");
        child.setLineNumber(13);

        parent.addSubModel(child);

        checker.check(parent);

        List<String> warnings = checker.getWarnings();
        // Null class name must not cause a NPE and must be considered non‑sifting,
        // therefore warnings should be emitted.
        assertEquals(2, warnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING, warnings.get(0));
        assertTrue(warnings.get(1).contains("line 11"));
        assertTrue(warnings.get(1).contains("line 13"));
    }

    /*** 4. Verification of the static warning constant ***/
    @Test
    public void testStaticWarningMessage_IsCorrect() {
        assertEquals("As of logback version 1.3, nested appenders are not allowed.",
                AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
    }
}
