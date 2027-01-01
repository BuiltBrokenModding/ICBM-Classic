package icbm.classic.content.blast.gas;

import icbm.classic.config.ConfigMain;
import icbm.classic.content.potion.CustomPotionEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.Vec3i;

/**
 * Created by Robin Seifert on 4/1/2022.
 */
public class BlastDebilitation extends BlastGasBase
{
    public static final int DURATION = 20 * 30; //TODO move to config

    public static final float red = 1f, green = 1f, blue = 1f;

    public BlastDebilitation()
    {
        setDuration(DURATION);
    }

    @Override
    protected boolean canEffectEntities()
    {
        return true;
    }

    @Override
    protected float minGasProtection() {
        return ConfigMain.MIN_DEBILITATION_GAS_PROTECTION.get().floatValue();
    }

    @Override
    protected void applyEffect(final LivingEntity entity, final int hitCount)
    {
        entity.addPotionEffect(new CustomPotionEffect(Effects.POISON, 18 * 20, 0)); //TODO scale and make configurable
        entity.addPotionEffect(new CustomPotionEffect(Effects.MINING_FATIGUE, 20 * 60, 0));
        entity.addPotionEffect(new CustomPotionEffect(Effects.SLOWNESS, 20 * 60, 2));
    }

    @Override
    protected float getParticleColorRed(final Vec3i pos)
    {
        return red;
    }

    @Override
    protected float getParticleColorGreen(final Vec3i pos)
    {
        return green;
    }

    @Override
    protected float getParticleColorBlue(final Vec3i pos)
    {
        return blue;
    }
}
