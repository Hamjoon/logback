package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link Parser#E()}.
 *
 * The method under test is:
 *
 * <pre>
 * Node E() throws ScanException {
 *     Node t = T();
 *     if (t == null) {
 *         return null;
 *     }
 *     Node eOpt = Eopt();
 *     if (eOpt != null) {
 *         t.setNext(eOpt);
 *     }
 *     return t;
 * }
 * </pre>
 *
 * The test covers the three logical branches:
 * <ul>
 *   <li>T() returns {@code null} → {@code E()} returns {@code null}.</li>
 *   <li>T() returns a node and Eopt() returns {@code null} → the node is returned unchanged.</li>
 *   <li>T() returns a node and Eopt() returns another node → the first node's {@code setNext}
 *       is invoked with the second node and the first node is returned.</li>
 * </ul>
 */
public class Parser_E_3_SBTest {

    @Test
    public void testE() throws ScanException {
        // -----------------------------------------------------------------
        // 1) T() returns null → E() must return null and never call Eopt()
        // -----------------------------------------------------------------
        Parser parserNullT = Mockito.spy(new Parser(""));
        // stub protected T() to return null
        doReturn(null).when(parserNullT).T();

        Parser.Node resultNullT = parserNullT.E();
        assertNull("When T() returns null, E() should return null", resultNullT);
        // verify that Eopt() was never invoked
        verify(parserNullT, never()).Eopt();

        // -----------------------------------------------------------------
        // 2) T() returns a node, Eopt() returns null → node returned unchanged
        // -----------------------------------------------------------------
        Parser parserNoEopt = Mockito.spy(new Parser(""));
        Parser.Node tNodeOnly = mock(Parser.Node.class);
        doReturn(tNodeOnly).when(parserNoEopt).T();
        doReturn(null).when(parserNoEopt).Eopt();

        Parser.Node resultNoEopt = parserNoEopt.E();
        assertSame("When Eopt() returns null, E() should return the node from T()", tNodeOnly, resultNoEopt);
        // setNext must not be called because eOpt is null
        verify(tNodeOnly, never()).setNext(any());

        // -----------------------------------------------------------------
        // 3) T() returns a node, Eopt() returns another node → setNext called
        // -----------------------------------------------------------------
        Parser parserWithEopt = Mockito.spy(new Parser(""));
        Parser.Node tNode = mock(Parser.Node.class);
        Parser.Node eNode = mock(Parser.Node.class);
        doReturn(tNode).when(parserWithEopt).T();
        doReturn(eNode).when(parserWithEopt).Eopt();

        Parser.Node resultWithEopt = parserWithEopt.E();
        assertSame("E() should return the node produced by T()", tNode, resultWithEopt);
        // verify that setNext was invoked exactly once with eNode
        verify(tNode, times(1)).setNext(eNode);
        // no further interactions on the nodes
        verifyNoMoreInteractions(tNode, eNode);
    }
}
