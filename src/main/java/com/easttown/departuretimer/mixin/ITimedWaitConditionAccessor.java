package com.easttown.departuretimer.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.simibubi.create.content.trains.schedule.condition.TimedWaitCondition;

@Mixin(TimedWaitCondition.class)
public interface ITimedWaitConditionAccessor {
    @Invoker("totalWaitTicks")
    int departuretimer$invokeTotalWaitTicks();
}