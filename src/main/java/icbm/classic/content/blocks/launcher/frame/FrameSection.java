package icbm.classic.content.blocks.launcher.frame;

import net.minecraft.util.IStringSerializable;

public enum FrameSection implements IStringSerializable {
    BASE("base", "launcher_frame_base"),
    MIDDLE("middle", "launcher_frame"),
    TOP("top", "launcher_frame_top");

    private final String name;
    private final String modelName;

    FrameSection(String name, String modelName) {
        this.name = name;
        this.modelName = modelName;
    }

    @Override
    public String getName() {
        return name;
    }

    public String getModelName() {
        return modelName;
    }

    @Override
    public String toString() {
        return name;
    }
}