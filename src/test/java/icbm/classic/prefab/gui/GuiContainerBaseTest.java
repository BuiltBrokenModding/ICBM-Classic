package icbm.classic.prefab.gui;

import net.minecraft.client.gui.widget.Widget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class GuiContainerBaseTest {

    @Test
    void ticksOnlyChildrenThatImplementTickingWidget() {
        final TestScreen screen = new TestScreen();
        final CountingWidget tickingWidget = new CountingWidget();
        final PlainWidget plainWidget = new PlainWidget();
        screen.add(tickingWidget);
        screen.add(plainWidget);

        screen.updateWidgets();

        assertEquals(1, tickingWidget.updates);
        assertEquals(0, plainWidget.updates);
    }

    @Test
    void renderCallsParentRendererAndHoveredItemTooltipHook() throws IOException, NoSuchMethodException {
        GuiContainerBase.class.getDeclaredMethod("render", int.class, int.class, float.class);

        final boolean[] invokesParentRenderer = { false };
        final boolean[] invokesTooltipHook = { false };
        try (InputStream classBytes = GuiContainerBase.class.getResourceAsStream("GuiContainerBase.class")) {
            assertNotNull(classBytes);
            new ClassReader(classBytes).accept(new ClassVisitor(Opcodes.ASM5) {
                @Override
                public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                    if (!"render".equals(name) || !"(IIF)V".equals(descriptor)) {
                        return null;
                    }
                    return new MethodVisitor(Opcodes.ASM5) {
                        @Override
                        public void visitMethodInsn(int opcode, String owner, String methodName, String methodDescriptor, boolean isInterface) {
                            if ("net/minecraft/client/gui/screen/inventory/ContainerScreen".equals(owner)
                                && "render".equals(methodName) && "(IIF)V".equals(methodDescriptor)) {
                                invokesParentRenderer[0] = true;
                            }
                            if ("renderHoveredToolTip".equals(methodName) && "(II)V".equals(methodDescriptor)) {
                                invokesTooltipHook[0] = true;
                            }
                        }
                    };
                }
            }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        }

        assertTrue(invokesParentRenderer[0]);
        assertTrue(invokesTooltipHook[0]);
    }

    private static final class TestScreen extends GuiContainerBase<Container> {
        private TestScreen() {
            super(mock(Container.class), mock(PlayerInventory.class), new StringTextComponent("title"));
        }

        @Override
        public ResourceLocation getBackground() {
            return null;
        }

        private void add(Widget widget) {
            children.add(widget);
        }
    }

    private static final class CountingWidget extends Widget implements ITickingWidget {
        private int updates;

        private CountingWidget() {
            super(0, 0, 10, 10, "");
        }

        @Override
        public void update() {
            updates++;
        }

        @Override
        public void renderButton(int mouseX, int mouseY, float partialTicks) {
        }
    }

    private static final class PlainWidget extends Widget {
        private int updates;

        private PlainWidget() {
            super(0, 0, 10, 10, "");
        }

        private void update() {
            updates++;
        }

        @Override
        public void renderButton(int mouseX, int mouseY, float partialTicks) {
        }
    }
}