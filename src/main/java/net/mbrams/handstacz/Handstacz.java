package net.mbrams.handstacz;

import com.mojang.logging.LogUtils;
import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.client.DiegesisClient;
import com.pockyl.diegesis.api.state.StationSchema;
import com.pockyl.diegesis.api.station.StationType;
import com.tacz.guns.api.resource.ResourceManager;
import net.mbrams.handstacz.client.GunSmithBook;
import net.mbrams.handstacz.logics.StillLogic;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;
import com.tacz.guns.init.ModBlocks;

import static com.tacz.guns.block.AbstractGunSmithTableBlock.FACING;
import static com.tacz.guns.block.GunSmithTableBlockB.PART;

@Mod(Handstacz.MODID)
public class Handstacz {
    public static final String MODID = "handstacz";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Handstacz(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        ResourceManager.registerExportResource(Handstacz.class, "/assets/handstacz/custom/handstacz_pack");

        NeoForge.EVENT_BUS.register(this);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("HELLO FROM COMMON SETUP");
        event.enqueueWork(TaCZStations::init);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {


        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                DiegesisClient.addBehavior(TaCZStations.GUN_SMITH_TABLE.id(), StillBehavior::new);

                DiegesisClient.addBook(TaCZStations.GUN_SMITH_TABLE.id(), GunSmithBook::new);
            });
            LOGGER.info("HELLO FROM CLIENT SETUP");
        }
    }
}

final class TaCZStations {
    static StationType GUN_SMITH_TABLE;

    static void init() {
        GUN_SMITH_TABLE = Diegesis.station(
                        ResourceLocation.fromNamespaceAndPath(Handstacz.MODID, "gun_smith_table")
                )
                .block(ModBlocks.GUN_SMITH_TABLE)
                .schema(StationSchema.builder()
                        .slots("ingredients", 6)
                        .output("result")
                        .build())
                .anchor((level, pos, state) -> state.getValue(PART) == BedPart.HEAD
                        ? pos
                        : pos.relative(state.getValue(FACING)))
                .logic(StillLogic::new)
                .build();

        Diegesis.register(GUN_SMITH_TABLE);
    }
}