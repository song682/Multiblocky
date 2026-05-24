package com.example.multiblocky;

import com.example.multiblocky.common.CommonProxy;
import com.example.multiblocky.common.registry.BlockRegistry;
import com.example.multiblocky.common.registry.ItemRegistry;
import com.example.multiblocky.common.registry.RecipeRegistry;
import com.example.multiblocky.gui.GuiHandler;
import com.example.multiblocky.machine.MachineDefinitionRegistry;
import com.example.multiblocky.network.PacketControllerSync;
import com.example.multiblocky.network.PacketToggleMachine;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = MultiBlocky.MODID, name = MultiBlocky.NAME, version = MultiBlocky.VERSION,
        dependencies = "required-after:Forge@[10.13.4.1614,);after:MineTweaker3;after:CraftTweaker;",
        acceptedMinecraftVersions = "[1.7.10]")
public class MultiBlocky {

    public static final String MODID   = "multiblocky";
    public static final String NAME    = "MultiBlocky";
    public static final String VERSION = "1.0.0";

    public static final String CLIENT_PROXY = "com.example.multiblocky.client.ClientProxy";
    public static final String COMMON_PROXY = "com.example.multiblocky.common.CommonProxy";

    public static final SimpleNetworkWrapper NETWORK =
        NetworkRegistry.INSTANCE.newSimpleChannel(MODID);

    public static Logger logger = LogManager.getLogger(NAME);

    @Mod.Instance(MODID)
    public static MultiBlocky instance;

    @SidedProxy(clientSide = CLIENT_PROXY, serverSide = COMMON_PROXY)
    public static CommonProxy proxy;

    // ── preInit ───────────────────────────────────────────────────────────────
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger.info("[MultiBlocky] preInit");

        // 注册方块、物品、TileEntity
        BlockRegistry.registerBlocks();
        ItemRegistry.registerItems();
        BlockRegistry.registerTileEntities();

        // 加载 JSON 机器定义（结构 + GUI + 内置配方）
        MachineDefinitionRegistry.load(event.getModConfigurationDirectory());

        // 注册网络包
        NETWORK.registerMessage(PacketControllerSync.class, PacketControllerSync.class, 0, Side.CLIENT);
        NETWORK.registerMessage(PacketToggleMachine.class, PacketToggleMachine.class, 1, Side.SERVER);

        proxy.preInit(event);
    }

    // ── init ──────────────────────────────────────────────────────────────────
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        logger.info("[MultiBlocky] init");

        GuiHandler.register();

        // 从机器定义中导入内置配方（CraftTweaker 稍后在 postInit 前追加）
        RecipeRegistry.loadRecipes();

        // 注册 CraftTweaker / MineTweaker 集成（Optional）
        registerCT();

        proxy.init(event);
    }

    // ── postInit ──────────────────────────────────────────────────────────────
    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        logger.info("[MultiBlocky] postInit");
        proxy.postInit(event);
    }

    // ── CraftTweaker 注册 ─────────────────────────────────────────────────────
    private void registerCT() {
        try {
            Class.forName("minetweaker.MineTweakerAPI");
            minetweaker.MineTweakerAPI.registerClass(
                com.example.multiblocky.integration.minetweaker.MTRecipe.class);
            minetweaker.MineTweakerAPI.registerClass(
                com.example.multiblocky.integration.minetweaker.MTMachine.class);
            logger.info("[MultiBlocky] CraftTweaker/MineTweaker integration loaded.");
        } catch (ClassNotFoundException e) {
            logger.info("[MultiBlocky] CraftTweaker not found, skipping integration.");
        }
    }
}
