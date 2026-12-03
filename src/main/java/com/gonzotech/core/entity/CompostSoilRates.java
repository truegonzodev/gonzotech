package com.gonzotech.core.entity;
import com.gonzotech.core.block.CompostSoilBlock.Kind;
/** Reference intensity at setchance=100; probability applies the selected per-kind tuning once. */
public final class CompostSoilRates {
    private CompostSoilRates(){}
    public static int defaultChancePercent(Kind kind){
        return switch(kind){
            case CUTE -> 8200;
            case VICIOUS -> 14000;
            case ACTIVE -> 31000;
            case ABSOLUTE -> 44000;
        };
    }
    public static double perDay(Kind kind,int count){
        if(count<=0)return 0;
        double saturation=1-Math.exp(-(count-1)/100.0);
        return switch(kind){
            case CUTE -> .4+1.6*saturation;
            case VICIOUS -> .61*(.4/.61+(2.0-.4)/.61*saturation);
            case ACTIVE -> 1.19*(1.0/1.19)*Math.sqrt(count);
            case ABSOLUTE -> 1.0/7 + (0.8-1.0/7)*saturation;
        };
    }
    public static double sharedRate(Kind kind,int localCount,int neighborhoodCount){
        return neighborhoodCount<=0?0:perDay(kind,neighborhoodCount)*localCount/neighborhoodCount;
    }
    public static double probability(Kind kind,int count,long elapsedTicks,boolean day){
        return probability(kind,count,count,elapsedTicks,day);
    }
    public static double probability(Kind kind,int localCount,int neighborhoodCount,long elapsedTicks,boolean day){
        return probability(kind,localCount,neighborhoodCount,elapsedTicks,day,defaultChancePercent(kind));
    }
    public static double probability(Kind kind,int localCount,int neighborhoodCount,long elapsedTicks,boolean day,int chancePercent){
        if(chancePercent<1 || chancePercent>100000)throw new IllegalArgumentException("chancePercent must be 1..100000");
        if(kind==Kind.CUTE && !day)return 0;
        // Cute soil only gets half the day, while the table expresses full-day throughput.
        // Scale intensity before conversion to probability: no probability > 1 at high debug values.
        return -Math.expm1(-sharedRate(kind,localCount,neighborhoodCount)*elapsedTicks/24000.0*(kind==Kind.CUTE?2:1)*(chancePercent/100.0));
    }
}
