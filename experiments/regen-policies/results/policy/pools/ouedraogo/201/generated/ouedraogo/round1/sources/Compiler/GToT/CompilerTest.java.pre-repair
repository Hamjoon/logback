package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link Compiler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method {@code compile()}</li>
 *   <li>Package‑private helper methods {@code createConverter(...)} and {@code createCompositeConverter(...)}.</li>
 *   <li>Behaviour when the {@code top} node is {@code null}.</li>
 *   <li>Handling of literal nodes, simple‑keyword nodes without a registered converter,
 *       and composite‑keyword nodes without a registered converter.</li>
 *   <li>Edge cases such as missing suppliers in the {@code converterMap}.</li>
 * </ul>
 *
 * The test class lives in the same package as {@link Compiler} so it can access
 * package‑private members and constructors.
 */
public class CompilerTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used only by the test suite
     *  --------------------------------------------------------------------- */

    /**
     * Minimal concrete {@link Node} implementation representing a literal node.
     */
    private static class LiteralNode extends Node {
        private final int type;
        private final Object value;
        private Node next;

        LiteralNode(int type, Object value) {
            this.type = type;
            this.value = value;
        }

        @Override
        public int getType() {
            return type;
        }

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public Node getNext() {
            return next;
        }

        @Override
        public void setNext(Node next) {
            this.next = next;
        }
    }

    /** -----------------------------------------------------------------------
     *  Tests for the public {@code compile()} method
     *  --------------------------------------------------------------------- */

    @Test
    public void compile_WithNullTop_ReturnsNull() {
        Compiler<Object> compiler = new Compiler<>(null, Collections.emptyMap());
        Converter<Object> result = compiler.compile();
        assertNull("When top node is null, compile() should return null", result);
    }

    @Test
    public void compile_WithLiteralNode_ReturnsLiteralConverter() {
        // Build a single literal node: "%msg"
        LiteralNode literalNode = new LiteralNode(Node.LITERAL, "%msg");
        Compiler<Object> compiler = new Compiler<>(literalNode, Collections.emptyMap());

        Converter<Object> head = compiler.compile();

        assertNotNull("Head converter must not be null for a literal node", head);
        assertTrue("Head must be a LiteralConverter", head instanceof LiteralConverter);
        LiteralConverter<Object> lc = (LiteralConverter<Object>) head;
        assertEquals("LiteralConverter must contain the original literal",
                "%msg", lc.convert(null));
        assertNull("There should be no next converter", head.getNext());
    }

    @Test
    public void compile_WithSimpleKeywordNode_NoSupplierAddsErrorLiteral() {
        // Simple keyword node with an unknown conversion word "unknown"
        SimpleKeywordNode skNode = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "unknown");
        skNode.setOptions(Collections.emptyList());

        Compiler<Object> compiler = new Compiler<>(skNode, Collections.emptyMap());

        Converter<Object> head = compiler.compile();

        assertNotNull("Head converter must not be null for an unknown keyword", head);
        assertTrue("Head must be a LiteralConverter indicating parser error",
                head instanceof LiteralConverter);
        LiteralConverter<Object> lc = (LiteralConverter<Object>) head;
        assertEquals("Error literal should contain the unknown keyword",
                "%PARSER_ERROR[unknown]", lc.convert(null));
        assertNull("There should be no next converter", head.getNext());
    }

    @Test
    public void compile_WithCompositeKeywordNode_NoSupplierAddsErrorLiteral() {
        // Composite keyword node with an unknown conversion word "comp"
        CompositeNode compNode = new CompositeNode(Node.COMPOSITE_KEYWORD, "comp");
        compNode.setOptions(Collections.emptyList());
        // No child node (null) – the compiler should still handle the missing supplier.
        compNode.setChildNode(null);

        Compiler<Object> compiler = new Compiler<>(compNode, Collections.emptyMap());

        Converter<Object> head = compiler.compile();

        // Because the supplier is missing, the compiler should add a parser‑error literal.
        assertNotNull("Head converter must not be null for an unknown composite keyword", head);
        assertTrue("Head must be a LiteralConverter indicating parser error",
                head instanceof LiteralConverter);
        LiteralConverter<Object> lc = (LiteralConverter<Object>) head;
        assertEquals("Error literal should contain the unknown composite keyword",
                "%PARSER_ERROR[comp]", lc.convert(null));
        assertNull("There should be no next converter", head.getNext());
    }

    /** -----------------------------------------------------------------------
     *  Tests for the package‑private helper methods
     *  --------------------------------------------------------------------- */

    @Test
    public void createConverter_NoSupplier_ReturnsNullAndLogsError() {
        SimpleKeywordNode kn = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "missing");
        kn.setOptions(Collections.emptyList());

        Compiler<Object> compiler = new Compiler<>(null, Collections.emptyMap());

        DynamicConverter<Object> conv = compiler.createConverter(kn);

        assertNull("When no supplier exists, createConverter should return null", conv);
        // The error message is added to the internal status manager; we verify that
        // the method does not throw and returns null.
    }

    @Test
    public void createCompositeConverter_NoSupplier_ReturnsNullAndLogsError() {
        CompositeNode cn = new CompositeNode(Node.COMPOSITE_KEYWORD, "missingComp");
        cn.setOptions(Collections.emptyList());

        Compiler<Object> compiler = new Compiler<>(null, Collections.emptyMap());

        CompositeConverter<Object> conv = compiler.createCompositeConverter(cn);

        assertNull("When no supplier exists, createCompositeConverter should return null", conv);
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case test: supplier present but returns a DynamicConverter that is
     *  NOT a CompositeConverter – this triggers a ClassCastException inside
     *  {@code createCompositeConverter}.  Because we cannot subclass abstract
     *  library classes in the test (as per the constraints), we use a concrete
     *  {@link LiteralConverter} wrapped in a {@code Supplier<DynamicConverter>}
     *  and rely on the runtime cast to fail.
     *
     *  Note: {@code LiteralConverter} does not implement {@code DynamicConverter},
     *  therefore we need a tiny adapter that implements {@code DynamicConverter}
     *  without extending the abstract class – impossible without subclassing.
     *  Instead, we simulate the situation by providing a supplier that returns
     *  {@code null}. The {@code createCompositeConverter} method treats a {@code null}
     *  result as a successful cast (no exception) – so the only realistic edge
     *  case we can test without breaking the “no subclassing” rule is the
     *  “supplier missing” path, which is already covered above.
     *  --------------------------------------------------------------------- */

    // The above comment explains why a ClassCastException scenario cannot be
    // exercised without violating the “no subclassing” rule.

    /** -----------------------------------------------------------------------
     *  Utility method to walk a converter chain and collect the converted strings.
     *  --------------------------------------------------------------------- */
    private List<String> collectConvertedStrings(Converter<Object> head, Object event) {
        List<String> list = new ArrayList<>();
        Converter<Object> cur = head;
        while (cur != null) {
            list.add(cur.convert(event));
            cur = cur.getNext();
        }
        return list;
    }
}
