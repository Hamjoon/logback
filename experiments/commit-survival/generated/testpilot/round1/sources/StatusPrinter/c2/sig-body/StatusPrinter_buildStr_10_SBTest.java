package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Iterator;

import static org.junit.Assert.*;

public class StatusPrinter_buildStr_10_SBTest {

    @Test
    public void testBuildStr() throws Exception {
        // Ensure the static date formatter is null so no date appears in the output
        Field dfField = StatusPrinter.class.getDeclaredField("cachingDateFormat");
        dfField.setAccessible(true);
        dfField.set(null, null);

        // ----- create child status (leaf) -----
        Status child = Mockito.mock(Status.class);
        Mockito.when(child.hasChildren()).thenReturn(false);
        Mockito.when(child.iterator()).thenReturn(Collections.emptyIterator());
        Mockito.when(child.getThrowable()).thenReturn(null);
        Mockito.when(child.toString()).thenReturn("ChildStatus");

        // ----- create parent status (has a child) -----
        Status parent = Mockito.mock(Status.class);
        Mockito.when(parent.hasChildren()).thenReturn(true);
        Iterator<Status> childIter = Collections.singletonList(child).iterator();
        Mockito.when(parent.iterator()).thenReturn(childIter);
        Mockito.when(parent.getThrowable()).thenReturn(null);
        Mockito.when(parent.toString()).thenReturn("ParentStatus");

        // ----- build the string -----
        StringBuilder sb = new StringBuilder();
        StatusPrinter.buildStr(sb, "", parent);

        // ----- expected output -----
        String expected = ""
                + "+ ParentStatus" + CoreConstants.LINE_SEPARATOR
                + "  |-ChildStatus" + CoreConstants.LINE_SEPARATOR;

        assertEquals("The built status string does not match the expected format.", expected, sb.toString());

        // ----- now test throwable handling -----
        Throwable ex = new RuntimeException("boom");
        Mockito.when(parent.getThrowable()).thenReturn(ex);

        StringBuilder sbWithThrowable = new StringBuilder();
        StatusPrinter.buildStr(sbWithThrowable, "", parent);

        String result = sbWithThrowable.toString();

        // The result must contain the parent line, the exception message and at least one stack trace element
        assertTrue("Result should contain parent status line.", result.contains("+ ParentStatus"));
        assertTrue("Result should contain exception message.", result.contains("java.lang.RuntimeException: boom"));
        // The stack trace lines are appended after the exception message; we just check that a line separator follows it
        assertTrue("Result should contain a line separator after the exception message.",
                result.contains("java.lang.RuntimeException: boom" + CoreConstants.LINE_SEPARATOR));
    }
}
