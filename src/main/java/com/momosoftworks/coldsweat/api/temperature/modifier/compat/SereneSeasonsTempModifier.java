package com.momosoftworks.coldsweat.api.temperature.modifier.compat;

import com.momosoftworks.coldsweat.api.temperature.modifier.TempModifier;
import com.momosoftworks.coldsweat.api.util.Temperature;
import com.momosoftworks.coldsweat.config.ConfigSettings;
import com.momosoftworks.coldsweat.data.codec.configuration.SeasonalTempData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.init.ModConfig;

import java.util.function.Function;

/**
 * Special TempModifier class for Serene Seasons
 */
public class SereneSeasonsTempModifier extends TempModifier
{
    public SereneSeasonsTempModifier() {}

    @Override
    public Function<Double, Double> calculate(LivingEntity entity, Temperature.Trait trait)
    {
        if (!ModConfig.seasons.whitelistedDimensions.contains(entity.level().dimension().identifier().toString()))
            return temp -> temp;

        ISeasonState season = SeasonHelper.getSeasonState(entity.level());
        double seasonal = seasonalOffset(season);
        double variation = dailyVariation(entity, season);

        return temp -> temp + seasonal + variation;
    }

    private static double seasonalOffset(ISeasonState season)
    {
        SeasonalTempData spring = ConfigSettings.SPRING_TEMPS.get();
        SeasonalTempData summer = ConfigSettings.SUMMER_TEMPS.get();
        SeasonalTempData autumn = ConfigSettings.AUTUMN_TEMPS.get();
        SeasonalTempData winter = ConfigSettings.WINTER_TEMPS.get();

        double[] points =
                {
                        (winter.getEndTemp() + spring.getStartTemp()) / 2,
                        spring.getMiddleTemp(),
                        (spring.getEndTemp() + summer.getStartTemp()) / 2,
                        summer.getMiddleTemp(),
                        (summer.getEndTemp() + autumn.getStartTemp()) / 2,
                        autumn.getMiddleTemp(),
                        (autumn.getEndTemp() + winter.getStartTemp()) / 2,
                        winter.getMiddleTemp()
                };

        double scaled = yearProgress(season) * points.length;
        int index = Math.floorMod((int)Math.floor(scaled), points.length);
        double partial = scaled - Math.floor(scaled);
        partial = partial * partial * (3 - 2 * partial);
        return Mth.lerp(partial, points[index], points[(index + 1) % points.length]);
    }

    private static double yearProgress(ISeasonState season)
    {
        int daysPerSubSeason = Math.max(1, season.getSubSeasonDuration() / Math.max(1, season.getDayDuration()));
        double dayInSubSeason = Math.floorMod(season.getDay(), daysPerSubSeason);
        double progress = (season.getSubSeason().ordinal() + dayInSubSeason / daysPerSubSeason) / 12.0;
        return progress - Math.floor(progress);
    }

    private static double dailyVariation(LivingEntity entity, ISeasonState season)
    {
        long dayTicks = Math.max(1, season.getDayDuration());
        long clock = entity.level().getOverworldClockTime();
        long day = Math.floorDiv(clock, dayTicks);
        double fraction = (double)Math.floorMod(clock, dayTicks) / dayTicks;
        int salt = entity.level().dimension().identifier().hashCode();

        double slow = noise(day / 4.0 + fraction / 4.0, salt);
        double fast = noise(day + fraction, salt + 1);
        return slow * 0.10 + fast * 0.12;
    }

    private static double noise(double position, int salt)
    {
        long base = (long)Math.floor(position);
        double partial = position - base;
        partial = partial * partial * (3 - 2 * partial);
        return Mth.lerp(partial, hash(base, salt), hash(base + 1, salt));
    }

    private static double hash(long value, int salt)
    {
        long x = value * 0x9E3779B97F4A7C15L + salt * 0xD1B54A32D192ED03L;
        x ^= x >>> 30;
        x *= 0xBF58476D1CE4E5B9L;
        x ^= x >>> 27;
        x *= 0x94D049BB133111EBL;
        x ^= x >>> 31;
        return (x >>> 11) * 0x1.0p-53 * 2.0 - 1.0;
    }
}
