package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link DynamicConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Life‑cycle handling (start, stop, isStarted)</li>
 *   <li>Option list handling (setOptionList, getFirstOption, getOptionList)</li>
 *   <li>ContextAware delegation (setContext, getContext, addInfo, addWarn, addError, addStatus)</li>
 * </ul>
 *
 * Because {@code DynamicConverter} is abstract we provide a minimal concrete
 * subclass that implements the abstract {@code convert} method.
 */
public class DynamicConverterTest {

    /** Simple concrete implementation used only for testing. */
    private static class TestDynamicConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            // trivial conversion – just return the supplied string
            return event;
        }
    }

    private TestDynamicConverter converter;

    @Before
    public void setUp() {
        converter = new TestDynamicConverter();
    }

    /* --------------------------------------------------------------------- */
    /*  Life‑cycle tests                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void startShouldMarkConverterAsStarted() {
        assertFalse("Initially not started", converter.isStarted());
        converter.start();
        assertTrue("After start() it must be started", converter.isStarted());
    }

    @Test
    public void stopShouldMarkConverterAsStopped() {
        converter.start(); // ensure it is started first
        assertTrue(converter.isStarted());
        converter.stop();
        assertFalse("After stop() it must not be started", converter.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  Option handling tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void getFirstOptionReturnsNullWhenOptionListIsNull() {
        converter.setOptionList(null);
        assertNull("First option must be null when option list is null",
                converter.getFirstOption());
    }

    @Test
    public void getFirstOptionReturnsNullWhenOptionListIsEmpty() {
        converter.setOptionList(java.util.Collections.emptyList());
        assertNull("First option must be null when option list is empty",
                converter.getFirstOption());
    }

    @Test
    public void getFirstOptionReturnsFirstElementWhenListHasElements() {
        java.util.List<String> opts = java.util.Arrays.asList("first", "second", "third");
        converter.setOptionList(opts);
        assertEquals("first", converter.getFirstOption());
    }

    @Test
    public void getOptionListReturnsExactReferenceProvided() {
        java.util.List<String> opts = new java.util.ArrayList<>();
        opts.add("alpha");
        converter.setOptionList(opts);
        assertSame("Returned list must be the same instance that was set",
                opts, converter.getOptionList());
    }

    /* --------------------------------------------------------------------- */
    /*  ContextAware delegation tests                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void setContextAndGetContextDelegateCorrectly() {
        Context mockContext = mock(Context.class);
        converter.setContext(mockContext);
        assertSame("getContext() must return the Context that was set",
                mockContext, converter.getContext());
    }

    @Test
    public void addInfoDelegatesToContextAwareBaseWithoutException() {
        // Using a mock Context just to ensure no NPE occurs inside ContextAwareBase
        Context mockContext = mock(Context.class);
        converter.setContext(mockContext);

        // No exception should be thrown
        converter.addInfo("info message");
        converter.addInfo("info with throwable", new RuntimeException("test"));
    }

    @Test
    public void addWarnDelegatesToContextAwareBaseWithoutException() {
        Context mockContext = mock(Context.class);
        converter.setContext(mockContext);

        converter.addWarn("warning message");
        converter.addWarn("warning with throwable", new IllegalStateException("test"));
    }

    @Test
    public void addErrorDelegatesToContextAwareBaseWithoutException() {
        Context mockContext = mock(Context.class);
        converter.setContext(mockContext);

        converter.addError("error message");
        converter.addError("error with throwable", new NullPointerException("test"));
    }

    @Test
    public void addStatusDelegatesToContextAwareBaseWithoutException() {
        Context mockContext = mock(Context.class);
        // The StatusManager is not needed for the test – we only verify that the call does not explode.
        converter.setContext(mockContext);

        Status mockStatus = mock(Status.class);
        converter.addStatus(mockStatus);
        // Verify that the underlying ContextAwareBase called addStatus on the supplied Status object.
        // Since ContextAwareBase simply forwards the call, we can only verify that no exception occurs.
        // (No direct observable state is exposed.)
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity check – write method inherited from FormattingConverter */
    /* --------------------------------------------------------------------- */

    @Test
    public void writeAppendsConvertedStringToStringBuilder() {
        StringBuilder sb = new StringBuilder();
        String event = "sample-event";
        // FormattingConverter implements write(StringBuilder, E) which calls convert(E) and appends the result.
        converter.write(sb, event);
        assertThat(sb.toString(), is(event));
    }
}
