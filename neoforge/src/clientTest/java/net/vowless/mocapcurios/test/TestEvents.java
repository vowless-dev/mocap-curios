package net.vowless.mocapcurios.test;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import top.theillusivec4.curios.common.data.CuriosSlotResources;

@EventBusSubscriber(modid = "mocap_curios", value = Dist.CLIENT)
public class TestEvents
{
	@SubscribeEvent public static void onClientTick(ClientTickEvent.Post event)
	{
		SlotTest.clientTick();
	}

	@SubscribeEvent(priority = EventPriority.LOWEST) public static void onServerTick(ServerTickEvent.Post event)
	{
		SlotTest.serverTick(event.getServer());
	}

	/** This version of Curios forgets all slots after "/reload" and loads them only when the server starts. */
	@SubscribeEvent(priority = EventPriority.HIGHEST) public static void onReload(OnDatapackSyncEvent event)
	{
		if (event.getPlayer() == null) { CuriosSlotResources.SERVER.populateData(); }
	}
}
