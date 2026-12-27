package net.vowless.mocapcurios.test;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.TickEvent;
import net.neoforged.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "mocap_curios", value = Dist.CLIENT)
public class TestEvents
{
	@SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent event)
	{
		if (event.phase == TickEvent.Phase.END) { SlotTest.clientTick(); }
	}

	@SubscribeEvent(priority = EventPriority.LOWEST) public static void onServerTick(TickEvent.ServerTickEvent event)
	{
		if (event.phase == TickEvent.Phase.END) { SlotTest.serverTick(event.getServer()); }
	}
}
