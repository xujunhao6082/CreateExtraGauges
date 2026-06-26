package net.liukrast.eg.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.FactoryGaugeDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import net.liukrast.deployer.lib.logistics.board.AbstractPanelBehaviour;
import net.liukrast.eg.content.logistics.board.StringPanelBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Stream;

@Mixin(value = FactoryGaugeDisplaySource.class, priority = 1500)
public abstract class FactoryGaugeDisplaySourceMixinSquared {

    @TargetHandler(
            mixin = "net.liukrast.deployer.lib.mixin.FactoryGaugeDisplaySourceMixin",
            name = "provideText"
    )
    @Redirect(
            method = "@MixinSquared:Handler",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/stream/Stream;map(Ljava/util/function/Function;)Ljava/util/stream/Stream;",
                    ordinal = 0
            )
    )
    private <T extends FactoryPanelPosition> Stream<MutableComponent> redirectProvideText(
            Stream<T> originalStream,
            Function<? super T, MutableComponent> originalMapper,
            DisplayLinkContext context,
            DisplayTargetStats stats
    ) {
        return createExtraGauges$mapper(originalStream, context);
    }
    @TargetHandler(
            mixin = "net.liukrast.deployer.lib.mixin.FactoryGaugeDisplaySourceMixin",
            name = "provideFlapDisplayText"
    )
    @Redirect(
            method = "@MixinSquared:Handler",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/stream/Stream;map(Ljava/util/function/Function;)Ljava/util/stream/Stream;",
                    ordinal = 0
            )
    )
    private <T extends FactoryPanelPosition> Stream<MutableComponent> redirectProvideFlapDisplayText(
            Stream<T> originalStream,
            Function<? super T, MutableComponent> originalMapper,
            DisplayLinkContext context,
            DisplayTargetStats stats
    ) {
        return createExtraGauges$mapper(originalStream, context);
    }

    @Unique
    private static <T extends FactoryPanelPosition> Stream<MutableComponent> createExtraGauges$mapper(Stream<T> originalStream, DisplayLinkContext context) {
        return originalStream.flatMap(pos -> {
            var panel = FactoryPanelBehaviour.at(context.level(), pos);
            if(panel instanceof AbstractPanelBehaviour ab) {
                MutableComponent component = ab.getDisplayLinkComponent(context.sourceConfig().getInt("Format") == 0);
                if(panel instanceof StringPanelBehaviour){
                    return Arrays.stream(component.getString().split("\n")).map(Component::literal);
                }
                return Stream.of(component);
            }
            return Stream.empty();
        });
    }
}