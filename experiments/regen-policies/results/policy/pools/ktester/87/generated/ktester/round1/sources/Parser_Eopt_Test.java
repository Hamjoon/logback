package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Parser_Eopt_Test {

    /**
     * Helper pattern that yields at least one token (a literal).
     */
    private static final String SIMPLE_PATTERN = "hello";

    /**
     * When the parser's token stream is exhausted {@code getCurentToken()} returns {@code null}
     * and {@code Eopt()} must return {@code null}.
     */
    @Test
    void testEoptReturnsNullWhenNoCurrentToken() throws Exception {
        // Create a Parser instance and override getCurentToken() to simulate an empty stream.
        Parser<Object> parser = new Parser<>(SIMPLE_PATTERN) {

            @Override
            Token getCurentToken() {
                // simulate end‑of‑input
                return null;
            }
        };
        // Call the package‑private method directly (same package).
        Node result = parser.Eopt();
        assertNull(result, "Eopt() should return null when there is no current token");
    }

    /**
     * When a token is present {@code Eopt()} should delegate to {@code E()} and return the node
     * produced by {@code E()}.
     */
    @Test
    void testEoptDelegatesToEWhenTokenExists() throws Exception {
        // Normal parser that will have a non‑null current token.
        Parser<Object> realParser = new Parser<>(SIMPLE_PATTERN);
        // Spy the parser so we can stub the E() method while keeping the rest of the logic intact.
        Parser<Object> parserSpy = spy(realParser);
        // Prepare a dummy node that E() will return.
        Node dummyNode = new Node(Node.LITERAL, "dummy");
        // Stub the E() method.
        doReturn(dummyNode).when(parserSpy).E();
        // Invoke Eopt().
        Node result = parserSpy.Eopt();
        // Verify that the result is exactly the stubbed node.
        assertSame(dummyNode, result, "Eopt() should return the node produced by E()");
    }

    /**
     * When the parser's token stream is exhausted {@code getCurentToken()} returns {@code null}
     * and {@code Eopt()} must return {@code null}.
     */
    @Test
    void test_Eopt_returnsNullWhenNoToken() throws Exception {
        // Override getCurentToken() to simulate an empty token list.
        Parser<Object> parser = new Parser<>(SIMPLE_PATTERN) {

            @Override
            Token getCurentToken() {
                // end‑of‑input
                return null;
            }
        };
        Node result = parser.Eopt();
        assertNull(result, "Eopt() should return null when there is no current token");
    }

    /**
     * When a token is present {@code Eopt()} should delegate to {@code E()} and return the node
     * produced by {@code E()}.
     */
    @Test
    void test_Eopt_delegatesToEWhenTokenExists() throws Exception {
        // Real parser that will have a non‑null current token.
        Parser<Object> realParser = new Parser<>(SIMPLE_PATTERN);
        // Spy so we can stub the E() method while keeping the rest of the logic intact.
        Parser<Object> parserSpy = spy(realParser);
        // Dummy node that the stubbed E() will return.
        Node dummyNode = new Node(Node.LITERAL, "dummy");
        // Stub E() to return the dummy node.
        doReturn(dummyNode).when(parserSpy).E();
        Node result = parserSpy.Eopt();
        assertSame(dummyNode, result, "Eopt() should return the node produced by E()");
    }

    /**
     * When a token is present but {@code E()} throws a {@link ScanException},
     * {@code Eopt()} must propagate that exception unchanged.
     */
    @Test
    void test_Eopt_propagatesScanExceptionFromE() throws Exception {
        // Use a real parser so that getCurentToken() returns a non‑null token.
        Parser<Object> realParser = new Parser<>(SIMPLE_PATTERN);
        Parser<Object> parserSpy = spy(realParser);
        // Force E() to throw ScanException.
        ScanException scanEx = new ScanException("forced for test");
        doThrow(scanEx).when(parserSpy).E();
        // Verify that the exception propagates.
        ScanException thrown = assertThrows(ScanException.class, parserSpy::Eopt, "Eopt() should propagate ScanException thrown by E()");
        assertSame(scanEx, thrown, "The propagated ScanException should be the original instance");
    }

    /**
     * If {@code getCurentToken()} throws a runtime exception (e.g. {@link NullPointerException}),
     * {@code Eopt()} does not catch it and the exception should propagate.
     */
    @Test
    void test_Eopt_unexpectedRuntimeException() throws Exception {
        // Override getCurentToken() to throw NPE, simulating a corrupted internal state.
        Parser<Object> parser = new Parser<>(SIMPLE_PATTERN) {

            @Override
            Token getCurentToken() {
                throw new NullPointerException("simulated NPE");
            }
        };
        NullPointerException thrown = assertThrows(NullPointerException.class, parser::Eopt, "Eopt() should propagate NullPointerException from getCurentToken()");
        assertEquals("simulated NPE", thrown.getMessage(), "Exception message should match the simulated cause");
    }
}
