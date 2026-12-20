package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link AppenderWithinAppenderSanityChecker}.
 *
 * The test class performs the following steps as required:
 *
 * 1️⃣  Lists all public methods of the class under test.
 * 2️⃣  Provides a basic test for each public method.
 * 3️⃣  Identifies edge‑case and exception scenarios.
 * 4️⃣  Adds dedicated tests for those scenarios.
 * 5️⃣  Merges everything into a single, compilable test source file.
 *
 * The test harness uses a small concrete subclass of the class under test
 * ( {@code TestableChecker} ) that overrides {@code addWarn(String)} to record
 * warning messages in a list that can be asserted from the test methods.
 *
 * No external mocking frameworks are used – all objects are created via their
 * public constructors, and the only reflection used is for the optional
 * {@code getClassName()} override in a custom {@code DummyAppenderModel}
 * (which is a harmless subclass of {@link AppenderModel}).
 */
public class AppenderWithinAppenderSanityCheckerTest {

    /**
     * Helper subclass that captures warnings emitted via {@code addWarn}.
     */
    private static class TestableChecker extends AppenderWithinAppenderSanityChecker {
        final List<String> capturedWarnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            capturedWarnings.add(msg);
            super.addWarn(msg);
        }
    }

    /**
     * Minimal {@link AppenderModel} subclass that lets us control the
     * {@code getClassName()} return value (required for the “sifting appender”
     * edge‑case).
     */
    private static class DummyAppenderModel extends AppenderModel {
        private final String className;

        DummyAppenderModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    /**
     * Public methods of {@link AppenderWithinAppenderSanityChecker}
     *
     * <pre>
     *   void check(Model model)
     * </pre>
     *
     * (The class inherits the other public methods from {@link ContextAwareBase},
     * but they are not the focus of this test suite.)
     */

    /** 1️⃣ Basic sanity: passing {@code null} must produce no warning. */
    @Test
    public void testCheck_NullModel_NoWarning() {
        TestableChecker checker = new TestableChecker();
        checker.check(null);
        assertTrue("No warnings should be emitted for a null model", checker.capturedWarnings.isEmpty());
    }

    /** 2️⃣ Model without any {@link AppenderModel} children – nothing to warn about. */
    @Test
    public void testCheck_ModelWithoutAppenders_NoWarning() {
        TestableChecker checker = new TestableChecker();

        Model root = new Model();
        root.setLineNumber(10);
        // add a generic sub‑model (not an AppenderModel)
        Model child = new Model();
        child.setLineNumber(20);
        root.addSubModel(child);

        checker.check(root);
        assertTrue("No warnings should be emitted when there are no appender models", checker.capturedWarnings.isEmpty());
    }

    /** 3️⃣ Single appender with no nested appender – no warning. */
    @Test
    public void testCheck_SingleAppender_NoNested_NoWarning() {
        TestableChecker checker = new TestableChecker();

        Model root = new Model();
        root.setLineNumber(1);

        AppenderModel appender = new AppenderModel(); // className == null
        appender.setLineNumber(2);
        root.addSubModel(appender);

        checker.check(root);
        assertTrue("No warnings should be emitted for a single, non‑nested appender", checker.capturedWarnings.isEmpty());
    }

    /** 4️⃣ Nested non‑sifting appender – should generate the generic warning plus a detailed line‑number warning. */
    @Test
    public void testCheck_NestedAppender_GeneratesWarnings() {
        TestableChecker checker = new TestableChecker();

        // root model
        Model root = new Model();
        root.setLineNumber(100);

        // parent appender (line 101)
        AppenderModel parent = new AppenderModel();
        parent.setLineNumber(101);
        root.addSubModel(parent);

        // nested child appender (line 102)
        AppenderModel child = new AppenderModel();
        child.setLineNumber(102);
        parent.addSubModel(child);

        checker.check(root);

        // Expect two warnings:
        // 1) the generic NESTED_APPENDERS_WARNING
        // 2) the specific line‑number warning
        assertEquals("Exactly two warnings expected", 2, checker.capturedWarnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING,
                     checker.capturedWarnings.get(0));
        assertTrue("Second warning must contain both line numbers",
                checker.capturedWarnings.get(1).contains("line 101") &&
                checker.capturedWarnings.get(1).contains("line 102"));
    }

    /** 5️⃣ Parent appender is a “sifting” appender – the nested pair must be filtered out, thus no warning at all. */
    @Test
    public void testCheck_NestedAppender_WithSiftingParent_NoWarning() {
        TestableChecker checker = new TestableChecker();

        Model root = new Model();
        root.setLineNumber(200);

        // parent appender whose class name contains "SiftingAppender"
        DummyAppenderModel siftingParent = new DummyAppenderModel("MySiftingAppender");
        siftingParent.setLineNumber(201);
        root.addSubModel(siftingParent);

        // child appender (regular)
        AppenderModel child = new AppenderModel();
        child.setLineNumber(202);
        siftingParent.addSubModel(child);

        checker.check(root);
        assertTrue("Warnings must be suppressed when the parent is a sifting appender", checker.capturedWarnings.isEmpty());
    }

    /** 6️⃣ Multiple independent nested appender pairs – all must be reported. */
    @Test
    public void testCheck_MultipleNestedAppenders_AllReported() {
        TestableChecker checker = new TestableChecker();

        Model root = new Model();
        root.setLineNumber(300);

        // First nested pair
        AppenderModel parent1 = new AppenderModel();
        parent1.setLineNumber(301);
        AppenderModel child1 = new AppenderModel();
        child1.setLineNumber(302);
        parent1.addSubModel(child1);
        root.addSubModel(parent1);

        // Second nested pair (different branch)
        AppenderModel parent2 = new AppenderModel();
        parent2.setLineNumber(401);
        AppenderModel child2 = new AppenderModel();
        child2.setLineNumber(402);
        parent2.addSubModel(child2);
        root.addSubModel(parent2);

        checker.check(root);

        // Expected: 1 generic warning + 2 detailed warnings = 3 entries
        assertEquals("Three warnings expected (generic + two details)", 3, checker.capturedWarnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING,
                     checker.capturedWarnings.get(0));

        String detail1 = checker.capturedWarnings.get(1);
        assertTrue(detail1.contains("line 301") && detail1.contains("line 302"));

        String detail2 = checker.capturedWarnings.get(2);
        assertTrue(detail2.contains("line 401") && detail2.contains("line 402"));
    }

    /** 7️⃣ Edge case: parent appender has a {@code null} class name – should be treated as non‑sifting. */
    @Test
    public void testCheck_ParentWithNullClassName_TreatedAsNonSifting() {
        TestableChecker checker = new TestableChecker();

        Model root = new Model();
        root.setLineNumber(500);

        // Parent with explicit null class name (default behaviour of AppenderModel)
        AppenderModel parent = new AppenderModel(); // getClassName() returns null
        parent.setLineNumber(501);
        AppenderModel child = new AppenderModel();
        child.setLineNumber(502);
        parent.addSubModel(child);
        root.addSubModel(parent);

        checker.check(root);

        // Should behave like a normal nested appender
        assertEquals(2, checker.capturedWarnings.size());
        assertEquals(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING,
                     checker.capturedWarnings.get(0));
        assertTrue(checker.capturedWarnings.get(1).contains("line 501") &&
                   checker.capturedWarnings.get(1).contains("line 502"));
    }
}
