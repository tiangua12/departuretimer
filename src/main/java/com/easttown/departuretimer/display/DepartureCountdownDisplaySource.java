package com.easttown.departuretimer.display;

import com.easttown.departuretimer.mixin.ITimedWaitConditionAccessor;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.schedule.ScheduleRuntime;
import com.simibubi.create.content.trains.schedule.condition.ScheduleWaitCondition;
import com.simibubi.create.content.trains.schedule.condition.ScheduledDelay;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.CreateLang;
import com.google.common.collect.ImmutableList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class DepartureCountdownDisplaySource extends SingleLineDisplaySource {

    private static final String KEY_MODE = "Mode";
    private static final String KEY_THRESHOLD = "Threshold";
    private static final String KEY_FORMAT = "Format";

    @Override
    protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof StationBlockEntity stationBE))
            return EMPTY_LINE;

        GlobalStation station = stationBE.getStation();
        if (station == null) return EMPTY_LINE;

        Train train = station.getPresentTrain();
        if (train == null) return EMPTY_LINE;

        ScheduleRuntime runtime = train.runtime;
        if (runtime.getSchedule() == null) return EMPTY_LINE;
        if (runtime.paused) return EMPTY_LINE;
        if (runtime.state != ScheduleRuntime.State.POST_TRANSIT) return EMPTY_LINE;

        if (runtime.currentEntry >= runtime.getSchedule().entries.size()) return EMPTY_LINE;
        var entry = runtime.getSchedule().entries.get(runtime.currentEntry);
        var conditions = entry.conditions;
        if (conditions.isEmpty()) return EMPTY_LINE;

        CompoundTag sourceConfig = context.sourceConfig();
        int mode = sourceConfig.contains(KEY_MODE) ? sourceConfig.getInt(KEY_MODE) : 0;
        int threshold = sourceConfig.contains(KEY_THRESHOLD) ? sourceConfig.getInt(KEY_THRESHOLD) : 5;
        if (threshold < 1) threshold = 1;
        String format = sourceConfig.contains(KEY_FORMAT) ? sourceConfig.getString(KEY_FORMAT) : "{}s";

        for (int groupIdx = 0; groupIdx < conditions.size(); groupIdx++) {
            if (groupIdx >= runtime.conditionProgress.size() || groupIdx >= runtime.conditionContext.size())
                continue;

            int progress = runtime.conditionProgress.get(groupIdx);
            var group = conditions.get(groupIdx);
            if (progress >= group.size()) continue;

            ScheduleWaitCondition cond = group.get(progress);
            if (!(cond instanceof ScheduledDelay delay)) continue;

            int totalTicks = ((ITimedWaitConditionAccessor) delay).departuretimer$invokeTotalWaitTicks();
            if (totalTicks <= 0) continue;

            CompoundTag tag = runtime.conditionContext.get(groupIdx);
            int elapsedTicks = tag.getInt("Time");

            int elapsedSeconds = elapsedTicks / 20;
            int remainingSeconds = (totalTicks - elapsedTicks) / 20;
            if (remainingSeconds < 0) remainingSeconds = 0;

            int displaySeconds = (mode == 0) ? remainingSeconds : elapsedSeconds;
            if (displaySeconds > 0 && displaySeconds <= threshold) {
                String formatted = format.replace("{}", String.valueOf(displaySeconds));
                return Component.literal(formatted);
            }
            return EMPTY_LINE;
        }

        return EMPTY_LINE;
    }

    @Override
    protected boolean allowsLabeling(DisplayLinkContext context) {
        return false;
    }

    @Override
    protected String getTranslationKey() {
        return "departure_countdown";
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        if (isFirstLine) {
            builder.addTextInput(0, 137, (e, t) -> {
                e.setValue(context.sourceConfig().getString(KEY_FORMAT));
                t.withTooltip(ImmutableList.of(CreateLang.translateDirect("display_source.departure_countdown.format_tooltip")));
            }, KEY_FORMAT);
        } else {
            builder.addSelectionScrollInput(0, 75, (si, l) -> {
                si.forOptions(CreateLang.translatedOptions("display_source.departure_countdown", "countdown", "elapsed"))
                        .titled(CreateLang.translateDirect("display_source.departure_countdown.mode"));
                si.setState(context.sourceConfig().getInt(KEY_MODE));
            }, KEY_MODE);

            builder.addScrollInput(80, 27, (si, l) -> {
                si.titled(CreateLang.translateDirect("display_source.departure_countdown.threshold"))
                        .withRange(1, 120)
                        .withShiftStep(15);
                si.setState(context.sourceConfig().getInt(KEY_THRESHOLD));
                l.withSuffix("s");
            }, KEY_THRESHOLD);
        }
    }
}