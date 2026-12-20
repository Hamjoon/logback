package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil}.
 *
 * The tests use real Logback classes (e.g. {@link LiteralConverter},
 * {@link CompositeConverter}, {@link DynamicConverter}) and Mockito spies
 * to verify that lifecycle methods are invoked. No custom subclasses of
 * Logback's abstract classes or interfaces are created.
 */
public class ConverterUtilTest {

    /**
     * Helper that creates a simple {@link LiteralConverter} with a given name.
     */
    private static LiteralConverter<String> newLiteral(String name) {
        LiteralConverter<String> c = new LiteralConverter<>();
        c.setName(name);
        return c;
    }

    /**
     * Helper that creates a {@link CompositeConverter} whose child is the
     * supplied converter.
     */
    private static CompositeConverter<String> newComposite(Converter<String> child) {
        CompositeConverter<String> c = new CompositeConverter<>();
        // CompositeConverter exposes the protected field 'childConverter' via the
        // protected setter in the real library; we use reflection because the
        // field is package‑private in the source we have.
        try {
            java.lang.reflect.Field f = CompositeConverter.class.getDeclaredField("childConverter");
            f.setAccessible(true);
            f.set(c, child);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return c;
    }

    /**
     * Helper that creates a {@link DynamicConverter} instance.
     */
    private static DynamicConverter<String> newDynamic() {
        return new DynamicConverter<String>() {
            @Override
            public String convert(String event) {
                return event;
            }
        };
    }

    @Test
    public void testStartConverters_SimpleChain() {
        // Build a chain: Literal -> Dynamic -> Composite(child=Literal)
        LiteralConverter<String> leaf = newLiteral("leaf");
        DynamicConverter<String> dyn = newDynamic();
        CompositeConverter<String> comp = newComposite(newLiteral("compChild"));

        // link them
        leaf.setNext(dyn);
        dyn.setNext(comp);

        // Spy on the converters that have a start() method
        LiteralConverter<String> leafSpy = Mockito.spy(leaf);
        DynamicConverter<String> dynSpy = Mockito.spy(dyn);
        CompositeConverter<String> compSpy = Mockito.spy(comp);

        // Re‑wire the chain with the spies
        leafSpy.setNext(dynSpy);
        dynSpy.setNext(compSpy);

        // Execute the utility method
        ConverterUtil.startConverters(leafSpy);

        // Verify that start() was called exactly once on each start‑able converter
        Mockito.verify(leafSpy, Mockito.times(1)).start(); // LiteralConverter extends DynamicConverter
        Mockito.verify(dynSpy, Mockito.times(1)).start();
        Mockito.verify(compSpy, Mockito.times(1)).start();

        // Verify that the child of the composite also had start() invoked
        // The child is a LiteralConverter (which also extends DynamicConverter)
        // Retrieve the child via reflection again
        try {
            java.lang.reflect.Field f = CompositeConverter.class.getDeclaredField("childConverter");
            f.setAccessible(true);
            Object child = f.get(compSpy);
            assertThat(child, instanceOf(LiteralConverter.class));
            // Spy on the child to verify start()
            LiteralConverter<String> childSpy = Mockito.spy((LiteralConverter<String>) child);
            // replace the child with the spy
            f.set(compSpy, childSpy);
            // start again (should be idempotent)
            ConverterUtil.startConverters(leafSpy);
            Mockito.verify(childSpy, Mockito.times(1)).start();
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testStartConverters_NullHeadDoesNothing() {
        // Should not throw any exception
        ConverterUtil.startConverters(null);
    }

    @Test
    public void testFindTail_MultipleElements() {
        LiteralConverter<String> c1 = newLiteral("c1");
        LiteralConverter<String> c2 = newLiteral("c2");
        LiteralConverter<String> c3 = newLiteral("c3");

        c1.setNext(c2);
        c2.setNext(c3);

        Converter<String> tail = ConverterUtil.findTail(c1);
        assertSame("Tail should be the last element in the chain", c3, tail);
    }

    @Test
    public void testFindTail_SingleElement() {
        LiteralConverter<String> only = newLiteral("only");
        Converter<String> tail = ConverterUtil.findTail(only);
        assertSame(only, tail);
    }

    @Test
    public void testFindTail_NullHeadReturnsNull() {
        assertNull(ConverterUtil.findTail(null));
    }

    @Test
    public void testSetContextForConverters_SimpleChain() {
        // Use a real Context implementation
        Context ctx = new ContextBase();
        ctx.setName("testContext");

        // Build a chain with different concrete converters
        LiteralConverter<String> leaf = newLiteral("leaf");
        DynamicConverter<String> dyn = newDynamic();
        CompositeConverter<String> comp = newComposite(newLiteral("compChild"));

        leaf.setNext(dyn);
        dyn.setNext(comp);

        // Before calling the util method, getContext() should be null
        assertNull(((ContextAware) leaf).getContext());
        assertNull(((ContextAware) dyn).getContext());
        assertNull(((ContextAware) comp).getContext());

        // Apply the context recursively
        ConverterUtil.setContextForConverters(ctx, leaf);

        // All converters (including the composite's child) must now hold the context
        assertSame(ctx, ((ContextAware) leaf).getContext());
        assertSame(ctx, ((ContextAware) dyn).getContext());
        assertSame(ctx, ((ContextAware) comp).getContext());

        // Verify the composite's child also received the context
        try {
            java.lang.reflect.Field f = CompositeConverter.class.getDeclaredField("childConverter");
            f.setAccessible(true);
            Object child = f.get(comp);
            assertThat(child, instanceOf(ContextAware.class));
            assertSame(ctx, ((ContextAware) child).getContext());
        } catch (Exception e) {
            fail("Reflection failed while checking composite child: " + e);
        }
    }

    @Test
    public void testSetContextForConverters_NullHeadDoesNothing() {
        Context ctx = new ContextBase();
        // Should not throw
        ConverterUtil.setContextForConverters(ctx, null);
    }

    @Test
    public void testSetContextForConverters_NullContextDoesNotThrow() {
        LiteralConverter<String> leaf = newLiteral("leaf");
        // Passing null context is allowed; the method should simply skip the setContext call
        ConverterUtil.setContextForConverters(null, leaf);
        // The leaf's context should remain null
        assertNull(((ContextAware) leaf).getContext());
    }
}
