package net.liukrast.eg.content.logistics.link;

import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import net.liukrast.eg.content.logistics.board.StringPanelBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class FactoryPanelDisplayTarget extends DisplayTarget {
    @Override
    public void acceptText(int line, List<MutableComponent> text, DisplayLinkContext context) {
        if(!(context.blockEntity() instanceof DisplayCollectorBlockEntity collector)) return;
        List<FactoryPanelPosition> panels = collector.factoryPanelSupport.getLinkedPanels();
        if(panels.isEmpty()) return;
        if (text.size() > 1) {
            collector.setComponent(Component.literal(text.stream().filter(Objects::nonNull).map(MutableComponent::getString)
                    .collect(Collectors.joining("\n"))));
        } else {
            collector.setComponent(text.getFirst());
        }
        collector.factoryPanelSupport.notifyPanels();
    }

    @Override
    public DisplayTargetStats provideStats(DisplayLinkContext context) {
        if(!(context.blockEntity() instanceof DisplayCollectorBlockEntity collector)) return new DisplayTargetStats(0,0,this);
        return collector.factoryPanelSupport.getLinkedPanels()
                .stream()
                .allMatch(pos -> FactoryPanelBehaviour.at(context.level(), pos) instanceof StringPanelBehaviour)
                ? new DisplayTargetStats(256, 100, this) : new DisplayTargetStats(0, 0, this);
    }

    @Override
    public boolean requiresComponentSanitization() {
        return true;
    }
}
