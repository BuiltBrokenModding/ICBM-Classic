package icbm.classic.lib.network.lambda.entity;

import icbm.classic.lib.network.lambda.PacketCodexReg;
import io.netty.buffer.Unpooled;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PacketLambdaEntityTest {

    private static final PacketCodexEntity<Entity, Payload> CODEX = createCodex();

    @BeforeAll
    static void registerCodex() {
        PacketCodexReg.register(CODEX);
    }

    @Test
    void encodeAndDecodePreservesEntityIdentityAndUpdates() {
        final Payload source = new Payload();
        source.setHealth(87.5f);
        source.setName("missile-target");
        final PacketLambdaEntity<Payload> packet = new PacketLambdaEntity<>();
        packet.setCodex(CODEX);
        packet.setEntityId(812);
        packet.setDimensionId(7);
        packet.setWriters(CODEX.encodeAsWriters(source));
        final PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());

        packet.encode(buffer);

        final PacketLambdaEntity<Payload> decoded = PacketLambdaEntity.decode(buffer);
        final Payload target = new Payload();
        decoded.getSetters().forEach(setter -> setter.accept(target));
        assertEquals(812, decoded.getEntityId());
        assertEquals(7, decoded.getDimensionId());
        assertEquals(87.5f, target.getHealth());
        assertEquals("missile-target", target.getName());
    }

    private static PacketCodexEntity<Entity, Payload> createCodex() {
        final PacketCodexEntity<Entity, Payload> codex = new PacketCodexEntity<>(
            new ResourceLocation("icbm_test", "packet"),
            new ResourceLocation("icbm_test", "entity_data"),
            entity -> new Payload()
        );
        codex.nodeFloat(Payload::getHealth, Payload::setHealth);
        codex.nodeString(Payload::getName, Payload::setName);
        return codex;
    }

    private static class Payload {
        private float health;
        private String name;

        float getHealth() {
            return health;
        }

        void setHealth(float health) {
            this.health = health;
        }

        String getName() {
            return name;
        }

        void setName(String name) {
            this.name = name;
        }
    }
}