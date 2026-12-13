package net.echoingechodev.hydroponics.jade;


import net.echoingechodev.hydroponics.blocks.FluidChuteBlock;
import net.echoingechodev.hydroponics.blocks.HydroponicPlanterBlock;
import net.echoingechodev.hydroponics.blocks.HydroponicTowerBlock;
import net.echoingechodev.hydroponics.blocks.blockentities.FluidChuteBlockEntity;
import net.echoingechodev.hydroponics.blocks.blockentities.HydroponicPlanterEntity;
import net.echoingechodev.hydroponics.blocks.blockentities.HydroponicTowerEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class HydroponicsJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {

        registration.registerBlockDataProvider(HydroponicsComponentProvider.INSTANCE, HydroponicTowerEntity.class);
        registration.registerBlockDataProvider(HydroponicsComponentProvider.INSTANCE, HydroponicPlanterEntity.class);
        registration.registerBlockDataProvider(HydroponicsComponentProvider.INSTANCE, FluidChuteBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {

        registration.registerBlockComponent(HydroponicsComponentProvider.INSTANCE, HydroponicTowerBlock.class);
        registration.registerBlockComponent(HydroponicsComponentProvider.INSTANCE, HydroponicPlanterBlock.class);
        registration.registerBlockComponent(HydroponicsComponentProvider.INSTANCE, FluidChuteBlock.class);
    }
}
