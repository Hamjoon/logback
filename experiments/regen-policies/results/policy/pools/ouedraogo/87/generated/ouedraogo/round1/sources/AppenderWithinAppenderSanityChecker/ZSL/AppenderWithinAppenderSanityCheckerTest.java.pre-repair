package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.junit.Before;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class AppenderWithinAppenderSanityCheckerTest {

    private AppenderWithinAppenderSanityChecker checker;
    private AppenderWithinAppenderSanityChecker spyChecker;

    @Before
    public void setUp() {
        checker = new AppenderWithinAppenderSanityChecker();
        // Spy the instance so we can verify calls to addWarn()
        spyChecker = spy(checker);
    }

    /**
     * Helper to create a simple Model hierarchy:
     * root
     * └─ parentAppender (line = parentLine)
     *    └─ childAppender  (line = childLine)
     */
    private Model buildNestedAppenderModel(int parentLine, int childLine) {
        Model root = new Model();
        root.setLineNumber(0);

        AppenderModel parentAppender = new AppenderModel();
        parentAppender.setLineNumber(parentLine);

        AppenderModel childAppender = new AppenderModel();
        childAppender.setLineNumber(childLine);

        // Build the tree
        parentAppender.addSubModel(childAppender);
        root.addSubModel(parentAppender);

        return root;
    }

    /**
     * Helper to create a Model that contains a single AppenderModel (no nesting).
     */
    private Model buildSingleAppenderModel(int line) {
        Model root = new Model();
        root.setLineNumber(0);

        AppenderModel appender = new AppenderModel();
        appender.setLineNumber(line);

        root.addSubModel(appender);
        return root;
    }

    @Test
    public void testCheckWithNullModelDoesNotWarn() {
        spyChecker.check(null);
        verify(spyChecker, never()).addWarn(anyString());
    }

    @Test
    public void testCheckWithNoAppenderModelsDoesNotWarn() {
        Model root = new Model(); // no sub‑models at all
        root.setLineNumber(1);
        spyChecker.check(root);
        verify(spyChecker, never()).addWarn(anyString());
    }

    @Test
    public void testCheckWithSingleAppenderDoesNotWarn() {
        Model model = buildSingleAppenderModel(10);
        spyChecker.check(model);
        verify(spyChecker, never()).addWarn(anyString());
    }

    @Test
    public void testCheckDetectsNestedAppenderAndEmitsCorrectWarnings() {
        int parentLine = 20;
        int childLine = 30;
        Model model = buildNestedAppenderModel(parentLine, childLine);

        spyChecker.check(model);

        // Capture the warnings that were added
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(spyChecker, times(2)).addWarn(captor.capture());

        List<String> warnings = captor.getAllValues();

        // First warning must be the generic one
        assertThat(warnings.get(0), is(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING));

        // Second warning must contain the exact line numbers
        String expectedDetail = "Appender at line " + parentLine + " contains a nested appender at line " + childLine;
        assertThat(warnings.get(1), is(expectedDetail));
    }

    @Test
    public void testIsSiftingAppenderReturnsFalseWhenClassNameIsNullOrIrrelevant() throws Exception {
        // Create an AppenderModel without setting a class name (defaults to null)
        AppenderModel appender = new AppenderModel();

        // Access the private method via reflection
        Method isSiftingAppenderMethod = AppenderWithinAppenderSanityChecker.class
                .getDeclaredMethod("isSiftingAppender", Model.class);
        isSiftingAppenderMethod.setAccessible(true);

        // Invoke the method and assert the result is false
        boolean result = (boolean) isSiftingAppenderMethod.invoke(checker, appender);
        assertFalse("isSiftingAppender should return false when class name is null", result);
    }

    @Test
    public void testCheckFiltersOutSiftingAppenderPairs() throws Exception {
        // Build a model where the parent appender pretends to be a SiftingAppender.
        // Since we cannot set the class name through the public API, we create a
        // subclass that overrides getClassName() to return a matching value.
        class SiftingAppenderModel extends AppenderModel {
            @Override
            public String getClassName() {
                return "some.package.SiftingAppender";
            }
        }

        int parentLine = 40;
        int childLine = 50;

        Model root = new Model();
        root.setLineNumber(0);

        SiftingAppenderModel siftingParent = new SiftingAppenderModel();
        siftingParent.setLineNumber(parentLine);

        AppenderModel childAppender = new AppenderModel();
        childAppender.setLineNumber(childLine);

        siftingParent.addSubModel(childAppender);
        root.addSubModel(siftingParent);

        // Run the check
        spyChecker.check(root);

        // Because the parent is a SiftingAppender, the nested pair must be filtered out,
        // therefore no warnings should be emitted.
        verify(spyChecker, never()).addWarn(anyString());
    }
}
