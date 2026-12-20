package ch.qos.logback.core.joran.sanity;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderWithinAppenderSanityChecker}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic behaviour with {@code null} or non‑appender models.</li>
 *   <li>Detection of nested appenders and the emission of the correct warning messages.</li>
 *   <li>Filtering of nested {@code SiftingAppender} instances.</li>
 *   <li>Multiple nested appenders handling.</li>
 * </ul>
 *
 * The test class uses a {@link Mockito#spy(Object)} on the checker so that calls to
 * {@link ContextAwareBase#addWarn(String)} can be verified without needing to inspect the
 * internal {@code StatusManager}.
 */
public class AppenderWithinAppenderSanityCheckerTest {

    /**
     * Helper that creates a plain {@link AppenderModel}, sets its line number
     * and returns it.
     */
    private AppenderModel createAppender(int lineNumber) {
        AppenderModel am = new AppenderModel();
        am.setLineNumber(lineNumber);
        return am;
    }

    /**
     * Helper that creates a synthetic “SiftingAppender” – a subclass of
     * {@link AppenderModel} whose {@code getClassName()} returns a value that
     * contains “SiftingAppender”.  This allows us to test the filtering logic
     * without needing the real class from Logback.
     */
    private static class FakeSiftingAppender extends AppenderModel {
        @Override
        public String getClassName() {
            return "org.example.FakeSiftingAppender";
        }
    }

    private AppenderModel createSiftingAppender(int lineNumber) {
        FakeSiftingAppender sa = new FakeSiftingAppender();
        sa.setLineNumber(lineNumber);
        return sa;
    }

    /**
     * Test that {@code check(null)} does nothing – no warning should be emitted.
     */
    @Test
    public void testCheckWithNullModel() {
        AppenderWithinAppenderSanityChecker checker = Mockito.spy(new AppenderWithinAppenderSanityChecker());

        checker.check(null);

        // No warning should be added.
        verify(checker, never()).addWarn(anyString());
    }

    /**
     * Test that a model containing no {@link AppenderModel} results in no warnings.
     */
    @Test
    public void testCheckWithModelWithoutAppenders() {
        AppenderWithinAppenderSanityChecker checker = Mockito.spy(new AppenderWithinAppenderSanityChecker());

        Model root = new Model();
        root.setLineNumber(100);
        // add a generic sub‑model (not an AppenderModel)
        Model sub = new Model();
        sub.setLineNumber(101);
        root.addSubModel(sub);

        checker.check(root);

        verify(checker, never()).addWarn(anyString());
    }

    /**
     * Test that a simple parent‑child appender pair triggers the generic warning
     * and the specific line‑number warning.
     */
    @Test
    public void testCheckDetectsNestedAppender() {
        AppenderWithinAppenderSanityChecker checker = Mockito.spy(new AppenderWithinAppenderSanityChecker());

        // parent appender at line 10
        AppenderModel parent = createAppender(10);
        // child (nested) appender at line 20
        AppenderModel child = createAppender(20);
        parent.addSubModel(child);

        // root model that holds the parent appender
        Model root = new Model();
        root.addSubModel(parent);

        checker.check(root);

        // Expect two warnings: the generic one and the detailed line‑number warning.
        verify(checker, times(2)).addWarn(anyString());

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(checker, times(2)).addWarn(captor.capture());

        // The first warning must be the constant generic warning.
        assertThat(captor.getAllValues().get(0), is(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING));

        // The second warning must contain both line numbers.
        String detailed = captor.getAllValues().get(1);
        assertThat(detailed, containsString("Appender at line 10"));
        assertThat(detailed, containsString("contains a nested appender at line 20"));
    }

    /**
     * Verify that a nested appender whose class name contains “SiftingAppender”
     * is filtered out and therefore produces **no** warnings.
     */
    @Test
    public void testCheckFiltersSiftingAppender() {
        AppenderWithinAppenderSanityChecker checker = Mockito.spy(new AppenderWithinAppenderSanityChecker());

        // Parent is a regular appender (line 30)
        AppenderModel parent = createAppender(30);
        // Child is a fake sifting appender (line 40)
        AppenderModel siftingChild = createSiftingAppender(40);
        parent.addSubModel(siftingChild);

        Model root = new Model();
        root.addSubModel(parent);

        checker.check(root);

        // Because the nested appender is a SiftingAppender, the pair is filtered out.
        // Hence **no** warning should be emitted.
        verify(checker, never()).addWarn(anyString());
    }

    /**
     * Test a more complex hierarchy: one parent appender with two nested
     * non‑sifting appenders.  The checker should emit one generic warning and
     * two detailed warnings (one per nested pair).
     */
    @Test
    public void testCheckMultipleNestedAppenders() {
        AppenderWithinAppenderSanityChecker checker = Mockito.spy(new AppenderWithinAppenderSanityChecker());

        AppenderModel parent = createAppender(1);
        AppenderModel child1 = createAppender(2);
        AppenderModel child2 = createAppender(3);

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        Model root = new Model();
        root.addSubModel(parent);

        checker.check(root);

        // 1 generic + 2 detailed = 3 warnings
        verify(checker, times(3)).addWarn(anyString());

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(checker, times(3)).addWarn(captor.capture());

        // First warning – generic constant
        assertThat(captor.getAllValues().get(0), is(AppenderWithinAppenderSanityChecker.NESTED_APPENDERS_WARNING));

        // Remaining warnings – each must contain the correct line numbers
        String msg1 = captor.getAllValues().get(1);
        String msg2 = captor.getAllValues().get(2);
        assertThat(msg1, both(containsString("Appender at line 1")).and(containsString("line 2")));
        assertThat(msg2, both(containsString("Appender at line 1")).and(containsString("line 3")));
    }
}
