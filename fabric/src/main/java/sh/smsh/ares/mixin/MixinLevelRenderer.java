package sh.smsh.ares.mixin;

import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderPassLayouts;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import sh.smsh.ares.fabric.disguise.DisguiseGlowOcclusion;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;

@Mixin(LevelRenderer.class)
public abstract class MixinLevelRenderer {

    @Shadow
    @Final
    private GameRenderer gameRenderer;

    /**
     * 26.4 draws entity outlines into a color-only pass. Disguise glow depth-tests against the
     * scene, so that pass gains the main depth buffer while a disguise is glowing. The depth is
     * not cleared. Vanilla outline pipelines still disable the depth test, so server glow is unchanged.
     */
    @Redirect(
            method = "executeOutline",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Ljava/util/Optional;)Lcom/mojang/renderpearl/api/commands/RenderPass;"
            )
    )
    private RenderPass ares$outlineSceneDepth(
            final CommandEncoder encoder,
            final Supplier<String> name,
            final RenderPassLayout layout,
            final GpuTextureView color,
            final Optional<Vector4fc> clear) {
        if (!DisguiseGlowOcclusion.hasMarks()) {
            return encoder.createRenderPass(name, layout, color, clear);
        }
        return encoder.createRenderPass(
                name,
                RenderPassLayouts.COLOR_DEPTH,
                color,
                clear,
                this.gameRenderer.mainRenderTarget().getDepthTextureView(),
                OptionalDouble.empty());
    }
}
