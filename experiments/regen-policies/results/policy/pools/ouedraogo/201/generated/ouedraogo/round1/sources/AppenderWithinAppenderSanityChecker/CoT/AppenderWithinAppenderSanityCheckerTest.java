package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderWithinAppenderSanityCheckerTest {

    /** Helper subclass that allows us to control the value returned by getClassName(). */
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

    /** -----------------------------------------------------------------
     *  1. Public method extraction
     *  -----------------------------------------------------------------
     *
     *  The class under test declares the following public members:
     *
     *   - static public String NESTED_APPENDERS_WARNING
     *   - public void check(Model model)
     *
     *  (All other public methods are inherited from ContextAwareBase or
     *   defined in the SanityChecker interface and are not the focus of
     *   these tests.)
     */
    
    /** -----------------------------------------------------------------
     *  2. Basic functionality tests
     *  -----------------------------------------------------------------
     */

    @Test
    public void testCheck_NullModel_NoWarning() {
        AppenderWithinAppenderSanityChecker checker = new AppenderWithinAppenderSanityChecker();
        AppenderWithinAppenderSanityChecker spyChecker = Mockito.spy(checker);

        spyChecker.check(null);

        // No warning should be issued
        verify(spyChecker, never()).addWarn(anyString());
    }

    @Test
    public void testCheck_NoAppenderModels_NoWarning() {
        // Root model without any AppenderModel sub‑models
        Model root = new Model();
        root.setLineNumber(10);
        AppenderWithinAppenderSanityChecker checker = new AppenderWithinAppenderSanityChecker();
        AppenderWithinAppenderSanityChecker spyChecker = Mockito.spy(checker);

        spyChecker.check(root);

        verify(spyChecker, never()).addWarn(anyString());
    }

    @Test
    public void testCheck_SingleAppender_NoNested_NoWarning() {
        Model root = new Model();
        root.setLineNumber(1);

        AppenderModel appender = new AppenderModel();
        appender.setLineNumber(2);
        root.addSubModel(appender);

        AppenderWithinAppenderSanityChecker checker = new AppenderWithinAppenderSanityChecker();
        AppenderWithinAppenderSanityChecker spyChecker = Mockito.spy(checker);

        spyChecker.check(root);

        // Only the top‑level appender exists – no nested pair → no warning
        verify(spyChecker, never()).addWarn(anyString());
    }

    @Test
    public void testCheck_NestedAppender_NonSifting_Warns() {
        // Build hierarchy: root -> parentAppender -> childAppender
        Model root = new Model();
        root.setLineNumber(100);

        AppenderModel parent = new AppenderModel();
        parent.setLineNumber(101);
        root.addSubModel(parent);

        AppenderModel child = new AppenderModel();
        child.setLineNumber(102);
        parent.addSubModel(child);

        AppenderWithinAppenderSanityChecker checker = new AppenderWithinAppenderSanityChecker();
        AppenderWithinAppenderSanityChecker spyChecker = Mockito.spy(checker);

        spyChecker.check(root);

        // Expect the generic warning + a line‑number specific warning
        verify(spyChecker, times(1)).addWarn(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
        verify(spyChecker, times(1)).addWarn(
                "Appender at line 101 contains a nested appender at line 102");
    }

    /** -----------------------------------------------------------------
     *  3. Edge‑case / exception handling tests
     *  -----------------------------------------------------------------
     */

    @Test
    public void testCheck_NestedAppender_IsSiftingAppender_NoWarning() {
        // Parent appender is normal, child is a SiftingAppender (should be filtered)
        Model root = new Model();
        root.setLineNumber(200);

        AppenderModel parent = new AppenderModel();
        parent.setLineNumber(201);
        root.addSubModel(parent);

        // Use the helper subclass to return a class name containing "SiftingAppender"
        TestAppenderModel siftingChild = new TestAppenderModel("com.example.SiftingAppender");
        siftingChild.setLineNumber(202);
        parent.addSubModel(siftingChild);

        AppenderWithinAppenderSanityChecker checker = new AppenderWithinAppenderSanityChecker();
        AppenderWithinAppenderSanityChecker spyChecker = Mockito.spy(checker);

        spyChecker.check(root);

        // Because the nested appender is a SiftingAppender, it must be ignored
        verify(spyChecker, never()).addWarn(anyString());
    }

    @Test
    public void testCheck_NestedAppender_ClassNameNull_NoWarning() {
        // Child appender with a null class name (isSiftingAppender returns false)
        // but we still expect a warning because null does NOT indicate a sifting appender.
        // This test confirms that a null class name does NOT cause a false‑positive filter.
        Model root = new Model();
        root.setLineNumber(300);

        AppenderModel parent = new AppenderModel();
        parent.setLineNumber(301);
        root.addSubModel(parent);

        // Create a subclass that returns null for getClassName()
        TestAppenderModel nullClassAppender = new TestAppenderModel(null);
        nullClassAppender.setLineNumber(302);
        parent.addSubModel(nullClassAppender);

        AppenderWithinAppenderSanityChecker checker = new AppenderWithinAppenderSanityChecker();
        AppenderWithinAppenderSanityChecker spyChecker = Mockito.spy(checker);

        spyChecker.check(root);

        // The null class name should *not* be treated as a SiftingAppender,
        // therefore a warning must be emitted.
        verify(spyChecker, times(1)).addWarn(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
        verify(spyChecker, times(1)).addWarn(
                "Appender at line 301 contains a nested appender at line 302");
    }

    @Test
    public void testCheck_MultipleNestedAppenders_AllReported() {
        // Build a model with two parent appenders, each containing a child appender.
        Model root = new Model();
        root.setLineNumber(400);

        // First pair
        AppenderModel parent1 = new AppenderModel();
        parent1.setLineNumber(401);
        AppenderModel child1 = new AppenderModel();
        child1.setLineNumber(402);
        parent1.addSubModel(child1);
        root.addSubModel(parent1);

        // Second pair
        AppenderModel parent2 = new AppenderModel();
        parent2.setLineNumber(403);
        AppenderModel child2 = new AppenderModel();
        child2.setLineNumber(404);
        parent2.addSubModel(child2);
        root.addSubModel(parent2);

        AppenderWithinAppenderSanityChecker checker = new AppenderWithinAppenderSanityChecker();
        AppenderWithinAppenderSanityChecker spyChecker = Mockito.spy(checker);

        spyChecker.check(root);

        // One generic warning + two detailed warnings
        verify(spyChecker, times(1)).addWarn(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING);
        verify(spyChecker, times(1)).addWarn(
                "Appender at line 401 contains a nested appender at line 402");
        verify(spyChecker, times(1)).addWarn(
                "Appender at line 403 contains a nested appender at line 404");
    }

    /** -----------------------------------------------------------------
     *  4. Public method signature list (as a comment for documentation)
     *  -----------------------------------------------------------------
     *
     *  public static String NESTED_APPENDERS_WARNING
     *  public void check(Model model)
     *
     *  (Inherited public methods from ContextAwareBase are not listed here
     *   because they are not part of the class‑under‑test's own API.)
     */
}
