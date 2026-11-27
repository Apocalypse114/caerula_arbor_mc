package net.apocalypse.careunite.core;

import software.bernie.geckolib.animatable.GeoEntity;
import net.apocalypse.careunite.core.IMCRSyncable;

public interface IMCRSyncable extends GeoEntity {
    String getSyncedAnimation();
    void setAnimation(String s);
    void setAnimationProcedure(String s);
}
