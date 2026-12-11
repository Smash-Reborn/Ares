package sh.smsh.ares.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Interface so disguise outline code can read setup and call {@code create}
 * without classloading a mixin class.
 */
@Mixin(RenderType.class)
public interface MixinRenderTypeAccess {

    @Accessor("state")
    RenderSetup ares$state();

    @Accessor("nonOitPipeline")
    RenderPipeline ares$pipeline();

    @Invoker("create")
    static RenderType ares$create(final String name, final RenderSetup setup) {
        throw new AssertionError();
    }
}
