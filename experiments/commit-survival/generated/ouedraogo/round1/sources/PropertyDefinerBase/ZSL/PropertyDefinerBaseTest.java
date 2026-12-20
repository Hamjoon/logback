package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link PropertyDefinerBase}.
 *
 * The class under test is deliberately tiny – it only supplies a single
 * protected static helper method and inherits the full contract of
 * {@link ContextAwareBase}.  The tests therefore cover:
 *
 * <ul>
 *   <li>Correct conversion of boolean values to {@code "true"} / {@code "false"}.</li>
 *   <li>Visibility and accessibility of the protected static method from the same package.</li>
 *   <li>That a concrete subclass can be instantiated and that the inherited
 *       {@link ContextAwareBase} behaviour works as expected (e.g. {@code setContext}
 *       / {@code getContext} and status handling).</li>
 * </ul>
 *
 * No external mocking frameworks are used for the class under test itself – we
 * only mock the {@link Context} interface to avoid pulling in the full Logback
 * runtime.
 */
public class PropertyDefinerBaseTest {

    /**
     * A minimal concrete implementation of {@link PropertyDefinerBase}
     * required for testing the inherited behaviour.
     */
    private static class DummyPropertyDefiner extends PropertyDefinerBase {
        @Override
        public String getPropertyValue() {
            // simple deterministic value – not used in the current tests
            return "dummy";
        }
    }

    // -----------------------------------------------------------------------
    // Tests for the protected static helper method booleanAsStr(...)
    // -----------------------------------------------------------------------

    @Test
    public void booleanAsStrShouldReturnTrueStringWhenArgumentIsTrue() {
        // direct access is allowed because the test class lives in the same package
        String result = PropertyDefinerBase.booleanAsStr(true);
        assertEquals("true", result);
        // also verify that the returned value is exactly the same instance as Boolean.TRUE.toString()
        assertSame(Boolean.TRUE.toString(), result);
    }

    @Test
    public void booleanAsStrShouldReturnFalseStringWhenArgumentIsFalse() {
        String result = PropertyDefinerBase.booleanAsStr(false);
        assertEquals("false", result);
        assertSame(Boolean.FALSE.toString(), result);
    }

    @Test
    public void booleanAsStrShouldNeverReturnNullOrEmpty() {
        assertNotNull(PropertyDefinerBase.booleanAsStr(true));
        assertNotNull(PropertyDefinerBase.booleanAsStr(false));
        assertFalse(PropertyDefinerBase.booleanAsStr(true).isEmpty());
        assertFalse(PropertyDefinerBase.booleanAsStr(false).isEmpty());
    }

    // -----------------------------------------------------------------------
    // Tests for the inherited ContextAwareBase functionality
    // -----------------------------------------------------------------------

    @Test
    public void concreteSubclassShouldBeInstanceOfContextAwareBaseAndPropertyDefiner() {
        DummyPropertyDefiner definer = new DummyPropertyDefiner();
        assertTrue(definer instanceof ContextAwareBase);
        assertTrue(definer instanceof PropertyDefiner);
    }

    @Test
    public void setContextShouldStoreAndReturnTheSameContextInstance() {
        DummyPropertyDefiner definer = new DummyPropertyDefiner();

        // create a mock Context – we only need identity semantics
        Context mockContext = Mockito.mock(Context.class);
        definer.setContext(mockContext);

        Context retrieved = definer.getContext();
        assertSame("The context retrieved must be the same instance that was set", mockContext, retrieved);
    }

    @Test
    public void addInfoShouldDelegateToStatusManagerWithoutThrowing() {
        DummyPropertyDefiner definer = new DummyPropertyDefiner();

        // Mock a StatusManager and inject it via a mock Context
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        definer.setContext(mockContext);

        // Exercise the addInfo method – we only assert that no exception is thrown
        // and that the underlying StatusManager receives a Status of type INFO.
        definer.addInfo("test info message");

        // Verify that addInfo eventually called addStatus on the mocked manager
        // (ContextAwareBase creates a Status object internally – we only check interaction)
        Mockito.verify(mockStatusManager, Mockito.atLeastOnce()).add(Mockito.argThat(
                status -> status != null && status.getMessage().contains("test info message")
        ));
    }

    @Test
    public void addErrorShouldDelegateToStatusManagerAndPreserveThrowable() {
        DummyPropertyDefiner definer = new DummyPropertyDefiner();

        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        definer.setContext(mockContext);

        RuntimeException ex = new RuntimeException("boom");
        definer.addError("error occurred", ex);

        // Verify that a Status containing the throwable was added
        Mockito.verify(mockStatusManager).add(Mockito.argThat(
                status -> status != null
                        && status.getMessage().contains("error occurred")
                        && status.getThrowableProxy() != null
                        && status.getThrowableProxy().getThrowable() == ex
        ));
    }

    // -----------------------------------------------------------------------
    // Edge‑case verification – calling booleanAsStr via reflection
    // -----------------------------------------------------------------------

    @Test
    public void booleanAsStrShouldBeInvokableViaReflectionEvenWhenDeclaredProtected() throws Exception {
        java.lang.reflect.Method method = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        // The method is protected – make it accessible
        method.setAccessible(true);
        String trueResult = (String) method.invoke(null, true);
        String falseResult = (String) method.invoke(null, false);
        assertThat(trueResult, is("true"));
        assertThat(falseResult, is("false"));
    }
}
